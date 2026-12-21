# Downit — عناصر وضع الخمول (الرئيسية + التنزيلات)

ملف واحد فيه وصف كل عنصر اتضاف في التصور، والكود بتاعه.
التصور: https://claude.ai/artifact/JNZ93y7dHV1d7Q3YxrmF6p («Downit · التصور النهائي»: صف الرئيسية وصف التنزيلات).
الإضافات الأخيرة (الصندوق تحت، كروت الجلب والتنزيل، الهيدر الموحد، القائمة الزجاجية، توفير البطارية) في القسم 8.

> الكود في القسم «الكود المشترك» اتعمله build جوه المشروع ونجح (`compileGenericDebugKotlin`).
> مقتطفات التركيب في الشاشتين (القسمين 3 و4) دليل للتعديل ومتعملهاش build لوحدها.
> ولا حاجة من دي اتجربت على موبايل.

---

## 1. القيم الثابتة (Tokens)

| العنصر | القيمة |
|---|---|
| مقاس مربع الشبكة | 48dp، خط في نص الشاشة بالظبط |
| لون خطوط الشبكة | داكن: أبيض 3.5% · فاتح: أسود 5% |
| التوهج | الأزرق الأساسي 10% داكن / 6% فاتح، نصف قطر 65% من العرض |
| تلاشي الشبكة في الخلفية | آخر 120dp من الشبكة في الشاشتين |
| الأزرق على الداكن | `#8DB2F5` (على الفاتح `primary`) |
| درجات وضوح العناصر الطايرة | 10% · 16% · 24% · 34% · 48% · 65% |
| حجم العنصر الطاير | من ×0.7 لـ ×1.6 (الكلمات لحد ×1.25) |
| مدة ظهور العنصر الواحد | من 5.5 لـ 10.5 ثانية (نفس السرعة في الشاشتين) |
| عدد العناصر | 22 في كل شاشة |
| خط العناصر | أرقام 13sp · كلمات 11sp · أسهم 18sp SemiBold |
| عداد السرعة في الخمول | 12.4 → 12.8 → 13.1 → 12.6 → 12.2 → 13.0 → 12.5، رقم كل 1.6 ثانية |
| سرعة السهم في المربع | `6.2 − min(MB/s,20)×0.25` ثانية، أقل حاجة 2.6 (في الخمول ≈ 3.1 ث) |

## 2. العناصر

### أ) الشبكة `Modifier.idleGrid()`
خطوط رفيعة كل 48dp، وتوهج أزرق خفيف، وآخر 120dp بيتلاشى في لون الصفحة (نفس التلاشي في الشاشتين).
- **الرئيسية:** من أعلى الشاشة لحد قبل صندوق الرابط (حوالي 430dp)، والتوهج حوالين شكل المواقع.
- **التنزيلات:** أعلى الصفحة (حوالي 422dp)، والتوهج فوق.

### ب) العناصر الطايرة `GridSparks`
- عناصر بتظهر في مربع من الشبكة: تطلع 8dp لفوق وهي بتظهر (12% من مدتها)، تفضل (لحد 55%)، تختفي وهي طالعة 4dp (لحد 68%)، وبعدين تستنى شوية وتظهر **في مربع تاني**.
- كل مرة بتظهر بحجم جديد ووضوح جديد، ولونها أزرق (55%) أو أبيض.
- مربعين مش بيتاخدوا في نفس الوقت، والعنصر مش بيرجع لنفس مربعه اللي فات.
- بيبعدوا 8dp (من حرف الرقم أو الكلمة نفسها، مش من نصها، فالكبير بياخد مسافة أكبر) عن أي حاجة متعلّم عليها `sparkObstacle` (العنوان، السويتش، المواقع، السرعة، المربع، البحث).
- كلمتي Download وUpload مش بيظهروا قريب من الحواف (أقل من 70dp) عشان ماتتقصش.
- **الرئيسية:** `SparkSet.Mixed` فيها 22 عنصر: أرقام 50%، Download 12%، Upload 10%، ↓ 14%، ↑ 14%.
- **التنزيلات:** `SparkSet.Numbers` فيها 22 عنصر، أرقام بس.
- مش بتظهر تحت الـ status bar.
- في الرئيسية مش بتظهر ورا شكل المواقع خالص: مساحته كلها ممنوعة، مش الأيقونات بس.
- لو حاجة اتحركت وبقت تحت عنصر ظاهر (عنوان طِول أو سطر زاد)، العنصر بيختفي على طول.
- الكلمة بتحجز المربعين اللي جنبها، فمفيش رقم يلزق فيها.
- مخفية عن TalkBack، وبتتقفل لو المستخدم قافل الحركة من الموبايل.

### ج) الرئيسية
1. **من غير عنوان ولا نقط:** شلنا `DownitTitleBar` و"Downit".
2. **سويتش بيانات الجوال أصغر:** كبسولة ارتفاعها 36dp، أيقونة 14dp، خط 12sp، والسويتش ×0.8، وفي الركن.
3. **شكل المواقع أصغر:** ×0.72، والخطوط اللي بتوصل للأيقونات وضوحها 40% بدل 55%، عشان ميبقاش أول حاجة تشد العين.
4. **صندوق الرابط تحت شكل المواقع:** نازل لتحت (القسم 8.1)، والترتيب من فوق لتحت: العناصر الطايرة ← المواقع ← الصندوق.
5. **زرار «لصق» ← «تنزيل»:**
   - لو الصندوق فاضي، الزرار مكتوب عليه «لصق» وبيلصق.
   - لو فيه رابط، الزرار يبقى «تنزيل» بأيقونة سهم، وجنبه زرار X للمسح.
   - «تنزيل» لو الجودات جاهزة بيبدأ التنزيل، ولو لسه بيبعت أو حصل خطأ بيعيد المحاولة.
   - تحت الصندوق سطر توضيحي: «الصق رابطًا من أي موقع من هذه المواقع».

### د) التنزيلات (مفيش تنزيلات شغالة)
1. **الجزء العلوي ظاهر دايمًا** (كان بيختفي).
2. **العداد:** فوقه «عرض توضيحي · لا توجد تنزيلات الآن»، وبيعدّي على أرقام وهمية كل 1.6 ثانية، والأرقام بتطلع من تحت زي التنزيل الحقيقي.
3. **المربع المايل -4°:** السهم بينزل بنفس سرعة التنزيل الحقيقي (≈ 3.1 ث)، وبنفس الوضوح (البرواز 22%، السهم 60%).
4. **تحت العداد:** «الصق رابطًا في الرئيسية لبدء التنزيل».
5. **أرقام طايرة في الشبكة:** `SparkSet.Numbers`.
6. أول ما يبدأ تنزيل حقيقي، كل ده يتحول للسرعة الحقيقية.

---

## 3. الكود المشترك — `ui/page/downloadv2/IdleDecor.kt`

```kotlin
package com.mo3gza.downit.ui.page.downloadv2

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
}

private const val CELL_DP = 48

/** Clear space between a spark and anything marked [sparkObstacle]. */
private const val GAP_DP = 8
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

        // Measured from the edges of the text, not its centre: a big number is wider than the gap.
        fun blocked(cx: Float, cy: Float, text: String, scale: Float): Boolean =
            with(density) {
                val px = Offset(origin.x + cx.dp.toPx(), origin.y + cy.dp.toPx())
                val halfWidth = (text.length.coerceAtLeast(2) * 3.6f * scale).sp.toPx() + GAP_DP.dp.toPx()
                val halfHeight = (9f * scale).sp.toPx() + GAP_DP.dp.toPx()
                obstacles.rects.any { r ->
                    px.x in (r.left - halfWidth)..(r.right + halfWidth) && px.y in (r.top - halfHeight)..(r.bottom + halfHeight)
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
                    val scale = rnd.nextDouble(0.7, if (wide) 1.25 else 1.6).toFloat()
                    val taken = sparks.mapNotNull { it.cell }.toSet()
                    // A word spills into the squares beside it, so those count as taken too.
                    val near = sparks.filter { it.text.length > 4 }.mapNotNull { it.cell }
                        .flatMap { (c, r) -> listOf(c - 1 to r, c + 1 to r) }.toSet()
                    val free =
                        (0 until rows).flatMap { r -> (0 until cols).map { c -> c to r } }.filter { (c, r) ->
                            val cx = firstX + c * CELL_DP + CELL_DP / 2f
                            val cy = r * CELL_DP + CELL_DP / 2f
                            val y = origin.y / density.density + r * CELL_DP
                            (c to r) != last && (c to r) !in taken && (c to r) !in near && !blocked(cx, cy, text, scale) &&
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
                    spark.scale = scale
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
            // Something moved under it (a new line of text, a longer title): it leaves at once.
            if (blocked(firstX + c * CELL_DP + CELL_DP / 2f, r * CELL_DP + CELL_DP / 2f, spark.text, spark.scale)) return@forEach
            val arrow = spark.text == "\u2193" || spark.text == "\u2191"
            val word = spark.text.length > 4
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
```

---

## 4. التركيب في الرئيسية — `DownitHome.kt` / `SupportedSites.kt`

### 4.1 ترتيب الشاشة (بدل العنوان + الصندوق فوق المواقع)

```kotlin
val obstacles = rememberSparkObstacles()
Box(Modifier.fillMaxSize()) {
    // الشبكة + العناصر الطايرة: من فوق لحد قبل صندوق الرابط، في وضع الخمول بس
    if (idle) {
        Box(Modifier.fillMaxWidth().height(430.dp).idleGrid(glowY = 0.55f)) {
            GridSparks(obstacles, Modifier.fillMaxSize(), set = SparkSet.Mixed)
        }
    }
    Column(/* نفس الـ Column الحالي */) {
        // بدل DownitTitleBar: السويتش لوحده في الركن
        Row(Modifier.fillMaxWidth().padding(top = 44.dp), horizontalArrangement = Arrangement.End) {
            DataSwitchPill(
                visible = showDataSwitch,
                checked = dataAllowed,
                onCheckedChange = onDataAllowedChange,
                modifier = Modifier.sparkObstacle(obstacles, "switch"),
            )
        }
        // CopiedLinkBar زي ما هو
        AnimatedVisibility(visible = idle /* نفس الدخول والخروج */) {
            SupportedSites(
                scale = 0.72f,
                modifier = Modifier.padding(top = 12.dp).sparkObstacle(obstacles, "sites"),
            )
        }
        LinkBox(
            url = url,
            fetching = state is HomeUiState.Fetching,
            ready = state is HomeUiState.Ready,
            onUrlChange = actions.onUrlChange,
            onPaste = actions.onPaste,
            onClear = actions.onClear,
            onDownload = actions.onDownload,
            onRetry = actions.onRetry,
        )
        if (idle) Text(stringResource(R.string.paste_hint), style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 10.dp))
        // باقي المحتوى (الجودات، الكروت...) زي ما هو
    }
}
```

### 4.2 `SupportedSites` — حجم أصغر وخطوط أهدى

```kotlin
fun SupportedSites(modifier: Modifier = Modifier, scale: Float = 1f) {
    // الارتفاع: 214.dp * scale
    // val k = min(1f, size.width / (2f * 166.dp.toPx())) * scale
    // كل مقاسات الـ dp جوه الرسم (30/24/19/18/2) تتضرب في scale
    // drawLine(ink.copy(alpha = 0.40f * p), ...)   // كانت 0.55
    // DownitBrandMark(size = 40.dp * scale, ...)
}
```

### 4.3 `DataSwitchPill` — أصغر

```kotlin
Row(
    modifier = Modifier.height(36.dp).clip(shape)
        .background(MaterialTheme.colorScheme.surfaceContainer)
        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
        .clickable { /* زي ما هو */ }
        .padding(start = 12.dp, end = 6.dp),
    verticalAlignment = Alignment.CenterVertically,
) {
    Icon(DownitIcons.SignalCellular4Bar, null, tint = ink, modifier = Modifier.size(14.dp))
    Spacer(Modifier.width(8.dp))
    Text(stringResource(R.string.mobile_data), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    Spacer(Modifier.width(8.dp))
    DownitSwitch(checked = checked, modifier = Modifier.graphicsLayer { scaleX = 0.8f; scaleY = 0.8f })
}
```

### 4.4 `LinkBox` — «لصق» يتحول لـ «تنزيل»

```kotlin
trailing = {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        if (url.isNotEmpty())
            KeptSmallIconButton(icon = DownitIcons.Close, contentDescription = stringResource(R.string.clear_link), onClick = onClear)
        val hasUrl = url.isNotEmpty()
        Row(
            modifier = Modifier.clip(DownitShapes.capsule)
                .background(MaterialTheme.colorScheme.primary)
                .clickable { if (!hasUrl) onPaste() else if (ready) onDownload() else onRetry() }
                .padding(horizontal = 18.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(if (hasUrl) DownitIcons.Download else DownitIcons.Paste, null,
                tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(16.dp))
            Text(stringResource(if (hasUrl) R.string.download else R.string.paste),
                color = MaterialTheme.colorScheme.onPrimary,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold))
        }
    }
}
```


---

## 5. التركيب في التنزيلات — `DownloadsHero.kt` / `VideoListPage.kt`

### 5.1 `DownloadsHero` — ظاهر دايمًا ومعاه عرض في الخمول

```kotlin
@Composable
fun DownloadsHero(obstacles: SparkObstacles, modifier: Modifier = Modifier, downloader: DownloaderV2 = koinInject()) {
    val speed = rememberTotalSpeed(downloader)         // null = مفيش تنزيل شغال
    val demo = rememberDemoSpeed()
    val idle = speed == null
    val mbps = if (idle) demo else speed!! / 1_048_576.0
    val text = String.format(Locale.US, "%.1f", mbps)
    val faint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
    Row(
        modifier = modifier.fillMaxWidth().height(150.dp).padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(Modifier.sparkObstacle(obstacles, "speed"), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(stringResource(if (idle) R.string.speed_demo_label else R.string.current_speed),
                style = MaterialTheme.typography.labelSmall, color = faint)
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    RollingNumber(text)
                    Text("MB/s", style = MaterialTheme.typography.labelSmall, color = faint, modifier = Modifier.padding(bottom = 4.dp))
                }
            }
            if (idle) Text(stringResource(R.string.speed_demo_hint), style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Box(Modifier.sparkObstacle(obstacles, "square")) { DropSquare(mbps) }   // نفس سرعة السهم
    }
}
```

### 5.2 `VideoListPage` — الشبكة + الأرقام الطايرة

```kotlin
val obstacles = rememberSparkObstacles()
// صندوق الشبكة اللي ورا الـ LazyColumn (380dp ويتحرك مع السكرول):
Box(Modifier.fillMaxWidth().height(380.dp).graphicsLayer { translationY = gridShift }.idleGrid()) {
    GridSparks(obstacles, Modifier.fillMaxSize(), set = SparkSet.Numbers)
}
// في الهيدر:
DownitTitleBar(title = ..., modifier = Modifier.sparkObstacle(obstacles, "title"), ...)
DownloadsHero(obstacles)
// خانة البحث:
KeptSearchField(..., modifier = Modifier.sparkObstacle(obstacles, "search"))
```

---

### 5.3 السجل: «اليوم» و«قبل ذلك»

- الترتيب بالتاريخ: «اليوم» و«قبل ذلك» الاتنين `TaperedSeparator` بنفس الشكل، ومفيش عنوان «السجل» فوقهم.
- أي ترتيب تاني (الحجم، الاسم، النوع): عنوان واحد «السجل» بنفس الشكل.
- الهوامش 16dp زي باقي الصفحة.
- شكل الفاصل: شريط رفيع على الجانبين، تخنه 2dp جنب الكلمة، ومدبب من الطرف وبيتلاشى، والكلمة في النص.
- لونه أبيض 28% على الداكن، وأسود 22% على الفاتح، وفيه 12dp بين الشريط والكلمة.
- بيتقري لـ TalkBack كعنوان.

## 6. النصوص الجديدة

```xml
<!-- values-ar/strings.xml -->
<string name="speed_demo_label">عرض توضيحي · لا توجد تنزيلات الآن</string>
<string name="speed_demo_hint">الصق رابطًا في الرئيسية لبدء التنزيل</string>
<string name="paste_hint">الصق رابطًا من أي موقع من هذه المواقع</string>
<string name="history_today">اليوم</string>
<string name="history_earlier">قبل ذلك</string>

<!-- values/strings.xml -->
<string name="speed_demo_label">Preview · nothing downloading</string>
<string name="speed_demo_hint">Paste a link on Home to start a download</string>
<string name="paste_hint">Paste a link from any of these sites</string>
<string name="history_today">Today</string>
<string name="history_earlier">Earlier</string>
```

## 7. ملاحظات
- العناصر الطايرة بترسم بـ `graphicsLayer` (شفافية/حجم/حركة)، فمش بتعمل recomposition كل فريم. الـ recomposition بيحصل بس لما عنصر ينط لمربع جديد (كل 5.5–10.5 ثانية لكل عنصر).
- لو المستخدم قافل الحركة من الموبايل (Animator duration = 0): العناصر الطايرة مش بتظهر، والعداد والسهم بيثبتوا.
- القيم الوهمية في الخمول مكتوب جنبها «عرض توضيحي»، عشان محدش يفتكر إن فيه تنزيل شغال.

---

## 8. إضافات التصور النهائي (v2)

> القسم ده وصف بالقيم بس، من غير كود Kotlin جديد. القيم مأخوذة من لوحات التصور (عرض الشاشة 412dp).
> ولا حاجة فيه متنفذة في التطبيق لسه.

### 8.1 الرئيسية — الترتيب في الخمول
| العنصر | القيمة |
|---|---|
| العناصر الطايرة | من تحت الـ status bar لحد بداية شكل المواقع، وصندوق المواقع كله ممنوع |
| شكل المواقع | ×0.72، بيبدأ عند 310dp من فوق |
| صندوق الرابط | بيبدأ عند 590dp من فوق (تحت المواقع) |
| زرار الصندوق | «لصق» وهو فاضي، و«تنزيل» أول ما يبقى فيه رابط |
| سويتش البيانات | كبسولة 36dp في الركن |

**سطر المواقع (`SitesLine`):** تحت صندوق الرابط في الخمول بس. بيقول تلصق إيه وعدد المواقع، والضغطة بتفتح صفحة المواقع. متعلّم `sparkObstacle` باسم `sitesLine`.

### 8.2 الرئيسية — بعد لصق الرابط
1. **شكل المواقع بيختفي**، والصندوق بيطلع لفوق لحد 200dp (حركة 0.35 ث).
2. **العناصر الطايرة بتقل وتتحصر في شريط فوق الصندوق:** من تحت الـ status bar لحد 16dp قبل الصندوق.
3. **مرحلة الجلب (Fetching):** كارت skeleton فيه:
   - مستطيل الصورة 16:9؛
   - سطرين للعنوان؛
   - 3 كبسولات للجودة؛
   - وميض بيمشي عليهم.
   
   مدته في التصور 1.8 ث.
4. **الكارت الجاهز:**
   - صورة الفيديو؛
   - العنوان والقناة؛
   - كبسولات الجودة 480 / 720 / 1080 (المختارة بلون أساسي)؛
   - تحتها شريط فيه زرار «جدولة» وزرار «تنزيل» عريض.
5. **بعد «تنزيل»:** الكارت مش بيختفي. بيتحول لكارت مضغوط مليان بصورة الـ thumbnail (الصورة خلفية الكارت كله وعليها تدرّج غامق من تحت) وفيه:
   - العنوان سطر واحد؛
   - سطر: `45% · 7.9 MB/s · متبقٍ 0:30`؛
   - زرار إيقاف مؤقت دايري على الجنب؛
   - شريط تقدم رفيع تحت.
   
   والصندوق بيتمسح عشان يستقبل رابط جديد.

### 8.3 التنزيلات — الهيدر الموحد
نفس الهيدر في الخمول وأثناء التنزيل، وبالترتيب:
1. العنوان «التنزيلات»، وزرار ⋮ (المزيد) في الركن.
2. **سطر ملخص:**
   - مفيش حاجة شغالة: «لا توجد تنزيلات جارية»؛
   - فيه تنزيلات: «2 قيد التنزيل · 1 في الانتظار».
3. السرعة + المربع المايل (القسم 5.1).
4. البحث.

- **رقم العرض التوضيحي باهت:** لونه `onSurfaceVariant` بشفافية 55%.
- **السرعة الحقيقية:** بلون النص العادي `onSurface`. كده الفرق بين الوهمي والحقيقي واضح من غير ما تقرا.

### 8.4 التنزيلات — العناصر الطايرة أثناء التنزيل
- أول ما يبدأ أي تنزيل: الأرقام الطايرة بتختفي (fade 0.4 ث).
- لما آخر تنزيل يخلص أو يتوقف: بتستنى **5 ثواني**، وبعدين ترجع تظهر من جديد.
- لو بدأ تنزيل جوه الـ 5 ثواني، العداد بيتلغي.

### 8.5 القوائم
بالترتيب:
1. **قيد التنزيل:** كروت فيها شريط تقدم وسرعة ووقت متبقي، وزرار إيقاف.
2. **في الانتظار:** نفس الكارت بشكل أهدى، ومكتوب عليه «في الانتظار».
3. **اليوم.**
4. **فاصل «قبل ذلك»** (القسم 5.3).
5. **الأقدم.**

### 8.6 توفير البطارية
- بعد **30 ثانية** من غير لمس، كل الحركة بتقف:
  - العناصر الطايرة؛
  - العداد الوهمي؛
  - سهم المربع؛
  - التوهج.
  
  التنزيل نفسه بيكمل عادي، والسرعة الحقيقية بتتحدث.
- أول لمسة (أي `PointerEvent`) بترجّع الحركة فورًا.
- برضه بترجع لما التطبيق يرجع من الخلفية (`ON_RESUME`).
- لما التطبيق في الخلفية، الحركة كلها متوقفة أصلًا.

### 8.7 قائمة «المزيد» (⋮) — قطرة مية زجاجية
- **الفتح:** بتطلع من مكان الزرار نفسه بتأثير قطرة مية.
  - الحجم بيبدأ ×0.12 وبيوصل ×1.035 وبعدين يرجع ×1؛
  - الحواف بتبدأ دايرة (50%) وتنتهي 22dp؛
  - المدة حوالي **0.28 ث**.
- **القفل:** أسرع، حوالي **0.16 ث**، بنفس الطريق بالعكس.
- **الشكل:**
  - خلفية شبه مصمتة: لون الكارت بشفافية 93% في الداكن و95% في الفاتح (الشفافية الأقل كانت بتخلي الكلام اللي ورا يبان ويلخبط القراءة)؛
  - مفيش blur حقيقي للي ورا القائمة في التنفيذ الحالي؛
  - خط لمعة رفيع جوه الحافة من فوق (أبيض 18% داكن / 60% فاتح)؛
  - ظل ناعم.
- **العناصر:**
  1. **تحديد:** يدخل وضع التحديد المتعدد.
  2. **ترتيب حسب:** بيفتح جوه القائمة كبسولات: التاريخ / الحجم / الاسم / النوع.
  3. **عرض:** كبسولات: الكل / فيديو / صوت / ملفات.
  4. فاصل رفيع.
  5. **تصدير نسخة احتياطية.**
  6. **استيراد نسخة احتياطية.**
- اللمس بره القائمة بيقفلها، وزرار الرجوع كمان.

### 8.8 نصوص إضافية للتصور v2
| المفتاح | عربي | English |
|---|---|---|
| `downloads_none_running` | لا توجد تنزيلات جارية | Nothing downloading |
| `downloads_summary` | %1$d قيد التنزيل · %2$d في الانتظار | %1$d downloading · %2$d queued |
| `section_queued` | في الانتظار | Queued |
| `more_select` | تحديد | Select |
| `more_sort_by` | ترتيب حسب | Sort by |
| `more_view` | عرض | Show |
| `backup_export` | تصدير نسخة احتياطية | Export backup |
| `backup_import` | استيراد نسخة احتياطية | Import backup |
| `section_active` | قيد التنزيل | Downloading |
| `filter_files` | ملفات | Files |
| `about_project` | المشروع | Project |

### 8.9 ملاحظات التنفيذ (اتكتشفت من لقطات الشاشة)
- **RTL:** `offset` بيتعكس في العربي، فالعناصر الطايرة بتتحط بـ `absoluteOffset` + `align(AbsoluteAlignment.TopLeft)`، والكلام جوهها بيترسم تحت `LocalLayoutDirection provides Ltr`.
- **قص الكلام:** صندوق النص `requiredWidth(140.dp)` ومتوسّط و`letterSpacing = 0`، عشان الأرقام والأسماء متتقصّش.
- **عنوان «التنزيلات»:** من غير letterSpacing سالب، عشان الكلمة العربي كانت بتتقص.
- **البطارية:** `rememberIdleRest()` + `Modifier.wakeOnTouch(rest)`: بعد 30 ثانية من غير لمس العناصر الطايرة بتقف، وأول لمسة بترجعها. العنصر اللي وقف في النص بيكمّل دورته.

### 8.10 كارت التنزيل الخارجي (المشاركة)
- صفحة واحدة صغيرة (أقصى عرض 460dp)، مش بطول الشاشة.
- الترتيب: الفيديو (صورة صغيرة 112×63 + العنوان سطرين + القناة) ← اسم الملف ← الجودة (الجودات الأساسية + MP3 كبسولات، ومعاها الحجم) ← «خيارات متقدمة».
- كل اللي بعد الجودة مخفي. لما تدوس «خيارات متقدمة» بيظهر تحتها: باقي الجودات، الترجمة، قص جزء، صيغ أكتر.
- تحت: زرار الجدولة والتنزيل زي ما هو.

### 8.11 صفحة «حول» — الترتيب الجديد
1. كارت الهوية: اللوجو، الإصدار، آخر فحص، زرار البحث عن تحديثات.
2. **التحديثات:** الجديد في الإصدار، ابحث تلقائيًا، الإصدارات التجريبية.
3. كارت آخر إصدار (لو فيه تحديث).
4. **محرك التنزيل:** yt-dlp ونسخته، حدّث المحرك.
5. **الخصوصية:** مشاركة تقارير الفشل.
6. **GitHub:** كارت الحساب.
7. **المشروع:** الكود المصدري، أحدث إصدار، الشكر.
