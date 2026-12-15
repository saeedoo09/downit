package com.mo3gza.downit.ui.component

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import com.mo3gza.downit.ui.theme.DownitColors
import com.mo3gza.downit.ui.theme.isDownitDark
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
val DownitTopRoutes = listOf(Route.HOME, Route.DOWNLOADS, Route.SETTINGS_PAGE)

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
        DownitTab(Route.SETTINGS_PAGE, R.string.settings, DownitIcons.SettingsGear),
    )

private const val REFRACTION_AGSL =
    """
    uniform shader content;
    uniform float2 size;
    uniform float radius;
    uniform float depth;
    uniform float maxShift;

    half4 main(float2 c) {
        float2 hs = size * 0.5;
        float2 q = abs(c - hs) - (hs - float2(radius));
        float dist = length(max(q, float2(0.0))) + min(max(q.x, q.y), 0.0) - radius;
        float inset = -dist;
        if (inset >= depth || inset < 0.0) {
            return content.eval(c);
        }
        float t = 1.0 - inset / depth;
        float shift = maxShift * t * t;
        float2 sgn = float2(c.x < hs.x ? -1.0 : 1.0, c.y < hs.y ? -1.0 : 1.0);
        float2 g = max(q, float2(0.0));
        float2 n;
        if (length(g) > 0.0001) {
            n = normalize(g) * sgn;
        } else if (q.x > q.y) {
            n = float2(sgn.x, 0.0);
        } else {
            n = float2(0.0, sgn.y);
        }
        return content.eval(c - n * shift);
    }
    """

/**
 * Liquid-glass backdrop (Android 13+): the app content behind the bar is
 * redrawn here, refracted along a 12dp band at the edge (max shift 0.55 x
 * depth = 6.6dp, falling off quadratically inwards, 32dp corner radius),
 * then blurred (NavGlass.ShaderBlur).
 */
@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@Composable
private fun LiquidBackdrop(layer: GraphicsLayer, origin: Offset) {
    val shader = remember { RuntimeShader(REFRACTION_AGSL) }
    Box(
        Modifier.fillMaxSize()
            .graphicsLayer {
                val depthPx = 12.dp.toPx()
                shader.setFloatUniform("size", size.width, size.height)
                shader.setFloatUniform("radius", minOf(18.dp.toPx(), size.height / 2f))
                shader.setFloatUniform("depth", depthPx)
                shader.setFloatUniform("maxShift", 0.55f * depthPx)
                val refraction = RenderEffect.createRuntimeShaderEffect(shader, "content")
                val blur = RenderEffect.createBlurEffect(com.mo3gza.downit.ui.theme.NavSpec.FullBlur.toPx(), com.mo3gza.downit.ui.theme.NavSpec.FullBlur.toPx(), Shader.TileMode.CLAMP)
                renderEffect = RenderEffect.createChainEffect(blur, refraction).asComposeRenderEffect()
                clip = true
            }
            .drawBehind { translate(-origin.x, -origin.y) { drawLayer(layer) } }
    )
}

/**
 * Floating liquid-glass tab bar, 64dp high. Android 13+: refraction + 3dp
 * blur of the content behind ([backdrop]); older: a 24dp blur only. The body
 * is a light frosted fill (see NavGlass), with a 1dp gradient rim and an 18dp
 * shadow. A highlight slides between tabs on a spring.
 */
@Composable
fun DownitFloatingNav(
    currentRoute: String?,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null,
    backdrop: GraphicsLayer? = null,
) {
    val shape = com.mo3gza.downit.ui.theme.DownitShapes.navBar
    val mode = NavStyle.mode
    val glass = com.mo3gza.downit.ui.theme.glassFill
    val highlight = com.mo3gza.downit.ui.theme.navHighlight
    val solid = com.mo3gza.downit.ui.theme.navFill
    val blurDp =
        if (mode == NavStyle.BLUR) com.mo3gza.downit.ui.theme.NavSpec.BlurBlur
        else com.mo3gza.downit.ui.theme.NavSpec.FullBlur
    val style =
        HazeStyle(
            backgroundColor = MaterialTheme.colorScheme.background,
            tints = listOf(HazeTint(glass)),
            blurRadius = blurDp,
            noiseFactor = 0f,
            fallbackTint = HazeTint(solid),
        )
    val selectedIndex = downitTabs.indexOfFirst { it.route == currentRoute }.coerceAtLeast(0)
    val pill = accentWash
    var origin by remember { mutableStateOf(Offset.Zero) }
    val shaderPath =
        mode == NavStyle.FULL && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && backdrop != null
    val blurPath = !shaderPath && mode != NavStyle.SIMPLE && hazeState != null
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .height(com.mo3gza.downit.ui.theme.NavSpec.Height)
                .onGloballyPositioned { origin = it.positionInRoot() }
                .shadow(
                    com.mo3gza.downit.ui.theme.NavSpec.Shadow,
                    shape,
                    clip = false,
                    ambientColor = Color.Black.copy(alpha = 0.06f),
                    spotColor = Color.Black.copy(alpha = 0.20f),
                )
                .clip(shape)
                .then(if (blurPath) Modifier.hazeEffect(state = hazeState!!, style = style) else Modifier)
                .border(1.dp, com.mo3gza.downit.ui.theme.navBorder, shape)
    ) {
        if (shaderPath) LiquidBackdrop(layer = backdrop!!, origin = origin)
        // Kept: Full/Blur = glass + highlight over the blurred backdrop; Simple = glass only.
        // With no blur available, fall back to the near-opaque 96% bar fill.
        val base = if (shaderPath || blurPath || mode == NavStyle.SIMPLE) glass else solid
        Box(Modifier.fillMaxSize().background(base))
        if (mode != NavStyle.SIMPLE) Box(Modifier.fillMaxSize().background(highlight))
    BoxWithConstraints(modifier = Modifier.fillMaxSize().padding(6.dp)) {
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
                .height(52.dp)
                .padding(horizontal = 2.dp)
                .clip(com.mo3gza.downit.ui.theme.DownitShapes.navItem)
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
                            .height(52.dp)
                            .clip(com.mo3gza.downit.ui.theme.DownitShapes.navItem)
                            .semantics { this.selected = selected }
                            .testTag("downit_tab_${tab.route}")
                            .clickable(
                                interactionSource = interaction,
                                indication = null,
                                role = Role.Tab,
                            ) { onNavigate(tab.route) }
                            .padding(horizontal = 2.dp, vertical = 5.dp),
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
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp, lineHeight = 18.sp, letterSpacing = 0.sp),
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
}


/** Bar style, chosen in Appearance: Kept's Full / Blur / Simple. */
object NavStyle {
    const val FULL = 0
    const val BLUR = 1
    const val SIMPLE = 2

    var mode by androidx.compose.runtime.mutableIntStateOf(
        with(com.mo3gza.downit.util.PreferenceUtil) { com.mo3gza.downit.util.NAV_STYLE.getInt() }
    )
        private set

    fun set(value: Int) {
        mode = value
        with(com.mo3gza.downit.util.PreferenceUtil) { com.mo3gza.downit.util.NAV_STYLE.updateInt(value) }
    }
}
