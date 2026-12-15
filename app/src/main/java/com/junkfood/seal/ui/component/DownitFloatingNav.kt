package com.junkfood.seal.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import com.junkfood.seal.R
import com.junkfood.seal.ui.common.Route
import com.junkfood.seal.ui.icon.DownitIcons
import com.junkfood.seal.ui.theme.DownitColors

/** Top-level destinations shown in the floating glass tab bar. */
val DownitTopRoutes = listOf(Route.HOME, Route.DOWNLOADS, Route.DOWNLOAD_QUEUE, Route.SETTINGS_PAGE)

/**
 * Switch top-level tabs the standard way: single-top, pop back to the
 * start destination while saving each tab's state, and restore it on
 * return. (1.1 navigated to the settings *graph* route without
 * save/restore, which left tab switching unreliable on device.)
 */
fun NavController.navigateDownitTab(route: String) {
    if (currentDestination?.route == route) return
    navigate(route) {
        launchSingleTop = true
        popUpTo(graph.findStartDestination().id) { saveState = true }
        restoreState = true
    }
}

private data class DownitTab(val route: String, val labelRes: Int, val icon: ImageVector)

private val downitTabs =
    listOf(
        DownitTab(Route.HOME, R.string.nav_home, DownitIcons.HomeIcon),
        DownitTab(Route.DOWNLOADS, R.string.nav_downloads, DownitIcons.FolderDown),
        DownitTab(Route.DOWNLOAD_QUEUE, R.string.nav_queue, DownitIcons.List),
        DownitTab(Route.SETTINGS_PAGE, R.string.settings, DownitIcons.SettingsGear),
    )

/**
 * Floating glass navigation: icon over label, a full-height touch target
 * per tab, gradient-soft pill on the selected tab. Rendered above the
 * content with its own opaque-enough surface so nothing underneath can
 * swallow the tap.
 */
@Composable
fun DownitFloatingNav(
    currentRoute: String?,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(24.dp)
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .shadow(18.dp, shape, clip = false)
                .clip(shape)
                .background(MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.94f))
                .border(
                    1.dp,
                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                    shape,
                )
                .padding(6.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        downitTabs.forEach { tab ->
            val selected = currentRoute == tab.route
            val tint =
                if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant
            val interaction = remember(tab.route) { MutableInteractionSource() }
            Column(
                modifier =
                    Modifier.weight(1f)
                        .heightIn(min = 52.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            if (selected) DownitColors.gradientAlpha(0.22f)
                            else androidx.compose.ui.graphics.Brush.horizontalGradient(
                                listOf(Color.Transparent, Color.Transparent)
                            )
                        )
                        .semantics { this.selected = selected }
                        .testTag("downit_tab_${tab.route}")
                        .clickable(
                            interactionSource = interaction,
                            indication = null,
                            role = Role.Tab,
                        ) { onNavigate(tab.route) }
                        .padding(horizontal = 2.dp, vertical = 7.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Icon(
                    imageVector = tab.icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(22.dp),
                )
                Text(
                    text = stringResource(tab.labelRes),
                    color = tint,
                    // Four tabs share one row: keep every label on a single
                    // line even at large font scales / narrow widths.
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
