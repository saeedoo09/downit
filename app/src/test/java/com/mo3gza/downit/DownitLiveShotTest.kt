package com.mo3gza.downit

import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.LayoutDirection
import com.mo3gza.downit.ui.page.downloadv2.DownitHomeContent
import com.mo3gza.downit.ui.page.downloadv2.HomeActions
import com.mo3gza.downit.ui.page.downloadv2.HomeRunning
import com.mo3gza.downit.ui.page.downloadv2.HomeUiState
import com.mo3gza.downit.ui.page.downloadv2.LocalIdleRestAfter
import com.mo3gza.downit.ui.page.downloadv2.SubtitleMode
import com.mo3gza.downit.ui.theme.DownitTheme
import java.io.File
import java.io.FileOutputStream
import org.junit.Rule
import androidx.compose.ui.test.performClick
import com.mo3gza.downit.ui.page.downloadv2.sparkObstacle
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Screenshots of screens whose look depends on running animations (the idle
 * sparks, the sites fan): the compose rule drives the clock, so delays and
 * animations really advance before the picture.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w412dp-h915dp-xxhdpi", application = DownitTestApplication::class)
class DownitLiveShotTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()

    private val actions =
        HomeActions(onUrlChange = {}, onPaste = {}, onClear = {}, onRetry = {}, onSelect = {}, onToggleFavorite = {}, onSubtitlesChange = {}, onDownload = {}, onMoreFormats = {})

    private fun live(name: String, dark: Boolean, before: () -> Unit = {}, height: Int = 2400, content: @Composable () -> Unit) {
        rule.mainClock.autoAdvance = false
        rule.runOnUiThread { rule.activity.actionBar?.hide() }
        rule.setContent {
            val base = LocalContext.current
            val config =
                android.content.res.Configuration(base.resources.configuration).apply {
                    setLocale(java.util.Locale("ar"))
                    uiMode =
                        (uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK.inv()) or
                            if (dark) android.content.res.Configuration.UI_MODE_NIGHT_YES
                            else android.content.res.Configuration.UI_MODE_NIGHT_NO
                }
            CompositionLocalProvider(
                LocalContext provides base.createConfigurationContext(config),
                LocalConfiguration provides config,
                LocalLayoutDirection provides LayoutDirection.Rtl,
                LocalIdleRestAfter provides Long.MAX_VALUE,
                androidx.activity.compose.LocalActivityResultRegistryOwner provides rule.activity,
            ) {
                DownitTheme(darkTheme = dark) {
                    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) { content() }
                }
            }
        }
        repeat(60) { rule.mainClock.advanceTimeBy(80) }
        before()
        repeat(60) { rule.mainClock.advanceTimeBy(80) }
        val root = rule.activity.window.decorView
        root.measure(
            android.view.View.MeasureSpec.makeMeasureSpec(1080, android.view.View.MeasureSpec.EXACTLY),
            android.view.View.MeasureSpec.makeMeasureSpec(height, android.view.View.MeasureSpec.EXACTLY),
        )
        root.layout(0, 0, 1080, height)
        rule.mainClock.advanceTimeBy(32)
        val bitmap = android.graphics.Bitmap.createBitmap(1080, height, android.graphics.Bitmap.Config.ARGB_8888)
        root.draw(android.graphics.Canvas(bitmap))
        val dir = File(System.getProperty("downit.screenshots") ?: "build/screenshots")
        dir.mkdirs()
        FileOutputStream(File(dir, "$name.png")).use { bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Composable
    private fun Home(url: String = "", state: HomeUiState = HomeUiState.Idle, running: HomeRunning? = null) =
        DownitHomeContent(
            url = url,
            state = state,
            selectedHeight = 0,
            favoriteHeight = 0,
            subtitles = SubtitleMode.None,
            actions = actions,
            running = running,
        )

    private val sample = HomeRunning("Lofi beats to relax · 3 hours", null, "45% · 7.9 MB/s · 0:30 left", 0.45f) {}

    @Test fun homeIdleDark() = live("30-live-home-idle-dark", true) { Home() }

    @Test fun homeIdleLight() = live("31-live-home-idle-light", false) { Home() }

    @Test fun homeFetching() = live("32-live-home-fetching-dark", true) {
        Home(url = "https://youtube.com/watch?v=abc123", state = HomeUiState.Fetching("https://youtube.com/watch?v=abc123"))
    }

    private fun fakeRunning() {
        val map = org.koin.java.KoinJavaComponent.get<com.mo3gza.downit.download.DownloaderV2>(com.mo3gza.downit.download.DownloaderV2::class.java).getTaskStateMap()
        map.clear()
        listOf(
                Triple("https://example.com/movie.mp4", 8_283_750L, 0.45f),
                Triple("https://example.com/assets.zip", 0L, -1f),
            )
            .forEachIndexed { i, (url, speed, p) ->
                val task = com.mo3gza.downit.download.Task(url = url, preferences = com.mo3gza.downit.util.DownloadUtil.DownloadPreferences.EMPTY)
                map[task] =
                    com.mo3gza.downit.download.Task.State(
                        if (i == 0) com.mo3gza.downit.download.Task.DownloadState.Running(taskId = task.id, progress = p, speed = speed, eta = 30)
                        else com.mo3gza.downit.download.Task.DownloadState.Idle,
                        null,
                        com.mo3gza.downit.download.Task.ViewState(url = url, title = url.substringAfterLast('/')),
                    )
            }
    }

    private fun clearTasks() =
        org.koin.java.KoinJavaComponent.get<com.mo3gza.downit.download.DownloaderV2>(com.mo3gza.downit.download.DownloaderV2::class.java).getTaskStateMap().clear()

    /** The real head, menu and list sections of the downloads page (the page itself needs MMKV). */
    @Composable
    private fun Downloads(menu: Boolean = false) {
        val obstacles = com.mo3gza.downit.ui.page.downloadv2.rememberSparkObstacles()
        Box(Modifier.fillMaxSize()) {
            com.mo3gza.downit.ui.page.downloadv2.DownloadsBackdrop(obstacles, paused = false, height = 380.dp)
            androidx.compose.foundation.layout.Column(Modifier.fillMaxSize()) {
                com.mo3gza.downit.ui.page.downloadv2.DownloadsHeader(obstacles, paused = false, onMore = {})
                com.mo3gza.downit.ui.component.KeptSearchField(
                    value = "",
                    onValueChange = {},
                    placeholder = androidx.compose.ui.res.stringResource(R.string.search_in_downloads),
                    modifier =
                        Modifier.padding(horizontal = 16.dp).padding(bottom = 12.dp)
                            .sparkObstacle(obstacles, "search"),
                )
                com.mo3gza.downit.ui.page.downloadv2.NowSection()
                androidx.compose.material3.Text(
                    androidx.compose.ui.res.stringResource(R.string.history_today),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 4.dp),
                )
                com.mo3gza.downit.ui.page.downloadv2.TaperedSeparator(
                    androidx.compose.ui.res.stringResource(R.string.history_earlier),
                    Modifier.padding(horizontal = 20.dp).padding(top = 14.dp, bottom = 6.dp),
                )
            }
            com.mo3gza.downit.ui.page.downloadv2.DownloadsMoreMenu(
                expanded = menu,
                onDismiss = {},
                canSelect = true,
                onSelect = {},
                sortOptions = listOf(0 to "التاريخ", 1 to "الحجم", 2 to "الاسم", 3 to "النوع"),
                sort = 0,
                onSort = {},
                view = 0,
                onView = {},
                canExport = true,
                onExport = {},
                onImport = {},
            )
        }
    }

    @Test fun downloadsIdleDark() = live("34-live-downloads-idle-dark", true) {
        androidx.compose.runtime.remember { clearTasks() }
        Downloads()
    }

    @Test fun downloadsIdleLight() = live("35-live-downloads-idle-light", false) {
        androidx.compose.runtime.remember { clearTasks() }
        Downloads()
    }

    @Test fun downloadsActive() = live("36-live-downloads-active-dark", true) {
        androidx.compose.runtime.remember { fakeRunning() }
        Downloads()
    }

    @Test fun downloadsMenu() = live("37-live-downloads-menu-dark", true) {
        androidx.compose.runtime.remember { clearTasks() }
        Downloads(menu = true)
    }

    @Composable
    private fun About() =
        com.mo3gza.downit.ui.page.settings.about.AboutContent(
            onNavigateBack = {},
            versionName = "1.0.0",
            lastCheckedText = "آخر فحص: اليوم",
            state = com.mo3gza.downit.ui.page.settings.about.CheckState.Idle,
            onCheck = {},
            onShowSheet = {},
            onWhatsNew = {},
            onCopyVersion = {},
            latestRelease = null,
            autoUpdate = true,
            onAutoUpdate = {},
            preRelease = true,
            onPreRelease = {},
            shareReports = false,
            onShareReports = {},
            isFDroid = false,
            engineVersion = "2025.11.12",
            updatingEngine = false,
            onUpdateEngine = {},
            onCredits = {},
            onOpen = {},
        )

    @Test fun aboutDark() = live("38-live-about-dark", true, height = 4600) { About() }

    /** The share window's card around the real compact content. */
    @Composable
    private fun ShareCard(advanced: Boolean = false) {
        val ready =
            HomeUiState.Ready(
                url = "https://facebook.com/reel/1",
                info = com.mo3gza.downit.util.VideoInfo(title = "3.5K reactions · 420 shares | المحا سب on Reels", uploader = "المحا سب", duration = 15.0),
                qualities = listOf(1920, 1280, 720, 480, 360).map { com.mo3gza.downit.ui.page.downloadv2.QualityOption(it, it * 9_000.0) },
                audioSize = 300_000.0,
            )
        Box(Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 24.dp), contentAlignment = androidx.compose.ui.Alignment.Center) {
            androidx.compose.foundation.layout.Column(
                Modifier.fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background, androidx.compose.foundation.shape.RoundedCornerShape(28.dp))
                    .padding(14.dp),
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp),
            ) {
                com.mo3gza.downit.ui.page.downloadv2.CompactShareContent(
                    ready = ready,
                    name = "3.5K reactions · 420 shares",
                    selectedHeight = 720,
                    subtitles = SubtitleMode.None,
                    actions = actions,
                    initiallyAdvanced = advanced,
                )
                com.mo3gza.downit.ui.component.DownitDownloadButton(text = "تنزيل", onClick = {})
            }
        }
    }

    @Test fun shareCard() = live("39-live-share-card-dark", true) { ShareCard() }

    @Test fun shareCardAdvanced() =
        live(
            "40-live-share-advanced-dark",
            true,
            height = 3200,
        ) { ShareCard(advanced = true) }

    @Test fun homeDownloading() = live("33-live-home-downloading-dark", true) { Home(running = sample) }
}
