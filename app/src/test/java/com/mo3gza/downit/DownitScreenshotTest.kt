package com.mo3gza.downit

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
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
import com.mo3gza.downit.ui.component.PreferenceSwitch
import com.mo3gza.downit.ui.component.SettingItem
import com.mo3gza.downit.ui.component.VideoFilterChip
import com.mo3gza.downit.ui.icon.DownitIcons
import com.mo3gza.downit.ui.page.downloadv2.DownitHomeContent
import com.mo3gza.downit.ui.page.downloadv2.DownitPreset
import com.mo3gza.downit.ui.page.downloadv2.HomePreview
import com.mo3gza.downit.ui.page.downloadv2.HomeTaskRow
import com.mo3gza.downit.ui.page.downloadv2.TaskBadge
import com.mo3gza.downit.ui.theme.DownitColors
import com.mo3gza.downit.ui.theme.DownitTheme
import org.junit.Rule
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
        val root = activity.window.decorView
        root.measure(
            android.view.View.MeasureSpec.makeMeasureSpec(1080, android.view.View.MeasureSpec.EXACTLY),
            android.view.View.MeasureSpec.makeMeasureSpec(2400, android.view.View.MeasureSpec.EXACTLY),
        )
        root.layout(0, 0, 1080, 2400)
        org.robolectric.shadows.ShadowLooper.idleMainLooper()
        val bitmap =
            android.graphics.Bitmap.createBitmap(
                1080,
                2400,
                android.graphics.Bitmap.Config.ARGB_8888,
            )
        root.draw(android.graphics.Canvas(bitmap))
        val dir = File("/home/hatch/workspace/downit/screenshots/v1.3")
        dir.mkdirs()
        FileOutputStream(File(dir, "$name.png")).use { out ->
            bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, out)
        }
        controller.pause().stop().destroy()
    }

    @Composable
    private fun Home() {
        DownitHomeContent(
            url = "https://youtube.com/watch?v=abc123",
            onUrlChange = {},
            onPaste = {},
            preview =
                HomePreview(
                    title = "Design lecture — part one",
                    uploader = "YouTube",
                    durationSec = 767,
                    fileSizeApprox = 148.0 * 1024 * 1024,
                ),
            fetchingPreview = false,
            preset = DownitPreset.P1080,
            onPresetChange = {},
            subtitles = false,
            onSubtitlesChange = {},
            onDownload = {},
            onAdvanced = {},
            runningProgress = 0.62f,
            runningText = "8.4 MiB/s ETA 00:18",
        )
    }

    @Composable
    private fun Downloads() {
        Column(modifier = Modifier.padding(top = 18.dp)) {
            Text(
                text = stringResource(R.string.downloads_history),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
            Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                VideoFilterChip(
                    selected = false,
                    onClick = {},
                    label = stringResource(R.string.audio),
                )
                VideoFilterChip(
                    selected = true,
                    onClick = {},
                    label = stringResource(R.string.video),
                )
            }
            MediaListItem(
                title = "Design lecture — part one",
                author = "YouTube",
                videoPath = "/downloads/lecture.mp4",
                videoFileSize = 148L * 1024 * 1024,
            )
            MediaListItem(
                title = "Song — audio version",
                author = "SoundCloud",
                videoPath = "/downloads/song.mp3",
                videoFileSize = 9L * 1024 * 1024,
            )
            MediaListItem(
                title = "Saved Instagram reel with a very long title that should ellipsize",
                author = "Instagram",
                videoPath = "/downloads/reel.mp4",
                videoFileSize = 24L * 1024 * 1024,
            )
        }
    }

    @OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
    @Composable
    private fun Settings() {
        Column(modifier = Modifier.padding(top = 18.dp)) {
            Text(
                text = stringResource(R.string.settings),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
            )
            SettingItem(
                title = stringResource(R.string.general_settings),
                description = stringResource(R.string.general_settings_desc),
                icon = DownitIcons.SettingsApplications,
            ) {}
            SettingItem(
                title = stringResource(R.string.download_directory),
                description = stringResource(R.string.download_directory_desc),
                icon = DownitIcons.Folder,
            ) {}
            SettingItem(
                title = stringResource(R.string.format),
                description = stringResource(R.string.format_settings_desc),
                icon = DownitIcons.VideoFile,
            ) {}
            SettingItem(
                title = stringResource(R.string.network),
                description = stringResource(R.string.network_settings_desc),
                icon = DownitIcons.Wifi,
            ) {}
            Spacer(Modifier.height(10.dp))
            PreferenceSwitch(
                title = stringResource(R.string.wifi_only),
                description = stringResource(R.string.wifi_only_desc),
                icon = DownitIcons.Wifi,
                isChecked = true,
            ) {}
            PreferenceSwitch(
                title = stringResource(R.string.notify_when_done),
                description = stringResource(R.string.notify_when_done_desc),
                icon = DownitIcons.Bell,
                isChecked = false,
            ) {}
            Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)) {
                Text(
                    text = stringResource(R.string.concurrent_download) + ": 2",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                val interaction =
                    androidx.compose.runtime.remember {
                        androidx.compose.foundation.interaction.MutableInteractionSource()
                    }
                Slider(
                    value = 0.5f,
                    onValueChange = {},
                    interactionSource = interaction,
                    thumb = {
                        com.mo3gza.downit.ui.component.DownitGlassSliderThumb(
                            interactionSource = interaction
                        )
                    },
                    colors =
                        SliderDefaults.colors(
                            thumbColor = Color.White,
                            activeTrackColor = DownitColors.Blue,
                        ),
                )
            }
        }
    }

    @Composable
    private fun Queue() {
        Column(modifier = Modifier.padding(top = 18.dp)) {
            Text(
                text = stringResource(R.string.queue_title),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
            )
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement =
                    androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
            ) {
                com.mo3gza.downit.ui.page.downloadv2.TaskRow(
                    task =
                        HomeTaskRow(
                            id = "1",
                            title = "Design lecture — part one",
                            meta = "YouTube · 1080p",
                            badge = TaskBadge.Running,
                            progress = 0.62f,
                        ),
                    onClick = {},
                )
                com.mo3gza.downit.ui.page.downloadv2.TaskRow(
                    task =
                        HomeTaskRow(
                            id = "2",
                            title = "Song — audio version",
                            meta = "SoundCloud · MP3",
                            badge = TaskBadge.Fetching,
                            isAudio = true,
                        ),
                    onClick = {},
                )
                com.mo3gza.downit.ui.page.downloadv2.TaskRow(
                    task =
                        HomeTaskRow(
                            id = "3",
                            title = "Saved Instagram reel",
                            meta = "Instagram · 720p",
                            badge = TaskBadge.Done,
                        ),
                    onClick = {},
                )
            }
        }
    }


    @Composable
    private fun Cookies() {
        Column(modifier = Modifier.padding(top = 18.dp)) {
            Text(
                text = stringResource(R.string.cookies),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
            )
            PreferenceSwitch(
                title = stringResource(R.string.use_cookies),
                description = stringResource(R.string.cookies_desc),
                icon = DownitIcons.Cookie,
                isChecked = true,
            ) {}
            com.mo3gza.downit.ui.component.PreferenceItemVariant(
                title = stringResource(R.string.generate_new_cookies),
                icon = DownitIcons.Add,
            ) {}
            com.mo3gza.downit.ui.component.PreferenceItemVariant(
                title = stringResource(R.string.import_cookies_file),
                description = stringResource(R.string.import_cookies_desc),
                icon = DownitIcons.FileCopy,
            ) {}
            com.mo3gza.downit.ui.page.settings.network.YoutubePoTokenPreference(
                value = "web.gvs+sampletoken",
                onValueChange = {},
            )
        }
    }

    @Test fun homeArDark() = shot("home-ar-dark", arabic = true, dark = true) { Home() }
    @Test fun homeArLight() = shot("home-ar-light", arabic = true, dark = false) { Home() }
    @Test fun homeEnDark() = shot("home-en-dark", arabic = false, dark = true) { Home() }
    @Test fun homeEnLight() = shot("home-en-light", arabic = false, dark = false) { Home() }
    @Test fun downloadsArDark() = shot("downloads-ar-dark", true, true, route = com.mo3gza.downit.ui.common.Route.DOWNLOADS) { Downloads() }
    @Test fun downloadsArLight() = shot("downloads-ar-light", true, false, route = com.mo3gza.downit.ui.common.Route.DOWNLOADS) { Downloads() }
    @Test fun downloadsEnDark() = shot("downloads-en-dark", false, true, route = com.mo3gza.downit.ui.common.Route.DOWNLOADS) { Downloads() }
    @Test fun downloadsEnLight() = shot("downloads-en-light", false, false, route = com.mo3gza.downit.ui.common.Route.DOWNLOADS) { Downloads() }
    @Test fun settingsArDark() = shot("settings-ar-dark", true, true, route = com.mo3gza.downit.ui.common.Route.SETTINGS_PAGE) { Settings() }
    @Test fun settingsArLight() = shot("settings-ar-light", true, false, route = com.mo3gza.downit.ui.common.Route.SETTINGS_PAGE) { Settings() }
    @Test fun settingsEnDark() = shot("settings-en-dark", false, true, route = com.mo3gza.downit.ui.common.Route.SETTINGS_PAGE) { Settings() }
    @Test fun settingsEnLight() = shot("settings-en-light", false, false, route = com.mo3gza.downit.ui.common.Route.SETTINGS_PAGE) { Settings() }
    @Test fun queueArDark() = shot("queue-ar-dark", true, true, route = com.mo3gza.downit.ui.common.Route.DOWNLOAD_QUEUE) { Queue() }
    @Test fun queueArLight() = shot("queue-ar-light", true, false, route = com.mo3gza.downit.ui.common.Route.DOWNLOAD_QUEUE) { Queue() }
    @Test fun queueEnDark() = shot("queue-en-dark", false, true, route = com.mo3gza.downit.ui.common.Route.DOWNLOAD_QUEUE) { Queue() }
    @Test fun queueEnLight() = shot("queue-en-light", false, false, route = com.mo3gza.downit.ui.common.Route.DOWNLOAD_QUEUE) { Queue() }
    @Test fun cookiesArDark() = shot("cookies-ar-dark", true, true, route = com.mo3gza.downit.ui.common.Route.SETTINGS_PAGE) { Cookies() }
    @Test fun cookiesArLight() = shot("cookies-ar-light", true, false, route = com.mo3gza.downit.ui.common.Route.SETTINGS_PAGE) { Cookies() }
    @Test fun cookiesEnDark() = shot("cookies-en-dark", false, true, route = com.mo3gza.downit.ui.common.Route.SETTINGS_PAGE) { Cookies() }
    @Test fun cookiesEnLight() = shot("cookies-en-light", false, false, route = com.mo3gza.downit.ui.common.Route.SETTINGS_PAGE) { Cookies() }
}

