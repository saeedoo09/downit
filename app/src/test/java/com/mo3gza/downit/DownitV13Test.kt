package com.mo3gza.downit

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.mo3gza.downit.ui.common.Route
import com.mo3gza.downit.ui.component.DownitFloatingNav
import com.mo3gza.downit.ui.page.downloadv2.DownitHomeContent
import com.mo3gza.downit.ui.page.downloadv2.HomeActions
import com.mo3gza.downit.ui.page.downloadv2.HomeUiState
import com.mo3gza.downit.ui.theme.DownitTheme
import com.mo3gza.downit.util.DownloadUtil
import com.mo3gza.downit.util.UpdateUtil
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w412dp-h915dp-xxhdpi", application = DownitTestApplication::class)
class DownitV13Test {

    @get:Rule val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun downloadsTabLabelStaysOnOneLineWhenNarrowAndLargeFont() {
        composeRule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density.density, fontScale = 1.3f)
            ) {
                DownitTheme(darkTheme = true) {
                    Box(modifier = Modifier.width(320.dp)) {
                        DownitFloatingNav(
                            currentRoute = Route.HOME,
                            onNavigate = {},
                        )
                    }
                }
            }
        }
        val node = composeRule.onNodeWithText("Downloads", useUnmergedTree = true).assertIsDisplayed()
        val bounds = node.fetchSemanticsNode().boundsInRoot
        assertTrue(
            "Downloads label should be one line tall, was ${bounds.height}px",
            bounds.height < 72f,
        )
    }

    @Test
    fun homeHasNoDuplicatedTaskList() {
        composeRule.setContent {
            DownitTheme(darkTheme = true) {
                DownitHomeContent(
                    url = "",
                    state = HomeUiState.Idle,
                    selectedHeight = 0,
                    favoriteHeight = 0,
                    subtitles = com.mo3gza.downit.ui.page.downloadv2.SubtitleMode.None,
                    actions = HomeActions(onUrlChange = {}, onPaste = {}, onClear = {}, onRetry = {}, onSelect = {}, onToggleFavorite = {}, onSubtitlesChange = {}, onDownload = {}, onMoreFormats = {}),
                    runningProgress = null,
                    runningText = "",
                )
            }
        }
        composeRule.onNodeWithText("Download queue").assertDoesNotExist()
        composeRule.onNodeWithText("You'll find your downloads here").assertDoesNotExist()
        composeRule.onNodeWithText("Paste").assertIsDisplayed()
    }

    @Test
    fun poTokenNormalizationAndExtractorArgs() {
        assertEquals("", DownloadUtil.YoutubePoToken.normalize("  "))
        assertEquals("web.gvs+abc123", DownloadUtil.YoutubePoToken.normalize(" abc123 "))
        assertEquals(
            "mweb.gvs+xyz",
            DownloadUtil.YoutubePoToken.normalize("youtube:po_token=mweb.gvs+xyz"),
        )
        assertEquals(
            "youtube:po_token=web.gvs+abc123",
            DownloadUtil.YoutubePoToken.extractorArgs("abc123"),
        )
        assertEquals(
            "youtube:po_token=web.gvs+abc123;skip=translated_subs",
            DownloadUtil.YoutubePoToken.extractorArgs("abc123", skipTranslatedSubs = true),
        )
        assertEquals(
            "youtube:skip=translated_subs",
            DownloadUtil.YoutubePoToken.extractorArgs("", skipTranslatedSubs = true),
        )
        assertNull(DownloadUtil.YoutubePoToken.extractorArgs(""))
    }

    @Test
    fun poTokenIsCarriedInDownloadPreferences() {
        val prefs =
            DownloadUtil.DownloadPreferences.EMPTY.copy(youtubePoToken = "web.gvs+token")
        assertEquals("web.gvs+token", prefs.youtubePoToken)
    }

    @Test
    fun netscapeCookiesValidation() {
        val valid =
            "# Netscape HTTP Cookie File\n" +
                ".youtube.com\tTRUE\t/\tTRUE\t1893456000\tSID\tabc\n"
        assertTrue(DownloadUtil.isValidNetscapeCookies(valid))
        assertFalse(DownloadUtil.isValidNetscapeCookies("not a cookies file"))
        assertFalse(DownloadUtil.isValidNetscapeCookies(""))
        assertFalse(DownloadUtil.isValidNetscapeCookies("# only a header\n"))
    }

    private fun release(
        tag: String,
        draft: Boolean = false,
        preRelease: Boolean = false,
    ) =
        UpdateUtil.Release(
            tagName = tag,
            name = "Downit $tag",
            draft = draft,
            preRelease = preRelease,
            assets =
                listOf(
                    UpdateUtil.AssetsItem(
                        name = "Downit-$tag-arm64-v8a.apk",
                        browserDownloadUrl = "https://example.invalid/downit.apk",
                    )
                ),
        )

    @Test
    fun updateCheckFindsNewerDownitRelease() {
        val current = with(UpdateUtil) { "1.3".toVersion() }
        val found =
            UpdateUtil.checkForUpdate(
                context = RuntimeEnvironment.getApplication(),
                fetch = { listOf(release("v1.2.0"), release("v1.4.0")) },
                currentVersion = current,
                stableOnly = true,
            )
        assertEquals("v1.4.0", found?.tagName)
    }

    @Test
    fun updateCheckSameVersionIsUpToDate() {
        val current = with(UpdateUtil) { "1.3".toVersion() }
        val found =
            UpdateUtil.checkForUpdate(
                context = RuntimeEnvironment.getApplication(),
                fetch = { listOf(release("v1.3.0")) },
                currentVersion = current,
                stableOnly = true,
            )
        assertNull(found)
    }

    @Test
    fun updateCheckSkipsDraftsAndPrereleasesOnStable() {
        val current = with(UpdateUtil) { "1.3".toVersion() }
        val releases =
            listOf(
                release("v2.0.0", draft = true),
                release("v1.9.0", preRelease = true),
            )
        assertNull(
            UpdateUtil.checkForUpdate(
                context = RuntimeEnvironment.getApplication(),
                fetch = { releases },
                currentVersion = current,
                stableOnly = true,
            )
        )
        assertEquals(
            "v1.9.0",
            UpdateUtil.checkForUpdate(
                    context = RuntimeEnvironment.getApplication(),
                    fetch = { releases },
                    currentVersion = current,
                    stableOnly = false,
                )
                ?.tagName,
        )
    }

    @Test
    fun updateCheckNetworkFailureThrows() {
        val current = with(UpdateUtil) { "1.3".toVersion() }
        try {
            UpdateUtil.checkForUpdate(
                context = RuntimeEnvironment.getApplication(),
                fetch = { throw Exception("HTTP 404") },
                currentVersion = current,
                stableOnly = true,
            )
            fail("network failure should throw, not look like up-to-date")
        } catch (e: Exception) {
            assertEquals("HTTP 404", e.message)
        }
    }
}
