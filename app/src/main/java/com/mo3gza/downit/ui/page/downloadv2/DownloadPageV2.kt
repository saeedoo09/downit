package com.mo3gza.downit.ui.page.downloadv2

import com.mo3gza.downit.download.statusLine

import com.mo3gza.downit.R
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mo3gza.downit.util.CELLULAR_DOWNLOAD
import com.mo3gza.downit.util.PreferenceUtil.getBoolean
import com.mo3gza.downit.util.PreferenceUtil.updateBoolean
import com.mo3gza.downit.download.DownloaderV2
import com.mo3gza.downit.download.Task.DownloadState.Running
import com.mo3gza.downit.ui.common.HapticFeedback.slightHapticFeedback
import com.mo3gza.downit.ui.page.downloadv2.configure.Config
import com.mo3gza.downit.ui.page.downloadv2.configure.DownloadDialog
import com.mo3gza.downit.ui.page.downloadv2.configure.DownloadDialogViewModel
import com.mo3gza.downit.ui.page.downloadv2.configure.DownloadDialogViewModel.Action
import com.mo3gza.downit.ui.page.downloadv2.configure.FormatPage
import com.mo3gza.downit.ui.page.downloadv2.configure.PlaylistSelectionPage
import com.mo3gza.downit.util.DownloadUtil
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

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

/** A link handed over from outside the Home screen (the share window's "More options"). */
object PendingLink {
    val url = kotlinx.coroutines.flow.MutableStateFlow<String?>(null)
}

/** Download settings for what Home (or the share window) has picked: a height, or 0 for audio only. */
fun homeDownloadPreferences(selectedHeight: Int, subtitles: Boolean): DownloadUtil.DownloadPreferences {
    val audio = selectedHeight == 0
    return DownloadUtil.DownloadPreferences.createFromPreferences()
        .copy(
            extractAudio = audio,
            formatIdString = if (audio) "" else formatForHeight(selectedHeight),
            downloadSubtitle = subtitles,
        )
}

/** The yt-dlp format string for "best video up to [height]p plus best audio". */
internal fun formatForHeight(height: Int): String =
    "bv*[height<=$height]+ba/b[height<=$height]/bv*+ba/b"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DownloadPageV2(
    modifier: Modifier = Modifier,
    dialogViewModel: DownloadDialogViewModel,
    homeViewModel: HomeViewModel = koinViewModel(),
    downloader: DownloaderV2 = koinInject(),
) {
    val view = LocalView.current
    val clipboardManager = LocalClipboardManager.current

    val url by homeViewModel.url.collectAsStateWithLifecycle()
    val state by homeViewModel.state.collectAsStateWithLifecycle()
    val selectedHeight by homeViewModel.selectedHeight.collectAsStateWithLifecycle()
    val favoriteHeight by homeViewModel.favoriteHeight.collectAsStateWithLifecycle()
    var subtitles by rememberSaveable { mutableStateOf(false) }

    val pending by PendingLink.url.collectAsStateWithLifecycle()
    LaunchedEffect(pending) {
        pending?.let {
            homeViewModel.onUrlChange(it)
            PendingLink.url.value = null
        }
    }

    val running =
        downloader
            .getTaskStateMap()
            .values
            .map { it.downloadState }
            .filterIsInstance<Running>()
            .firstOrNull()

    val actions =
        HomeActions(
            onUrlChange = homeViewModel::onUrlChange,
            onPaste = {
                view.slightHapticFeedback()
                clipboardManager.getText()?.let {
                    homeViewModel.onUrlChange(it.toString())
                    val link = com.mo3gza.downit.util.matchUrlFromString(it.toString())
                    if (link.isNotEmpty())
                        com.mo3gza.downit.util.PreferenceUtil.run { com.mo3gza.downit.util.LAST_CLIP.updateString(link.hashCode().toString()) }
                }
            },
            onClear = homeViewModel::clear,
            onRetry = homeViewModel::retry,
            onSelect = {
                view.slightHapticFeedback()
                homeViewModel.select(it)
            },
            onToggleFavorite = {
                view.slightHapticFeedback()
                homeViewModel.toggleFavorite(it)
            },
            onSubtitlesChange = { subtitles = it },
            onDownload = {
                view.slightHapticFeedback()
                val ready = state as? HomeUiState.Ready
                if (ready != null) {
                    val prefs = homeDownloadPreferences(selectedHeight, subtitles)
                    dialogViewModel.postAction(
                        Action.DownloadWithPreset(urlList = listOf(ready.url), preferences = prefs)
                    )
                    homeViewModel.clear()
                }
            },
            onSchedule = { choice ->
                view.slightHapticFeedback()
                val ready = state as? HomeUiState.Ready
                if (ready != null) {
                    val prefs = homeDownloadPreferences(selectedHeight, subtitles)
                    com.mo3gza.downit.download.ScheduledDownloads.schedule(
                        context = view.context.applicationContext,
                        url = ready.url,
                        title = ready.info.title,
                        preferences = prefs,
                        choice = choice,
                    )
                    android.widget.Toast.makeText(
                            view.context,
                            R.string.schedule_added,
                            android.widget.Toast.LENGTH_SHORT,
                        )
                        .show()
                    homeViewModel.clear()
                }
            },
            onMoreFormats = {
                view.slightHapticFeedback()
                val ready = state as? HomeUiState.Ready
                dialogViewModel.postAction(
                    Action.ShowSheet(urlList = ready?.let { listOf(it.url) })
                )
            },
        )

    // Catch a link copied in another app: checked each time Home comes back to the front.
    // Android 10+ only lets the focused app read the clipboard, so wait a beat after resume.
    var clipUrl by remember { mutableStateOf<String?>(null) }
    val lifecycle = androidx.lifecycle.compose.LocalLifecycleOwner.current.lifecycle
    androidx.compose.runtime.DisposableEffect(lifecycle) {
        val observer =
            androidx.lifecycle.LifecycleEventObserver { _, event ->
                if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME)
                    view.postDelayed(
                        {
                            val text = runCatching { clipboardManager.getText()?.text }.getOrNull().orEmpty()
                            val link = com.mo3gza.downit.util.matchUrlFromString(text)
                            val seen = com.mo3gza.downit.util.PreferenceUtil.run { com.mo3gza.downit.util.LAST_CLIP.getString() }
                            clipUrl =
                                link.takeIf {
                                    it.isNotEmpty() && it.hashCode().toString() != seen && homeViewModel.url.value.isEmpty()
                                }
                        },
                        400,
                    )
            }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    fun markClipSeen() {
        clipUrl?.let { com.mo3gza.downit.util.PreferenceUtil.run { com.mo3gza.downit.util.LAST_CLIP.updateString(it.hashCode().toString()) } }
        clipUrl = null
    }

    Box(modifier = modifier.fillMaxSize().statusBarsPadding()) {
        val metered = rememberIsMetered()
        var dataAllowed by remember { mutableStateOf(CELLULAR_DOWNLOAD.getBoolean()) }
        DownitHomeContent(
            showDataSwitch = metered,
            dataAllowed = dataAllowed,
            onDataAllowedChange = {
                dataAllowed = it
                CELLULAR_DOWNLOAD.updateBoolean(it)
            },
            url = url,
            state = state,
            selectedHeight = selectedHeight,
            favoriteHeight = favoriteHeight,
            subtitles = subtitles,
            actions = actions,
            clipUrl = clipUrl,
            onUseClip = {
                view.slightHapticFeedback()
                val link = clipUrl
                markClipSeen()
                link?.let { homeViewModel.onUrlChange(it) }
            },
            onDismissClip = { markClipSeen() },
            runningProgress = running?.progress,
            runningText = running?.statusLine(androidx.compose.ui.platform.LocalContext.current) ?: "",
        )
    }

    var preferences by remember {
        mutableStateOf(DownloadUtil.DownloadPreferences.createFromPreferences())
    }
    val sheetValue by dialogViewModel.sheetValueFlow.collectAsStateWithLifecycle()
    val sheetStateValue by dialogViewModel.sheetStateFlow.collectAsStateWithLifecycle()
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
            state = sheetStateValue,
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
