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
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.fillMaxHeight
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

/** True when the user turned off animations system-wide (animator_duration_scale == 0). */
fun motionReduced(): Boolean =
    runCatching {
            android.provider.Settings.Global.getFloat(
                com.mo3gza.downit.App.context.contentResolver,
                android.provider.Settings.Global.ANIMATOR_DURATION_SCALE,
                1f,
            ) == 0f
        }
        .getOrDefault(false)

/** Compose `spring(damping, stiffness)`, or an instant jump when motion is reduced. */
fun <T> motionSpring(damping: Float, stiffness: Float): androidx.compose.animation.core.FiniteAnimationSpec<T> =
    if (motionReduced()) androidx.compose.animation.core.tween(0)
    else androidx.compose.animation.core.spring(dampingRatio = damping, stiffness = stiffness)

/** Kept's "Decelerate" easing: cubic-bezier(0.2, 0, 0, 1). */
val DecelerateEasing = androidx.compose.animation.core.CubicBezierEasing(0.2f, 0f, 0f, 1f)

fun <T> motionTween(ms: Int, delay: Int = 0): androidx.compose.animation.core.FiniteAnimationSpec<T> =
    androidx.compose.animation.core.tween(
        durationMillis = if (motionReduced()) 0 else ms,
        delayMillis = if (motionReduced()) 0 else delay,
        easing = DecelerateEasing,
    )

/** The highest glass level this device can show: power-save or API < 31 → Simple, 31–32 → Blur, ≥ 33 → Full. */
@Composable
private fun glassCeiling(): Int {
    val context = androidx.compose.ui.platform.LocalContext.current
    val pm = remember { context.getSystemService(android.content.Context.POWER_SERVICE) as android.os.PowerManager }
    var powerSave by remember { mutableStateOf(pm.isPowerSaveMode) }
    androidx.compose.runtime.DisposableEffect(context) {
        val receiver =
            object : android.content.BroadcastReceiver() {
                override fun onReceive(c: android.content.Context?, i: android.content.Intent?) {
                    powerSave = pm.isPowerSaveMode
                }
            }
        context.registerReceiver(
            receiver,
            android.content.IntentFilter(android.os.PowerManager.ACTION_POWER_SAVE_MODE_CHANGED),
        )
        onDispose { context.unregisterReceiver(receiver) }
    }
    return when {
        powerSave || Build.VERSION.SDK_INT < Build.VERSION_CODES.S -> NavStyle.SIMPLE
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU -> NavStyle.BLUR
        else -> NavStyle.FULL
    }
}

/**
 * Kept 0.7.4 floating glass tab bar: 64dp, full capsule (32dp), 14/12dp margins,
 * 4dp inner padding, 18dp shadow. Levels: Full (refraction + 3dp blur), Blur (10dp),
 * Simple (flat fill), capped by what the device can do. A glass bubble (28dp) under
 * the selected tab stretches: its leading edge springs (0.75, 700), its trailing
 * edge (0.8, 260). Tab tint tweens 240ms Decelerate; presses scale to 0.9.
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
    val level = maxOf(NavStyle.mode, glassCeiling()) // FULL=0 is the highest level
    val tint = com.mo3gza.downit.ui.theme.navHighlight
    val flat = com.mo3gza.downit.ui.theme.navFill
    val blurDp =
        if (level == NavStyle.BLUR) com.mo3gza.downit.ui.theme.NavSpec.BlurBlur
        else com.mo3gza.downit.ui.theme.NavSpec.FullBlur
    val style =
        HazeStyle(
            backgroundColor = MaterialTheme.colorScheme.background,
            tints = listOf(HazeTint(tint)),
            blurRadius = blurDp,
            noiseFactor = 0f,
            fallbackTint = HazeTint(flat),
        )
    val selectedIndex = downitTabs.indexOfFirst { it.route == currentRoute }.coerceAtLeast(0)
    var origin by remember { mutableStateOf(Offset.Zero) }
    val shaderPath =
        level == NavStyle.FULL && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && backdrop != null
    val blurPath = !shaderPath && level != NavStyle.SIMPLE && hazeState != null
    val borderBase =
        if (isDownitDark) com.mo3gza.downit.ui.theme.NavSpec.BorderBaseDark
        else com.mo3gza.downit.ui.theme.NavSpec.BorderBase
    val border =
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = borderBase),
                Color.White.copy(alpha = borderBase * 0.25f),
                Color.White.copy(alpha = borderBase * 0.55f),
            )
        )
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
                .border(1.dp, border, shape)
    ) {
        if (shaderPath) LiquidBackdrop(layer = backdrop!!, origin = origin)
        when {
            level == NavStyle.SIMPLE || (!shaderPath && !blurPath) ->
                Box(Modifier.fillMaxSize().background(flat))
            else -> {
                // Full / Blur: tint over the blurred backdrop + a soft top highlight.
                Box(Modifier.fillMaxSize().background(tint))
                Box(
                    Modifier.fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0f to Color.White.copy(alpha = 0.10f),
                                0.5f to Color.Transparent,
                            )
                        )
                )
            }
        }
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize().padding(com.mo3gza.downit.ui.theme.NavSpec.InnerPadding)
        ) {
            val segW = maxWidth / downitTabs.size
            val last = remember { intArrayOf(selectedIndex) }
            val forward = remember(selectedIndex) { (selectedIndex >= last[0]).also { last[0] = selectedIndex } }
            val lead = motionSpring<androidx.compose.ui.unit.Dp>(0.75f, 700f)
            val trail = motionSpring<androidx.compose.ui.unit.Dp>(0.8f, 260f)
            val left by animateDpAsState(segW * selectedIndex, if (forward) trail else lead, label = "bubbleL")
            val right by animateDpAsState(segW * (selectedIndex + 1), if (forward) lead else trail, label = "bubbleR")
            val bubbleW = (right - left).coerceAtLeast(0.dp)
            val squash = ((bubbleW / segW) - 1f).coerceIn(0f, 1f) * 2f
            Box(
                Modifier.offset(x = left, y = (squash / 2f).dp)
                    .width(bubbleW)
                    .height(56.dp - squash.dp)
                    .clip(com.mo3gza.downit.ui.theme.DownitShapes.navItem)
                    .background(accentWash)
                    .border(
                        1.dp,
                        com.mo3gza.downit.ui.theme.glassBorder,
                        com.mo3gza.downit.ui.theme.DownitShapes.navItem,
                    )
            )
            Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                downitTabs.forEach { tab ->
                    val selected = currentRoute == tab.route
                    val tabTint by
                        animateColorAsState(
                            targetValue =
                                if (selected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                            animationSpec = motionTween(240),
                            label = "tabTint",
                        )
                    val interaction = remember(tab.route) { MutableInteractionSource() }
                    val pressed by interaction.collectIsPressedAsState()
                    val scale by
                        animateFloatAsState(
                            targetValue = if (pressed) 0.9f else 1f,
                            animationSpec = motionSpring(0.6f, 400f),
                            label = "tabPress",
                        )
                    Column(
                        modifier =
                            Modifier.weight(1f)
                                .fillMaxHeight()
                                .graphicsLayer {
                                    scaleX = scale
                                    scaleY = scale
                                }
                                .clip(com.mo3gza.downit.ui.theme.DownitShapes.navItem)
                                .semantics { this.selected = selected }
                                .testTag("downit_tab_${tab.route}")
                                .clickable(
                                    interactionSource = interaction,
                                    indication = null,
                                    role = Role.Tab,
                                ) { onNavigate(tab.route) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = null,
                            tint = tabTint,
                            modifier = Modifier.size(22.dp),
                        )
                        Text(
                            text = stringResource(tab.labelRes),
                            color = tabTint,
                            style =
                                MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 12.sp,
                                    lineHeight = 18.sp,
                                    letterSpacing = 0.sp,
                                ),
                            fontWeight = FontWeight.Medium,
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
