package com.mo3gza.downit.ui.page

import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.height
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import androidx.compose.runtime.remember
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer

import com.mo3gza.downit.ui.icon.DownitIcons

import android.webkit.CookieManager
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.navigation
import com.mo3gza.downit.App
import com.mo3gza.downit.R
import com.mo3gza.downit.ui.common.HapticFeedback.slightHapticFeedback
import com.mo3gza.downit.ui.common.LocalWindowWidthState
import com.mo3gza.downit.ui.common.Route
import com.mo3gza.downit.ui.common.animatedComposable
import com.mo3gza.downit.ui.common.animatedComposableVariant
import com.mo3gza.downit.ui.common.arg
import com.mo3gza.downit.ui.common.id
import com.mo3gza.downit.ui.common.slideInVerticallyComposable
import com.mo3gza.downit.ui.component.DownitFloatingNav
import com.mo3gza.downit.ui.component.DownitTopRoutes
import com.mo3gza.downit.ui.component.navigateDownitTab
import com.mo3gza.downit.ui.page.downloadv2.DownloadPageV2
import com.mo3gza.downit.ui.page.settings.SettingsPage
import com.mo3gza.downit.ui.page.settings.about.AboutPage
import com.mo3gza.downit.ui.page.settings.about.CreditsPage
import com.mo3gza.downit.ui.page.settings.appearance.AppearancePreferences
import com.mo3gza.downit.ui.page.settings.appearance.DarkThemePreferences
import com.mo3gza.downit.ui.page.settings.appearance.LanguagePage
import com.mo3gza.downit.ui.page.settings.directory.DownloadDirectoryPreferences
import com.mo3gza.downit.ui.page.settings.network.CookieProfilePage
import com.mo3gza.downit.ui.page.settings.network.CookiesViewModel
import com.mo3gza.downit.ui.page.settings.network.WebViewPage
import com.mo3gza.downit.ui.page.videolist.VideoListPage
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

private const val TAG = "HomeEntry"

private val TopDestinations =
    listOf(Route.HOME, Route.SETTINGS_PAGE, Route.DOWNLOADS)

@Composable
fun AppEntry() {

    val navController = rememberNavController()
    val hazeState = remember { HazeState() }
    val backdropLayer = rememberGraphicsLayer()
    val context = LocalContext.current
    val view = LocalView.current
    val windowWidth = LocalWindowWidthState.current
    val cookiesViewModel: CookiesViewModel = koinViewModel()

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val versionReport = App.packageInfo.versionName.toString()
    val appName = stringResource(R.string.app_name)
    val scope = rememberCoroutineScope()

    val onNavigateBack: () -> Unit = {
        with(navController) {
            if (currentBackStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED) {
                popBackStack()
            }
        }
    }

    // First launch on Android 13+: ask once for notifications (download progress lives there).
    com.mo3gza.downit.ui.page.settings.AskNotificationsOnce()

    // A link handed over from outside (share window, "open in app") always lands on Home.
    val pendingLink by com.mo3gza.downit.ui.page.downloadv2.PendingLink.url.collectAsStateWithLifecycle()
    val pendingPick by com.mo3gza.downit.ui.page.downloadv2.PendingLink.pick.collectAsStateWithLifecycle()
    val pendingBrowse by com.mo3gza.downit.ui.page.downloadv2.PendingLink.browse.collectAsStateWithLifecycle()
    LaunchedEffect(pendingBrowse) {
        if (pendingBrowse != null) navController.navigate(Route.BROWSER) { launchSingleTop = true }
    }
    LaunchedEffect(pendingLink, pendingPick) {
        if ((pendingLink != null || pendingPick != null) && navController.currentDestination?.route != Route.HOME) {
            navController.popBackStack(route = Route.HOME, inclusive = false, saveState = true)
        }
    }

    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
    var currentTopDestination by rememberSaveable { mutableStateOf(currentRoute) }

    LaunchedEffect(currentRoute) {
        if (currentRoute in TopDestinations) {
            currentTopDestination = currentRoute
        }
    }

    androidx.compose.material3.Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground,
    ) {
    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            modifier =
                Modifier.align(Alignment.Center)
                    .hazeSource(hazeState)
                    .drawWithContent {
                        // Record the page once so the glass tab bar can refract it.
                        backdropLayer.record { this@drawWithContent.drawContent() }
                        drawLayer(backdropLayer)
                    },
            navController = navController,
            startDestination = Route.HOME,
        ) {
            animatedComposable(Route.HOME) {
                DownloadPageV2(onOpenSites = { navController.navigate(Route.SITES) { launchSingleTop = true } })
            }
            animatedComposable(Route.SITES) {
                com.mo3gza.downit.ui.page.sites.SitesPage(
                    onNavigateBack = onNavigateBack,
                    onBrowse = { com.mo3gza.downit.ui.page.downloadv2.PendingLink.browse.value = it },
                )
            }
            animatedComposable(Route.BROWSER) {
                com.mo3gza.downit.ui.page.sites.BrowserPage(
                    onNavigateBack = onNavigateBack,
                    onPick = { com.mo3gza.downit.ui.page.downloadv2.PendingLink.pick.value = it },
                )
            }
            animatedComposable(Route.DOWNLOADS) { VideoListPage { onNavigateBack() } }
            settingsGraph(
                onNavigateBack = onNavigateBack,
                onNavigateTo = { route ->
                    navController.navigate(route = route) { launchSingleTop = true }
                },
                cookiesViewModel = cookiesViewModel,
            )
        }
        AppUpdater()
        YtdlpUpdater()

        // Downit: floating glass navigation over the top destinations.
        if (currentRoute in DownitTopRoutes) {
            // Content fades out before the bar and never shows under it, down to the
            // gesture line.
            val bg = MaterialTheme.colorScheme.background
            Box(
                Modifier.align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .height(com.mo3gza.downit.ui.theme.NavSpec.Height + 12.dp + 28.dp)
                    .background(Brush.verticalGradient(0f to bg.copy(alpha = 0f), 0.45f to bg.copy(alpha = 0.85f), 1f to bg))
            )
            Box(
                Modifier.align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .windowInsetsBottomHeight(WindowInsets.navigationBars)
                    .background(bg)
            )
            DownitFloatingNav(
                currentRoute = currentRoute,
                hazeState = hazeState,
                backdrop = backdropLayer,
                onNavigate = { route ->
                    view.slightHapticFeedback()
                    navController.navigateDownitTab(route)
                },
                modifier =
                    Modifier.align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(start = 14.dp, end = 14.dp, bottom = 12.dp),
            )
        }
    }
    }
}

fun NavGraphBuilder.settingsGraph(
    onNavigateBack: () -> Unit,
    onNavigateTo: (route: String) -> Unit,
    cookiesViewModel: CookiesViewModel,
) {
    navigation(startDestination = Route.SETTINGS_PAGE, route = Route.SETTINGS) {
        animatedComposable(Route.DOWNLOAD_DIRECTORY) {
            DownloadDirectoryPreferences(onNavigateBack)
        }
        animatedComposable(Route.SETTINGS_PAGE) {
            SettingsPage(onNavigateBack = onNavigateBack, onNavigateTo = onNavigateTo)
        }
        animatedComposable(Route.ABOUT) {
            AboutPage(
                onNavigateBack = onNavigateBack,
                onNavigateToCreditsPage = { onNavigateTo(Route.CREDITS) },
            )
        }
        animatedComposable(Route.CREDITS) { CreditsPage(onNavigateBack) }
        animatedComposable(Route.APPEARANCE) {
            AppearancePreferences(onNavigateBack = onNavigateBack, onNavigateTo = onNavigateTo)
        }
        animatedComposable(Route.LANGUAGES) { LanguagePage { onNavigateBack() } }
        animatedComposable(Route.DARK_THEME) { DarkThemePreferences { onNavigateBack() } }
        animatedComposable(Route.DOWNLOAD_BEHAVIOUR) {
            com.mo3gza.downit.ui.page.settings.download.DownloadBehaviourPage(onNavigateBack)
        }
        animatedComposable(Route.BACKUP) { com.mo3gza.downit.ui.page.settings.backup.BackupPage(onNavigateBack) }
        animatedComposable(Route.COOKIE_PROFILE) {
            CookieProfilePage(
                cookiesViewModel = cookiesViewModel,
                navigateToCookieGeneratorPage = { onNavigateTo(Route.COOKIE_GENERATOR_WEBVIEW) },
            ) {
                onNavigateBack()
            }
        }
        animatedComposable(Route.COOKIE_GENERATOR_WEBVIEW) {
            WebViewPage(cookiesViewModel = cookiesViewModel) {
                onNavigateBack()
                CookieManager.getInstance().flush()
            }
        }
    }
}
