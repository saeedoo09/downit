package com.mo3gza.downit.ui.component

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import com.mo3gza.downit.ui.theme.accentWash
import com.mo3gza.downit.ui.theme.glassFill
import com.mo3gza.downit.ui.theme.glassLine
import com.mo3gza.downit.ui.theme.glassRim
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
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
import com.mo3gza.downit.R
import com.mo3gza.downit.ui.common.Route
import com.mo3gza.downit.ui.icon.DownitIcons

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
 * Floating glass navigation: real 24dp blur of the content behind it
 * (Android 12+; a near-opaque tint below that), a bright rim along the top,
 * soft light at the bottom edge, and a highlight that slides between tabs
 * on a spring. Icon over label, full-height touch target per tab.
 */
@Composable
fun DownitFloatingNav(
    currentRoute: String?,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null,
) {
    val shape = RoundedCornerShape(24.dp)
    val tint = glassFill
    val style =
        HazeStyle(
            backgroundColor = MaterialTheme.colorScheme.background,
            tints = listOf(HazeTint(tint)),
            blurRadius = 24.dp,
            noiseFactor = 0f,
            fallbackTint = HazeTint(MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.94f)),
        )
    val selectedIndex = downitTabs.indexOfFirst { it.route == currentRoute }.coerceAtLeast(0)
    val rim = glassRim
    val edge = glassLine
    val pill = accentWash
    BoxWithConstraints(
        modifier =
            modifier
                .fillMaxWidth()
                .shadow(18.dp, shape, clip = false, ambientColor = Color.Black.copy(alpha = 0.25f))
                .clip(shape)
                .then(
                    if (hazeState != null) Modifier.hazeEffect(state = hazeState, style = style)
                    else Modifier.background(MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.94f))
                )
                .border(1.dp, edge, shape)
                .drawWithContent {
                    drawContent()
                    // bright rim along the top edge
                    drawLine(
                        brush = Brush.horizontalGradient(listOf(Color.Transparent, rim, Color.Transparent)),
                        start = Offset(size.height / 2f, 0.75f),
                        end = Offset(size.width - size.height / 2f, 0.75f),
                        strokeWidth = 1.5f,
                    )
                    // soft light at the bottom edge
                    drawRect(
                        brush =
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color.White.copy(alpha = 0.10f)),
                                startY = size.height - 10.dp.toPx(),
                                endY = size.height,
                            ),
                        topLeft = Offset(0f, size.height - 10.dp.toPx()),
                    )
                }
                .padding(6.dp)
    ) {
        val tabWidth = maxWidth / downitTabs.size
        val pillOffset by
            animateDpAsState(
                targetValue = tabWidth * selectedIndex,
                animationSpec = spring(dampingRatio = 0.75f, stiffness = 380f),
                label = "pill",
            )
        Box(
            Modifier.offset(x = pillOffset)
                .width(tabWidth)
                .height(54.dp)
                .padding(horizontal = 2.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(pill)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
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
                            .height(54.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .semantics { this.selected = selected }
                            .testTag("downit_tab_${tab.route}")
                            .clickable(
                                interactionSource = interaction,
                                indication = null,
                                role = Role.Tab,
                            ) { onNavigate(tab.route) }
                            .padding(horizontal = 2.dp, vertical = 7.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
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
}
