package com.mo3gza.downit

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navigation
import com.mo3gza.downit.ui.common.Route
import com.mo3gza.downit.ui.component.DownitFloatingNav
import com.mo3gza.downit.ui.component.DownitGlassSliderThumb
import com.mo3gza.downit.ui.component.DownitTopRoutes
import com.mo3gza.downit.ui.component.PreferenceSwitch
import com.mo3gza.downit.ui.component.navigateDownitTab
import com.mo3gza.downit.ui.icon.DownitIcons
import com.mo3gza.downit.ui.page.downloadv2.DownitHomeContent
import com.mo3gza.downit.ui.page.downloadv2.DownitPreset
import com.mo3gza.downit.ui.theme.DownitTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Regression tests for the 1.1 report "التبويبات مش شغالة": every tab is
 * actually tapped and the destination must change, including the settings
 * destination that lives inside a nested graph, and switching back and
 * forth (state save/restore).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w412dp-h915dp-xxhdpi", application = DownitTestApplication::class)
class DownitNavigationTest {

    @get:Rule val composeRule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var navController: NavHostController

    private fun setUpNav() {
        composeRule.setContent {
            DownitTheme(darkTheme = true) {
                navController = rememberNavController()
                val currentRoute =
                    navController.currentBackStackEntryAsState().value?.destination?.route
                Box(modifier = Modifier.fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = Route.HOME,
                        modifier =
                            Modifier.fillMaxSize()
                                .padding(
                                    bottom = if (currentRoute in DownitTopRoutes) 92.dp else 0.dp
                                ),
                    ) {
                        composable(Route.HOME) { Text("screen-home") }
                        composable(Route.DOWNLOADS) { Text("screen-downloads") }
                        composable(Route.DOWNLOAD_QUEUE) { Text("screen-queue") }
                        navigation(
                            startDestination = Route.SETTINGS_PAGE,
                            route = Route.SETTINGS,
                        ) {
                            composable(Route.SETTINGS_PAGE) { Text("screen-settings") }
                        }
                    }
                    if (currentRoute in DownitTopRoutes) {
                        DownitFloatingNav(
                            currentRoute = currentRoute,
                            onNavigate = { navController.navigateDownitTab(it) },
                            modifier =
                                Modifier.align(Alignment.BottomCenter)
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                        )
                    }
                }
            }
        }
    }

    private fun tapTabAndAssert(route: String, screenText: String) {
        composeRule.onNodeWithTag("downit_tab_$route").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertEquals(route, navController.currentDestination?.route)
        composeRule.onNodeWithText(screenText).assertIsDisplayed()
    }

    @Test
    fun everyTabTapSwitchesScreen() {
        setUpNav()
        composeRule.onNodeWithText("screen-home").assertIsDisplayed()
        tapTabAndAssert(Route.DOWNLOADS, "screen-downloads")
        tapTabAndAssert(Route.DOWNLOAD_QUEUE, "screen-queue")
        tapTabAndAssert(Route.SETTINGS_PAGE, "screen-settings")
        tapTabAndAssert(Route.HOME, "screen-home")
    }

    @Test
    fun switchingBackAndForthKeepsWorking() {
        setUpNav()
        repeat(2) {
            tapTabAndAssert(Route.SETTINGS_PAGE, "screen-settings")
            tapTabAndAssert(Route.DOWNLOADS, "screen-downloads")
            tapTabAndAssert(Route.HOME, "screen-home")
            tapTabAndAssert(Route.DOWNLOAD_QUEUE, "screen-queue")
        }
        // Tapping the current tab is a no-op, not a crash or a duplicate.
        tapTabAndAssert(Route.DOWNLOAD_QUEUE, "screen-queue")
    }

    @Test
    fun homeControlsRespond() {
        var url by mutableStateOf("")
        var preset by mutableStateOf(DownitPreset.P1080)
        var subtitles by mutableStateOf(false)
        var pasteClicks = 0
        var downloadClicks = 0
        var advancedClicks = 0
        composeRule.setContent {
            DownitTheme(darkTheme = true) {
                DownitHomeContent(
                    url = url,
                    onUrlChange = { url = it },
                    onPaste = {
                        pasteClicks++
                        url = "https://youtube.com/watch?v=abc123"
                    },
                    preview = null,
                    fetchingPreview = false,
                    preset = preset,
                    onPresetChange = { preset = it },
                    subtitles = subtitles,
                    onSubtitlesChange = { subtitles = it },
                    onDownload = { downloadClicks++ },
                    onAdvanced = { advancedClicks++ },
                    runningProgress = null,
                    runningText = "",
                )
            }
        }
        composeRule.onNodeWithText("Paste").performClick()
        composeRule.waitForIdle()
        assertEquals(1, pasteClicks)
        assertTrue(url.contains("youtube.com"))

        composeRule.onNodeWithText("720p").performClick()
        composeRule.waitForIdle()
        assertEquals(DownitPreset.P720, preset)

        composeRule.onNodeWithText("Subtitles").performClick()
        composeRule.waitForIdle()
        assertTrue(subtitles)

        composeRule.onNodeWithText("Download").performClick()
        composeRule.waitForIdle()
        assertEquals(1, downloadClicks)

        composeRule.onNodeWithText("Advanced options").performClick()
        composeRule.waitForIdle()
        assertEquals(1, advancedClicks)
    }

    @Test
    fun homeUrlFieldAcceptsTyping() {
        var url by mutableStateOf("")
        composeRule.setContent {
            DownitTheme(darkTheme = false) {
                DownitHomeContent(
                    url = url,
                    onUrlChange = { url = it },
                    onPaste = {},
                    preview = null,
                    fetchingPreview = false,
                    preset = DownitPreset.P1080,
                    onPresetChange = {},
                    subtitles = false,
                    onSubtitlesChange = {},
                    onDownload = {},
                    onAdvanced = {},
                    runningProgress = null,
                    runningText = "",
                )
            }
        }
        composeRule
            .onNodeWithTag("downit_url_field")
            .performTextInput("https://example.com/v")
        composeRule.waitForIdle()
        assertEquals("https://example.com/v", url)
    }

    @Test
    fun preferenceSwitchToggles() {
        var checked by mutableStateOf(false)
        composeRule.setContent {
            DownitTheme(darkTheme = true) {
                PreferenceSwitch(
                    title = "Wi-Fi only",
                    description = "Pause downloads on mobile data",
                    icon = DownitIcons.Wifi,
                    isChecked = checked,
                ) { checked = !checked }
            }
        }
        composeRule.onNodeWithText("Wi-Fi only").performClick()
        composeRule.waitForIdle()
        assertTrue(checked)
    }

    @OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
    @Test
    fun glassSliderResponds() {
        var value by mutableFloatStateOf(0.25f)
        composeRule.setContent {
            DownitTheme(darkTheme = true) {
                Column(modifier = Modifier.padding(24.dp)) {
                    val interaction =
                        remember {
                            androidx.compose.foundation.interaction.MutableInteractionSource()
                        }
                    Slider(
                        value = value,
                        onValueChange = { value = it },
                        interactionSource = interaction,
                        thumb = { DownitGlassSliderThumb(interactionSource = interaction) },
                        modifier = Modifier.testTag("glass_slider"),
                    )
                }
            }
        }
        val node = composeRule.onNodeWithTag("glass_slider").assertIsDisplayed()
        node.performClick()
        composeRule.waitForIdle()
        assertTrue("slider value should move from 0.25, was $value", value != 0.25f)
    }
}
