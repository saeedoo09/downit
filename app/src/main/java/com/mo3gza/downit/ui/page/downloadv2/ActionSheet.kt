package com.mo3gza.downit.ui.page.downloadv2

import com.mo3gza.downit.ui.component.KeptActionTile
import com.mo3gza.downit.ui.theme.downitCard
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp

import com.mo3gza.downit.ui.icon.DownitIcons

import android.content.res.Configuration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SheetState
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mo3gza.downit.R
import com.mo3gza.downit.download.FakeDownloaderV2
import com.mo3gza.downit.download.Task
import com.mo3gza.downit.download.Task.*
import com.mo3gza.downit.download.Task.DownloadState.Canceled
import com.mo3gza.downit.download.Task.DownloadState.Completed
import com.mo3gza.downit.download.Task.DownloadState.Error
import com.mo3gza.downit.download.Task.DownloadState.FetchingInfo
import com.mo3gza.downit.download.Task.DownloadState.Idle
import com.mo3gza.downit.download.Task.DownloadState.ReadyWithInfo
import com.mo3gza.downit.download.Task.DownloadState.Running
import com.mo3gza.downit.ui.common.LocalFixedColorRoles
import com.mo3gza.downit.ui.component.ActionSheetItem
import com.mo3gza.downit.ui.component.DownitModalBottomSheet
import com.mo3gza.downit.ui.page.downloadv2.configure.PreferencesMock
import com.mo3gza.downit.ui.theme.ErrorTonalPalettes
import com.mo3gza.downit.ui.theme.DownitTheme
import com.mo3gza.downit.util.Format
import com.mo3gza.downit.util.toBitrateText
import com.mo3gza.downit.util.toDurationText
import com.mo3gza.downit.util.toFileSizeText
import com.mo3gza.downit.util.toSiteName
import com.mo3gza.downit.util.toLocalizedString
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@Composable
private fun ShareButton(modifier: Modifier = Modifier, onClick: () -> Unit) {
    KeptActionTile(
        modifier = modifier,
        icon = DownitIcons.Share,
        text = stringResource(R.string.share),
        danger = false,
        onClick = onClick,
    )
}

@Composable
private fun PlayButton(modifier: Modifier = Modifier, onClick: () -> Unit) {
    KeptActionTile(
        modifier = modifier,
        icon = DownitIcons.PlayArrow,
        text = stringResource(R.string.open_file),
        danger = false,
        onClick = onClick,
    )
}

@Composable
private fun ResumeButton(modifier: Modifier = Modifier, onClick: () -> Unit) {
    KeptActionTile(
        modifier = modifier,
        icon = DownitIcons.RestartAlt,
        text = stringResource(R.string.resume),
        danger = false,
        onClick = onClick,
    )
}

@Composable
private fun ErrorReportButton(modifier: Modifier = Modifier, onClick: () -> Unit) {
    KeptActionTile(
        modifier = modifier,
        icon = DownitIcons.ErrorOutline,
        text = stringResource(R.string.copy_error_report),
        danger = true,
        onClick = onClick,
    )
}

@Composable
private fun DeleteButton(modifier: Modifier = Modifier, onClick: () -> Unit) {
    KeptActionTile(
        modifier = modifier,
        icon = DownitIcons.Delete,
        text = stringResource(R.string.delete),
        danger = true,
        onClick = onClick,
    )
}

@Composable
private fun CancelButton(modifier: Modifier = Modifier, onClick: () -> Unit) {
    KeptActionTile(
        modifier = modifier,
        icon = DownitIcons.Cancel,
        text = stringResource(R.string.cancel),
        danger = false,
        onClick = onClick,
    )
}

@Composable
private fun DownloadLogButton(modifier: Modifier = Modifier, onClick: () -> Unit) {
    KeptActionTile(
        modifier = modifier,
        icon = DownitIcons.TextSnippet,
        text = stringResource(R.string.show_logs),
        danger = false,
        onClick = onClick,
    )
}

@Composable
private fun CopyURLButton(modifier: Modifier = Modifier, onClick: () -> Unit) {
    KeptActionTile(
        modifier = modifier,
        icon = DownitIcons.ContentCopy,
        text = stringResource(R.string.copy_link),
        danger = false,
        onClick = onClick,
    )
}

@Composable
private fun OpenVideoURLButton(modifier: Modifier = Modifier, onClick: () -> Unit) {
    KeptActionTile(
        modifier = modifier,
        icon = DownitIcons.OpenInNew,
        text = stringResource(R.string.open_url),
        danger = false,
        onClick = onClick,
    )
}

@Composable
private fun OpenThumbnailURLButton(modifier: Modifier = Modifier, onClick: () -> Unit) {
    KeptActionTile(
        modifier = modifier,
        icon = DownitIcons.Image,
        text = stringResource(R.string.thumbnail),
        danger = false,
        onClick = onClick,
    )
}

@Composable
fun Title(imageModel: Any?, title: String, author: String, downloadState: DownloadState) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            if (author.isNotEmpty() && author != "null")
                Text(
                    text = author,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            ListItemStateText(downloadState = downloadState)
        }
    }
}

@Composable
fun SheetContent(
    task: Task,
    viewState: ViewState,
    downloadState: DownloadState,
    onDismissRequest: () -> Unit,
    onActionPost: (Task, UiAction) -> Unit,
) {

    LazyColumn {
        item {
            Title(
                imageModel = viewState.thumbnailUrl,
                title = viewState.title,
                author = viewState.uploader,
                downloadState = downloadState,
            )
        }

        item {
            ActionGrid(
                task = task,
                downloadState = downloadState,
                viewState = viewState,
                onDismissRequest = onDismissRequest,
                onActionPost = onActionPost,
            )
        }

        item { ActionSheetInfo(task = task, viewState = viewState) }
    }
}

/** The sheet's actions as an even 3-column grid, so nothing hides off-screen. */
@Composable
private fun ActionGrid(
    task: Task,
    downloadState: DownloadState,
    viewState: ViewState,
    onDismissRequest: () -> Unit,
    onActionPost: (Task, UiAction) -> Unit,
) {
    val tiles = mutableListOf<@Composable (Modifier) -> Unit>()
    fun post(action: UiAction, dismiss: Boolean) {
        onActionPost(task, action)
        if (dismiss) onDismissRequest()
    }
    when (downloadState) {
        is Canceled, is Error -> tiles += { m -> ResumeButton(modifier = m) { post(UiAction.Resume, true) } }
        is Completed -> {
            tiles += { m -> PlayButton(modifier = m) { post(UiAction.OpenFile(downloadState.filePath), true) } }
            tiles += { m -> ShareButton(modifier = m) { post(UiAction.ShareFile(downloadState.filePath), false) } }
        }
        else -> tiles += { m -> CancelButton(modifier = m) { post(UiAction.Cancel, true) } }
    }
    if (downloadState is Error)
        tiles += { m -> ErrorReportButton(modifier = m) { post(UiAction.CopyErrorReport(downloadState.throwable), false) } }
    if (downloadState is DownloadState.Restartable || downloadState is Completed)
        tiles += { m -> DeleteButton(modifier = m) { post(UiAction.Delete, true) } }
    tiles += { m -> CopyURLButton(modifier = m) { post(UiAction.CopyVideoURL, false) } }
    tiles += { m -> OpenVideoURLButton(modifier = m) { post(UiAction.OpenVideoURL(viewState.url), false) } }
    if (!viewState.thumbnailUrl.isNullOrEmpty())
        tiles += { m -> OpenThumbnailURLButton(modifier = m) { post(UiAction.OpenThumbnailURL(viewState.thumbnailUrl), false) } }

    Column(
        modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        tiles.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { tile -> tile(Modifier.weight(1f)) }
                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

fun LazyListScope.ActionButtons(
    task: Task,
    downloadState: DownloadState,
    viewState: ViewState,
    onDismissRequest: () -> Unit,
    onActionPost: (Task, UiAction) -> Unit,
) {
    when (downloadState) {
        is Canceled, is Task.DownloadState.Paused -> {
            item(key = "ResumeButton") {
                ResumeButton(modifier = Modifier.animateItem()) {
                    onActionPost(task, UiAction.Resume)
                    onDismissRequest()
                }
            }
        }
        is Completed -> {
            item(key = "PlayButton") {
                PlayButton(modifier = Modifier.animateItem()) {
                    onActionPost(task, UiAction.OpenFile(downloadState.filePath))
                    onDismissRequest()
                }
            }
            item(key = "ShareButton") {
                ShareButton(modifier = Modifier.animateItem()) {
                    onActionPost(task, UiAction.ShareFile(downloadState.filePath))
                }
            }
        }
        is Error -> {
            item(key = "ResumeButton") {
                ResumeButton(modifier = Modifier.animateItem()) {
                    onActionPost(task, UiAction.Resume)
                    onDismissRequest()
                }
            }
            item(key = "ErrorReportButton") {
                ErrorReportButton(modifier = Modifier.animateItem()) {
                    onActionPost(task, UiAction.CopyErrorReport(downloadState.throwable))
                }
            }
        }
        is FetchingInfo,
        ReadyWithInfo,
        Idle,
        is Running -> {
            item(key = "CancelButton") {
                CancelButton(modifier = Modifier.animateItem()) {
                    onActionPost(task, UiAction.Cancel)
                    onDismissRequest()
                }
            }
        }
    }
    if (downloadState is DownloadState.Restartable || downloadState is Completed) {
        item(key = "DeleteButton") {
            DeleteButton(modifier = Modifier.animateItem()) {
                onActionPost(task, UiAction.Delete)
                onDismissRequest()
            }
        }
    }
    item(key = "CopyURLButton") {
        CopyURLButton(modifier = Modifier.animateItem()) {
            onActionPost(task, UiAction.CopyVideoURL)
        }
    }
    item(key = "OpenVideoURLButton") {
        OpenVideoURLButton(modifier = Modifier.animateItem()) {
            onActionPost(task, UiAction.OpenVideoURL(viewState.url))
        }
    }
    if (!viewState.thumbnailUrl.isNullOrEmpty()) {
        item(key = "OpenThumbnailURLButton") {
            OpenThumbnailURLButton(modifier = Modifier.animateItem()) {
                onActionPost(task, UiAction.OpenThumbnailURL(viewState.thumbnailUrl))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview
@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SheetPreview() {
    val sheetState =
        with(LocalDensity.current) {
            SheetState(
                initialValue = SheetValue.Expanded,
                skipPartiallyExpanded = true,
                velocityThreshold = { 56.dp.toPx() },
                positionalThreshold = { 125.dp.toPx() },
            )
        }

    var downloadState: DownloadState by remember { mutableStateOf(Running(Job(), "", 0.58f)) }

    val fakeStateList =
        listOf(
            Running(Job(), "", 0.58f),
            Error(throwable = Throwable(), RestartableAction.Download),
            FetchingInfo(Job(), ""),
            Canceled(RestartableAction.Download),
            ReadyWithInfo,
            Idle,
            Completed(null),
        )
    LaunchedEffect(Unit) {
        while (true) {
            fakeStateList.forEach {
                downloadState = it
                kotlinx.coroutines.delay(1000)
            }
        }
    }

    val context = LocalContext.current
    val downloader = FakeDownloaderV2
    val scope = rememberCoroutineScope()

    val viewState =
        ViewState(
            title = "video title looooooooooooooooooooooooooooong title sample",
            uploader = "author loooooooooooooooooooooonggggggggggggggggg",
            videoFormats =
                listOf(
                    Format(
                        vcodec = "vp9",
                        resolution = "1280x720",
                        vbr = 129400.0,
                        fileSize = 11451400.0,
                    )
                ),
            audioOnlyFormats = listOf(Format(acodec = "mp4a", abr = 129.0, fileSize = 114514.0)),
        )

    DownitTheme {
        Surface() {
            DownitModalBottomSheet(
                contentPadding = PaddingValues(),
                onDismissRequest = {},
                sheetState = sheetState,
            ) {
                SheetContent(
                    task = Task(url = "https://www.example.com", preferences = PreferencesMock),
                    viewState = viewState,
                    downloadState = downloadState,
                    onDismissRequest = { scope.launch { sheetState.hide() } },
                ) { task, action ->
                }
            }
        }
    }
}

/** Download details as a Kept info card: label in `sub`, value in SemiBold, rows split by `line`. */
@Composable
fun ActionSheetInfo(modifier: Modifier = Modifier, task: Task, viewState: ViewState) {
    with(viewState) {
        Column(modifier = modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            com.mo3gza.downit.ui.component.DownitSectionHeader(stringResource(R.string.media_info))
            Spacer(Modifier.height(8.dp))
            Column(Modifier.fillMaxWidth().downitCard().padding(horizontal = 16.dp, vertical = 4.dp)) {
                val rows = buildList {
                    add(stringResource(R.string.date_added) to task.timeCreated.toLocalizedString())
                    if (duration > 0) add(stringResource(R.string.duration) to duration.toDurationText())
                    if (fileSizeApprox > 0) add(stringResource(R.string.size) to fileSizeApprox.toFileSizeText())
                    videoFormats?.firstOrNull()?.let { fmt ->
                        add(
                            stringResource(R.string.video) to
                                listOf(fmt.resolution, fmt.vcodec?.substringBefore("."), fmt.vbr.toBitrateText())
                                    .filterNot { it.isNullOrBlank() }
                                    .joinToString(" · ")
                        )
                    }
                    (audioOnlyFormats?.firstOrNull() ?: videoFormats?.firstOrNull { it.containsAudio() })?.let { fmt ->
                        add(
                            stringResource(R.string.audio) to
                                listOf(fmt.acodec?.substringBefore("."), fmt.abr.toBitrateText())
                                    .filterNot { it.isNullOrBlank() }
                                    .joinToString(" · ")
                        )
                    }
                    if (extractorKey.isNotEmpty()) extractorKey.toSiteName().takeIf { it.isNotEmpty() }?.let { add(stringResource(R.string.site) to it) }
                    add(stringResource(R.string.download_page) to url)
                }
                rows.forEachIndexed { index, (label, value) ->
                    com.mo3gza.downit.ui.component.KeptInfoRow(label = label, value = value, showDivider = index < rows.lastIndex)
                }
            }
        }
    }
}
