package com.mo3gza.downit.ui.page.downloadv2

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.mo3gza.downit.R
import com.mo3gza.downit.download.Task
import com.mo3gza.downit.download.Task.DownloadState.Canceled
import com.mo3gza.downit.download.Task.DownloadState.Completed
import com.mo3gza.downit.download.Task.DownloadState.Error
import com.mo3gza.downit.download.Task.DownloadState.FetchingInfo
import com.mo3gza.downit.download.Task.DownloadState.Paused
import com.mo3gza.downit.download.Task.DownloadState.Running
import com.mo3gza.downit.download.statusLine
import com.mo3gza.downit.util.FailureKind
import com.mo3gza.downit.util.FileKind
import com.mo3gza.downit.util.messageRes
import com.mo3gza.downit.util.toCompactSize
import com.mo3gza.downit.util.toEtaText
import com.mo3gza.downit.util.toSiteName
import java.io.File
import kotlinx.coroutines.delay

/** What the task is, for the row icon and the folder it lands in. */
val Task.fileKind: FileKind
    get() =
        when (val t = type) {
            is Task.TypeInfo.DirectFile -> FileKind.of(t.fileName, t.mime)
            else -> if (preferences.extractAudio) FileKind.Audio else FileKind.Video
        }

/** The name shown for a task: the file name for direct links, else the video title. */
fun Task.displayTitle(state: Task.State): String =
    (type as? Task.TypeInfo.DirectFile)?.fileName?.takeIf { it.isNotBlank() }
        ?: state.viewState.title.ifEmpty { url }

/**
 * One row per task, IDM style: the name and a single line under it that
 * only says what matters right now (speed and time left while running,
 * how far it got when paused, the size when done, why it failed).
 */
@Composable
fun Task.toRow(state: Task.State): HomeTaskRow {
    val context = LocalContext.current
    val ds = state.downloadState
    val meta = state.meta
    val line: String =
        when (ds) {
            is Running ->
                ds.statusLine(context).ifEmpty {
                    if (ds.downloaded > 0) ds.downloaded.toCompactSize() else ""
                }
            is Paused ->
                if (meta.downloadedBytes > 0 && meta.totalBytes > 0)
                    stringResource(
                        R.string.paused_of,
                        meta.downloadedBytes.toCompactSize(),
                        meta.totalBytes.toCompactSize(),
                    )
                else stringResource(R.string.status_paused)
            is Completed -> {
                val size =
                    ds.filePath?.let { File(it).length().takeIf { l -> l > 0 } }
                        ?: meta.downloadedBytes.takeIf { it > 0 }
                if (size != null) stringResource(R.string.done_size, size.toCompactSize())
                else stringResource(R.string.done_badge)
            }
            is FetchingInfo -> state.viewState.extractorKey.toSiteName()
            else ->
                listOfNotNull(
                        state.viewState.uploader.takeIf { it.isNotEmpty() && it != "null" },
                        state.viewState.extractorKey.toSiteName().takeIf { it.isNotEmpty() },
                    )
                    .joinToString(" · ")
        }
    val error: String? =
        (ds as? Error)?.let { err ->
            if (meta.retryAt > 0) {
                // Tick once a second so "Retrying in 0:12" counts down.
                var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
                LaunchedEffect(meta.retryAt) {
                    while (now < meta.retryAt) {
                        delay(1000)
                        now = System.currentTimeMillis()
                    }
                }
                val left = ((meta.retryAt - now) / 1000).coerceAtLeast(0)
                stringResource(R.string.retrying_in, left.toEtaText().ifEmpty { "0:00" })
            } else
                meta.failureReason.ifEmpty {
                    stringResource(
                        FailureKind.classify(err.throwable)
                            .messageRes(fetching = err.action == Task.RestartableAction.FetchInfo)
                    )
                }
        }
    val canPause = (ds is Running || ds is FetchingInfo) && type !is Task.TypeInfo.CustomCommand
    return HomeTaskRow(
        id = id,
        title = displayTitle(state),
        meta = line,
        badge =
            when (ds) {
                is Completed -> TaskBadge.Done
                is Running -> TaskBadge.Running
                is FetchingInfo -> TaskBadge.Fetching
                is Error -> TaskBadge.Error
                is Canceled -> TaskBadge.Canceled
                is Paused -> TaskBadge.Canceled
                else -> TaskBadge.Idle
            },
        progress =
            when (ds) {
                is Running -> ds.progress
                is Paused -> ds.progress
                else -> null
            },
        isAudio = preferences.extractAudio,
        error = error,
        kind = fileKind,
        canPause = canPause,
        paused = ds is Paused,
        parts = (ds as? Running)?.partCount?.takeIf { type is Task.TypeInfo.DirectFile } ?: 0,
    )
}
