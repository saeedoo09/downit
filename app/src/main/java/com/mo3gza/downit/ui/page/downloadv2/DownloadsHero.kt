package com.mo3gza.downit.ui.page.downloadv2

import android.provider.Settings
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.runtime.CompositionLocalProvider
import com.mo3gza.downit.R
import com.mo3gza.downit.download.DownloaderV2
import com.mo3gza.downit.download.Task.DownloadState.Running
import com.mo3gza.downit.ui.theme.isDownitDark
import java.util.Locale
import kotlinx.coroutines.delay
import org.koin.compose.koinInject

/** The blue that reads on the dark background; the brand blue elsewhere. */
@Composable
private fun heroAccent(): Color = if (isDownitDark) Color(0xFF8DB2F5) else MaterialTheme.colorScheme.primary

/** True when the phone asks for no animations (developer option or accessibility). */
@Composable
private fun reducedMotion(): Boolean {
    val context = LocalContext.current
    return remember {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
}

/**
 * The quiet grid behind the top of the downloads page: thin lines every
 * 48dp, a faint blue glow at the top, fading into the page at the bottom.
 */
@Composable
fun Modifier.downloadsGrid(): Modifier {
    val dark = isDownitDark
    val line = if (dark) Color.White.copy(alpha = 0.035f) else Color.Black.copy(alpha = 0.05f)
    val glow = MaterialTheme.colorScheme.primary.copy(alpha = if (dark) 0.10f else 0.06f)
    val bg = MaterialTheme.colorScheme.background
    return clipToBounds().drawBehind {
        val step = 48.dp.toPx()
        val stroke = 1.dp.toPx()
        var x = (size.width / 2) % step
        while (x < size.width) {
            drawLine(line, Offset(x, 0f), Offset(x, size.height), stroke)
            x += step
        }
        var y = step
        while (y < size.height) {
            drawLine(line, Offset(0f, y), Offset(size.width, y), stroke)
            y += step
        }
        drawCircle(
            brush = Brush.radialGradient(listOf(glow, Color.Transparent), center = Offset(size.width / 2, size.height * 0.05f), radius = size.width * 0.65f),
            radius = size.width * 0.65f,
            center = Offset(size.width / 2, size.height * 0.05f),
        )
        drawRect(Brush.verticalGradient(0.4f to Color.Transparent, 1f to bg))
    }
}

/**
 * Speed across every running download, read once a second and smoothed so
 * the number doesn't jump around. Null when nothing is downloading.
 */
@Composable
private fun rememberTotalSpeed(downloader: DownloaderV2): Long? {
    fun runningNow() = downloader.getTaskStateMap().values.map { it.downloadState }.filterIsInstance<Running>()
    // Whether anything runs is read straight away; the number itself is sampled once a second.
    val anyRunning = runningNow().isNotEmpty()
    var shown by remember { mutableLongStateOf(runningNow().sumOf { it.speed }) }
    LaunchedEffect(downloader) {
        var smooth = -1.0
        while (true) {
            val running = downloader.getTaskStateMap().values.map { it.downloadState }.filterIsInstance<Running>()
            if (running.isEmpty()) {
                smooth = -1.0
                shown = -1L
            } else {
                val now = running.sumOf { it.speed }.toDouble()
                smooth = if (smooth < 0) now else smooth * 0.6 + now * 0.4
                shown = smooth.toLong()
            }
            delay(1000)
        }
    }
    return if (anyRunning) shown.coerceAtLeast(0) else null
}

/**
 * The top of the downloads page while something downloads: the current speed
 * on one side (digits roll up from below as it changes) and, on the other, a
 * tilted square where an arrow drops into a tray. The arrow speeds up a little
 * with the real speed. Hidden when nothing is running.
 */
@Composable
fun DownloadsHero(modifier: Modifier = Modifier, downloader: DownloaderV2 = koinInject()) {
    val speed = rememberTotalSpeed(downloader)
    AnimatedVisibility(
        visible = speed != null,
        modifier = modifier,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
    ) {
        val mbps = (speed ?: 0L) / 1_048_576.0
        val label = stringResource(R.string.current_speed)
        val text = String.format(Locale.US, "%.1f", mbps)
        Row(
            modifier = Modifier.fillMaxWidth().height(150.dp).padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                modifier = Modifier.semantics(mergeDescendants = true) { contentDescription = "$label $text MB/s" },
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                val faint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
                Text(label, style = MaterialTheme.typography.labelSmall, color = faint)
                // Numbers always read left to right, also in Arabic.
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        RollingNumber(text)
                        Text(
                            "MB/s",
                            style = MaterialTheme.typography.labelSmall.copy(textDirection = TextDirection.Ltr),
                            color = faint,
                            modifier = Modifier.padding(bottom = 4.dp),
                        )
                    }
                }
            }
            DropSquare(mbps)
        }
    }
}

/** Each digit that changes slides in from below; the ones that stay put don't move. */
@Composable
private fun RollingNumber(text: String) {
    val style = MaterialTheme.typography.headlineMedium.copy(fontSize = 30.sp, fontWeight = FontWeight.Medium, textDirection = TextDirection.Ltr)
    val still = reducedMotion()
    Row {
        // Keyed from the right so "9.8" -> "10.1" keeps the decimals in place.
        text.forEachIndexed { index, ch ->
            key(text.length - index) {
                if (still || !ch.isDigit()) Text(ch.toString(), style = style, color = MaterialTheme.colorScheme.onSurface)
                else
                    AnimatedContent(
                        targetState = ch,
                        transitionSpec = {
                            (slideInVertically(tween(450, easing = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f))) { it } + fadeIn(tween(250))) togetherWith
                                (slideOutVertically(tween(450, easing = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f))) { -it } + fadeOut(tween(200)))
                        },
                        modifier = Modifier.clipToBounds(),
                        label = "digit",
                    ) { digit ->
                        Text(digit.toString(), style = style, color = MaterialTheme.colorScheme.onSurface)
                    }
            }
        }
    }
}

/** The tilted square: its border, a fixed tray, and an arrow dropping into it. */
@Composable
private fun DropSquare(mbps: Double) {
    val accent = heroAccent()
    val line = accent.copy(alpha = 0.22f)
    val ink = accent.copy(alpha = 0.6f)
    val still = reducedMotion()
    // Faster download, faster arrow, but always calm; in half-second steps so it doesn't restart every tick.
    val seconds = (6.2 - mbps.coerceAtMost(20.0) * 0.25).coerceAtLeast(2.6)
    val millis = ((seconds * 2).toInt() * 500)
    val shape = RoundedCornerShape(32.dp)
    Box(
        modifier = Modifier.size(112.dp).rotate(-4f).clip(shape).border(1.dp, line, shape),
        contentAlignment = Alignment.Center,
    ) {
        val (dy, alpha) =
            if (still) 0f to 1f
            else
                key(millis) {
                    val t = rememberInfiniteTransition(label = "drop")
                    val p by
                        t.animateFloat(
                            initialValue = 0f,
                            targetValue = 1f,
                            animationSpec = infiniteRepeatable(tween(millis, easing = CubicBezierEasing(0.45f, 0f, 0.55f, 1f)), RepeatMode.Restart),
                            label = "p",
                        )
                    // 0..0.72: from 26dp above to 2dp below its place; then sink 7dp more while fading.
                    val y = if (p < 0.72f) -26f + 28f * (p / 0.72f) else 2f + 7f * ((p - 0.72f) / 0.28f)
                    val a = when {
                        p < 0.3f -> p / 0.3f
                        p < 0.72f -> 1f
                        else -> 1f - (p - 0.72f) / 0.28f
                    }
                    y to a
                }
        Canvas(Modifier.size(52.dp)) {
            val u = size.width / 24f
            val stroke = Stroke(width = 1.6f * u, cap = StrokeCap.Round, join = StrokeJoin.Round)
            val tray =
                Path().apply {
                    moveTo(4.5f * u, 15f * u)
                    lineTo(4.5f * u, 17.5f * u)
                    quadraticTo(4.5f * u, 19.5f * u, 6.5f * u, 19.5f * u)
                    lineTo(17.5f * u, 19.5f * u)
                    quadraticTo(19.5f * u, 19.5f * u, 19.5f * u, 17.5f * u)
                    lineTo(19.5f * u, 15f * u)
                }
            drawPath(tray, ink, style = stroke)
            translate(top = dy.dp.toPx()) {
                val arrow =
                    Path().apply {
                        moveTo(12f * u, 3.5f * u)
                        lineTo(12f * u, 14.5f * u)
                        moveTo(8f * u, 11f * u)
                        lineTo(12f * u, 15f * u)
                        lineTo(16f * u, 11f * u)
                    }
                drawPath(arrow, ink.copy(alpha = ink.alpha * alpha.coerceIn(0f, 1f)), style = stroke)
            }
        }
    }
}
