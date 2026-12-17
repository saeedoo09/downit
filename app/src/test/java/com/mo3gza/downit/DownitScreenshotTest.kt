package com.mo3gza.downit

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.mo3gza.downit.ui.component.MediaListItem
import com.mo3gza.downit.ui.component.SettingItem
import com.mo3gza.downit.ui.component.VideoFilterChip
import com.mo3gza.downit.ui.icon.DownitIcons
import com.mo3gza.downit.ui.page.downloadv2.DownitHomeContent
import com.mo3gza.downit.ui.page.downloadv2.downloadsGrid
import com.mo3gza.downit.ui.page.downloadv2.HomeActions
import com.mo3gza.downit.ui.page.downloadv2.HomeRunning
import com.mo3gza.downit.ui.page.downloadv2.HomeUiState
import com.mo3gza.downit.ui.page.downloadv2.QualityOption
import com.mo3gza.downit.ui.page.downloadv2.HomeTaskRow
import com.mo3gza.downit.ui.page.downloadv2.TaskBadge
import com.mo3gza.downit.ui.theme.DownitColors
import com.mo3gza.downit.ui.theme.DownitTheme
import org.junit.Rule
import org.koin.core.module.dsl.viewModel
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.graphics.asAndroidBitmap
import java.io.File
import java.io.FileOutputStream

class DownitTestApplication : android.app.Application() {
    override fun onCreate() {
        super.onCreate()
        // The history database and its scope, for screens that read the real view model.
        App.context = this
        // MMKV's native library doesn't load on the JVM: keep settings in memory instead.
        com.mo3gza.downit.util.Kv.store = com.mo3gza.downit.util.MemoryStore()
        App.applicationScope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.SupervisorJob())
    }

    init {
        if (org.koin.core.context.GlobalContext.getOrNull() == null) {
            org.koin.core.context.startKoin {
                modules(
                    org.koin.dsl.module {
                        single<com.mo3gza.downit.download.DownloaderV2> {
                            object : com.mo3gza.downit.download.DownloaderV2 {
                                private val map =
                                    androidx.compose.runtime.mutableStateMapOf<
                                        com.mo3gza.downit.download.Task,
                                        com.mo3gza.downit.download.Task.State,
                                    >()

                                override fun getTaskStateMap() = map
                                override fun cancel(
                                    task: com.mo3gza.downit.download.Task
                                ) = false

                                override fun restart(task: com.mo3gza.downit.download.Task) {}
                                override fun pause(task: com.mo3gza.downit.download.Task) = false
                                override fun resume(task: com.mo3gza.downit.download.Task) {}
                                override fun setPriority(task: com.mo3gza.downit.download.Task, priority: Int) {}
                                override fun refreshLink(task: com.mo3gza.downit.download.Task) {}
                                override fun enqueue(task: com.mo3gza.downit.download.Task) {}
                                override fun enqueue(
                                    task: com.mo3gza.downit.download.Task,
                                    state: com.mo3gza.downit.download.Task.State,
                                ) {}

                                override fun remove(
                                    task: com.mo3gza.downit.download.Task
                                ) = true
                            }
                        }
                        viewModel { com.mo3gza.downit.ui.page.videolist.VideoListViewModel() }
                    }
                )
            }
        }
    }
}

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w412dp-h915dp-xxhdpi", application = DownitTestApplication::class)
class DownitScreenshotTest {


    private fun shot(name: String, arabic: Boolean, dark: Boolean, route: String = com.mo3gza.downit.ui.common.Route.HOME, content: @Composable () -> Unit) {
        val controller =
            org.robolectric.Robolectric.buildActivity(ComponentActivity::class.java).create()
        val activity = controller.get()
        activity.setTheme(android.R.style.Theme_Material_NoActionBar)
        controller.start().resume().visible()
        val config =
            android.content.res.Configuration(activity.resources.configuration).apply {
                setLocale(java.util.Locale(if (arabic) "ar" else "en"))
                uiMode =
                    (uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK.inv()) or
                        if (dark) android.content.res.Configuration.UI_MODE_NIGHT_YES
                        else android.content.res.Configuration.UI_MODE_NIGHT_NO
            }
        val localizedContext = activity.createConfigurationContext(config)
        activity.setContent {
            CompositionLocalProvider(
                androidx.compose.ui.platform.LocalContext provides localizedContext,
                androidx.activity.compose.LocalActivityResultRegistryOwner provides activity,
                com.mo3gza.downit.ui.page.downloadv2.LocalIdleRestAfter provides Long.MAX_VALUE,
                androidx.compose.ui.platform.LocalConfiguration provides config,
                LocalLayoutDirection provides
                    if (arabic) LayoutDirection.Rtl else LayoutDirection.Ltr,
            ) {
                DownitTheme(darkTheme = dark) {
                    androidx.compose.material3.Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background,
                        contentColor = MaterialTheme.colorScheme.onBackground,
                    ) {
                        androidx.compose.foundation.layout.Box(
                            modifier = Modifier.fillMaxSize()
                        ) {
                            androidx.compose.foundation.layout.Box(
                                modifier =
                                    Modifier.fillMaxSize().padding(top = 52.dp, bottom = 92.dp)
                            ) { content() }
                            com.mo3gza.downit.ui.component.DownitFloatingNav(
                                currentRoute = route,
                                onNavigate = {},
                                modifier =
                                    Modifier.align(
                                            androidx.compose.ui.Alignment.BottomCenter
                                        )
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                            )
                        }
                    }
                }
            }
        }
        org.robolectric.shadows.ShadowLooper.idleMainLooper()
        // Let enter animations (the downloads hero) settle before the picture.
        val root = activity.window.decorView
        // Lay out at the phone size first, so what depends on size (the sparks) runs while the clock steps.
        repeat(25) {
            root.measure(
                android.view.View.MeasureSpec.makeMeasureSpec(1080, android.view.View.MeasureSpec.EXACTLY),
                android.view.View.MeasureSpec.makeMeasureSpec(2400, android.view.View.MeasureSpec.EXACTLY),
            )
            root.layout(0, 0, 1080, 2400)
            org.robolectric.shadows.ShadowLooper.idleMainLooper(80, java.util.concurrent.TimeUnit.MILLISECONDS)
        }
        org.robolectric.shadows.ShadowLooper.idleMainLooper()
        val bitmap =
            android.graphics.Bitmap.createBitmap(
                1080,
                2400,
                android.graphics.Bitmap.Config.ARGB_8888,
            )
        root.draw(android.graphics.Canvas(bitmap))
        val dir = File(System.getProperty("downit.screenshots") ?: "build/screenshots")
        dir.mkdirs()
        FileOutputStream(File(dir, "$name.png")).use { out ->
            bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, out)
        }
        controller.pause().stop().destroy()
    }

    private val actions =
        HomeActions(onUrlChange = {}, onPaste = {}, onClear = {}, onRetry = {}, onSelect = {}, onToggleFavorite = {}, onSubtitlesChange = {}, onDownload = {}, onMoreFormats = {})

    @Composable
    private fun HomeIdle() = CompositionLocalProvider(androidx.compose.ui.platform.LocalInspectionMode provides true) {
        DownitHomeContent(
            url = "",
            state = HomeUiState.Idle,
            selectedHeight = 0,
            favoriteHeight = 0,
            subtitles = com.mo3gza.downit.ui.page.downloadv2.SubtitleMode.None,
            actions = actions,
        )
    }

    private val readyState =
        HomeUiState.Ready(
            url = "https://youtube.com/watch?v=abc123",
            info = com.mo3gza.downit.util.VideoInfo(title = "Design lecture — part one", uploader = "YouTube", duration = 767.0),
            qualities =
                listOf(1080, 720, 480, 360, 240).map { QualityOption(it, it * 90_000.0, ext = if (it > 720) "webm" else "mp4") },
            audioSize = 12_000_000.0,
            audioOptions =
                listOf(
                    com.mo3gza.downit.ui.page.downloadv2.AudioOption("251", 160, "opus", 15_000_000.0),
                    com.mo3gza.downit.ui.page.downloadv2.AudioOption("140", 129, "m4a", 12_400_000.0),
                ),
        )

    @Composable
    private fun HomeAudio() {
        DownitHomeContent(
            url = "https://youtube.com/watch?v=abc123",
            state = readyState,
            selectedHeight = 0,
            favoriteHeight = 720,
            audioFormatId = "140",
            subtitles = com.mo3gza.downit.ui.page.downloadv2.SubtitleMode.None,
            actions = actions,
        )
    }

    @Composable
    private fun Home() {
        DownitHomeContent(
            url = "https://youtube.com/watch?v=abc123",
            state = readyState,
            selectedHeight = 720,
            favoriteHeight = 720,
            folder = System.getProperty("java.io.tmpdir").orEmpty(),
            subtitles = com.mo3gza.downit.ui.page.downloadv2.SubtitleMode.None,
            actions = actions,
            running = HomeRunning("Lofi beats to relax · 3 hours", null, "45% · 7.9 MB/s · 0:30 left", 0.45f) {},
        )
    }

    @Composable
    private fun HomeFetching() = CompositionLocalProvider(androidx.compose.ui.platform.LocalInspectionMode provides true) {
        DownitHomeContent(
            url = "https://youtube.com/watch?v=abc123",
            state = HomeUiState.Fetching("https://youtube.com/watch?v=abc123"),
            selectedHeight = 0,
            favoriteHeight = 0,
            subtitles = com.mo3gza.downit.ui.page.downloadv2.SubtitleMode.None,
            actions = actions,
        )
    }

    @Composable
    private fun HomeDownloading() = CompositionLocalProvider(androidx.compose.ui.platform.LocalInspectionMode provides true) {
        DownitHomeContent(
            url = "",
            state = HomeUiState.Idle,
            selectedHeight = 0,
            favoriteHeight = 0,
            subtitles = com.mo3gza.downit.ui.page.downloadv2.SubtitleMode.None,
            actions = actions,
            running = HomeRunning("Lofi beats to relax · 3 hours", null, "45% · 7.9 MB/s · 0:30 left", 0.45f) {},
        )
    }

    @Composable
    private fun HomeError() {
        DownitHomeContent(
            url = "https://example.com/x",
            state = HomeUiState.Error("https://example.com/x"),
            selectedHeight = 0,
            favoriteHeight = 0,
            subtitles = com.mo3gza.downit.ui.page.downloadv2.SubtitleMode.None,
            actions = actions,
        )
    }

    @Composable
    private fun Downloads() {
        androidx.compose.foundation.lazy.LazyColumn {
            item {
                com.mo3gza.downit.ui.component.DownitTitleBar(
                    title = stringResource(R.string.downloads_history),
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 14.dp),
                ) {
                    com.mo3gza.downit.ui.component.DownitCircleButton(DownitIcons.MoreVert, null) {}
                }
            }
            item {
                com.mo3gza.downit.ui.component.KeptSearchField(
                    value = "",
                    onValueChange = {},
                    placeholder = stringResource(R.string.search_in_downloads),
                    modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 12.dp),
                )
            }
            item {
                Row(
                    Modifier.padding(horizontal = 16.dp).padding(bottom = 6.dp),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(10.dp),
                ) {
                    com.mo3gza.downit.ui.component.KeptChip(stringResource(R.string.filter_all), selected = true, onClick = {})
                    com.mo3gza.downit.ui.component.KeptChip(stringResource(R.string.video), selected = false, icon = DownitIcons.Movie, onClick = {})
                    com.mo3gza.downit.ui.component.KeptChip(stringResource(R.string.audio), selected = false, icon = DownitIcons.MusicNote, onClick = {})
                }
            }
            item {
                Column(
                    Modifier.padding(horizontal = 16.dp).padding(bottom = 8.dp),
                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(10.dp),
                ) {
                    com.mo3gza.downit.ui.component.DownitSectionHeader(stringResource(R.string.section_now))
                    com.mo3gza.downit.ui.page.downloadv2.TaskRow(
                        HomeTaskRow("1", "Drishyam 3 (2026) 1080p WEB-DL", "YouTube · 6.4 MB", TaskBadge.Running, 0.45f),
                        onClick = {},
                    )
                    com.mo3gza.downit.ui.page.downloadv2.TaskRow(
                        HomeTaskRow("2", "Podcast episode 42", "SoundCloud", TaskBadge.Error, isAudio = true),
                        onClick = {},
                    )
                }
            }
            item {
                com.mo3gza.downit.ui.component.DownitSectionHeader(
                    stringResource(R.string.section_history),
                    modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 6.dp),
                )
            }
            item { MediaListItem(title = "Design lecture — part one", author = "YouTube", videoFileSize = 48_000_000L) }
            item { MediaListItem(title = "Morning playlist", author = "SoundCloud", videoPath = "a.mp3", videoFileSize = 6_000_000L, isSelectEnabled = { true }, isSelected = { true }) }
            item { MediaListItem(title = "Deleted clip", author = "Instagram", videoFileSize = 0L) }
        }
    }

    @Composable
    private fun DownloadsEmpty() {
        Column {
            com.mo3gza.downit.ui.component.DownitTitleBar(
                title = stringResource(R.string.downloads_history),
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 14.dp),
            )
            Spacer(Modifier.height(120.dp))
            com.mo3gza.downit.ui.component.KeptEmptyState(
                icon = DownitIcons.Download,
                title = stringResource(R.string.no_downloaded_media),
                description = stringResource(R.string.no_downloads_desc),
            )
        }
    }

    @Composable
    private fun SettingsReal() {
        val ctx = androidx.compose.ui.platform.LocalContext.current
        App.packageInfo = ctx.packageManager.getPackageInfo(ctx.packageName, 0)
        com.mo3gza.downit.ui.page.settings.SettingsPage(onNavigateBack = {}, onNavigateTo = {})
    }

    @Composable
    private fun Appearance() {
        com.mo3gza.downit.ui.page.settings.appearance.AppearancePreferences(onNavigateBack = {}, onNavigateTo = {})
    }

    @Composable
    private fun TaskSheet() {
        Column(
            Modifier.fillMaxSize().padding(top = 200.dp)
                .background(MaterialTheme.colorScheme.surfaceContainerLow, com.mo3gza.downit.ui.theme.DownitShapes.sheet)
                .padding(top = 24.dp)
        ) {
            com.mo3gza.downit.ui.page.downloadv2.SheetContent(
                task = com.mo3gza.downit.download.Task(url = "https://youtube.com/watch?v=abc123", preferences = com.mo3gza.downit.util.DownloadUtil.DownloadPreferences.EMPTY),
                viewState = com.mo3gza.downit.download.Task.ViewState(url = "https://youtube.com/watch?v=abc123", title = "Design lecture — part one", uploader = "YouTube", extractorKey = "Youtube", duration = 767, fileSizeApprox = 48_000_000.0),
                downloadState = com.mo3gza.downit.download.Task.DownloadState.Completed("/x.mp4"),
                onDismissRequest = {},
                onActionPost = { _, _ -> },
            )
        }
    }

    @Composable
    private fun DialogPreview() {
        androidx.compose.foundation.layout.Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.4f)), contentAlignment = androidx.compose.ui.Alignment.Center) {
            Column(
                Modifier.padding(horizontal = 24.dp)
                    .background(MaterialTheme.colorScheme.surfaceContainer, com.mo3gza.downit.ui.theme.DownitShapes.card)
                    .padding(22.dp),
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(10.dp),
            ) {
                com.mo3gza.downit.ui.component.DownitIconTile(DownitIcons.Delete, danger = true)
                Text(stringResource(R.string.delete_info), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.delete_multiple_items_msg).format(3), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                com.mo3gza.downit.ui.component.DownitSwitchRow(title = stringResource(R.string.delete_file), description = "120 MB", checked = true, onCheckedChange = {})
                Row(horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(10.dp)) {
                    com.mo3gza.downit.ui.component.DownitPillButton(stringResource(R.string.cancel), Modifier.weight(1f), height = 48.dp) {}
                    com.mo3gza.downit.ui.component.DownitPillButton(stringResource(R.string.remove), Modifier.weight(1f), filled = true, danger = true, height = 48.dp) {}
                }
            }
        }
    }

    private val D = com.mo3gza.downit.ui.common.Route.DOWNLOADS
    private val S = com.mo3gza.downit.ui.common.Route.SETTINGS_PAGE

    private val fileState =
        HomeUiState.File(
            url = "https://rap7c5roebejl0.streamruby.net/subs/Drishyam.3.2026.ar.vtt",
            probe =
                com.mo3gza.downit.download.ProbeResult(
                    originalUrl = "https://rap7c5roebejl0.streamruby.net/subs/Drishyam.3.2026.ar.vtt",
                    finalUrl = "https://rap7c5roebejl0.streamruby.net/subs/Drishyam.3.2026.ar.vtt",
                    isFile = true,
                    fileName = "Drishyam.3.2026.ar.vtt",
                    size = 1763,
                    mime = "text/vtt",
                    resumable = true,
                ),
        )

    @Composable
    private fun FileCardPreview() {
        androidx.compose.foundation.layout.Box(
            Modifier.fillMaxSize().padding(horizontal = 14.dp),
            contentAlignment = androidx.compose.ui.Alignment.Center,
        ) {
            com.mo3gza.downit.ui.page.downloadv2.FileDownloadCard(
                state = fileState,
                name = "مشاهدة فيلم Drishyam 3 2026 مترجم.vtt",
                onNameChange = {},
                onEditUrl = {},
                onClose = {},
                onDownload = {},
                onSchedule = { _, _ -> },
            )
        }
    }

    @Composable
    private fun HomeFile() {
        DownitHomeContent(
            url = "https://rap7c5roebejl0.streamruby.net/file.vtt",
            state = fileState,
            selectedHeight = 0,
            favoriteHeight = 0,
            subtitles = com.mo3gza.downit.ui.page.downloadv2.SubtitleMode.None,
            actions = actions,
            fileCard = { file ->
                com.mo3gza.downit.ui.page.downloadv2.FileDownloadCard(
                    inline = true,
                    state = file,
                    name = "مشاهدة فيلم Drishyam 3 2026 مترجم.vtt",
                    onNameChange = {},
                    onEditUrl = {},
                    onClose = {},
                    onDownload = {},
                    onSchedule = { _, _ -> },
                )
            },
        )
    }

    @Composable
    private fun DownloadsTop() {
        val downloader = org.koin.compose.koinInject<com.mo3gza.downit.download.DownloaderV2>()
        androidx.compose.runtime.remember {
            val map = downloader.getTaskStateMap()
            map.clear()
            listOf(
                    Triple("https://example.com/movie.mp4", 8_283_750L, 0.45f),
                    Triple("https://example.com/assets.zip", 4_718_592L, 0.12f),
                )
                .forEach { (url, speed, p) ->
                    val task = com.mo3gza.downit.download.Task(url = url, preferences = com.mo3gza.downit.util.DownloadUtil.DownloadPreferences.EMPTY)
                    map[task] =
                        com.mo3gza.downit.download.Task.State(
                            com.mo3gza.downit.download.Task.DownloadState.Running(taskId = task.id, progress = p, speed = speed),
                            null,
                            com.mo3gza.downit.download.Task.ViewState(url = url, title = url.substringAfterLast('/')),
                        )
                }
        }
        androidx.compose.foundation.layout.Box(Modifier.fillMaxSize()) {
          androidx.compose.foundation.layout.Box(Modifier.fillMaxWidth().height(380.dp).downloadsGrid())
          Column(Modifier.fillMaxSize()) {
            val summary = com.mo3gza.downit.ui.page.downloadv2.downloadsSummary()
            Column {
                com.mo3gza.downit.ui.component.DownitTitleBar(
                    title = stringResource(R.string.downloads_history),
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 2.dp),
                ) {
                    com.mo3gza.downit.ui.component.DownitCircleButton(DownitIcons.MoreVert, null) {}
                }
                if (summary != null)
                    Text(
                        text = summary,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Normal),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 10.dp),
                    )
                com.mo3gza.downit.ui.page.downloadv2.DownloadsHero(Modifier.padding(horizontal = 16.dp))
            }
          }
        }
    }

    @Test fun aboutAr() = shot("18-github-card-ar-dark", true, true, S) {
        androidx.compose.foundation.layout.Box(androidx.compose.ui.Modifier.padding(16.dp)) { com.mo3gza.downit.ui.page.settings.about.GitHubCard(owner = "saeedoo09", onOpen = {}) }
    }
    @Test fun permissionsAr() = shot("19-permissions-ar-light", true, false, S) {
        androidx.compose.foundation.layout.Box(androidx.compose.ui.Modifier.padding(16.dp)) { com.mo3gza.downit.ui.page.settings.PermissionsSection() }
    }
    @Test fun fileCardAr() = shot("14-file-card-ar-dark", true, true) { FileCardPreview() }
    @Test fun fileCardEnLight() = shot("15-file-card-en-light", false, false) { FileCardPreview() }
    @Test fun homeFileAr() = shot("22-home-file-ar-dark", true, true) { HomeFile() }
    @Test fun homeAudioAr() = shot("23-home-audio-ar-dark", true, true) { HomeAudio() }
    @Test fun downloadsTopAr() = shot("16-downloads-top-ar-dark", true, true, D) { DownloadsTop() }
    @Test fun downloadsTopArLight() = shot("17-downloads-top-ar-light", true, false, D) { DownloadsTop() }
    @Test fun homeIdleAr() = shot("01-home-idle-ar-light", true, false) { HomeIdle() }
    @Test fun homeIdleArDark() = shot("02-home-idle-ar-dark", true, true) { HomeIdle() }
    @Test fun homeReadyAr() = shot("03-home-ready-ar-light", true, false) { Home() }
    @Test fun homeReadyEnDark() = shot("04-home-ready-en-dark", false, true) { Home() }
    @Test fun homeFetchingAr() = shot("20-home-fetching-ar-dark", true, true) { HomeFetching() }
    @Test fun homeDownloadingAr() = shot("21-home-downloading-ar-dark", true, true) { HomeDownloading() }
    @Test fun homeErrorAr() = shot("05-home-error-ar-light", true, false) { HomeError() }
    @Test fun downloadsAr() = shot("06-downloads-ar-light", true, false, D) { Downloads() }
    @Test fun downloadsArDark() = shot("07-downloads-ar-dark", true, true, D) { Downloads() }
    @Test fun downloadsEmptyAr() = shot("08-downloads-empty-ar-light", true, false, D) { DownloadsEmpty() }
    @Test fun settingsAr() = shot("09-settings-ar-light", true, false, S) { SettingsReal() }
    @Test fun settingsEnDark() = shot("10-settings-en-dark", false, true, S) { SettingsReal() }
    @Test fun appearanceAr() = shot("11-appearance-ar-light", true, false, S) { Appearance() }
    @Test fun sheetAr() = shot("12-task-sheet-ar-light", true, false, D) { TaskSheet() }
    @Test fun dialogAr() = shot("13-dialog-ar-light", true, false, D) { DialogPreview() }
}
