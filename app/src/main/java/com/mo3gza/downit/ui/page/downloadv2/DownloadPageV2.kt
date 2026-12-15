package com.mo3gza.downit.ui.page.downloadv2

import com.mo3gza.downit.ui.icon.DownitIcons

import android.content.Intent
import android.content.res.Configuration
import androidx.compose.animation.core.AnimationState
import androidx.compose.animation.core.animateTo
import androidx.compose.animation.rememberSplineBasedDecay
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalOverscrollFactory
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mo3gza.downit.R
import com.mo3gza.downit.download.DownloaderV2
import com.mo3gza.downit.download.Task
import com.mo3gza.downit.download.Task.DownloadState.Canceled
import com.mo3gza.downit.download.Task.DownloadState.Completed
import com.mo3gza.downit.download.Task.DownloadState.Error
import com.mo3gza.downit.download.Task.DownloadState.FetchingInfo
import com.mo3gza.downit.download.Task.DownloadState.Idle
import com.mo3gza.downit.download.Task.DownloadState.ReadyWithInfo
import com.mo3gza.downit.download.Task.DownloadState.Running
import com.mo3gza.downit.ui.common.HapticFeedback.slightHapticFeedback
import com.mo3gza.downit.ui.common.LocalDarkTheme
import com.mo3gza.downit.ui.common.LocalFixedColorRoles
import com.mo3gza.downit.ui.common.LocalWindowWidthState
import com.mo3gza.downit.ui.component.DownitModalBottomSheet
import com.mo3gza.downit.ui.component.SelectionGroupDefaults
import com.mo3gza.downit.ui.component.SelectionGroupItem
import com.mo3gza.downit.ui.component.SelectionGroupRow
import com.mo3gza.downit.ui.page.downloadv2.configure.DownloadDialogViewModel.Action
import com.mo3gza.downit.ui.page.downloadv2.configure.Config
import com.mo3gza.downit.ui.page.downloadv2.configure.DownloadDialog
import com.mo3gza.downit.ui.page.downloadv2.configure.DownloadDialogViewModel
import com.mo3gza.downit.ui.page.downloadv2.configure.FormatPage
import com.mo3gza.downit.ui.page.downloadv2.configure.PlaylistSelectionPage
import com.mo3gza.downit.ui.page.downloadv2.configure.PreferencesMock
import com.mo3gza.downit.ui.svg.DynamicColorImageVectors
import com.mo3gza.downit.ui.svg.drawablevectors.download
import com.mo3gza.downit.ui.theme.DownitTheme
import com.mo3gza.downit.util.DownloadUtil
import com.mo3gza.downit.util.FileUtil
import com.mo3gza.downit.util.getErrorReport
import com.mo3gza.downit.util.makeToast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

private const val TAG = "DownloadPageV2"

enum class Filter {
    All,
    Downloading,
    Canceled,
    Finished;

    @Composable
    @ReadOnlyComposable
    fun label(): String =
        when (this) {
            All -> stringResource(R.string.all)
            Downloading -> stringResource(R.string.status_downloading)
            Canceled -> stringResource(R.string.status_canceled)
            Finished -> stringResource(R.string.status_completed)
        }

    fun predict(entry: Pair<Task, Task.State>): Boolean {
        if (this == All) return true
        val state = entry.second.downloadState
        return when (this) {
            Downloading -> {
                when (state) {
                    is FetchingInfo,
                    Idle,
                    ReadyWithInfo,
                    is Running -> true
                    else -> false
                }
            }
            Canceled -> {
                state is Error || state is Task.DownloadState.Canceled
            }
            Finished -> {
                state is Completed
            }
            else -> {
                true
            }
        }
    }
}

sealed interface UiAction {
    data class OpenFile(val filePath: String?) : UiAction

    data class ShareFile(val filePath: String?) : UiAction

    data class OpenThumbnailURL(val url: String) : UiAction

    data object CopyVideoURL : UiAction

    data class OpenVideoURL(val url: String) : UiAction

    data object Cancel : UiAction

    data object Delete : UiAction

    data object Resume : UiAction

    data class CopyErrorReport(val throwable: Throwable) : UiAction
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DownloadPageV2(
    modifier: Modifier = Modifier,
    onMenuOpen: (() -> Unit) = {},
    dialogViewModel: DownloadDialogViewModel,
    downloader: DownloaderV2 = koinInject(),
) {
    val view = LocalView.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val clipboardManager = LocalClipboardManager.current
    val uriHandler = LocalUriHandler.current

    var homeUrl by rememberSaveable { mutableStateOf("") }
    var preset by rememberSaveable { mutableStateOf(DownitPreset.P1080) }
    var subtitles by rememberSaveable { mutableStateOf(false) }
    var preview by remember { mutableStateOf<HomePreview?>(null) }
    var fetchingPreview by remember { mutableStateOf(false) }

    LaunchedEffect(homeUrl) {
        val matched = com.mo3gza.downit.util.matchUrlFromString(homeUrl)
        if (matched.isEmpty()) {
            preview = null
            fetchingPreview = false
            return@LaunchedEffect
        }
        delay(900)
        fetchingPreview = true
        val result =
            kotlinx.coroutines.withContext(Dispatchers.IO) {
                DownloadUtil.fetchVideoInfoFromUrl(url = matched)
            }
        fetchingPreview = false
        result.onSuccess { info ->
            preview =
                HomePreview(
                    title = info.title,
                    uploader = info.uploader ?: info.channel ?: "",
                    thumbnailUrl = info.thumbnail,
                    durationSec = info.duration?.toInt() ?: 0,
                    fileSizeApprox = info.fileSize ?: info.fileSizeApprox ?: 0.0,
                )
        }
    }

    DownloadPageImplV2(
        modifier = modifier,
        taskDownloadStateMap = downloader.getTaskStateMap(),
        homeUrl = homeUrl,
        onHomeUrlChange = { homeUrl = it },
        onPaste = {
            view.slightHapticFeedback()
            clipboardManager.getText()?.let { homeUrl = it.toString() }
        },
        preview = preview,
        fetchingPreview = fetchingPreview,
        preset = preset,
        onPresetChange = { preset = it },
        subtitles = subtitles,
        onSubtitlesChange = { subtitles = it },
        downloadCallback = {
            view.slightHapticFeedback()
            val matched = com.mo3gza.downit.util.matchUrlFromString(homeUrl)
            if (matched.isEmpty()) {
                dialogViewModel.postAction(Action.ShowSheet())
            } else {
                val prefs =
                    DownloadUtil.DownloadPreferences.createFromPreferences()
                        .copy(
                            extractAudio = preset == DownitPreset.MP3,
                            videoResolution =
                                when (preset) {
                                    DownitPreset.P1080 -> 3
                                    DownitPreset.P720 -> 4
                                    DownitPreset.P480 -> 5
                                    DownitPreset.MP3 -> 0
                                },
                            downloadSubtitle = subtitles,
                        )
                dialogViewModel.postAction(
                    Action.DownloadWithPreset(urlList = listOf(matched), preferences = prefs)
                )
                homeUrl = ""
                preview = null
            }
        },
        onAdvanced = {
            view.slightHapticFeedback()
            val matched = com.mo3gza.downit.util.matchUrlFromString(homeUrl)
            dialogViewModel.postAction(
                Action.ShowSheet(urlList = if (matched.isEmpty()) null else listOf(matched))
            )
        },
        onMenuOpen = onMenuOpen,
    ) { task, action ->
        view.slightHapticFeedback()
        when (action) {
            UiAction.Cancel -> downloader.cancel(task)
            UiAction.Delete -> downloader.remove(task)
            UiAction.Resume -> downloader.restart(task)
            is UiAction.CopyErrorReport -> {
                clipboardManager.setText(
                    AnnotatedString(getErrorReport(action.throwable, task.url))
                )
                context.makeToast(R.string.error_copied)
            }
            UiAction.CopyVideoURL -> {
                clipboardManager.setText(AnnotatedString(task.url))
                context.makeToast(R.string.link_copied)
            }
            is UiAction.OpenFile -> {
                action.filePath?.let {
                    FileUtil.openFile(path = it) { context.makeToast(R.string.file_unavailable) }
                }
            }
            is UiAction.OpenThumbnailURL -> {
                uriHandler.openUri(action.url)
            }
            is UiAction.OpenVideoURL -> {
                uriHandler.openUri(action.url)
            }
            is UiAction.ShareFile -> {
                val shareTitle = context.getString(R.string.share)
                FileUtil.createIntentForSharingFile(action.filePath)?.let {
                    context.startActivity(Intent.createChooser(it, shareTitle))
                }
            }
        }
    }

    var preferences by remember {
        mutableStateOf(DownloadUtil.DownloadPreferences.createFromPreferences())
    }
    val sheetValue by dialogViewModel.sheetValueFlow.collectAsStateWithLifecycle()
    val state by dialogViewModel.sheetStateFlow.collectAsStateWithLifecycle()

    val selectionState = dialogViewModel.selectionStateFlow.collectAsStateWithLifecycle().value

    var showDialog by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    LaunchedEffect(sheetValue) {
        if (sheetValue == DownloadDialogViewModel.SheetValue.Expanded) {
            showDialog = true
        } else {
            launch { sheetState.hide() }.invokeOnCompletion { showDialog = false }
        }
    }

    if (showDialog) {

        DownloadDialog(
            state = state,
            sheetState = sheetState,
            config = Config(),
            preferences = preferences,
            onPreferencesUpdate = { preferences = it },
            onActionPost = { dialogViewModel.postAction(it) },
        )
    }
    when (selectionState) {
        is DownloadDialogViewModel.SelectionState.FormatSelection ->
            FormatPage(
                state = selectionState,
                onDismissRequest = { dialogViewModel.postAction(Action.Reset) },
            )

        is DownloadDialogViewModel.SelectionState.PlaylistSelection -> {
            PlaylistSelectionPage(
                state = selectionState,
                onDismissRequest = { dialogViewModel.postAction(Action.Reset) },
            )
        }

        DownloadDialogViewModel.SelectionState.Idle -> {}
    }
}

@Composable
private operator fun PaddingValues.plus(other: PaddingValues): PaddingValues {
    val layoutDirection = LocalLayoutDirection.current
    return PaddingValues(
        top = calculateTopPadding() + other.calculateTopPadding(),
        bottom = calculateBottomPadding() + other.calculateBottomPadding(),
        start =
            calculateStartPadding(layoutDirection) + other.calculateStartPadding(layoutDirection),
        end = calculateEndPadding(layoutDirection) + other.calculateEndPadding(layoutDirection),
    )
}

private const val HeaderSpacingDp = 28

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DownloadPageImplV2(
    modifier: Modifier = Modifier,
    taskDownloadStateMap: SnapshotStateMap<Task, Task.State>,
    downloadCallback: () -> Unit = {},
    onMenuOpen: (() -> Unit) = {},
    homeUrl: String = "",
    onHomeUrlChange: (String) -> Unit = {},
    onPaste: () -> Unit = {},
    preview: HomePreview? = null,
    fetchingPreview: Boolean = false,
    preset: DownitPreset = DownitPreset.P1080,
    onPresetChange: (DownitPreset) -> Unit = {},
    subtitles: Boolean = false,
    onSubtitlesChange: (Boolean) -> Unit = {},
    onAdvanced: () -> Unit = downloadCallback,
    onActionPost: (Task, UiAction) -> Unit,
) {
    val running =
        taskDownloadStateMap.values
            .map { it.downloadState }
            .filterIsInstance<Running>()
            .firstOrNull()

    Box(modifier = modifier.fillMaxSize().statusBarsPadding()) {
        // Home is only link + preview + quality + download + progress.
        // Tasks are not duplicated here; they live in Queue/Downloads.
        DownitHomeContent(
            url = homeUrl,
            onUrlChange = onHomeUrlChange,
            onPaste = onPaste,
            preview = preview,
            fetchingPreview = fetchingPreview,
            preset = preset,
            onPresetChange = onPresetChange,
            subtitles = subtitles,
            onSubtitlesChange = onSubtitlesChange,
            onDownload = downloadCallback,
            onAdvanced = onAdvanced,
            runningProgress = running?.progress,
            runningText = running?.progressText ?: "",
        )
    }
}

internal class DownloadPageV2Test {
    private val mockDownloader =
        object : DownloaderV2 {
            private val map = mutableStateMapOf<Task, Task.State>()

            init {
                val viewState =
                    Task.ViewState(title = "Sample title", uploader = "dummy video uploader")
                val list =
                    listOf(
                        Task.State(Idle, null, viewState),
                        Task.State(Canceled(Task.RestartableAction.Download), null, viewState),
                        Task.State(Completed(null), null, viewState),
                    )
                map.run {
                    repeat(9) {
                        put(Task(url = "$it", preferences = PreferencesMock), list[it % 3])
                    }
                }
                val scope = CoroutineScope(SupervisorJob())

                scope.launch(Dispatchers.Default) {
                    while (true) {
                        delay(1000)
                        val newEntries =
                            map.toMap().map { (task, state) ->
                                val newDownloadState =
                                    when (state.downloadState) {
                                        is Canceled -> Idle
                                        is Completed -> Idle
                                        is Error -> Idle
                                        is FetchingInfo -> ReadyWithInfo
                                        Idle -> FetchingInfo(Job(), task.id)
                                        ReadyWithInfo -> Running(Job(), task.id)
                                        is Running -> {
                                            val preState: Running = state.downloadState
                                            if (preState.progress >= 1f) Completed(null)
                                            else preState.copy(progress = preState.progress + 0.1f)
                                        }
                                    }
                                task to state.copy(downloadState = newDownloadState)
                            }
                        Snapshot.withMutableSnapshot {
                            newEntries.forEach { (task, state) ->
                                delay(100)
                                map[task] = state
                            }
                        }
                    }
                }
            }

            override fun getTaskStateMap(): SnapshotStateMap<Task, Task.State> {
                return map
            }

            override fun cancel(task: Task): Boolean {
                return false
            }

            override fun restart(task: Task) {}

            override fun enqueue(task: Task) {}

            override fun enqueue(task: Task, state: Task.State) {}

            override fun remove(task: Task): Boolean {
                return true
            }
        }

    @Composable
    @Preview(name = "Light", uiMode = Configuration.UI_MODE_NIGHT_NO)
    @Preview(name = "Tablet", device = "spec:width=600dp,height=800dp,dpi=240")
    private fun Preview() {

        val downloader: DownloaderV2 = mockDownloader
        DownitTheme {
            Column() {
                DownloadPageImplV2(
                    taskDownloadStateMap = downloader.getTaskStateMap(),
                    onActionPost = { task, state -> },
                    onMenuOpen = {},
                )
            }
        }
    }
}
