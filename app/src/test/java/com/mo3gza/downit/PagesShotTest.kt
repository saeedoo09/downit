package com.mo3gza.downit

import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.mo3gza.downit.download.DownloaderV2
import com.mo3gza.downit.download.Task
import com.mo3gza.downit.ui.page.downloadv2.HomeActions
import com.mo3gza.downit.ui.page.downloadv2.HomePicks
import com.mo3gza.downit.ui.page.downloadv2.HomeUiState
import com.mo3gza.downit.ui.page.downloadv2.QualityOption
import com.mo3gza.downit.ui.page.downloadv2.SubtitleMode
import com.mo3gza.downit.ui.theme.DownitTheme
import com.mo3gza.downit.util.DownloadUtil.DownloadPreferences
import com.mo3gza.downit.util.FoundKind
import com.mo3gza.downit.util.FoundMedia
import com.mo3gza.downit.util.VideoInfo
import java.io.File
import java.io.FileOutputStream
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.java.KoinJavaComponent
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowDialog

/** Screenshots of the inner pages and dialogs, each drawn as tall as it needs. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "ar-w412dp-h915dp-xxhdpi", application = DownitTestApplication::class)
class PagesShotTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()

    private fun page(name: String, dark: Boolean = true, height: Int = 2400, arabic: Boolean = true, dialog: Boolean = false, content: @Composable () -> Unit) {
        rule.mainClock.autoAdvance = false
        org.robolectric.shadows.ShadowEnvironment.addExternalDir("sdcard")
        rule.runOnUiThread {
            rule.activity.actionBar?.hide()
            App.packageInfo = rule.activity.packageManager.getPackageInfo(rule.activity.packageName, 0)
            App.videoDownloadDir = "/storage/emulated/0/Download/Downit"
            App.audioDownloadDir = "/storage/emulated/0/Download/Downit/Audio"
        }
        rule.setContent {
            val base = LocalContext.current
            val config =
                android.content.res.Configuration(base.resources.configuration).apply {
                    setLocale(java.util.Locale(if (arabic) "ar" else "en"))
                    uiMode =
                        (uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK.inv()) or
                            if (dark) android.content.res.Configuration.UI_MODE_NIGHT_YES
                            else android.content.res.Configuration.UI_MODE_NIGHT_NO
                }
            CompositionLocalProvider(
                // Still wraps the activity: the permission helpers look for it.
                LocalContext provides remember { android.view.ContextThemeWrapper(base, base.theme).apply { applyOverrideConfiguration(config) } },
                LocalConfiguration provides config,
                LocalLayoutDirection provides if (arabic) LayoutDirection.Rtl else LayoutDirection.Ltr,
                androidx.activity.compose.LocalActivityResultRegistryOwner provides rule.activity,
            ) {
                DownitTheme(darkTheme = dark) {
                    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) { content() }
                }
            }
        }
        repeat(20) {
            rule.mainClock.advanceTimeBy(80)
            Thread.sleep(10) // the database answers on its own threads
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
        }
        val root = if (dialog) ShadowDialog.getLatestDialog().window!!.decorView else rule.activity.window.decorView
        val exactly = android.view.View.MeasureSpec.EXACTLY
        if (!dialog) {
            root.measure(android.view.View.MeasureSpec.makeMeasureSpec(1080, exactly), android.view.View.MeasureSpec.makeMeasureSpec(height, exactly))
            root.layout(0, 0, 1080, height)
        }
        repeat(8) { rule.mainClock.advanceTimeBy(80) }
        val bitmap = android.graphics.Bitmap.createBitmap(root.width, root.height, android.graphics.Bitmap.Config.ARGB_8888)
        root.draw(android.graphics.Canvas(bitmap))
        val dir = File(System.getProperty("downit.screenshots") ?: "build/screenshots")
        dir.mkdirs()
        FileOutputStream(File(dir, "$name.png")).use { bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
    }

    private val actions =
        HomeActions(onUrlChange = {}, onPaste = {}, onClear = {}, onRetry = {}, onSelect = {}, onToggleFavorite = {}, onSubtitlesChange = {}, onDownload = {}, onMoreFormats = {}, onOpenSites = {}, onBrowse = {})

    private fun ready(count: Int?, unknown: Boolean = false) =
        HomeUiState.Ready(
            url = "https://example.com/lesson",
            info = VideoInfo(title = "الدرس الأول — مقدمة التصميم", uploader = "example.com", duration = 767.0, playlistCount = count),
            qualities =
                if (unknown) listOf(QualityOption(QualityOption.UNKNOWN_HEIGHT, 0.0))
                else listOf(1080, 720, 480).map { QualityOption(it, it * 90_000.0, ext = "mp4") },
            audioSize = 12_000_000.0,
        )

    @Composable
    private fun Home(state: HomeUiState, height: Int = 720) =
        com.mo3gza.downit.ui.page.downloadv2.DownitHomeContent(
            url = "https://example.com/lesson",
            state = state,
            selectedHeight = height,
            favoriteHeight = 0,
            subtitles = SubtitleMode.None,
            actions = actions,
        )

    private val downloader
        get() = KoinJavaComponent.get<DownloaderV2>(DownloaderV2::class.java)

    private fun task(url: String) = Task(url = url, preferences = DownloadPreferences.EMPTY)

    private fun state(url: String, title: String, ds: Task.DownloadState, meta: Task.Meta = Task.Meta()) =
        Task.State(ds, null, Task.ViewState(url = url, title = title, uploader = "قناة التصميم", extractorKey = "Youtube", duration = 767), meta)

    private fun queue() {
        val map = downloader.getTaskStateMap()
        map.clear()
        val first = task("https://youtube.com/watch?v=1")
        map[first] = state(first.url, "محاضرة التصميم — الجزء الأول", Task.DownloadState.Running(taskId = first.id, progress = 0.45f, speed = 8_283_750, eta = 30))
        listOf("محاضرة التصميم — الجزء التاني", "بودكاست الحلقة 42", "مراجعة ليلة الامتحان").forEachIndexed { i, t ->
            val k = task("https://youtube.com/watch?v=q$i")
            map[k] = state(k.url, t, Task.DownloadState.Idle, Task.Meta(addedAt = 1_000L + i))
        }
    }

    @Composable private fun Padded(content: @Composable () -> Unit) = Box(Modifier.padding(16.dp)) { content() }

    // Settings and what is under it.
    @Test fun settings() = page("66-settings-dark", height = 3700) { com.mo3gza.downit.ui.page.settings.SettingsPage({}, {}) }
    @Test fun settingsLight() = page("67-settings-light", dark = false, height = 3700) { com.mo3gza.downit.ui.page.settings.SettingsPage({}, {}) }
    @Test fun settingsEnglish() = page("68-settings-en", arabic = false, height = 3700) { com.mo3gza.downit.ui.page.settings.SettingsPage({}, {}) }
    @Test fun behaviour() = page("43-behaviour") { com.mo3gza.downit.ui.page.settings.download.DownloadBehaviourPage {} }
    @Test fun directory() = page("44-directory", height = 4200) { com.mo3gza.downit.ui.page.settings.directory.DownloadDirectoryPreferences {} }
    @Test fun backup() = page("45-backup") { com.mo3gza.downit.ui.page.settings.backup.BackupPage {} }
    @Test fun cookies() = page("46-cookies") {
        com.mo3gza.downit.ui.page.settings.network.CookieProfilePage(remember { com.mo3gza.downit.ui.page.settings.network.CookiesViewModel() })
    }
    @Test fun appearance() = page("47-appearance") { com.mo3gza.downit.ui.page.settings.appearance.AppearancePreferences({}, {}) }
    @Test fun darkTheme() = page("48-dark-theme") { com.mo3gza.downit.ui.page.settings.appearance.DarkThemePreferences {} }
    @Test fun languages() = page("49-languages") { com.mo3gza.downit.ui.page.settings.appearance.LanguagePage {} }
    @Test fun credits() = page("50-credits", height = 4600) { com.mo3gza.downit.ui.page.settings.about.CreditsPage {} }

    // Sites and the browser.
    @Test fun sites() = page("51-sites", height = 3700) { com.mo3gza.downit.ui.page.sites.SitesPage({}, {}) }
    @Test fun sitesLight() = page("52-sites-light", dark = false) { com.mo3gza.downit.ui.page.sites.SitesPage({}, {}) }
    @Test fun browser() = page("53-browser") { com.mo3gza.downit.ui.page.sites.BrowserPage({}, {}) }
    @Test fun found() = page("54-browser-found", height = 1200) {
        Padded {
            com.mo3gza.downit.ui.page.sites.FoundList(
                listOf(
                    FoundMedia("https://cdn.example.com/lesson/master.m3u8", FoundKind.entries[0], "https://example.com/lesson"),
                    FoundMedia("https://cdn.example.com/lesson/intro.mp4", FoundKind.entries[1], "https://example.com/lesson"),
                    FoundMedia("https://player.vimeo.com/video/76979871", FoundKind.Embed, "https://example.com/lesson"),
                )
            ) {}
        }
    }

    // Home's new parts.
    @Test fun homeSeveral() = page("55-home-page-videos") { Home(ready(count = 7)) }
    @Test fun homeUnknown() = page("56-home-best-quality", dark = false) { Home(ready(count = null, unknown = true), QualityOption.UNKNOWN_HEIGHT) }
    @Test fun homeError() = page("57-home-no-media") { Home(HomeUiState.Error("https://example.com/lesson", com.mo3gza.downit.ui.page.downloadv2.FetchFailure.NoMedia)) }
    @Test fun homeLogin() = page("58-home-login", dark = false) { Home(HomeUiState.Error("https://example.com/lesson", com.mo3gza.downit.ui.page.downloadv2.FetchFailure.Login)) }
    @Test fun moreFormats() = page("59-more-formats", height = 3600) {
        com.mo3gza.downit.ui.page.downloadv2.MoreFormatsContent(ready(count = 7), HomePicks(720, SubtitleMode.None, null, null), {}, {}, downloader)
    }

    // The queue.
    @Test fun queueDark() = page("60-queue-waiting") {
        remember { queue() }
        Padded { com.mo3gza.downit.ui.page.downloadv2.NowSection() }
    }
    @Test fun queueLight() = page("61-queue-waiting-light", dark = false) {
        remember { queue() }
        Padded { com.mo3gza.downit.ui.page.downloadv2.NowSection() }
    }
    private fun history() {
        downloader.getTaskStateMap().clear()
        val dir = rule.activity.cacheDir
        val names = listOf("محاضرة التصميم.mp4" to 0L, "بودكاست الحلقة 42.mp3" to 0L, "كتاب التصميم.pdf" to 3L, "رحلة أسوان.mp4" to 5L)
        kotlinx.coroutines.runBlocking {
            com.mo3gza.downit.util.DatabaseUtil.deleteInfoList(com.mo3gza.downit.util.DatabaseUtil.getDownloadHistory())
            com.mo3gza.downit.util.DatabaseUtil.insertHistory(
                names.mapIndexed { i, (name, days) ->
                    val f = File(dir, name).apply { writeBytes(ByteArray(3_000_000)) }
                    f.setLastModified(System.currentTimeMillis() - days * 86_400_000L - i * 1000L)
                    com.mo3gza.downit.database.objects.DownloadedVideoInfo(0, name.substringBeforeLast('.'), "قناة التصميم", "https://youtube.com/watch?v=$i", "", f.path, "Youtube")
                }
            )
        }
    }
    /** The real downloads page over a real (in-memory) history. */
    @Test fun downloads() {
        history()
        page("64-downloads-history") {
            com.mo3gza.downit.ui.page.videolist.VideoListPage(remember { com.mo3gza.downit.ui.page.videolist.VideoListViewModel() }) {}
        }
    }
    @Test fun downloadsLight() {
        history()
        page("65-downloads-history-light", dark = false) {
            com.mo3gza.downit.ui.page.videolist.VideoListPage(remember { com.mo3gza.downit.ui.page.videolist.VideoListViewModel() }) {}
        }
    }
    @Test fun siteNames() {
        org.junit.Assert.assertEquals("OK.ru", with(com.mo3gza.downit.util.Sites) { nameOf("Odnoklassniki") })
        org.junit.Assert.assertNull(com.mo3gza.downit.util.Sites.nameOf("SomethingElse"))
    }
    @Test fun waitingSheet() = page("62-waiting-sheet", height = 2000) {
        val t = remember { task("https://youtube.com/watch?v=1") }
        Column(Modifier.background(MaterialTheme.colorScheme.surfaceContainerLow).padding(top = 24.dp)) {
            com.mo3gza.downit.ui.page.downloadv2.SheetContent(t, state(t.url, "بودكاست الحلقة 42", Task.DownloadState.Idle).viewState, Task.DownloadState.Idle, {}, canMove = true) { _, _ -> }
        }
    }
    @Test fun properties() = page("63-properties", height = 3000) {
        val t = remember { task("https://youtube.com/watch?v=1") }
        Padded {
            com.mo3gza.downit.ui.page.downloadv2.PropertiesContent(
                t,
                state(t.url, "بودكاست الحلقة 42", Task.DownloadState.Paused(Task.RestartableAction.Download, 0.4f), Task.Meta(downloadedBytes = 21_000_000, totalBytes = 48_000_000)),
                onPriority = {},
                onRefreshLink = {},
                onRemove = {},
            )
        }
    }

    // Dialogs.
    @Test fun exportDialog() = page("70-dialog-export", dialog = true) { com.mo3gza.downit.ui.page.videolist.ExportDialog(itemCount = 12) { _, _ -> } }
    @Test fun importDialog() = page("71-dialog-import", dialog = true) { com.mo3gza.downit.ui.page.videolist.ImportDialog {} }
    @Test fun foldersDialog() = page("72-dialog-folders", dialog = true) {
        com.mo3gza.downit.ui.page.settings.directory.DirectoryPreferenceDialog(isWebsiteSelected = true, isPlaylistTitleSelected = false)
    }
    @Test fun templateDialog() = page("73-dialog-template", dialog = true) {
        com.mo3gza.downit.ui.page.settings.directory.OutputTemplateDialog(selectedTemplate = "x")
    }
    @Test fun cookieDialog() = page("74-dialog-cookie", dialog = true) {
        com.mo3gza.downit.ui.page.settings.network.CookieGeneratorDialog(remember { com.mo3gza.downit.ui.page.settings.network.CookiesViewModel() }) {}
    }
}
