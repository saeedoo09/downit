package com.mo3gza.downit.ui.page.downloadv2

import androidx.compose.foundation.background
import android.provider.Settings
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mo3gza.downit.ui.theme.isDownitDark
import java.util.Locale
import kotlin.random.Random
import kotlinx.coroutines.delay

// ─────────────────────────────────────────────────────────────────────────────
// 1. The grid: thin lines every 48dp, a faint blue glow, fading into the page.
// ─────────────────────────────────────────────────────────────────────────────

/**
 * @param glowY where the glow sits, as a fraction of the height (0 = top).
 * @param fadeHeight how much of the bottom fades into the page (same on every screen).
 */
@Composable
fun Modifier.idleGrid(glowY: Float = 0.05f, fadeHeight: Dp = 120.dp): Modifier {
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
        val c = Offset(size.width / 2, size.height * glowY)
        val r = size.width * 0.65f
        drawCircle(Brush.radialGradient(listOf(glow, Color.Transparent), center = c, radius = r), r, c)
        val fade = fadeHeight.toPx().coerceAtMost(size.height)
        drawRect(Brush.verticalGradient(listOf(Color.Transparent, bg), startY = size.height - fade, endY = size.height))
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 2. Things the sparks must not cover (title, switch, sites, search, ...).
//    Each one marks itself with Modifier.sparkObstacle(obstacles).
// ─────────────────────────────────────────────────────────────────────────────

class SparkObstacles {
    internal val rects: SnapshotStateList<Rect> = mutableStateListOf()
    internal val byKey = HashMap<Any, Int>()

    internal fun put(key: Any, rect: Rect) {
        val i = byKey[key]
        if (i == null) {
            byKey[key] = rects.size
            rects.add(rect)
        } else if (rects[i] != rect) rects[i] = rect
    }
}

@Composable fun rememberSparkObstacles() = remember { SparkObstacles() }

/** Marks this element (its bounds on screen) as a place sparks keep away from. */
fun Modifier.sparkObstacle(obstacles: SparkObstacles, key: Any): Modifier =
    onGloballyPositioned { obstacles.put(key, it.boundsInRoot()) }

// ─────────────────────────────────────────────────────────────────────────────
// 3. Sparks: numbers / words / arrows that appear in one grid square, stay a
//    moment, fade out, then come back in a different square, each time with a
//    new size and a new strength.
// ─────────────────────────────────────────────────────────────────────────────

enum class SparkSet {
    /** Downloads page: speed numbers only. */
    Numbers,

    /** Home: numbers, "Download", "Upload", ↓ and ↑. */
    Mixed,

    /** No text: a grid square lights up softly, then fades. Used on both pages. */
    Glow,
}

private const val CELL_DP = 48
private val Strengths = floatArrayOf(0.10f, 0.16f, 0.24f, 0.34f, 0.48f, 0.65f)

private fun randomSpark(set: SparkSet, rnd: Random): String {
    fun number(): String {
        val v =
            when (rnd.nextInt(3)) {
                0 -> rnd.nextDouble(0.2, 2.9)
                1 -> rnd.nextDouble(3.0, 9.9)
                else -> rnd.nextDouble(10.0, 48.0)
            }
        return String.format(Locale.US, "%.1f", v)
    }
    if (set == SparkSet.Glow) return ""
    if (set == SparkSet.Numbers) return number()
    val r = rnd.nextFloat()
    return when {
        r < 0.50f -> number()
        r < 0.62f -> "Download"
        r < 0.72f -> "Upload"
        r < 0.86f -> "\u2193"
        else -> "\u2191"
    }
}

private class Spark {
    var cell by mutableStateOf<Pair<Int, Int>?>(null)
    var text by mutableStateOf("")
    var scale by mutableStateOf(1f)
    var strength by mutableStateOf(0f)
    var blue by mutableStateOf(true)
    val progress = Animatable(0f)
    var duration = 8000
}

/**
 * Fills its box with [count] sparks. Draw it in the same box as [idleGrid] so
 * the squares line up. Turns itself off when the phone asks for no animations.
 */
@Composable
fun GridSparks(
    obstacles: SparkObstacles,
    modifier: Modifier = Modifier,
    set: SparkSet = SparkSet.Mixed,
    count: Int = 22,
    /** Battery rest: every spark freezes where it is and picks up again on wake. */
    paused: Boolean = false,
) {
    val context = LocalContext.current
    val still = remember {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
    if (still) return
    val preview = androidx.compose.ui.platform.LocalInspectionMode.current
    val accent = if (isDownitDark) Color(0xFF8DB2F5) else MaterialTheme.colorScheme.primary
    val ink = MaterialTheme.colorScheme.onSurface
    val density = LocalDensity.current
    val statusBarDp = with(density) { WindowInsets.statusBars.getTop(this).toDp().value }
    var origin by remember { mutableStateOf(Offset.Zero) }

    BoxWithConstraints(
        modifier
            .clipToBounds()
            .onGloballyPositioned { origin = it.boundsInRoot().topLeft }
            .clearAndSetSemantics {} // decoration only, nothing for TalkBack
    ) {
        val widthDp = maxWidth.value
        val heightDp = maxHeight.value
        // Columns line up with idleGrid: one line sits on the centre.
        val firstX = (widthDp / 2f) % CELL_DP
        val cols = ((widthDp - firstX) / CELL_DP).toInt()
        val rows = ((heightDp - 30f) / CELL_DP).toInt() // the faded bottom stays empty
        val sparks = remember(count) { List(count) { Spark() } }

        fun blocked(cx: Float, cy: Float): Boolean =
            with(density) {
                val px = Offset(origin.x + cx.dp.toPx(), origin.y + cy.dp.toPx())
                val margin = 14.dp.toPx()
                obstacles.rects.any { r ->
                    px.x in (r.left - margin)..(r.right + margin) && px.y in (r.top - margin)..(r.bottom + margin)
                }
            }

        sparks.forEachIndexed { index, spark ->
            LaunchedEffect(spark, cols, rows, paused) {
                if (paused) return@LaunchedEffect
                val rnd = Random(index * 7919 + System.nanoTime())
                var last: Pair<Int, Int>? = spark.cell
                if (spark.cell != null) {
                    // Woken from rest: finish the round it froze in.
                    val left = ((1f - spark.progress.value) * spark.duration).toInt().coerceAtLeast(1)
                    spark.progress.animateTo(1f, tween(left, easing = LinearEasing))
                    spark.cell = null
                } else if (!preview) delay(rnd.nextLong(0, 6000)) // start at different moments
                while (true) {
                    val text = randomSpark(set, rnd)
                    val wide = text.length > 4
                    val taken = sparks.mapNotNull { it.cell }.toSet()
                    // A word spills into the squares beside it, so those count as taken too.
                    val near = sparks.filter { it.text.length > 4 }.mapNotNull { it.cell }
                        .flatMap { (c, r) -> listOf(c - 1 to r, c + 1 to r) }.toSet()
                    val free =
                        (0 until rows).flatMap { r -> (0 until cols).map { c -> c to r } }.filter { (c, r) ->
                            val cx = firstX + c * CELL_DP + CELL_DP / 2f
                            val cy = r * CELL_DP + CELL_DP / 2f
                            val y = origin.y / density.density + r * CELL_DP
                            (c to r) != last && (c to r) !in taken && (c to r) !in near && !blocked(cx, cy) &&
                                y >= statusBarDp && // never under the status bar
                                (!wide || (c - 1 to r) !in taken && (c + 1 to r) !in taken) &&
                                (!wide || cx in 70f..(widthDp - 70f)) // words never touch the edges
                        }
                    if (free.isEmpty()) {
                        delay(1500)
                        continue
                    }
                    val cell = free[rnd.nextInt(free.size)]
                    spark.text = text
                    spark.scale = rnd.nextDouble(0.7, if (wide) 1.25 else 1.6).toFloat()
                    spark.strength = Strengths[rnd.nextInt(Strengths.size)]
                    spark.blue = rnd.nextFloat() < 0.55f
                    spark.cell = cell
                    last = cell
                    if (preview) {
                        // Previews and screenshots: hold each spark fully shown.
                        spark.progress.snapTo(0.3f)
                        return@LaunchedEffect
                    }
                    spark.progress.snapTo(0f)
                    spark.duration = rnd.nextInt(5500, 10500)
                    spark.progress.animateTo(1f, tween(spark.duration, easing = LinearEasing))
                    spark.cell = null
                }
            }
        }

        // Sparks are Latin digits and words laid on a left-to-right grid: lay them out LTR in Arabic too.
        androidx.compose.runtime.CompositionLocalProvider(
            androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Ltr
        ) {
        sparks.forEach { spark ->
            val cell = spark.cell ?: return@forEach
            val (c, r) = cell
            if (c >= cols || r >= rows) return@forEach // the box shrank since it was placed
            val arrow = spark.text == "\u2193" || spark.text == "\u2191"
            val word = spark.text.length > 4
            if (spark.text.isEmpty()) {
                // A lit square: the same in/stay/out rhythm, no text to read.
                Box(
                    Modifier.align(androidx.compose.ui.AbsoluteAlignment.TopLeft)
                        .absoluteOffset((firstX + c * CELL_DP).dp + 1.dp, (r * CELL_DP).dp + 1.dp)
                        .size(CELL_DP.dp - 1.dp)
                        .graphicsLayer {
                            val p = spark.progress.value
                            val a =
                                when {
                                    p < 0.15f -> p / 0.15f
                                    p < 0.55f -> 1f
                                    p < 0.75f -> 1f - (p - 0.55f) / 0.2f
                                    else -> 0f
                                }
                            alpha = a * spark.strength * 0.45f
                        }
                        .background(if (spark.blue) accent else ink.copy(alpha = 0.6f))
                )
                return@forEach
            }
            Box(
                // absoluteOffset: the grid is drawn left to right in Arabic too, so the squares must not mirror.
                modifier =
                    Modifier.align(androidx.compose.ui.AbsoluteAlignment.TopLeft)
                        .absoluteOffset((firstX + c * CELL_DP).dp, (r * CELL_DP).dp)
                        .size(CELL_DP.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = spark.text,
                    color = if (spark.blue) accent else ink,
                    fontSize = if (arrow) 18.sp else if (word) 11.sp else 13.sp,
                    fontWeight = if (arrow) FontWeight.SemiBold else FontWeight.Medium,
                    style =
                        MaterialTheme.typography.labelMedium.copy(
                            textDirection = TextDirection.Ltr,
                            letterSpacing = 0.sp,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        ),
                    softWrap = false,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Visible,
                    // A box wider than any spark, centred on the square, so nothing is ever cut.
                    modifier =
                        Modifier.wrapContentSize(unbounded = true).requiredWidth(140.dp).graphicsLayer {
                            // 0–12%: rise 8dp and fade in · 12–55%: stay · 55–68%: fade out rising 4dp · then gone
                            val p = spark.progress.value
                            val a =
                                when {
                                    p < 0.12f -> p / 0.12f
                                    p < 0.55f -> 1f
                                    p < 0.68f -> 1f - (p - 0.55f) / 0.13f
                                    else -> 0f
                                }
                            val dy =
                                when {
                                    p < 0.12f -> 8f * (1f - p / 0.12f)
                                    p < 0.55f -> 0f
                                    else -> -4f * ((p - 0.55f) / 0.13f).coerceAtMost(1f)
                                }
                            alpha = a * spark.strength
                            translationY = dy.dp.toPx()
                            scaleX = spark.scale
                            scaleY = spark.scale
                        },
                )
            }
        }
    }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 4. Downloads page with nothing running: the speed counter keeps moving with
//    sample values, at the same pace (and the same arrow speed) as a real one.
// ─────────────────────────────────────────────────────────────────────────────

private val DemoSpeeds = doubleArrayOf(12.4, 12.8, 13.1, 12.6, 12.2, 13.0, 12.5)

/** Steps through [DemoSpeeds] every 1.6 s, in MB/s. */
@Composable
fun rememberDemoSpeed(paused: Boolean = false): Double {
    var i by remember { mutableStateOf(0) }
    LaunchedEffect(paused) {
        while (!paused) {
            delay(1600)
            i = (i + 1) % DemoSpeeds.size
        }
    }
    return DemoSpeeds[i]
}

// ─────────────────────────────────────────────────────────────────────────────
// 5. History separator: a thin bar, pointed at both ends, with the label in the
//    middle ("قبل ذلك"). Thickest (2dp) next to the word, fading to nothing.
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun TaperedSeparator(label: String, modifier: Modifier = Modifier) {
    val ink = if (isDownitDark) Color.White.copy(alpha = 0.28f) else Color(0xFF12161F).copy(alpha = 0.22f)
    Row(
        modifier = modifier.fillMaxWidth().padding(top = 8.dp, bottom = 2.dp).semantics { heading() },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // "start" is the side away from the word: right in Arabic, left in English.
        TaperLine(ink, pointAtStart = true, modifier = Modifier.weight(1f))
        Text(
            label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
        TaperLine(ink, pointAtStart = false, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun TaperLine(ink: Color, pointAtStart: Boolean, modifier: Modifier) {
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    // Which screen edge holds the point.
    val pointLeft = pointAtStart != rtl
    Canvas(modifier.height(2.dp)) {
        val h = size.height
        val w = size.width
        val path =
            Path().apply {
                if (pointLeft) {
                    moveTo(0f, h / 2); lineTo(w, 0f); lineTo(w, h)
                } else {
                    moveTo(w, h / 2); lineTo(0f, 0f); lineTo(0f, h)
                }
                close()
            }
        val brush =
            if (pointLeft) Brush.horizontalGradient(listOf(Color.Transparent, ink))
            else Brush.horizontalGradient(listOf(ink, Color.Transparent))
        drawPath(path, brush)
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 6. Battery rest: after 30 s with no touch every idle animation stops (the
//    download itself and the real speed keep going). Any touch, or the app
//    coming back to the front, wakes them at once.
// ─────────────────────────────────────────────────────────────────────────────

class IdleRest {
    var resting by mutableStateOf(false)
        internal set
    internal var touch by mutableStateOf(0L)

    fun wake() {
        touch = System.nanoTime()
        resting = false
    }
}

/** How long without a touch before the idle animations rest (tests turn it off). */
val LocalIdleRestAfter = androidx.compose.runtime.staticCompositionLocalOf { 30_000L }

@Composable
fun rememberIdleRest(afterMillis: Long = LocalIdleRestAfter.current): IdleRest {
    val rest = remember { IdleRest() }
    val lifecycle = androidx.lifecycle.compose.LocalLifecycleOwner.current.lifecycle
    androidx.compose.runtime.DisposableEffect(lifecycle) {
        val observer =
            androidx.lifecycle.LifecycleEventObserver { _, event ->
                if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) rest.wake()
            }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(rest.touch) {
        delay(afterMillis)
        rest.resting = true
    }
    return rest
}

/** Watches every touch on this element (without taking it) to wake [rest]. */
fun Modifier.wakeOnTouch(rest: IdleRest): Modifier =
    pointerInput(rest) {
        awaitPointerEventScope {
            while (true) {
                val e = awaitPointerEvent(androidx.compose.ui.input.pointer.PointerEventPass.Initial)
                if (e.type == androidx.compose.ui.input.pointer.PointerEventType.Press) rest.wake()
            }
        }
    }
