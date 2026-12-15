package com.mo3gza.downit.ui.page.downloadv2

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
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
fun QueuePage(downloader: DownloaderV2 = koinInject()) {
    val view = LocalView.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val clipboardManager = LocalClipboardManager.current
    val uriHandler = LocalUriHandler.current
    val taskMap = downloader.getTaskStateMap()
    val sorted = taskMap.toList().sortedBy { (_, state) -> state.downloadState }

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

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
        Text(
            text = stringResource(R.string.queue_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 10.dp),
        )
        if (sorted.isEmpty()) {
            Text(
                text = stringResource(R.string.you_ll_find_your_downloads_here),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 40.dp),
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = com.mo3gza.downit.ui.theme.FloatingNavReservedHeight),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(sorted, key = { it.first.id }) { (task, state) ->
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
                                            state.viewState.extractorKey.takeIf {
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
                            ),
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
