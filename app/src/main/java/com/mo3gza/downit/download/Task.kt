package com.mo3gza.downit.download

import com.mo3gza.downit.database.objects.CommandTemplate
import com.mo3gza.downit.download.Task.TypeInfo
import com.mo3gza.downit.download.Task.ViewState
import com.mo3gza.downit.util.DownloadUtil
import com.mo3gza.downit.util.Format
import com.mo3gza.downit.util.VideoInfo
import com.mo3gza.downit.util.toHttpsUrl
import kotlinx.coroutines.Job
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import kotlin.math.roundToInt

private val TypeInfo.id: String
    get() =
        when (this) {
            is TypeInfo.CustomCommand -> "${template.id}_${template.name}"
            is TypeInfo.Playlist -> "$index"
            TypeInfo.URL -> ""
            is TypeInfo.DirectFile -> "direct"
        }

// The random tail keeps two downloads of the same link apart ("download again" while the
// first copy still runs); before it, both shared one key and one overwrote the other.
private fun makeId(url: String, type: TypeInfo, preferences: DownloadUtil.DownloadPreferences): String =
    "${url}_${type.id}_${preferences.hashCode()}_${java.util.UUID.randomUUID().toString().take(8)}"

@Serializable
data class Task(
    val url: String,
    val type: TypeInfo = TypeInfo.URL,
    val preferences: DownloadUtil.DownloadPreferences,
    val id: String = makeId(url, type, preferences),
) : Comparable<Task> {

    val timeCreated: Long = System.currentTimeMillis()

    override fun compareTo(other: Task): Int {
        return timeCreated.compareTo(other.timeCreated)
    }

    @Serializable
    sealed interface TypeInfo {

        @Serializable data class Playlist(val index: Int = 0) : TypeInfo

        @Serializable data class CustomCommand(val template: CommandTemplate) : TypeInfo

        @Serializable data object URL : TypeInfo

        /** A plain file link (zip, apk, pdf...) fetched by [DirectDownloader], not yt-dlp. */
        @Serializable
        data class DirectFile(
            val fileName: String,
            val size: Long = -1,
            val mime: String = "",
            /** Folder picked for this file in the download card; empty = the usual per-type folder. */
            val folder: String = "",
        ) : TypeInfo
    }

    @Serializable
    data class State(
        val downloadState: DownloadState,
        val videoInfo: VideoInfo?,
        val viewState: ViewState,
        val meta: Meta = Meta(),
    )

    /** What the Properties sheet, the queue order and auto-retry need to remember about a task. */
    @Serializable
    data class Meta(
        val addedAt: Long = System.currentTimeMillis(),
        /** 1 high, 0 normal, -1 low. Higher runs first, then the older one. */
        val priority: Int = 0,
        /** Auto-retries spent since the last real progress. */
        val attempts: Int = 0,
        /** Bytes on disk when the current attempt began, to tell real progress from a stall. */
        val attemptStartBytes: Long = 0,
        /** Whether an expired link was already refreshed once for this attempt. */
        val renewed: Boolean = false,
        val downloadedBytes: Long = 0,
        val totalBytes: Long = 0,
        /** Time actually spent downloading, for the average speed. */
        val activeMillis: Long = 0,
        val finishedAt: Long = 0,
        /** The final address after redirects (direct files), shown as "Download link". */
        val finalUrl: String = "",
        val filePath: String = "",
        val parts: Int = 1,
        /** False when the server can't resume, so a pause starts over. */
        val resumable: Boolean = true,
        /** Paused by the user: never auto-resumed. */
        val userPaused: Boolean = false,
        val failureReason: String = "",
        /** When the next automatic retry runs (wall clock), 0 when none is planned. */
        val retryAt: Long = 0,
        /** Off in the download card: a failure stops the task instead of retrying on its own. */
        val autoRetry: Boolean = true,
        /** The place the user gave it in the queue; 0 = never moved, so its age decides. */
        val position: Long = 0,
    ) {
        /** What orders tasks of the same priority: the smaller runs first. */
        val orderKey: Long
            get() = if (position != 0L) position else addedAt

        val averageSpeed: Long
            get() = if (activeMillis > 1000) downloadedBytes * 1000 / activeMillis else 0
    }

    @Serializable
    sealed interface DownloadState : Comparable<DownloadState> {

        interface Cancelable {
            val job: Job
            val taskId: String
            val action: RestartableAction
        }

        interface Restartable {
            val action: RestartableAction
        }

        @Serializable data object Idle : DownloadState

        @Serializable
        data class FetchingInfo(
            @Transient override val job: Job = Job(),
            override val taskId: String,
        ) : DownloadState, Cancelable {
            override val action: RestartableAction = RestartableAction.FetchInfo
        }

        @Serializable data object ReadyWithInfo : DownloadState

        @Serializable
        data class Running(
            @Transient override val job: Job = Job(),
            override val taskId: String,
            val progress: Float = PROGRESS_INDETERMINATE,
            val progressText: String = "",
            /** Bytes per second, 0 when unknown. */
            val speed: Long = 0,
            /** Seconds left, -1 when unknown. */
            val eta: Long = -1,
            val downloaded: Long = 0,
            val total: Long = 0,
            /** "Part x of y": fragments for streams, connections for direct files. */
            val part: Int = 0,
            val partCount: Int = 0,
        ) : DownloadState, Cancelable {
            override val action: RestartableAction = RestartableAction.Download
        }

        /** Stopped by the user; files on disk are kept so resuming continues where it stopped. */
        @Serializable
        data class Paused(override val action: RestartableAction, val progress: Float? = null) :
            DownloadState, Restartable

        @Serializable
        data class Canceled(override val action: RestartableAction, val progress: Float? = null) :
            DownloadState, Restartable

        @Serializable
        data class Error(
            @Transient val throwable: Throwable = Throwable(),
            override val action: RestartableAction,
        ) : DownloadState, Restartable

        @Serializable data class Completed(val filePath: String?) : DownloadState

        override fun compareTo(other: DownloadState): Int {
            return ordinal - other.ordinal
        }

        private val ordinal: Int
            get() =
                when (this) {
                    is Paused -> 4
                    is Canceled -> 4
                    is Error -> 5
                    is Completed -> 6
                    Idle -> 3
                    is FetchingInfo -> 2
                    ReadyWithInfo -> 1
                    is Running -> 0
                }
    }

    @Serializable
    sealed interface RestartableAction {
        @Serializable data object FetchInfo : RestartableAction

        @Serializable data object Download : RestartableAction
    }

    @Serializable
    data class ViewState(
        val url: String = "https://www.example.com",
        val title: String = "",
        val uploader: String = "",
        val extractorKey: String = "",
        val duration: Int = 0,
        val fileSizeApprox: Double = .0,
        val thumbnailUrl: String? = null,
        val videoFormats: List<Format>? = null,
        val audioOnlyFormats: List<Format>? = null,
    ) {
        companion object {
            fun fromVideoInfo(info: VideoInfo): ViewState {
                val formats =
                    info.requestedFormats
                        ?: info.requestedDownloads?.map { it.toFormat() }
                        ?: emptyList()

                val videoFormats = formats.filter { it.containsVideo() }
                val audioOnlyFormats = formats.filter { it.isAudioOnly() }

                return ViewState(
                    url = info.originalUrl.toString(),
                    title = info.title,
                    uploader = info.uploader ?: info.channel ?: info.uploaderId.orEmpty(),
                    extractorKey = info.extractorKey,
                    duration = info.duration?.roundToInt() ?: 0,
                    thumbnailUrl = info.thumbnail.toHttpsUrl(),
                    fileSizeApprox = info.fileSize ?: info.fileSizeApprox ?: .0,
                    videoFormats = videoFormats,
                    audioOnlyFormats = audioOnlyFormats,
                )
            }
        }
    }

    companion object {
        private const val PROGRESS_INDETERMINATE = -1f
    }
}
