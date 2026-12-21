package com.mo3gza.downit.ui.page.downloadv2

import com.mo3gza.downit.util.withSource
import com.mo3gza.downit.util.makeToast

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

    data object DownloadNext : UiAction

    data object MoveLast : UiAction

    data class CopyErrorReport(val throwable: Throwable) : UiAction
}

/** A link handed over from outside the Home screen (the share window's "More options"). */
object PendingLink {
    val url = kotlinx.coroutines.flow.MutableStateFlow<String?>(null)

    /** Picked in the in-app browser. */
    val pick = kotlinx.coroutines.flow.MutableStateFlow<BrowserPick?>(null)

    /** A page to open in the in-app browser ("" = the empty browser). */
    val browse = kotlinx.coroutines.flow.MutableStateFlow<String?>(null)
}

/** A stream or a page to download, handed over by the in-app browser. */
data class BrowserPick(val url: String, val referer: String = "", val userAgent: String = "", val title: String = "")

/** Subtitles for one download: none, inside the video, or a separate .srt next to it. */
enum class SubtitleMode { None, Embedded, Separate }

/** Part of the video to keep, in seconds; [accurate] cuts exactly (slower). */
data class ClipRange(val start: Int, val end: Int, val accurate: Boolean = false)

/** Device language first, English as the fallback: "ar.*,en.*". */
fun autoSubtitleLanguages(): String {
    val lang = java.util.Locale.getDefault().language.ifEmpty { "en" }
    return if (lang == "en") "en.*" else "$lang.*,en.*"
}

/** Download settings for what Home (or the share window) has picked: a height, or 0 for audio only. */
fun homeDownloadPreferences(
    selectedHeight: Int,
    subtitles: SubtitleMode = SubtitleMode.None,
    name: String? = null,
    clip: ClipRange? = null,
    /** With audio only: the stream picked; "" = MP3 as the settings say. */
    audioFormatId: String = "",
    /** Folder picked in the card; "" = the usual folder. */
    folder: String = "",
    /** The way the link was read ([HomeUiState.Ready.source]). */
    source: com.mo3gza.downit.util.LinkSource = com.mo3gza.downit.util.LinkSource(),
): DownloadUtil.DownloadPreferences {
    val audio = selectedHeight == 0
    val base = DownloadUtil.DownloadPreferences.createFromPreferences()
    val withSubs = !audio && subtitles != SubtitleMode.None
    return base.copy(
        extractAudio = audio,
        formatIdString = if (audio) audioFormatId else formatForHeight(selectedHeight),
        downloadSubtitle = withSubs,
        embedSubtitle = withSubs && subtitles == SubtitleMode.Embedded,
        keepSubtitle = false,
        autoSubtitle = withSubs,
        subtitleLanguage = if (withSubs) autoSubtitleLanguages() else base.subtitleLanguage,
        convertSubtitle = if (withSubs && subtitles == SubtitleMode.Separate) com.mo3gza.downit.util.CONVERT_SRT else base.convertSubtitle,
        newTitle = name?.trim().orEmpty(),
        outputTemplate = name?.takeIf { it.isNotBlank() }?.let { com.mo3gza.downit.util.FileNameTemplate.literalOutput(it) } ?: base.outputTemplate,
        videoClips = clip?.let { listOf(com.mo3gza.downit.util.VideoClip(it.start, it.end)) } ?: emptyList(),
        forceKeyframes = clip?.accurate == true,
        downloadDir = folder,
    )
        .withSource(source)
}

/** "Download started", or "waiting for Wi-Fi" when mobile data is off for downloads. */
fun startedText(downloader: DownloaderV2): Int =
    if (downloader.canStartNow()) R.string.download_started else R.string.waiting_wifi

/** The yt-dlp format string for "best video up to [height]p plus best audio". */
internal fun formatForHeight(height: Int): String =
    "bv*[height<=$height]+ba/b[height<=$height]/bv*+ba/b"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DownloadPageV2(
    modifier: Modifier = Modifier,
    homeViewModel: HomeViewModel = koinViewModel(),
    downloader: DownloaderV2 = koinInject(),
    onOpenSites: () -> Unit = {},
) {
    val view = LocalView.current
    val clipboardManager = LocalClipboardManager.current

    val url by homeViewModel.url.collectAsStateWithLifecycle()
    val state by homeViewModel.state.collectAsStateWithLifecycle()
    val selectedHeight by homeViewModel.selectedHeight.collectAsStateWithLifecycle()
    val favoriteHeight by homeViewModel.favoriteHeight.collectAsStateWithLifecycle()
    val subtitles by homeViewModel.subtitles.collectAsStateWithLifecycle()
    val customName by homeViewModel.customName.collectAsStateWithLifecycle()
    val clip by homeViewModel.clip.collectAsStateWithLifecycle()
    val audioFormatId by homeViewModel.audioFormatId.collectAsStateWithLifecycle()
    val folder by homeViewModel.folder.collectAsStateWithLifecycle()
    val destination by homeViewModel.destination.collectAsStateWithLifecycle()
    val suggestedName = remember(state, selectedHeight) { HomeDownload.suggestedName(state, selectedHeight) }
    val guard = rememberDownloadGuard()
    val guardScope = androidx.compose.runtime.rememberCoroutineScope()
    var showMore by remember { mutableStateOf(false) }

    val pending by PendingLink.url.collectAsStateWithLifecycle()
    LaunchedEffect(pending) {
        pending?.let {
            homeViewModel.onUrlChange(it)
            PendingLink.url.value = null
        }
    }
    val pick by PendingLink.pick.collectAsStateWithLifecycle()
    LaunchedEffect(pick) {
        pick?.let {
            homeViewModel.open(it)
            PendingLink.pick.value = null
        }
    }

    val runningEntry =
        downloader.getTaskStateMap().entries.firstOrNull { it.value.downloadState is Running }
    val running =
        runningEntry?.let { (task, st) ->
            val ds = st.downloadState as Running
            HomeRunning(
                title = task.displayTitle(st),
                thumbnail = st.viewState.thumbnailUrl,
                line = ds.statusLine(androidx.compose.ui.platform.LocalContext.current),
                progress = ds.progress,
                onPause = {
                    view.slightHapticFeedback()
                    downloader.pause(task)
                },
            )
        }

    /** Download (or just queue, paused) what the card shows, after the duplicate and space checks. */
    fun startHome(startNow: Boolean) {
        view.slightHapticFeedback()
        val current = state
        if (current is HomeUiState.Ready || current is HomeUiState.File) {
            val name = customName ?: suggestedName
            val height = selectedHeight
            val subs = subtitles
            val cut = clip
            val audioId = audioFormatId
            val dir = if (current is HomeUiState.Ready) folder else ""
            guard.run(
                guardScope,
                check = { HomeDownload.check(current, height, name, downloader, audioId, dir) },
            ) {
                HomeDownload.enqueue(
                    downloader,
                    current,
                    height,
                    subs,
                    name = if (current is HomeUiState.File) name else customName,
                    clip = cut,
                    folder = dir,
                    audioFormatId = audioId,
                    startNow = startNow,
                )
                view.context.makeToast(if (startNow) startedText(downloader) else R.string.queued_paused)
                homeViewModel.clear()
            }
        }
    }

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
            onSubtitlesChange = homeViewModel::setSubtitles,
            onNameChange = { homeViewModel.setName(it.takeIf { n -> n != suggestedName }) },
            onClipChange = homeViewModel::setClip,
            onDownload = { startHome(true) },
            onQueue = { startHome(false) },
            onSelectAudio = {
                view.slightHapticFeedback()
                homeViewModel.selectAudio(it)
            },
            onFolder = homeViewModel::setFolder,
            onSchedule = { choice ->
                view.slightHapticFeedback()
                val ready = state as? HomeUiState.Ready
                if (ready != null) {
                    val prefs = homeDownloadPreferences(selectedHeight, subtitles, customName, clip, audioFormatId, folder, ready.source)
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
            onOpenSites = onOpenSites,
            onBrowse = { PendingLink.browse.value = it },
            onMoreFormats = {
                view.slightHapticFeedback()
                if (state is HomeUiState.Ready) showMore = true
            },
        )

    // Catch a link copied in another app: checked each time Home comes back to the front.
    // Android 10+ only lets the focused app read the clipboard, so wait a beat after resume.
    var clipUrl by remember { mutableStateOf<String?>(null) }
    val lifecycle = androidx.lifecycle.compose.LocalLifecycleOwner.current.lifecycle
    androidx.compose.runtime.DisposableEffect(lifecycle) {
        // One pending check at a time, dropped when the page goes away.
        var pending: Runnable? = null
        val observer =
            androidx.lifecycle.LifecycleEventObserver { _, event ->
                if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                    pending?.let(view::removeCallbacks)
                    pending =
                        Runnable {
                            val text = runCatching { clipboardManager.getText()?.text }.getOrNull().orEmpty()
                            val link = com.mo3gza.downit.util.matchUrlFromString(text)
                            val seen = com.mo3gza.downit.util.PreferenceUtil.run { com.mo3gza.downit.util.LAST_CLIP.getString() }
                            clipUrl =
                                link.takeIf {
                                    it.isNotEmpty() && it.hashCode().toString() != seen && homeViewModel.url.value.isEmpty()
                                }
                        }
                    view.postDelayed(pending, 400)
                }
            }
        lifecycle.addObserver(observer)
        onDispose {
            lifecycle.removeObserver(observer)
            pending?.let(view::removeCallbacks)
        }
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
                downloader.onNetworkRuleChanged()
            },
            url = url,
            state = state,
            selectedHeight = selectedHeight,
            favoriteHeight = favoriteHeight,
            subtitles = subtitles,
            actions = actions,
            folder = folder,
            audioFormatId = audioFormatId,
            clipUrl = clipUrl,
            onUseClip = {
                view.slightHapticFeedback()
                val link = clipUrl
                markClipSeen()
                link?.let { homeViewModel.onUrlChange(it) }
            },
            onDismissClip = { markClipSeen() },
            name = customName ?: suggestedName,
            clip = clip,
            destination = destination,
            running = running,
            fileCard = { file ->
                val context = androidx.compose.ui.platform.LocalContext.current
                FileDownloadCard(
                    inline = true,
                    state = file,
                    name = customName ?: suggestedName,
                    onNameChange = actions.onNameChange,
                    onEditUrl = homeViewModel::onUrlChange,
                    onClose = homeViewModel::clear,
                    onDownload = { choice ->
                        view.slightHapticFeedback()
                        val name = customName ?: suggestedName
                        guard.run(guardScope, check = { HomeDownload.check(file, 0, name, downloader) }) {
                            HomeDownload.enqueue(
                                downloader,
                                file,
                                0,
                                subtitles,
                                name = name,
                                clip = null,
                                autoRetry = choice.autoRetry,
                                folder = choice.folder,
                            )
                            context.makeToast(startedText(downloader))
                            homeViewModel.clear()
                        }
                    },
                    onSchedule = { whenTo, choice ->
                        view.slightHapticFeedback()
                        HomeDownload.scheduleFile(
                            context.applicationContext,
                            file,
                            customName ?: suggestedName,
                            whenTo,
                            choice.autoRetry,
                            choice.folder,
                        )
                        context.makeToast(R.string.schedule_added)
                        homeViewModel.clear()
                    },
                )
            },
        )

        DownloadGuardDialogs(guard)
    }

    // "More formats": the full list of streams for the link Home already read.
    val moreFor = (state as? HomeUiState.Ready)?.takeIf { showMore }
    if (moreFor != null) {
        MoreFormatsPage(
            ready = moreFor,
            picks = HomePicks(selectedHeight, subtitles, customName, clip, folder),
            onDismiss = { showMore = false },
            onQueued = {
                showMore = false
                homeViewModel.clear()
            },
        )
    }
}
