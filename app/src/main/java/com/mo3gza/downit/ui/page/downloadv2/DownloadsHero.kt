package com.mo3gza.downit.ui.page.downloadv2

import androidx.compose.foundation.clickable
import androidx.compose.animation.core.snap
import androidx.compose.animation.SizeTransform
import com.mo3gza.downit.ui.theme.heroNumber
import com.mo3gza.downit.ui.theme.heroTitle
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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.mutableStateOf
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
import androidx.compose.ui.unit.Dp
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

/** True while any download is running (read straight from the queue). */
@Composable
fun rememberAnyRunning(downloader: DownloaderV2 = koinInject()): Boolean =
    downloader.getTaskStateMap().values.any { it.downloadState is Running }

/**
 * The top of the downloads page, always shown: the speed on one side (digits
 * roll up from below as it changes) and, on the other, a tilted square where
 * an arrow drops into a tray at the pace of the download.
 *
 * With nothing running it keeps moving with sample values ("Preview"), the
 * number dimmed so it never reads as a real download; [paused] (battery rest)
 * stops it.
 */
@Composable
fun DownloadsHero(
    modifier: Modifier = Modifier,
    obstacles: SparkObstacles? = null,
    paused: Boolean = false,
    downloader: DownloaderV2 = koinInject(),
) {
    val speed = rememberTotalSpeed(downloader)
    val idle = speed == null
    // Nothing moving but something paused: not an empty screen, so no sample numbers.
    val pausedCount =
        downloader.getTaskStateMap().values.count { it.downloadState is com.mo3gza.downit.download.Task.DownloadState.Paused }
    val waiting = idle && pausedCount > 0
    val demo = rememberDemoSpeed(paused = paused || !idle || waiting)
    val mbps = if (waiting) 0.0 else if (idle) demo else speed!! / 1_048_576.0
    val label =
        if (waiting) stringResource(R.string.downloads_summary_paused, pausedCount.toString())
        else stringResource(if (idle) R.string.speed_demo_label else R.string.current_speed)
    val text = String.format(Locale.US, "%.1f", mbps)
    val faint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
    val numberColor =
        if (idle) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f) else MaterialTheme.colorScheme.onSurface
    Row(
        modifier = modifier.fillMaxWidth().height(150.dp).padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        // The square leads, the speed reads after it.
        Box(Modifier.let { if (obstacles != null) it.sparkObstacle(obstacles, "square") else it }) {
            DropSquare(mbps, paused = (paused && idle) || waiting)
        }
        Column(
            modifier =
                Modifier.weight(1f, fill = false)
                    .padding(start = 16.dp)
                    .let { if (obstacles != null) it.sparkObstacle(obstacles, "speed") else it }
                    .semantics(mergeDescendants = true) { contentDescription = "$label $text MB/s" },
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = Alignment.End,
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = faint)
            // Numbers always read left to right, also in Arabic.
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    RollingNumber(text, numberColor)
                    Text(
                        "MB/s",
                        style = MaterialTheme.typography.labelSmall.copy(textDirection = TextDirection.Ltr),
                        color = faint,
                        modifier = Modifier.padding(bottom = 4.dp),
                    )
                }
            }
            if (waiting)
                Text(
                    stringResource(R.string.hero_resume),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.primary,
                    modifier =
                        Modifier.clip(com.mo3gza.downit.ui.theme.DownitShapes.capsule)
                            .clickable { downloader.resumeAll() }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                )
            else if (idle)
                Text(
                    stringResource(R.string.speed_demo_hint),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = androidx.compose.ui.text.style.TextAlign.End,
                )
        }
    }
}

/** Each digit that changes slides in from below; the ones that stay put don't move. */
@Composable
private fun RollingNumber(text: String, color: Color) {
    val style = MaterialTheme.typography.heroNumber
    val still = reducedMotion()
    Row {
        // Keyed from the right so "9.8" -> "10.1" keeps the decimals in place.
        text.forEachIndexed { index, ch ->
            key(text.length - index) {
                if (still || !ch.isDigit()) Text(ch.toString(), style = style, color = color)
                else
                    AnimatedContent(
                        targetState = ch,
                        transitionSpec = {
                            (slideInVertically(tween(450, easing = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f))) { it } + fadeIn(tween(250))) togetherWith
                                (slideOutVertically(tween(450, easing = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f))) { -it } + fadeOut(tween(200))) using
                                // No width animation: with tabular digits it would only jiggle.
                                SizeTransform(clip = false) { _, _ -> snap() }
                        },
                        modifier = Modifier.clipToBounds(),
                        label = "digit",
                    ) { digit ->
                        Text(digit.toString(), style = style, color = color)
                    }
            }
        }
    }
}

/** The tilted square: its border, a fixed tray, and an arrow dropping into it. */
@Composable
private fun DropSquare(mbps: Double, paused: Boolean = false) {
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
            if (still || paused) 0f to 1f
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

/** Sparks go while something downloads and come back [afterMillis] after it stops. */
@Composable
fun rememberSparksOn(afterMillis: Long = 5000): Boolean {
    val anyRunning = rememberAnyRunning()
    var on by remember { mutableStateOf(!anyRunning) }
    LaunchedEffect(anyRunning) {
        if (anyRunning) on = false
        else {
            delay(afterMillis)
            on = true
        }
    }
    return on
}

/** The grid behind the top of the downloads page, with the number sparks over it. */
@Composable
fun DownloadsBackdrop(obstacles: SparkObstacles, paused: Boolean, height: Dp, modifier: Modifier = Modifier) {
    // Decoration belongs to the quiet page only: grid and sparks leave while something downloads.
    val idle = rememberSparksOn()
    AnimatedVisibility(visible = idle, enter = fadeIn(tween(400)), exit = fadeOut(tween(400)), modifier = modifier) {
        Box(Modifier.fillMaxWidth().height(height).idleGrid()) {
            GridSparks(obstacles, Modifier.fillMaxSize(), set = SparkSet.Numbers, paused = paused)
        }
    }
}

/**
 * The head of the downloads page, the same with or without downloads: the
 * title and the ⋮ button, one summary line, then the speed (real or sample).
 */
@Composable
fun DownloadsHeader(obstacles: SparkObstacles, paused: Boolean, onMore: () -> Unit, modifier: Modifier = Modifier) {
    val summary = downloadsSummary()
    Column(modifier.fillMaxWidth()) {
        // Kept page title; only the words and the button keep sparks away, not the whole row.
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.downloads_history),
                style = MaterialTheme.typography.heroTitle,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.sparkObstacle(obstacles, "title"),
            )
            Spacer(Modifier.weight(1f))
            com.mo3gza.downit.ui.component.DownitCircleButton(
                icon = com.mo3gza.downit.ui.icon.DownitIcons.MoreVert,
                contentDescription = stringResource(R.string.show_more_actions),
                onClick = onMore,
                modifier = Modifier.sparkObstacle(obstacles, "more"),
            )
        }
        Text(
            text = summary ?: stringResource(R.string.downloads_none_running),
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Normal),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 10.dp).sparkObstacle(obstacles, "summary"),
        )
        DownloadsHero(Modifier.padding(horizontal = 16.dp).padding(bottom = 6.dp), obstacles = obstacles, paused = paused)
    }
}

/**
 * The ⋮ menu of the downloads page, as a glass drop: Select, Sort by (chips),
 * Show (All / Video / Audio / Files), then backup export and import.
 */
@Composable
fun DownloadsMoreMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    canSelect: Boolean,
    onSelect: () -> Unit,
    sortOptions: List<Pair<Int, String>>,
    sort: Int,
    onSort: (Int) -> Unit,
    view: Int,
    onView: (Int) -> Unit,
    canExport: Boolean,
    onExport: () -> Unit,
    onImport: () -> Unit,
) {
    DropMenu(expanded = expanded, onDismiss = onDismiss, modifier = Modifier.padding(top = 66.dp, start = 16.dp, end = 16.dp)) {
        if (canSelect) DropMenuItem(com.mo3gza.downit.ui.icon.DownitIcons.CheckCircle, stringResource(R.string.more_select), onSelect)
        DropMenuChips(com.mo3gza.downit.ui.icon.DownitIcons.Sort, stringResource(R.string.more_sort_by), sortOptions, sort, onSort)
        DropMenuChips(
            com.mo3gza.downit.ui.icon.DownitIcons.Visibility,
            stringResource(R.string.more_view),
            listOf(
                0 to stringResource(R.string.filter_all),
                1 to stringResource(R.string.video),
                2 to stringResource(R.string.audio),
                3 to stringResource(R.string.filter_files),
            ),
            view,
            onView,
        )
        DropMenuDivider()
        if (canExport) DropMenuItem(com.mo3gza.downit.ui.icon.DownitIcons.DriveFileMove, stringResource(R.string.export_backup), onExport)
        DropMenuItem(com.mo3gza.downit.ui.icon.DownitIcons.Restore, stringResource(R.string.import_backup), onImport)
    }
}
