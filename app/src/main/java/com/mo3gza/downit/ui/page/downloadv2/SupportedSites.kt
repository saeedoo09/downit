package com.mo3gza.downit.ui.page.downloadv2

import android.net.ConnectivityManager
import android.net.Network
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mo3gza.downit.App
import com.mo3gza.downit.R
import com.mo3gza.downit.ui.component.DownitBrandMark
import com.mo3gza.downit.ui.component.DownitSwitch
import com.mo3gza.downit.ui.icon.DownitIcons
import com.mo3gza.downit.ui.icon.SiteIcons
import com.mo3gza.downit.ui.theme.DownitColors
import com.mo3gza.downit.ui.theme.DownitShapes
import com.mo3gza.downit.ui.theme.isDownitDark
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/** (angle in degrees counter-clockwise from +x, distance in dp) of each logo around the brand mark. */
private val FanSpec =
    listOf(172f to 128f, 150f to 112f, 128f to 122f, 106f to 132f, 84f to 118f, 62f to 130f, 40f to 110f, 18f to 124f, -4f to 100f)

/**
 * The supported-sites showcase: a small tilted Downit mark with site logos
 * fanned out above it, each joined by a straight stroke of its own length that
 * stops short of the logo. Logos pop in one after another and then drift.
 */
@Composable
fun SupportedSites(modifier: Modifier = Modifier) {
    val ink = if (isDownitDark) DownitColors.BrandSoft else DownitColors.Brand
    val glass = if (isDownitDark) Color(0xFF1C212C).copy(alpha = 0.5f) else Color.White.copy(alpha = 0.7f)
    val logos = remember { SiteIcons.all }
    val appear = remember { Animatable(0f) }
    LaunchedEffect(Unit) { appear.animateTo(1f, tween(1100, easing = FastOutSlowInEasing)) }
    val drift by
        rememberInfiniteTransition(label = "drift")
            .animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(tween(5200, easing = LinearEasing), RepeatMode.Restart),
                label = "driftValue",
            )
    Box(modifier = modifier.fillMaxWidth().height(214.dp)) {
        Canvas(modifier = Modifier.fillMaxWidth().height(214.dp)) {
            val cx = size.width / 2f
            val cy = size.height - 20.dp.toPx()
            // Shrink the fan on narrow screens so the outer logos never clip.
            val k = min(1f, size.width / (2f * 166.dp.toPx()))
            logos.forEachIndexed { i, (_, path) ->
                val (deg, dist) = FanSpec[i]
                val p = (appear.value * 1.6f - i * 0.09f).coerceIn(0f, 1f)
                val rad = deg * PI.toFloat() / 180f
                val ux = cos(rad)
                val uy = -sin(rad)
                val r = dist.dp.toPx() * k
                val bob = sin((drift + i / 9f) * 2f * PI.toFloat()) * 2.dp.toPx() * p
                val ex = cx + ux * r * 1.12f
                val ey = cy + uy * r + bob
                // Straight stroke: starts 30dp from the mark, stops 24dp short of the logo.
                val start = Offset(cx + ux * 30.dp.toPx(), cy + uy * 30.dp.toPx())
                val end = Offset(ex - ux * 24.dp.toPx(), ey - uy * 24.dp.toPx())
                val tip = Offset(start.x + (end.x - start.x) * p, start.y + (end.y - start.y) * p)
                drawLine(ink.copy(alpha = 0.55f * p), start, tip, strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
                val radius = 19.dp.toPx() * (0.6f + 0.4f * p)
                drawCircle(glass.copy(alpha = glass.alpha * p), radius, Offset(ex, ey))
                drawCircle(ink.copy(alpha = 0.4f * p), radius, Offset(ex, ey), style = Stroke(1.4.dp.toPx()))
                val logo = 18.dp.toPx()
                translate(ex - logo / 2f, ey - logo / 2f) {
                    scale(logo / 24f, logo / 24f, pivot = Offset.Zero) { drawPath(path, ink, alpha = p) }
                }
            }
        }
        DownitBrandMark(size = 40.dp, modifier = Modifier.align(Alignment.BottomCenter).rotate(-4f))
    }
}

/** True while the active network is metered (mobile data, hotspot); follows network changes. */
@Composable
fun rememberIsMetered(): Boolean {
    var metered by remember { mutableStateOf(App.connectivityManager.isActiveNetworkMetered) }
    DisposableEffect(Unit) {
        val cm = App.connectivityManager
        val callback =
            object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    metered = cm.isActiveNetworkMetered
                }

                override fun onCapabilitiesChanged(
                    network: Network,
                    caps: android.net.NetworkCapabilities,
                ) {
                    metered = cm.isActiveNetworkMetered
                }

                override fun onLost(network: Network) {
                    metered = cm.isActiveNetworkMetered
                }
            }
        runCatching { cm.registerDefaultNetworkCallback(callback) }
        onDispose { runCatching { cm.unregisterNetworkCallback(callback) } }
    }
    return metered
}

/**
 * Quick "use mobile data" switch, top corner of Home. Only composed on a
 * metered network; once turned on it folds into a small icon after a moment.
 */
@Composable
fun DataSwitchPill(
    visible: Boolean,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    var folded by remember { mutableStateOf(false) }
    LaunchedEffect(checked) {
        if (checked) {
            kotlinx.coroutines.delay(2500)
            folded = true
        } else {
            folded = false
        }
    }
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn() + androidx.compose.animation.expandVertically(),
        exit = fadeOut() + androidx.compose.animation.shrinkVertically(),
    ) {
        val shape = RoundedCornerShape(DownitShapes.Radius)
        val ink = if (isDownitDark) DownitColors.BrandSoft else DownitColors.Brand
        Row(
            modifier =
                Modifier.clip(shape)
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .border(1.dp, ink.copy(alpha = 0.35f), shape)
                    .clickable { if (folded) folded = false else onCheckedChange(!checked) }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = DownitIcons.SignalCellular4Bar,
                contentDescription = null,
                tint = ink,
                modifier = Modifier.size(18.dp),
            )
            if (!folded) {
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.mobile_data),
                    fontSize = 12.sp,
                    maxLines = 1,
                    softWrap = false,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.width(10.dp))
                DownitSwitch(checked = checked)
            }
        }
    }
}
