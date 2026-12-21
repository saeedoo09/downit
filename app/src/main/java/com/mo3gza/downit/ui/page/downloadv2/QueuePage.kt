package com.mo3gza.downit.ui.page.downloadv2

import com.mo3gza.downit.ui.theme.rowTitle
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
import com.mo3gza.downit.download.QueueRules
import com.mo3gza.downit.download.Task
import com.mo3gza.downit.download.Task.DownloadState.Canceled
import com.mo3gza.downit.download.Task.DownloadState.Completed
import com.mo3gza.downit.download.Task.DownloadState.Error
import com.mo3gza.downit.download.Task.DownloadState.FetchingInfo
import com.mo3gza.downit.download.Task.DownloadState.Running
import com.mo3gza.downit.download.Task.DownloadState.Paused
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

    fun Task.State.waiting() = QueueRules.isWaiting(downloadState)
    // The order they will really start in.
    val waiting = QueueRules.waitingOrder(taskMap.toMap())
    val onlyWaiting = sorted.isNotEmpty() && sorted.all { (_, st) -> st.waiting() }

    var selectedTask by remember { mutableStateOf<Task?>(null) }
    var propertiesTask by remember { mutableStateOf<Task?>(null) }
    var selecting by remember { mutableStateOf(false) }
    val selection = remember { androidx.compose.runtime.mutableStateListOf<String>() }
    fun toggle(task: Task) {
        if (!selection.remove(task.id)) selection.add(task.id)
        if (selection.isEmpty()) selecting = false
    }
    val selectedTasks = { taskMap.keys.filter { it.id in selection } }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)

    fun onActionPost(task: Task, action: UiAction) {
        view.slightHapticFeedback()
        when (action) {
            UiAction.Cancel -> downloader.cancel(task)
            UiAction.Delete -> downloader.remove(task)
            UiAction.Resume -> downloader.restart(task)
            UiAction.DownloadNext -> {
                downloader.moveFirst(task)
                context.makeToast(R.string.queue_moved_next)
            }
            UiAction.MoveLast -> {
                downloader.moveLast(task)
                context.makeToast(R.string.queue_moved_last)
            }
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
            androidx.compose.foundation.layout.Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                com.mo3gza.downit.ui.component.DownitSectionHeader(
                    text =
                        if (selecting) stringResource(R.string.selected_count, selection.size)
                        else if (onlyWaiting) stringResource(R.string.section_queued)
                        else stringResource(R.string.section_active),
                    modifier = Modifier.padding(bottom = 0.dp).weight(1f),
                )
                // One clear button for everything, instead of a hidden gesture.
                val anyGoing = sorted.any { (_, st) -> st.downloadState.let { it is Running || it is FetchingInfo || it is Task.DownloadState.Idle || it is Task.DownloadState.ReadyWithInfo } }
                val anyPaused = sorted.any { (_, st) -> st.downloadState is Paused }
                if (!selecting && (anyGoing || anyPaused))
                    com.mo3gza.downit.ui.component.DownitPillButton(
                        text = stringResource(if (anyGoing) R.string.pause_all else R.string.resume_all),
                        icon = if (anyGoing) com.mo3gza.downit.ui.icon.DownitIcons.Pause else com.mo3gza.downit.ui.icon.DownitIcons.PlayArrow,
                        height = 36.dp,
                        modifier = Modifier.padding(end = 6.dp),
                        onClick = {
                            view.slightHapticFeedback()
                            if (anyGoing) downloader.pauseAll() else downloader.resumeAll()
                        },
                    )
                if (sorted.size > 1 || selecting)
                    com.mo3gza.downit.ui.component.KeptSmallIconButton(
                        icon = if (selecting) com.mo3gza.downit.ui.icon.DownitIcons.Close
                        else com.mo3gza.downit.ui.icon.DownitIcons.CheckBoxOutlineBlank,
                        contentDescription = stringResource(if (selecting) R.string.cancel else R.string.select),
                        onClick = {
                            view.slightHapticFeedback()
                            selecting = !selecting
                            selection.clear()
                        },
                    )
            }
            if (selecting)
                BulkBar(
                    allSelected = selection.size == sorted.size,
                    onSelectAll = {
                        if (selection.size == sorted.size) selection.clear()
                        else {
                            selection.clear()
                            selection.addAll(sorted.map { it.first.id })
                        }
                    },
                    onPause = { selectedTasks().forEach { downloader.pause(it) } },
                    onResume = {
                        selectedTasks().forEach {
                            val st = taskMap[it]?.downloadState
                            if (st is Paused || st is Error || st is Canceled) downloader.resume(it)
                        }
                    },
                    onPriority = { p -> selectedTasks().forEach { downloader.setPriority(it, p) } },
                    onShare = {
                        val paths =
                            selectedTasks().mapNotNull { (taskMap[it]?.downloadState as? Completed)?.filePath }
                        FileUtil.createIntentForSharingFiles(paths)?.let {
                            context.startActivity(Intent.createChooser(it, context.getString(R.string.share)))
                        } ?: context.makeToast(R.string.nothing_to_share)
                    },
                    onDelete = {
                        selectedTasks().forEach {
                            downloader.cancel(it)
                            downloader.remove(it)
                        }
                        selection.clear()
                        selecting = false
                    },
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
            val row: @Composable (Task, Task.State, Modifier?) -> Unit = { task, state, handle ->
                key(task.id) {
                    val ds = state.downloadState
                    TaskRow(
                        task = task.toRow(state),
                        selected = task.id in selection,
                        handle = handle,
                        onRetry = {
                            view.slightHapticFeedback()
                            downloader.resume(task)
                        },
                        onPauseToggle = {
                            view.slightHapticFeedback()
                            if (ds is Paused) downloader.resume(task) else downloader.pause(task)
                        },
                        onLongClick = {
                            view.slightHapticFeedback()
                            if (selecting) toggle(task) else propertiesTask = task
                        },
                        onClick = {
                            view.slightHapticFeedback()
                            if (selecting) {
                                toggle(task)
                                return@TaskRow
                            }
                            selectedTask = task
                            scope.launch {
                                delay(50)
                                sheetState.show()
                            }
                        },
                    )
                }
            }
            // Running, paused and finished first; then what waits its turn, under its own header.
            val active = sorted.filterNot { (_, st) -> st.waiting() }
            active.forEach { (task, state) -> row(task, state, null) }
            if (waiting.isNotEmpty()) {
                if (active.isNotEmpty())
                    com.mo3gza.downit.ui.component.DownitSectionHeader(
                        text = stringResource(R.string.section_queued),
                        modifier = Modifier.padding(top = 6.dp, bottom = 0.dp),
                    )
                com.mo3gza.downit.ui.component.ReorderColumn(
                    items = waiting,
                    id = { it.id },
                    spacing = 10.dp,
                    onMove = downloader::move,
                    onStep = { view.slightHapticFeedback() },
                ) { task, handle ->
                    taskMap[task]?.let { row(task, it, handle.takeIf { !selecting && waiting.size > 1 }) }
                }
            }
        }
    }

    propertiesTask?.let { task ->
        val entry = taskMap[task]
        if (entry == null) {
            propertiesTask = null
            return@let
        }
        DownitModalBottomSheet(
            contentPadding = PaddingValues(),
            onDismissRequest = { propertiesTask = null },
        ) {
            PropertiesContent(
                task = task,
                state = entry,
                onPriority = { downloader.setPriority(task, it) },
                onRefreshLink = {
                    downloader.refreshLink(task)
                    propertiesTask = null
                },
                onRemove = {
                    view.slightHapticFeedback()
                    propertiesTask = null
                    downloader.cancel(task)
                    downloader.remove(task)
                },
            )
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
                    canMove = waiting.size > 1 && task in waiting,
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
                    style = MaterialTheme.typography.rowTitle,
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

/** Actions for the selected downloads: select all, pause, resume, priority, share, delete. */
@Composable
private fun BulkBar(
    allSelected: Boolean,
    onSelectAll: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onPriority: (Int) -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit,
) {
    var confirmDelete by remember { mutableStateOf(false) }
    var priorityMenu by remember { mutableStateOf(false) }
    com.mo3gza.downit.ui.component.KeptCard(
        modifier = Modifier.fillMaxWidth(),
        padding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
    ) {
        androidx.compose.foundation.layout.Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            val icons = com.mo3gza.downit.ui.icon.DownitIcons
            com.mo3gza.downit.ui.component.KeptSmallIconButton(
                icon = if (allSelected) icons.CheckBox else icons.CheckBoxOutlineBlank,
                contentDescription = stringResource(R.string.select_all),
                onClick = onSelectAll,
            )
            com.mo3gza.downit.ui.component.KeptSmallIconButton(icons.Pause, stringResource(R.string.pause), onClick = onPause)
            com.mo3gza.downit.ui.component.KeptSmallIconButton(icons.PlayArrow, stringResource(R.string.resume), onClick = onResume)
            com.mo3gza.downit.ui.component.KeptSmallIconButton(
                icons.PriorityHigh,
                stringResource(R.string.priority),
                onClick = { priorityMenu = !priorityMenu },
            )
            com.mo3gza.downit.ui.component.KeptSmallIconButton(icons.Share, stringResource(R.string.share), onClick = onShare)
            com.mo3gza.downit.ui.component.KeptSmallIconButton(
                icons.Delete,
                stringResource(R.string.remove),
                tint = MaterialTheme.colorScheme.error,
                onClick = { confirmDelete = true },
            )
        }
        // The priority choices open inside the bar itself.
        androidx.compose.animation.AnimatedVisibility(visible = priorityMenu) {
            androidx.compose.foundation.layout.Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, androidx.compose.ui.Alignment.CenterHorizontally),
            ) {
                listOf(1 to R.string.priority_high, 0 to R.string.priority_normal, -1 to R.string.priority_low)
                    .forEach { (p, label) ->
                        com.mo3gza.downit.ui.component.KeptChip(
                            text = stringResource(label),
                            selected = false,
                            onClick = {
                                priorityMenu = false
                                onPriority(p)
                            },
                        )
                    }
            }
        }
    }
    if (confirmDelete)
        com.mo3gza.downit.ui.component.KeptDialog(
            title = stringResource(R.string.remove_selected_title),
            text = stringResource(R.string.remove_selected_text),
            confirmText = stringResource(R.string.remove),
            danger = true,
            onConfirm = {
                confirmDelete = false
                onDelete()
            },
            onDismissRequest = { confirmDelete = false },
        )
}

/** "2 downloading · 1 paused · 2 waiting" under the page title; null when the queue is empty. */
@Composable
fun downloadsSummary(downloader: DownloaderV2 = koinInject()): String? {
    val states = downloader.getTaskStateMap().values.map { it.downloadState }
    val active = states.count { it is Running || it is FetchingInfo }
    val paused = states.count { it is Paused }
    val waiting = states.count { it is Task.DownloadState.Idle || it is Task.DownloadState.ReadyWithInfo }
    val parts =
        listOfNotNull(
            if (active > 0) stringResource(R.string.downloads_summary_active, active.toString()) else null,
            if (paused > 0) stringResource(R.string.downloads_summary_paused, paused.toString()) else null,
            if (waiting > 0) stringResource(R.string.downloads_summary_queued, waiting.toString()) else null,
        )
    return parts.takeIf { it.isNotEmpty() }?.joinToString(" · ")
}
