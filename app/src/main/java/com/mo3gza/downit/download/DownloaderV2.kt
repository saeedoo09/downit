package com.mo3gza.downit.download

import android.app.PendingIntent
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.os.SystemClock
import android.util.Log
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.snapshots.SnapshotStateMap
import com.mo3gza.downit.App
import com.mo3gza.downit.R
import com.mo3gza.downit.download.Task.DownloadState
import com.mo3gza.downit.download.Task.DownloadState.Canceled
import com.mo3gza.downit.download.Task.DownloadState.Completed
import com.mo3gza.downit.download.Task.DownloadState.Error
import com.mo3gza.downit.download.Task.DownloadState.FetchingInfo
import com.mo3gza.downit.download.Task.DownloadState.Idle
import com.mo3gza.downit.download.Task.DownloadState.Paused
import com.mo3gza.downit.download.Task.DownloadState.ReadyWithInfo
import com.mo3gza.downit.download.Task.DownloadState.Running
import com.mo3gza.downit.download.Task.RestartableAction
import com.mo3gza.downit.download.Task.RestartableAction.Download
import com.mo3gza.downit.download.Task.RestartableAction.FetchInfo
import com.mo3gza.downit.download.Task.TypeInfo
import com.mo3gza.downit.util.AUTO_RESUME
import com.mo3gza.downit.util.CELLULAR_DOWNLOAD
import com.mo3gza.downit.util.DownloadUtil
import com.mo3gza.downit.util.FailureKind
import com.mo3gza.downit.util.FailureReporter
import com.mo3gza.downit.util.FileUtil
import com.mo3gza.downit.util.MAX_CONCURRENT
import com.mo3gza.downit.util.NotificationUtil
import com.mo3gza.downit.util.PreferenceUtil
import com.mo3gza.downit.util.PreferenceUtil.getBoolean
import com.mo3gza.downit.util.PreferenceUtil.getInt
import com.mo3gza.downit.util.ProgressParser
import com.mo3gza.downit.util.QUEUE_SUMMARY
import com.mo3gza.downit.util.RETRY_COUNT
import com.mo3gza.downit.util.RETRY_DELAY
import com.mo3gza.downit.util.RETRY_MAX_DELAY
import com.mo3gza.downit.util.VideoInfo
import com.mo3gza.downit.util.messageRes
import com.mo3gza.downit.util.toCompactSize
import com.mo3gza.downit.util.toEtaText
import com.mo3gza.downit.util.toSpeedText
import com.yausername.youtubedl_android.YoutubeDL
import java.io.File
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap
import kotlin.coroutines.cancellation.CancellationException
import kotlin.random.Random
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.job
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.core.component.KoinComponent

private const val TAG = "DownloaderV2"

interface DownloaderV2 {
    fun getTaskStateMap(): SnapshotStateMap<Task, Task.State>

    fun cancel(task: Task): Boolean

    fun cancel(taskId: String): Boolean = find(taskId)?.let { cancel(it) } ?: false

    /** Starts a failed, canceled or paused task again from where it stopped. */
    fun restart(task: Task)

    /** Stops a task but keeps what was downloaded; [resume] continues from there. */
    fun pause(task: Task): Boolean

    fun pause(taskId: String): Boolean = find(taskId)?.let { pause(it) } ?: false

    fun resume(task: Task)

    fun resume(taskId: String) {
        find(taskId)?.let { resume(it) }
    }

    /** 1 high, 0 normal, -1 low. */
    fun setPriority(task: Task, priority: Int)

    /** Puts a waiting task right before [before] in the queue; last when [before] is null. */
    fun move(task: Task, before: Task?) {}

    /** Starts right after what is downloading now. */
    fun moveFirst(task: Task) {
        QueueRules.next(getTaskStateMap().toMap())?.let { move(task, it) }
    }

    fun moveLast(task: Task) = move(task, null)

    /** Whether a failure is retried on its own (the switch in the download card). */
    fun setAutoRetry(task: Task, enabled: Boolean) {}

    /** Asks the original page/link for a fresh address, then continues the same partial file. */
    fun refreshLink(task: Task)

    fun pauseAll() = getTaskStateMap().keys.toList().forEach { pause(it) }

    fun resumeAll() =
        getTaskStateMap().filterValues { it.downloadState is Paused }.keys.toList().forEach { resume(it) }

    /** Enqueue a [Task] with an empty [Task.State] */
    fun enqueue(task: Task)

    fun enqueue(task: Task, state: Task.State)

    fun enqueue(taskWithState: TaskFactory.TaskWithState) {
        val (task, state) = taskWithState
        enqueue(task, state)
    }

    fun remove(task: Task): Boolean

    /** The network or the mobile-data switch changed: start what may run now. */
    fun onNetworkRuleChanged() {}

    /** False while on mobile data with "Use mobile data to download" off: new downloads wait for Wi-Fi. */
    fun canStartNow(): Boolean = true

    private fun find(taskId: String): Task? = getTaskStateMap().keys.find { it.id == taskId }
}

internal object FakeDownloaderV2 : DownloaderV2 {
    override fun getTaskStateMap(): SnapshotStateMap<Task, Task.State> = mutableStateMapOf()

    override fun cancel(task: Task): Boolean = false

    override fun restart(task: Task) {}

    override fun pause(task: Task): Boolean = false

    override fun resume(task: Task) {}

    override fun setPriority(task: Task, priority: Int) {}

    override fun refreshLink(task: Task) {}

    override fun enqueue(task: Task) {}

    override fun enqueue(task: Task, state: Task.State) {}

    override fun remove(task: Task): Boolean = true
}

/** One line for a running task: "45% · 2.1 MB/s · 0:30 left" (parts the parser couldn't read are left out). */
fun Running.statusLine(context: Context): String =
    listOfNotNull(
            progress.takeIf { it >= 0 }?.let { "${(it * 100).toInt()}%" },
            speed.toSpeedText().takeIf { it.isNotEmpty() },
            eta.toEtaText().takeIf { it.isNotEmpty() }?.let { context.getString(R.string.time_left, it) },
        )
        .joinToString(" · ")

/**
 * The download queue. Tasks run by priority (then age), up to the user's
 * limit at once. A pause keeps every byte on disk; a failure is retried with
 * growing waits; an expired link is refreshed once; and the whole queue is
 * saved continuously, so closing the app or restarting the phone picks it up
 * again where it stopped.
 */
@OptIn(FlowPreview::class)
class DownloaderV2Impl(private val appContext: Context) : DownloaderV2, KoinComponent {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val taskStateMap = mutableStateMapOf<Task, Task.State>()
    private val snapshotFlow = snapshotFlow { taskStateMap.toMap() }

    /** Last progress time per task, for the active-time clock behind the average speed. */
    private val lastTick = ConcurrentHashMap<String, Long>()
    private val lastNotified = ConcurrentHashMap<String, Long>()
    private val retryJobs = ConcurrentHashMap<String, Job>()

    // What finished since the queue was last empty, for the one summary notification.
    private val batchNotificationIds = mutableListOf<Int>()
    private var batchFailed = 0
    private var batchBytes = 0L

    init {
        registerAutoResume()
        scope.launch(Dispatchers.Default) {
            snapshotFlow
                .onEach { doYourWork() }
                .map { it.countRunning() }
                .distinctUntilChanged()
                .collect {
                    if (it > 0) App.startService()
                    else {
                        App.stopService()
                        onQueueIdle()
                    }
                }
        }

        scope.launch(Dispatchers.IO) {
            // don't write before we read
            enqueueFromBackup()

            snapshotFlow
                .map { it.filter { it.value.downloadState !is Completed } }
                .distinctUntilChanged()
                .collect { PreferenceUtil.encodeTaskListBackup(it) }
        }
    }

    /**
     * Brings back the queue saved before the app was closed, killed or the phone
     * restarted. Unless the user turned it off, everything that was running or
     * waiting carries on; what the user paused stays paused.
     */
    private fun enqueueFromBackup() {
        val carryOn = AUTO_RESUME.getBoolean()
        var carried = 0
        PreferenceUtil.decodeTaskListBackup()
            .filter { it.value.downloadState !is Completed }
            .forEach { (task, state) ->
                val canDownload = state.videoInfo != null || task.type is TypeInfo.DirectFile
                val downloadState =
                    when (val pre = state.downloadState) {
                        is FetchingInfo,
                        Idle -> if (carryOn) Idle else Paused(FetchInfo)
                        is Running ->
                            if (carryOn) (if (canDownload) ReadyWithInfo else Idle)
                            else Paused(Download, pre.progress)
                        ReadyWithInfo ->
                            if (carryOn) (if (canDownload) ReadyWithInfo else Idle) else Paused(Download)
                        else -> pre
                    }
                if (carryOn && downloadState !is Paused && state.downloadState.let { it is Running || it is FetchingInfo || it == ReadyWithInfo || it == Idle })
                    carried++
                // Straight into the map: it keeps the place it had.
                taskStateMap += task to state.copy(downloadState = downloadState, meta = state.meta.copy(retryAt = 0))
            }
        if (carried > 0)
            NotificationUtil.notifySummary(
                appContext.getString(R.string.app_name),
                appContext.getString(R.string.resumed_after_restart, carried),
            )
    }

    private fun Map<Task, Task.State>.countRunning(): Int = count { (_, state) -> QueueRules.holdsSlot(state.downloadState) }

    override fun getTaskStateMap(): SnapshotStateMap<Task, Task.State> = taskStateMap

    override fun enqueue(task: Task) {
        val title = (task.type as? TypeInfo.DirectFile)?.fileName ?: task.url
        enqueue(task, Task.State(Idle, null, Task.ViewState(url = task.url, title = title)))
    }

    /** The order key given to the newest task. */
    private var lastKey = 0L

    override fun enqueue(task: Task, state: Task.State) {
        synchronized(stateLock) {
            // A playlist adds its videos within the same millisecond: each still gets its own
            // place, so they download in the playlist's order.
            val key = maxOf(state.meta.orderKey, lastKey + 1)
            lastKey = key
            val meta = if (key == state.meta.orderKey) state.meta else state.meta.copy(position = key)
            taskStateMap += task to state.copy(meta = meta)
        }
    }

    /** The caller stops the task first; this also drops its notification and any half-downloaded direct file. */
    override fun remove(task: Task): Boolean {
        if (!taskStateMap.contains(task)) return false
        retryJobs.remove(task.id)?.cancel()
        (task.type as? TypeInfo.DirectFile)?.let { DirectDownloader(task.id, it.size, true).discard() }
        NotificationUtil.cancelNotification(task.notificationId)
        lastTick.remove(task.id)
        lastNotified.remove(task.id)
        // A worker that is still winding down may read the task once more (a last
        // progress line, its notification title): keep the final state for it.
        taskStateMap[task]?.let {
            removedStates[task] = it
            // Long enough for any worker to wind down; then it's dropped, so this never grows.
            scope.launch { delay(60_000); removedStates.remove(task) }
        }
        taskStateMap.remove(task)
        return true
    }

    override fun cancel(task: Task): Boolean = task.stop(paused = false)

    override fun pause(task: Task): Boolean = task.stop(paused = true)

    override fun restart(task: Task) = resume(task)

    override fun resume(task: Task) {
        if (!taskStateMap.contains(task)) return
        retryJobs.remove(task.id)?.cancel()
        task.updateMeta { it.copy(userPaused = false, attempts = 0, retryAt = 0) }
        NotificationUtil.cancelNotification(task.notificationId)
        task.restartImpl()
    }

    override fun setPriority(task: Task, priority: Int) {
        if (taskStateMap.contains(task)) task.updateMeta { it.copy(priority = priority.coerceIn(-1, 1)) }
    }

    override fun move(task: Task, before: Task?) {
        synchronized(stateLock) {
            QueueRules.move(taskStateMap.toMap(), task, before).forEach { (t, meta) -> t.updateMeta { meta } }
        }
    }

    override fun setAutoRetry(task: Task, enabled: Boolean) {
        if (taskStateMap.contains(task)) task.updateMeta { it.copy(autoRetry = enabled) }
    }

    override fun refreshLink(task: Task) {
        if (!taskStateMap.contains(task)) return
        val ds = task.downloadState
        if (ds is Running || ds is FetchingInfo || ds is Completed) return
        retryJobs.remove(task.id)?.cancel()
        task.updateMeta { it.copy(finalUrl = "", renewed = false, userPaused = false, attempts = 0, retryAt = 0) }
        NotificationUtil.cancelNotification(task.notificationId)
        // yt-dlp reads the page again (the old format URLs are what expired); the
        // direct engine probes the original link again and keeps its saved parts.
        task.downloadState = if (task.type is TypeInfo.DirectFile) ReadyWithInfo else Idle
    }

    private val removedStates = ConcurrentHashMap<Task, Task.State>()

    private var Task.state: Task.State
        get() = taskStateMap[this] ?: removedStates[this]
            ?: Task.State(Canceled(action = Task.RestartableAction.Download), null, Task.ViewState())
        set(value) {
            taskStateMap[this] = value
        }

    /**
     * Every read-modify-write of a task's state goes through here. Progress
     * arrives on worker threads while pause/cancel run on the main thread;
     * without one lock a late progress line could turn a paused task back
     * into a running one.
     */
    private val stateLock = Any()

    private inline fun Task.mutate(change: (Task.State) -> Task.State?) {
        synchronized(stateLock) {
            val cur = taskStateMap[this] ?: return
            change(cur)?.let { taskStateMap[this] = it }
        }
    }

    private var Task.downloadState: DownloadState
        get() = state.downloadState
        set(value) = mutate { it.copy(downloadState = value) }

    private var Task.info: VideoInfo?
        get() = state.videoInfo
        set(value) = mutate { it.copy(videoInfo = value) }

    private var Task.viewState: Task.ViewState
        get() = state.viewState
        set(value) = mutate { it.copy(viewState = value) }

    private fun Task.downloadStateOrNull(): DownloadState? = taskStateMap[this]?.downloadState

    private val Task.meta: Task.Meta
        get() = taskStateMap[this]?.meta ?: Task.Meta()

    private fun Task.updateMeta(change: (Task.Meta) -> Task.Meta) = mutate { it.copy(meta = change(it.meta)) }

    private val Task.notificationId: Int
        get() = id.hashCode()

    override fun canStartNow(): Boolean =
        CELLULAR_DOWNLOAD.getBoolean() || runCatching { !App.connectivityManager.isActiveNetworkMetered }.getOrDefault(true)

    override fun onNetworkRuleChanged() {
        scope.launch(Dispatchers.Default) { doYourWork() }
    }

    private val queueLock = Any()

    /** Starts the next waiting task: highest priority first, then the oldest. */
    private fun doYourWork() = synchronized(queueLock) { startNext() }

    private fun startNext() {
        if (!QueueRules.hasFreeSlot(taskStateMap.values, MAX_CONCURRENT.getInt())) return
        // Mobile data with the switch off: what waits stays queued until Wi-Fi (or the switch).
        if (!canStartNow()) return

        val task = QueueRules.next(taskStateMap.toMap()) ?: return
        val state = taskStateMap[task] ?: return
        run {
                // One bad task must never stop the queue: mark it failed and move on.
                runCatching {
                        when (state.downloadState) {
                            Idle -> task.prepare()
                            ReadyWithInfo -> task.download()
                            else -> Unit
                        }
                    }
                    .onFailure {
                        Log.e(TAG, "task ${task.id} could not start", it)
                        val action = if (state.downloadState == Idle) FetchInfo else Download
                        task.downloadState = Error(throwable = it, action = action)
                    }
            }
    }

    private fun Task.prepare() {
        when (type) {
            is TypeInfo.CustomCommand -> execute()
            // A direct file needs no info from yt-dlp: it's ready as soon as it's queued.
            is TypeInfo.DirectFile -> downloadState = ReadyWithInfo
            else -> fetchInfo()
        }
    }

    /** Launches [block] and marks the task with its job before it can report anything. */
    private fun Task.launchTracked(
        makeState: (Job) -> DownloadState,
        block: suspend CoroutineScope.() -> Unit,
    ) {
        val job = scope.launch(Dispatchers.Default, start = CoroutineStart.LAZY, block = block)
        downloadState = makeState(job)
        lastTick.remove(id)
        job.start()
    }

    private fun Task.fetchInfo() {
        val task = this
        val playlistIndex = (type as? TypeInfo.Playlist)?.index
        launchTracked({ FetchingInfo(job = it, taskId = id) }) {
            task.fetchWithRetry(playlistIndex)
                .onSuccess { fetched ->
                    // A pause or cancel that landed while yt-dlp was answering wins.
                    mutate { st ->
                        if (st.downloadState !is FetchingInfo) null
                        else st.copy(videoInfo = fetched, viewState = Task.ViewState.fromVideoInfo(fetched), downloadState = ReadyWithInfo)
                    }
                }
                .onFailure { throwable -> task.handleFailure(throwable, FetchInfo) }
        }
    }

    /** Info fetch with a couple of quick retries on transient network trouble. */
    private suspend fun Task.fetchWithRetry(playlistIndex: Int?): Result<VideoInfo> {
        var result =
            DownloadUtil.fetchVideoInfoFromUrl(url = url, playlistIndex = playlistIndex, preferences = preferences, taskKey = id)
        var tries = 0
        while (result.isFailure && tries < 2) {
            val error = result.exceptionOrNull() ?: break
            if (error is YoutubeDL.CanceledException || !FailureKind.classify(error).retryable) break
            tries++
            delay(1500L * tries)
            result =
                DownloadUtil.fetchVideoInfoFromUrl(url = url, playlistIndex = playlistIndex, preferences = preferences, taskKey = id)
        }
        return result
    }

    private fun Task.download() {
        when (type) {
            is TypeInfo.CustomCommand -> execute()
            is TypeInfo.DirectFile -> directDownload(type)
            else -> {
                val videoInfo = info
                // Restored without its info (old backup): fetch it again first.
                if (videoInfo == null) downloadState = Idle else ytDlpDownload(videoInfo)
            }
        }
    }

    private fun Task.ytDlpDownload(videoInfo: VideoInfo) {
        val task = this
        launchTracked({ Running(job = it, taskId = id) }) {
            val job = coroutineContext.job
            DownloadUtil.downloadVideo(
                    videoInfo = videoInfo,
                    taskId = id,
                    downloadPreferences = preferences,
                    isCancelled = { !job.isActive || task.downloadStateOrNull() !is Running },
                    progressCallback = { percent, etaSeconds, text ->
                        val p = ProgressParser.parse(text)
                        task.onProgress(
                            progress = (p.percent ?: percent) / 100f,
                            speed = p.speed,
                            eta = if (p.eta >= 0) p.eta else etaSeconds,
                            downloaded = p.downloaded,
                            total = p.total,
                            part = p.part,
                            partCount = p.partCount,
                            text = text,
                        )
                    },
                )
                .onSuccess { pathList -> task.complete(pathList.firstOrNull()) }
                .onFailure { throwable -> task.handleFailure(throwable, Download) }
        }
    }

    /** Plain file: fetched in parts by [DirectDownloader], then moved to the download folder. */
    private fun Task.directDownload(file: TypeInfo.DirectFile) {
        val task = this
        launchTracked({ Running(job = it, taskId = id) }) {
            try {
                val engine = DirectDownloader(id, file.size, meta.resumable)
                var link = meta.finalUrl
                if (link.isBlank()) {
                    // First start, or the old address expired: ask the original link again.
                    val probe = DirectProbe.probe(url).getOrThrow()
                    if (!probe.isFile) throw IOException("This link no longer points to a file")
                    if (file.size > 0 && probe.size > 0 && probe.size != file.size) {
                        engine.discard()
                        throw IOException("The file at this link changed")
                    }
                    link = probe.finalUrl
                    task.updateMeta { it.copy(finalUrl = link, resumable = probe.resumable, totalBytes = probe.size) }
                }
                var lastBytes = engine.savedBytes()
                val part =
                    engine.run(link) { p ->
                        task.updateMeta { it.copy(downloadedBytes = it.downloadedBytes + (p.downloaded - lastBytes).coerceAtLeast(0)) }
                        lastBytes = p.downloaded
                        task.onProgress(
                            progress = if (p.total > 0) p.downloaded.toFloat() / p.total else -1f,
                            speed = p.speed,
                            eta = if (p.speed > 0 && p.total > 0) (p.total - p.downloaded) / p.speed else -1,
                            downloaded = p.downloaded,
                            total = p.total,
                            part = p.activeParts,
                            partCount = p.parts,
                            text = "",
                            countBytes = false,
                        )
                    }
                val saved = DirectFiles.finish(task, part, file)
                task.complete(saved)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                if (e is NotResumableException) {
                    // The server stopped honouring ranges: start the file over on the next try.
                    DirectDownloader(id, file.size, false).discard()
                    task.updateMeta { it.copy(resumable = false) }
                }
                task.handleFailure(e, Download)
            }
        }
    }

    private fun Task.onProgress(
        progress: Float,
        speed: Long,
        eta: Long,
        downloaded: Long,
        total: Long,
        part: Int,
        partCount: Int,
        text: String,
        countBytes: Boolean = true,
    ) {
        var stillRunning = false
        mutate { st ->
            val pre = st.downloadState as? Running ?: return@mutate null
            stillRunning = true
            st.copy(
                downloadState =
                    pre.copy(
                        progress = progress,
                        progressText = text,
                        speed = speed,
                        eta = eta,
                        downloaded = downloaded,
                        total = total,
                        part = part,
                        partCount = partCount,
                    )
            )
        }
        if (!stillRunning) return
        val now = SystemClock.elapsedRealtime()
        val dt = lastTick.put(id, now)?.let { (now - it).coerceIn(0, 5000) } ?: 0
        updateMeta { m ->
            // A stream switch (video → audio) starts counting from zero again.
            val base = if (downloaded < m.attemptStartBytes) downloaded else m.attemptStartBytes
            val realProgress = downloaded - base > 1_000_000
            m.copy(
                // yt-dlp only reports speed, so its byte count is speed × time.
                downloadedBytes = if (countBytes) m.downloadedBytes + speed * dt / 1000 else m.downloadedBytes,
                totalBytes = if (total > 0) total else m.totalBytes,
                activeMillis = m.activeMillis + dt,
                attemptStartBytes = if (realProgress) downloaded else base,
                attempts = if (realProgress) 0 else m.attempts,
                renewed = if (realProgress) false else m.renewed,
                failureReason = "",
            )
        }
        // The shade doesn't need more than one update a second.
        if (now - (lastNotified[id] ?: 0) >= 1000 && downloadState is Running) {
            lastNotified[id] = now
            NotificationUtil.notifyProgress(
                notificationId = notificationId,
                progress = (progress * 100).toInt(),
                text = (downloadState as? Running)?.statusLine(appContext),
                title = viewState.title,
                taskId = id,
            )
        }
    }

    private fun Task.complete(filePath: String?) {
        lastTick.remove(id)
        val fileSize = filePath?.let { File(it).length() }?.takeIf { it > 0 }
        var size = 0L
        var finished = false
        // One locked check-and-set: stopped by the user in the same moment it finished
        // keeps it stopped, and a pause can't land between the check and the write.
        mutate { st ->
            if (st.downloadState !is Running) null
            else {
                finished = true
                size = fileSize ?: st.meta.totalBytes
                st.copy(
                    downloadState = Completed(filePath),
                    meta =
                        st.meta.copy(
                            finishedAt = System.currentTimeMillis(),
                            filePath = filePath.orEmpty(),
                            totalBytes = size,
                            attempts = 0,
                        ),
                )
            }
        }
        if (!finished) return
        synchronized(batchNotificationIds) {
            batchNotificationIds += notificationId
            batchBytes += size
        }
        val text =
            appContext.getString(if (filePath == null) R.string.status_completed else R.string.download_finish_notification)
        val open =
            FileUtil.createIntentForOpeningFile(filePath)?.let {
                PendingIntent.getActivity(appContext, notificationId, it, PendingIntent.FLAG_IMMUTABLE)
            }
        NotificationUtil.finishNotification(notificationId, title = viewState.title, text = text, intent = open)
    }

    private fun isExpiredLink(t: Throwable): Boolean {
        if (t is LinkExpiredException) return true
        return QueueRules.isExpiredLinkMessage(t.message)
    }

    /**
     * A failure: refresh an expired link once, retry network trouble with
     * growing waits (10s, 20s, 40s... up to the cap, a little random so
     * several tasks don't all hit the server together), and only then give up.
     */
    private fun Task.handleFailure(throwable: Throwable, action: RestartableAction) {
        // A pause or cancel stops the process on purpose: the state is already set.
        if (throwable is YoutubeDL.CanceledException || throwable is CancellationException) return
        val current = downloadStateOrNull() ?: return
        if (!QueueRules.acceptsFailure(current)) return
        lastTick.remove(id)
        val kind = FailureKind.classify(throwable)

        if (type !is TypeInfo.CustomCommand && isExpiredLink(throwable) && !meta.renewed) {
            Log.i(TAG, "link expired, fetching a fresh one: $id")
            val next = if (type is TypeInfo.DirectFile) ReadyWithInfo else Idle
            // yt-dlp: fetch the page again, then continue the same .part files.
            // Direct file: ask the original link for a new address, keep the saved parts.
            mutate { st ->
                if (st.downloadState is Paused || st.downloadState is Canceled) null
                else st.copy(downloadState = next, meta = st.meta.copy(renewed = true, finalUrl = ""))
            }
            return
        }

        val reason = appContext.getString(kind.messageRes(fetching = action == FetchInfo))
        var failed = false
        mutate { st ->
            // Checked again under the lock: a pause that just landed stays a pause.
            if (!QueueRules.acceptsFailure(st.downloadState)) null
            else {
                failed = true
                st.copy(downloadState = Error(throwable = throwable, action = action), meta = st.meta.copy(failureReason = reason))
            }
        }
        if (!failed) return

        val maxRetries = if (meta.autoRetry) RETRY_COUNT.getInt().coerceIn(0, 10) else 0
        val offline = App.connectivityManager.activeNetwork == null
        if (kind.retryable && offline && meta.autoRetry) {
            // No attempt spent: registerAutoResume() picks it up the moment a connection returns.
            updateMeta { it.copy(failureReason = appContext.getString(R.string.waiting_network)) }
            return
        }
        if (kind.retryable && meta.attempts < maxRetries) {
            val n = meta.attempts
            val base = RETRY_DELAY.getInt().coerceIn(1, 600).toLong()
            val cap = RETRY_MAX_DELAY.getInt().coerceIn(5, 3600).toLong()
            val waitMs = QueueRules.retryDelayMs(n, base, cap, jitter = Random.nextDouble(0.8, 1.2))
            updateMeta { it.copy(attempts = n + 1, retryAt = System.currentTimeMillis() + waitMs) }
            Log.w(TAG, "retry ${n + 1}/$maxRetries for $id in ${waitMs}ms: ${throwable.message}")
            retryJobs[id] =
                scope.launch {
                    delay(waitMs)
                    withContext(Dispatchers.Main) {
                        retryJobs.remove(id)
                        if (taskStateMap.contains(this@handleFailure) && downloadState is Error) {
                            updateMeta { it.copy(retryAt = 0) }
                            restartImpl()
                        }
                    }
                }
            return
        }

        synchronized(batchNotificationIds) { batchFailed++ }
        FailureReporter.report(url, kind)
        NotificationUtil.notifyError(
            title = viewState.title,
            textId = kind.messageRes(fetching = action == FetchInfo),
            notificationId = notificationId,
            report = throwable.stackTraceToString(),
        )
    }

    /** Pause ([paused] = true, files kept, never auto-resumed) or cancel a task. */
    private fun Task.stop(paused: Boolean): Boolean {
        if (!taskStateMap.contains(this)) return false
        retryJobs.remove(id)?.cancel()
        fun stoppedState(action: RestartableAction, progress: Float?): DownloadState =
            if (paused) Paused(action, progress) else Canceled(action, progress)

        // Read and replace the state under one lock, so a finish or a retry landing in
        // between can't be overwritten (or overwrite this stop).
        var pre: DownloadState? = null
        mutate { st ->
            pre = st.downloadState
            when (val cur = st.downloadState) {
                is DownloadState.Cancelable ->
                    st.copy(downloadState = stoppedState(cur.action, (cur as? Running)?.progress?.takeIf { it >= 0 }))
                else -> QueueRules.stoppedFromWaiting(cur, paused)?.let { st.copy(downloadState = it) }
            }
        }
        when (val pre = pre) {
            is DownloadState.Cancelable -> {
                val progress = (pre as? Running)?.progress?.takeIf { it >= 0 }
                lastTick.remove(id)
                // yt-dlp: kill the process; its .part / .ytdl files stay for the resume.
                if (type !is TypeInfo.DirectFile) runCatching { YoutubeDL.destroyProcessById(pre.taskId) }
                pre.job.cancel()
                if (paused) {
                    val total = meta.totalBytes
                    NotificationUtil.notifyPaused(
                        title = viewState.title,
                        notificationId = notificationId,
                        taskId = id,
                        progress = ((progress ?: 0f) * 100).toInt(),
                        text =
                            if (total > 0 && progress != null)
                                appContext.getString(
                                    R.string.paused_of,
                                    (total * progress).toLong().toCompactSize(),
                                    total.toCompactSize(),
                                )
                            else appContext.getString(R.string.status_paused),
                    )
                } else NotificationUtil.cancelNotification(notificationId)
            }
            null -> return false
            else -> if (QueueRules.stoppedFromWaiting(pre, paused) == null) return false
        }
        if (paused) updateMeta { it.copy(userPaused = true, retryAt = 0) }
        return true
    }

    private fun Task.restartImpl() {
        when (val preState = downloadState) {
            is DownloadState.Restartable ->
                downloadState =
                    when (preState.action) {
                        Download -> if (info != null || type is TypeInfo.DirectFile) ReadyWithInfo else Idle
                        FetchInfo -> Idle
                    }
            // Already running or finished: nothing to restart.
            else -> Unit
        }
    }

    /** The queue just emptied: one summary for the batch instead of a pile of notifications. */
    private fun onQueueIdle() {
        val (ids, failed, bytes) =
            synchronized(batchNotificationIds) {
                Triple(batchNotificationIds.toList(), batchFailed, batchBytes).also {
                    batchNotificationIds.clear()
                    batchFailed = 0
                    batchBytes = 0
                }
            }
        if (!QUEUE_SUMMARY.getBoolean() || ids.size + failed < 2) return
        ids.forEach { NotificationUtil.cancelNotification(it) }
        val text =
            buildString {
                append(appContext.getString(R.string.summary_text, ids.size, bytes.toCompactSize()))
                if (failed > 0) append(" · ").append(appContext.getString(R.string.summary_failed, failed))
            }
        NotificationUtil.notifySummary(appContext.getString(R.string.summary_title), text)
    }

    /** Picks failed downloads back up as soon as a connection returns. */
    private fun registerAutoResume() {
        runCatching {
            App.connectivityManager.registerDefaultNetworkCallback(
                object : ConnectivityManager.NetworkCallback() {
                    // Called on a binder thread: hop to the main thread before touching the
                    // snapshot state map the UI and the queue read.
                    override fun onAvailable(network: Network) {
                        scope.launch(Dispatchers.Main) { resumeAfterReconnect() }
                    }

                    // Wi-Fi ↔ mobile data: queued downloads may be allowed to start now.
                    override fun onCapabilitiesChanged(network: Network, caps: android.net.NetworkCapabilities) {
                        scope.launch(Dispatchers.Main) { doYourWork() }
                    }
                }
            )
        }
    }

    private fun resumeAfterReconnect() {
        val maxRetries = RETRY_COUNT.getInt().coerceIn(0, 10)
        val waitingText = appContext.getString(R.string.waiting_network)
        taskStateMap.entries.toList().forEach { (task, state) ->
            val ds = state.downloadState
            if (ds is Error && !state.meta.userPaused) {
                val kind = FailureKind.classify(ds.throwable)
                val waiting =
                    state.meta.autoRetry && (kind == FailureKind.Offline || state.meta.failureReason == waitingText || state.meta.attempts < maxRetries)
                if (kind.retryable && waiting) {
                    retryJobs.remove(task.id)?.cancel()
                    task.updateMeta { it.copy(retryAt = 0) }
                    task.restartImpl()
                }
            }
        }
    }

    /**
     * Execute a custom command task
     *
     * @see Task.TypeInfo.CustomCommand
     */
    private fun Task.execute() {
        val template = (type as? TypeInfo.CustomCommand)?.template ?: return
        val task = this
        launchTracked({ Running(job = it, taskId = id) }) {
            DownloadUtil.executeCustomCommandTask(url, id, template, preferences) { progressPercentage, _, text ->
                    var running = false
                    mutate { st ->
                        val pre = st.downloadState as? Running ?: return@mutate null
                        running = true
                        st.copy(downloadState = pre.copy(progress = progressPercentage / 100f, progressText = text))
                    }
                    if (!running) return@executeCustomCommandTask
                    NotificationUtil.makeNotificationForCustomCommand(
                        notificationId = notificationId,
                        taskId = id,
                        progress = progressPercentage.toInt(),
                        templateName = template.name,
                        taskUrl = url,
                        text = text,
                    )
                }
                .onFailure { throwable -> task.handleFailure(throwable, Download) }
                .onSuccess { task.complete(null) }
        }
    }
}
