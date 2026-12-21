package com.mo3gza.downit.ui.page.downloadv2

import android.os.StatFs
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mo3gza.downit.App
import com.mo3gza.downit.R
import com.mo3gza.downit.download.DirectFiles
import com.mo3gza.downit.download.DownloaderV2
import com.mo3gza.downit.download.Task
import com.mo3gza.downit.download.sanitizeFileName
import com.mo3gza.downit.ui.component.DownitPillButton
import com.mo3gza.downit.ui.component.KeptDialog
import com.mo3gza.downit.ui.icon.DownitIcons
import com.mo3gza.downit.util.DatabaseUtil
import com.mo3gza.downit.util.FileNameTemplate
import com.mo3gza.downit.util.FileUtil
import com.mo3gza.downit.util.makeToast
import com.mo3gza.downit.util.toCompactSize
import java.io.File
import java.net.URI
import java.text.DateFormat
import java.util.Date
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Why a download should wait for the user's OK. */
sealed interface DownloadProblem {
    /** Downloaded or queued before. [at] is when the file was saved, when known. */
    data class Duplicate(val at: Long?, val path: String?, val inQueue: Boolean) : DownloadProblem

    data class NoSpace(val need: Long, val have: Long) : DownloadProblem
}

/** What Home and the share window do with "Download": name it, check it, queue it. */
object HomeDownload {
    /** Free space kept aside on top of the file itself. */
    private const val SPACE_MARGIN = 50L * 1024 * 1024

    private val trackingParams =
        setOf("fbclid", "gclid", "igshid", "si", "feature", "ref", "ref_src", "s", "mibextid", "share_id")

    /** Same link with or without "www.", tracking parameters or a trailing slash. */
    fun normalizeUrl(url: String): String =
        runCatching {
                val uri = URI(url.trim())
                val host = uri.host.orEmpty().lowercase().removePrefix("www.").removePrefix("m.")
                val query =
                    uri.rawQuery
                        ?.split('&')
                        ?.filter { p ->
                            val key = p.substringBefore('=').lowercase()
                            key.isNotEmpty() && !key.startsWith("utm_") && key !in trackingParams
                        }
                        ?.sorted()
                        ?.joinToString("&")
                        .orEmpty()
                host + uri.rawPath.orEmpty().trimEnd('/') + if (query.isNotEmpty()) "?$query" else ""
            }
            .getOrDefault(url.trim())

    /** The name shown in the editable field before the user touches it. */
    fun suggestedName(state: HomeUiState, selectedHeight: Int): String =
        when (state) {
            is HomeUiState.Ready ->
                FileNameTemplate.render(
                    title = state.info.title,
                    quality = if (selectedHeight in 1 until QualityOption.UNKNOWN_HEIGHT) "${selectedHeight}p" else "",
                    site = state.info.extractorKey,
                    id = state.info.id,
                )
            is HomeUiState.File ->
                FileNameTemplate.renderFileName(
                    state.probe.fileName,
                    site = runCatching { URI(state.url).host.removePrefix("www.") }.getOrDefault(""),
                )
            else -> ""
        }

    /** Bytes the picked quality (or audio stream) should take; 0 when unknown. */
    fun expectedBytes(state: HomeUiState, selectedHeight: Int, audioFormatId: String = ""): Long =
        when (state) {
            is HomeUiState.Ready ->
                (if (selectedHeight == 0)
                    state.audioOptions.firstOrNull { it.formatId == audioFormatId }?.sizeBytes ?: state.audioSize
                    else state.qualities.firstOrNull { it.height == selectedHeight }?.sizeBytes ?: 0.0)
                    .toLong()
            is HomeUiState.File -> state.probe.size
            else -> 0L
        }

    /** Looks for a reason to ask first; null means go ahead. Reads the history: call off the main thread. */
    suspend fun check(
        state: HomeUiState,
        selectedHeight: Int,
        name: String,
        downloader: DownloaderV2,
        audioFormatId: String = "",
        folder: String = "",
    ): DownloadProblem? {
        val url =
            when (state) {
                is HomeUiState.Ready -> state.url
                is HomeUiState.File -> state.url
                else -> return null
            }
        val key = normalizeUrl(url)
        val queued =
            withContext(Dispatchers.Main) {
                downloader.getTaskStateMap().entries.firstOrNull { normalizeUrl(it.key.url) == key }
            }
        if (queued != null) {
            val path = (queued.value.downloadState as? Task.DownloadState.Completed)?.filePath
            return DownloadProblem.Duplicate(at = queued.value.meta.addedAt, path = path, inQueue = path == null)
        }
        val history =
            withContext(Dispatchers.IO) {
                runCatching { DatabaseUtil.getDownloadHistory() }.getOrDefault(emptyList())
            }
        history
            .firstOrNull { normalizeUrl(it.videoUrl) == key && fileExists(it.videoPath) }
            ?.let { return DownloadProblem.Duplicate(at = savedAt(it.videoPath), path = it.videoPath, inQueue = false) }
        if (state is HomeUiState.File) {
            val probeTask = Task(url = url, preferences = homeDownloadPreferences(selectedHeight))
            val existing = File(DirectFiles.targetDir(probeTask, state.probe.kind), sanitizeFileName(name))
            if (existing.isFile)
                return DownloadProblem.Duplicate(at = existing.lastModified(), path = existing.absolutePath, inQueue = false)
        }

        val need = expectedBytes(state, selectedHeight, audioFormatId)
        if (need > 0) {
            val dir = folder.ifBlank { defaultDir(audio = selectedHeight == 0 && state is HomeUiState.Ready) }
            val have = freeBytes(dir)
            if (have in 0 until need + SPACE_MARGIN) return DownloadProblem.NoSpace(need, have)
        }
        return null
    }

    private fun fileExists(path: String): Boolean =
        if (path.startsWith("content://")) true else File(path).exists()

    private fun savedAt(path: String): Long? = File(path).takeIf { it.exists() }?.lastModified()

    /** Where a video (or audio) goes when no folder was picked in the card. */
    fun defaultDir(audio: Boolean): String = if (audio) App.audioDownloadDir else App.videoDownloadDir

    /** Free bytes on the volume holding [dir], or -1 when it can't be read. */
    private fun freeBytes(dir: String): Long {
        var f: File? = File(dir)
        while (f != null && !f.exists()) f = f.parentFile
        return runCatching { StatFs((f ?: return -1).absolutePath).availableBytes }.getOrDefault(-1)
    }

    /** Queues what Home shows. A video keeps the info already fetched, so it starts without asking again. */
    fun enqueue(
        downloader: DownloaderV2,
        state: HomeUiState,
        selectedHeight: Int,
        subtitles: SubtitleMode,
        name: String?,
        clip: ClipRange?,
        autoRetry: Boolean = true,
        folder: String = "",
        audioFormatId: String = "",
        /** False: "Queue" in the card. It waits, paused, until the user starts it. */
        startNow: Boolean = true,
    ) {
        when (state) {
            is HomeUiState.Ready -> {
                val prefs = homeDownloadPreferences(selectedHeight, subtitles, name, clip, audioFormatId, folder, state.source)
                val task = Task(url = state.url, preferences = prefs)
                val view = Task.ViewState.fromVideoInfo(state.info).let { v -> name?.let { v.copy(title = it) } ?: v }
                downloader.enqueue(
                    task,
                    if (startNow) Task.State(Task.DownloadState.ReadyWithInfo, state.info, view)
                    else
                        Task.State(
                            downloadState = Task.DownloadState.Paused(Task.RestartableAction.Download),
                            videoInfo = state.info,
                            viewState = view,
                            meta = Task.Meta(userPaused = true),
                        ),
                )
            }
            is HomeUiState.File -> {
                val p = state.probe
                val fileName = sanitizeFileName(name?.takeIf { it.isNotBlank() } ?: suggestedName(state, 0))
                val task =
                    Task(
                        url = state.url,
                        type = Task.TypeInfo.DirectFile(fileName = fileName, size = p.size, mime = p.mime, folder = folder),
                        preferences = homeDownloadPreferences(selectedHeight),
                    )
                downloader.enqueue(
                    task,
                    Task.State(
                        downloadState = Task.DownloadState.ReadyWithInfo,
                        videoInfo = null,
                        viewState = Task.ViewState(url = state.url, title = fileName),
                        meta =
                            Task.Meta(
                                finalUrl = p.finalUrl,
                                totalBytes = p.size.coerceAtLeast(0),
                                resumable = p.resumable,
                                autoRetry = autoRetry,
                            ),
                    ),
                )
            }
            else -> Unit
        }
    }

    /** Puts a plain file link on the schedule with what was picked in the download card. */
    fun scheduleFile(
        context: android.content.Context,
        state: HomeUiState.File,
        name: String,
        choice: com.mo3gza.downit.download.ScheduleChoice,
        autoRetry: Boolean,
        folder: String,
    ) {
        val p = state.probe
        val fileName = sanitizeFileName(name.ifBlank { suggestedName(state, 0) })
        com.mo3gza.downit.download.ScheduledDownloads.schedule(
            context = context,
            url = state.url,
            title = fileName,
            preferences = homeDownloadPreferences(0),
            choice = choice,
            direct = Task.TypeInfo.DirectFile(fileName = fileName, size = p.size, mime = p.mime, folder = folder),
            autoRetry = autoRetry,
        )
    }
}

/** Holds the question asked before a download, and what to do if the user says go. */
@Stable
class DownloadGuard internal constructor() {
    var problem by mutableStateOf<DownloadProblem?>(null)
        internal set

    internal var proceed: (() -> Unit)? = null

    /** Runs [check]; asks the user when it finds a problem, else calls [onGo] right away. */
    fun run(scope: CoroutineScope, check: suspend () -> DownloadProblem?, onGo: () -> Unit) {
        scope.launch {
            val found = runCatching { check() }.getOrNull()
            if (found == null) onGo()
            else {
                proceed = onGo
                problem = found
            }
        }
    }

    internal fun dismiss() {
        problem = null
        proceed = null
    }
}

@Composable
fun rememberDownloadGuard(): DownloadGuard = remember { DownloadGuard() }

/** "Downloaded before" and "Not enough space" questions. */
@Composable
fun DownloadGuardDialogs(guard: DownloadGuard) {
    val context = LocalContext.current
    when (val p = guard.problem) {
        is DownloadProblem.Duplicate ->
            KeptDialog(
                title = stringResource(if (p.inQueue) R.string.dup_queued_title else R.string.dup_title),
                text =
                    p.at?.let {
                        stringResource(
                            R.string.dup_text,
                            DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT, com.mo3gza.downit.util.displayLocale()).format(Date(it)),
                        )
                    } ?: stringResource(R.string.dup_text_nodate),
                icon = DownitIcons.Restore,
                confirmText = stringResource(R.string.dup_again),
                onConfirm = {
                    val go = guard.proceed
                    guard.dismiss()
                    go?.invoke()
                },
                onDismissRequest = guard::dismiss,
            ) {
                if (p.path != null)
                    DownitPillButton(
                        text = stringResource(R.string.open_file),
                        icon = DownitIcons.PlayArrow,
                        modifier = Modifier.fillMaxWidth(),
                        height = 44.dp,
                    ) {
                        guard.dismiss()
                        FileUtil.openFile(path = p.path) { context.makeToast(R.string.file_unavailable) }
                    }
            }
        is DownloadProblem.NoSpace ->
            KeptDialog(
                title = stringResource(R.string.no_space_title),
                text = stringResource(R.string.no_space_text, p.need.toCompactSize(), p.have.toCompactSize()),
                icon = DownitIcons.Storage,
                danger = true,
                confirmText = stringResource(R.string.download_anyway),
                onConfirm = {
                    val go = guard.proceed
                    guard.dismiss()
                    go?.invoke()
                },
                onDismissRequest = guard::dismiss,
            )
        null -> Unit
    }
}
