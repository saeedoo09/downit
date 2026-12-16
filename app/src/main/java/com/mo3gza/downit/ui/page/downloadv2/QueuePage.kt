package com.mo3gza.downit.ui.page.downloadv2

import com.mo3gza.downit.util.messageRes
import com.mo3gza.downit.util.toSiteName
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import com.mo3gza.downit.ui.theme.downitCard
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mo3gza.downit.R
import com.mo3gza.downit.download.DownloaderV2
import com.mo3gza.downit.download.Task
import com.mo3gza.downit.download.Task.DownloadState.Canceled
import com.mo3gza.downit.download.Task.DownloadState.Completed
import com.mo3gza.downit.download.Task.DownloadState.Error
import com.mo3gza.downit.download.Task.DownloadState.FetchingInfo
import com.mo3gza.downit.download.Task.DownloadState.Running
import com.mo3gza.downit.ui.common.HapticFeedback.slightHapticFeedback
import com.mo3gza.downit.ui.component.DownitModalBottomSheet
import com.mo3gza.downit.util.FileUtil
import com.mo3gza.downit.util.getErrorReport
import com.mo3gza.downit.util.makeToast
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

/**
 * The real download queue as its own top-level screen (design-v1's fourth
 * tab, wired to the actual DownloaderV2 task map — not the custom-command
 * task list). Rows and the action sheet are the same ones the home uses.
 */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun NowSection(historyPaths: Set<String> = emptySet(), downloader: DownloaderV2 = koinInject()) {
    val view = LocalView.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val clipboardManager = LocalClipboardManager.current
    val uriHandler = LocalUriHandler.current
    val taskMap = downloader.getTaskStateMap()
    val sorted =
        taskMap
            .toList()
            .filter { (_, state) ->
                val ds = state.downloadState
                ds !is Completed || ds.filePath == null || ds.filePath !in historyPaths
            }
            .sortedBy { (_, state) -> state.downloadState }

    var selectedTask by remember { mutableStateOf<Task?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)

    fun onActionPost(task: Task, action: UiAction) {
        view.slightHapticFeedback()
        when (action) {
            UiAction.Cancel -> downloader.cancel(task)
            UiAction.Delete -> downloader.remove(task)
            UiAction.Resume -> downloader.restart(task)
            is UiAction.CopyErrorReport -> {
                clipboardManager.setText(AnnotatedString(getErrorReport(action.throwable, task.url)))
                context.makeToast(R.string.error_copied)
            }
            UiAction.CopyVideoURL -> {
                clipboardManager.setText(AnnotatedString(task.url))
                context.makeToast(R.string.link_copied)
            }
            is UiAction.OpenFile ->
                action.filePath?.let {
                    FileUtil.openFile(path = it) { context.makeToast(R.string.file_unavailable) }
                }
            is UiAction.OpenThumbnailURL -> uriHandler.openUri(action.url)
            is UiAction.OpenVideoURL -> uriHandler.openUri(action.url)
            is UiAction.ShareFile -> {
                val shareTitle = context.getString(R.string.share)
                FileUtil.createIntentForSharingFile(action.filePath)?.let {
                    context.startActivity(Intent.createChooser(it, shareTitle))
                }
            }
        }
    }

    val scheduled = com.mo3gza.downit.download.ScheduledDownloads.items.also {
        com.mo3gza.downit.download.ScheduledDownloads.load()
    }

    if (sorted.isNotEmpty() || scheduled.isNotEmpty()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            com.mo3gza.downit.ui.component.DownitSectionHeader(
                text = stringResource(R.string.section_now),
                modifier = Modifier.padding(bottom = 0.dp),
            )
            scheduled.toList().forEach { item ->
                key(item.id) {
                    ScheduledRow(
                        item = item,
                        onStart = {
                            view.slightHapticFeedback()
                            com.mo3gza.downit.download.ScheduledDownloads.startNow(context, item.id)
                        },
                        onCancel = {
                            view.slightHapticFeedback()
                            com.mo3gza.downit.download.ScheduledDownloads.cancel(context, item.id)
                        },
                    )
                }
            }
            sorted.forEach { (task, state) ->
                key(task.id) {
                    TaskRow(
                        task =
                            HomeTaskRow(
                                id = task.id,
                                title = state.viewState.title.ifEmpty { task.url },
                                meta =
                                    listOfNotNull(
                                            state.viewState.uploader.takeIf {
                                                it.isNotEmpty() && it != "null"
                                            },
                                            state.viewState.extractorKey.toSiteName().takeIf {
                                                it.isNotEmpty()
                                            },
                                        )
                                        .joinToString(" · "),
                                badge =
                                    when (state.downloadState) {
                                        is Completed -> TaskBadge.Done
                                        is Running -> TaskBadge.Running
                                        is FetchingInfo -> TaskBadge.Fetching
                                        is Error -> TaskBadge.Error
                                        is Canceled -> TaskBadge.Canceled
                                        else -> TaskBadge.Idle
                                    },
                                progress = (state.downloadState as? Running)?.progress,
                                isAudio = task.preferences.extractAudio,
                                error =
                                    (state.downloadState as? Error)?.let { err ->
                                        stringResource(
                                            com.mo3gza.downit.util.FailureKind.classify(err.throwable)
                                                .messageRes(fetching = err.action == Task.RestartableAction.FetchInfo)
                                        )
                                    },
                            ),
                        onRetry = {
                            view.slightHapticFeedback()
                            downloader.restart(task)
                        },
                        onClick = {
                            view.slightHapticFeedback()
                            selectedTask = task
                            scope.launch {
                                delay(50)
                                sheetState.show()
                            }
                        },
                    )
                }
            }
        }
    }

    if (selectedTask != null) {
        val task = selectedTask!!
        val entry = taskMap[task]
        if (entry != null) {
            val (downloadState, _, viewState) = entry
            DownitModalBottomSheet(
                sheetState = sheetState,
                contentPadding = PaddingValues(),
                onDismissRequest = {
                    scope.launch { sheetState.hide() }.invokeOnCompletion { selectedTask = null }
                },
            ) {
                SheetContent(
                    task = task,
                    downloadState = downloadState,
                    viewState = viewState,
                    onDismissRequest = {
                        scope.launch { sheetState.hide() }.invokeOnCompletion {
                            selectedTask = null
                        }
                    },
                    onActionPost = ::onActionPost,
                )
            }
        }
    }
}


/** A scheduled download: sits at the top of the list with a clock mark until it starts. */
@Composable
private fun ScheduledRow(
    item: com.mo3gza.downit.download.ScheduledDownload,
    onStart: () -> Unit,
    onCancel: () -> Unit,
) {
    val whenText =
        when {
            item.whenWifi -> stringResource(R.string.scheduled_wifi)
            item.triggerAt != null ->
                stringResource(
                    R.string.scheduled_at,
                    android.text.format.DateUtils.formatDateTime(
                        androidx.compose.ui.platform.LocalContext.current,
                        item.triggerAt,
                        android.text.format.DateUtils.FORMAT_SHOW_TIME or
                            android.text.format.DateUtils.FORMAT_SHOW_WEEKDAY,
                    ),
                )
            else -> stringResource(R.string.scheduled)
        }
    com.mo3gza.downit.ui.component.KeptCard(
        modifier = Modifier.fillMaxWidth(),
        padding = androidx.compose.foundation.layout.PaddingValues(14.dp),
    ) {
        androidx.compose.foundation.layout.Row(
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            com.mo3gza.downit.ui.component.DownitIconTile(com.mo3gza.downit.ui.icon.DownitIcons.Schedule)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = whenText,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp, fontWeight = FontWeight.SemiBold),
                    maxLines = 2,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                )
            }
        }
        androidx.compose.foundation.layout.Spacer(Modifier.size(12.dp))
        androidx.compose.foundation.layout.Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            com.mo3gza.downit.ui.component.DownitPillButton(
                text = stringResource(R.string.start_now),
                icon = com.mo3gza.downit.ui.icon.DownitIcons.PlayArrow,
                filled = true,
                height = 44.dp,
                modifier = Modifier.weight(1f),
                onClick = onStart,
            )
            com.mo3gza.downit.ui.component.DownitPillButton(
                text = stringResource(R.string.cancel_schedule),
                height = 44.dp,
                modifier = Modifier.weight(1f),
                onClick = onCancel,
            )
        }
    }
}

/** True when there is anything to show in "Now": running, scheduled or finished-but-unlisted tasks. */
@Composable
fun nowHasItems(historyPaths: Set<String>, downloader: DownloaderV2 = koinInject()): Boolean {
    val tasks = downloader.getTaskStateMap()
    val scheduled = com.mo3gza.downit.download.ScheduledDownloads.items
    return scheduled.isNotEmpty() ||
        tasks.any { (_, st) ->
            val ds = st.downloadState
            ds !is Completed || ds.filePath == null || ds.filePath !in historyPaths
        }
}
