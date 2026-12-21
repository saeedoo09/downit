package com.mo3gza.downit

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.widthIn
import com.mo3gza.downit.ui.page.downloadv2.FileCardChoice
import com.mo3gza.downit.ui.page.downloadv2.FileDownloadCard
import com.mo3gza.downit.ui.page.downloadv2.useBlurBehind
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mo3gza.downit.download.DownloaderV2
import com.mo3gza.downit.download.ScheduleChoice
import com.mo3gza.downit.download.ScheduledDownloads
import com.mo3gza.downit.download.Task
import com.mo3gza.downit.ui.common.LocalDarkTheme
import com.mo3gza.downit.ui.common.SettingsProvider
import com.mo3gza.downit.ui.component.DownitBrandMark
import com.mo3gza.downit.ui.component.DownitCircleButton
import com.mo3gza.downit.ui.component.DownitDownloadButton
import com.mo3gza.downit.ui.component.pageStartAlign
import com.mo3gza.downit.ui.icon.DownitIcons
import com.mo3gza.downit.ui.page.downloadv2.ErrorCard
import com.mo3gza.downit.ui.page.downloadv2.DownloadGuardDialogs
import com.mo3gza.downit.ui.page.downloadv2.HomeDownload
import com.mo3gza.downit.ui.page.downloadv2.NameField
import com.mo3gza.downit.ui.page.downloadv2.rememberDownloadGuard
import com.mo3gza.downit.ui.page.downloadv2.HomeActions
import com.mo3gza.downit.ui.page.downloadv2.HomeUiState
import com.mo3gza.downit.ui.page.downloadv2.HomeViewModel
import com.mo3gza.downit.ui.page.downloadv2.VideoSkeleton
import com.mo3gza.downit.ui.page.downloadv2.homeDownloadPreferences
import com.mo3gza.downit.ui.theme.DownitTheme
import com.mo3gza.downit.ui.theme.hairline
import com.mo3gza.downit.util.PreferenceUtil
import com.mo3gza.downit.util.matchUrlFromSharedText
import com.mo3gza.downit.util.setLanguage
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel

/**
 * The share target: a small card that slides up over the app the link came
 * from (the browser, YouTube...). It reads the link, shows the video and its
 * qualities, and starts the download without opening the full app.
 */
class QuickDownloadActivity : ComponentActivity() {
    private val homeViewModel: HomeViewModel by viewModel()
    private val downloader: DownloaderV2 by inject()

    /** The link in a SEND (shared text) or VIEW (opened link) intent, or null. */
    private fun Intent.sharedUrl(): String? =
        when (action) {
            Intent.ACTION_VIEW -> dataString
            Intent.ACTION_SEND -> getStringExtra(Intent.EXTRA_TEXT)?.let { matchUrlFromSharedText(it) }
            else -> null
        }?.takeIf { it.isNotBlank() }

    private fun openApp() {
        startActivity(
            Intent(this, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        )
        finish()
    }

    /** Loads the link from [intent]; returns false (and closes) when there is none. */
    private fun take(intent: Intent?): Boolean {
        val url = intent?.sharedUrl()
        if (url == null) {
            Toast.makeText(this, R.string.share_no_link, Toast.LENGTH_SHORT).show()
            finish()
            return false
        }
        homeViewModel.onUrlChange(url)
        return true
    }

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT < 33) {
            // A quick settings read: no coroutine, nothing blocks the main thread.
            setLanguage(PreferenceUtil.getLocaleFromPreference())
        }
        // Only on a fresh start: after rotation the view model still holds the link.
        if (savedInstanceState == null && !take(intent)) return
        // No service here: the queue binds it the moment a download starts (this window is
        // still in front then), so closing without downloading leaves no notification behind.
        enableEdgeToEdge()
        // No dark veil over the app the link came from: a light blur behind the card.
        window.useBlurBehind(this, (18 * resources.displayMetrics.density).toInt())

        setContent {
            SettingsProvider(calculateWindowSizeClass(this).widthSizeClass) {
                DownitTheme(
                    darkTheme = LocalDarkTheme.current.isDarkTheme(),
                    isHighContrastModeEnabled = LocalDarkTheme.current.isHighContrastModeEnabled,
                ) {
                    ShareWindow()
                }
            }
        }
    }

    /** A second share while the window is open replaces the link. */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        take(intent)
    }

    @Composable
    private fun ShareWindow() {
        val url by homeViewModel.url.collectAsStateWithLifecycle()
        val state by homeViewModel.state.collectAsStateWithLifecycle()
        val selectedHeight by homeViewModel.selectedHeight.collectAsStateWithLifecycle()
        val favoriteHeight by homeViewModel.favoriteHeight.collectAsStateWithLifecycle()
        val subtitles by homeViewModel.subtitles.collectAsStateWithLifecycle()
        val customName by homeViewModel.customName.collectAsStateWithLifecycle()
        val clip by homeViewModel.clip.collectAsStateWithLifecycle()
        val destination by homeViewModel.destination.collectAsStateWithLifecycle()
        val suggestedName = remember(state, selectedHeight) { HomeDownload.suggestedName(state, selectedHeight) }
        val guard = rememberDownloadGuard()
        val scope = rememberCoroutineScope()
        val visible = remember { MutableTransitionState(false).apply { targetState = true } }

        fun close() {
            visible.targetState = false
            scope.launch {
                delay(220)
                finish()
            }
        }
        BackHandler { close() }

        fun start(choice: ScheduleChoice?) {
            val current = state
            if (choice == null) {
                if (current !is HomeUiState.Ready && current !is HomeUiState.File) return
                val name = customName ?: suggestedName
                val height = selectedHeight
                val subs = subtitles
                val cut = clip
                guard.run(scope, check = { HomeDownload.check(current, height, name, downloader) }) {
                    HomeDownload.enqueue(
                        downloader,
                        current,
                        height,
                        subs,
                        name = if (current is HomeUiState.File) name else customName,
                        clip = cut,
                    )
                    Toast.makeText(this, com.mo3gza.downit.ui.page.downloadv2.startedText(downloader), Toast.LENGTH_SHORT).show()
                    close()
                }
                return
            }
            val ready = current as? HomeUiState.Ready ?: return
            val prefs = homeDownloadPreferences(selectedHeight, subtitles, customName, clip, source = ready.source)
            run {
                ScheduledDownloads.schedule(
                    context = applicationContext,
                    url = ready.url,
                    title = ready.info.title,
                    preferences = prefs,
                    choice = choice,
                )
                Toast.makeText(this, R.string.schedule_added, Toast.LENGTH_SHORT).show()
            }
            close()
        }

        val actions =
            HomeActions(
                onUrlChange = homeViewModel::onUrlChange,
                onPaste = {},
                onClear = { close() },
                onRetry = homeViewModel::retry,
                onSelect = homeViewModel::select,
                onToggleFavorite = homeViewModel::toggleFavorite,
                onSubtitlesChange = homeViewModel::setSubtitles,
                onNameChange = { homeViewModel.setName(it.takeIf { n -> n != suggestedName }) },
                onClipChange = homeViewModel::setClip,
                onDownload = { start(null) },
                onSchedule = { start(it) },
                onMoreFormats = {
                    // Every format and option lives in the app: open it with this link.
                    com.mo3gza.downit.ui.page.downloadv2.PendingLink.url.value = url
                    openApp()
                },
            )

        fun startFile(file: HomeUiState.File, choice: FileCardChoice, whenTo: ScheduleChoice?) {
            val name = customName ?: suggestedName
            if (whenTo != null) {
                HomeDownload.scheduleFile(applicationContext, file, name, whenTo, choice.autoRetry, choice.folder)
                Toast.makeText(this, R.string.schedule_added, Toast.LENGTH_SHORT).show()
                close()
                return
            }
            guard.run(scope, check = { HomeDownload.check(file, 0, name, downloader) }) {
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
                Toast.makeText(this, com.mo3gza.downit.ui.page.downloadv2.startedText(downloader), Toast.LENGTH_SHORT).show()
                close()
            }
        }

        // The card sits in the middle of the screen; the app behind is lightly blurred
        // (see onCreate). A tap outside closes the window.
        Box(
            modifier =
                Modifier.fillMaxSize()
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { close() }
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center,
        ) {
            AnimatedVisibility(
                visibleState = visible,
                enter = scaleIn(initialScale = 0.94f) + fadeIn(),
                exit = scaleOut(targetScale = 0.96f) + fadeOut(),
            ) {
                val file = state as? HomeUiState.File
                if (file != null) {
                    FileDownloadCard(
                        state = file,
                        name = customName ?: suggestedName,
                        onNameChange = actions.onNameChange,
                        onEditUrl = homeViewModel::onUrlChange,
                        onClose = { close() },
                        onDownload = { startFile(file, it, null) },
                        onSchedule = { whenTo, choice -> startFile(file, choice, whenTo) },
                    )
                    return@AnimatedVisibility
                }
                Column(
                    modifier =
                        Modifier.widthIn(max = 460.dp)
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.background, com.mo3gza.downit.ui.theme.DownitShapes.cardLarge)
                            .border(1.dp, hairline, com.mo3gza.downit.ui.theme.DownitShapes.cardLarge)
                            // Swallow taps so they don't reach the backdrop.
                            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
                            .padding(horizontal = 14.dp)
                            .padding(top = 16.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Header(url = destination ?: url, onClose = { close() })
                    Column(
                        modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        when (val s = state) {
                            is HomeUiState.Ready ->
                                com.mo3gza.downit.ui.page.downloadv2.CompactShareContent(
                                    ready = s,
                                    name = customName ?: suggestedName,
                                    selectedHeight = selectedHeight,
                                    subtitles = subtitles,
                                    actions = actions,
                                    clip = clip,
                                )
                            is HomeUiState.Error -> 
                                ErrorCard(
                                    onRetry = actions.onRetry,
                                    reason = s.reason,
                                    onBrowse = {
                                        // The browser is a page of the app: open it there.
                                        com.mo3gza.downit.ui.page.downloadv2.PendingLink.browse.value = s.url
                                        openApp()
                                    },
                                )
                            else -> VideoSkeleton()
                        }
                    }
                    if (state is HomeUiState.Ready)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            DownitCircleButton(
                                icon = DownitIcons.Schedule,
                                contentDescription = stringResource(R.string.schedule),
                                tint = MaterialTheme.colorScheme.primary,
                                onClick = { start(ScheduleChoice.NoTime) },
                            )
                            DownitDownloadButton(
                                modifier = Modifier.weight(1f),
                                text = stringResource(R.string.download),
                                onClick = { start(null) },
                            )
                        }
                }
            }
        }
        DownloadGuardDialogs(guard)
    }

    @Composable
    private fun Header(url: String, onClose: () -> Unit) {
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            DownitBrandMark(size = 40.dp)
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold),
                    textAlign = pageStartAlign(),
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    text = android.net.Uri.parse(url).host?.removePrefix("www.").orEmpty().ifEmpty { url },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = pageStartAlign(),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            DownitCircleButton(
                icon = DownitIcons.Close,
                contentDescription = stringResource(R.string.close),
                size = 44.dp,
                onClick = onClose,
            )
        }
    }
}
