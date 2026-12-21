package com.mo3gza.downit.ui.component

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.zIndex
import com.mo3gza.downit.R
import kotlinx.coroutines.launch

/** [ids] after the dragged one trades places with a neighbour, and what is left of the drag. */
internal data class DragStep(val ids: List<String>, val offset: Float)

/**
 * The dragged row passes a neighbour once it is over half of it. [offset] is how far the row is
 * from its place in [ids]; [step] is a row's height with the gap under it.
 */
internal fun dragStep(ids: List<String>, dragged: String, offset: Float, step: (String) -> Float): DragStep {
    val list = ids.toMutableList()
    var left = offset
    while (true) {
        val i = list.indexOf(dragged)
        val down = left > 0
        val other = list.getOrNull(if (down) i + 1 else i - 1) ?: break
        val h = step(other)
        if (h <= 0f || kotlin.math.abs(left) <= h / 2) break
        list.removeAt(i)
        list.add(if (down) i + 1 else i - 1, dragged)
        left += if (down) -h else h
    }
    return DragStep(list, left)
}

/**
 * A column whose rows change places by dragging their handle. [row] puts the given modifier on
 * the handle; screen readers get "move up" and "move down" on it. [onMove] gets the row and the
 * one it now sits before (null = last), once, when the finger lifts.
 */
@Composable
fun <T> ReorderColumn(
    items: List<T>,
    id: (T) -> String,
    spacing: Dp,
    onMove: (T, T?) -> Unit,
    onStep: () -> Unit = {},
    row: @Composable (item: T, handle: Modifier) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val gap = with(LocalDensity.current) { spacing.toPx() }
    val heights = remember { mutableMapOf<String, Int>() }
    val slides = remember { mutableMapOf<String, Animatable<Float, *>>() }
    var dragged by remember { mutableStateOf<String?>(null) }
    var offset by remember { mutableFloatStateOf(0f) }
    // The order under the finger; the real one changes only on release.
    var draft by remember { mutableStateOf<List<String>?>(null) }

    val byId = items.associateBy(id)
    val shown = draft?.let { d -> d.filter { it in byId } + byId.keys.filter { it !in d } } ?: byId.keys.toList()
    val current by rememberUpdatedState(shown)
    val latest by rememberUpdatedState(byId)
    val move by rememberUpdatedState(onMove)
    val tick by rememberUpdatedState(onStep)
    val slideSpec = motionSpring<Float>(0.85f, 500f)
    val upLabel = stringResource(R.string.queue_up)
    val downLabel = stringResource(R.string.queue_down)

    fun drop() {
        val moved = dragged
        val after = moved?.let { m -> current.getOrNull(current.indexOf(m) + 1) }
        val changed = draft != null
        dragged = null
        offset = 0f
        latest[moved]?.let { if (changed) move(it, after?.let(latest::get)) }
        draft = null
    }

    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(spacing)) {
        shown.forEach { k ->
            val item = byId.getValue(k)
            key(k) {
                val slide = slides.getOrPut(k) { Animatable(0f) }
                val handle =
                    Modifier.pointerInput(k) {
                            detectVerticalDragGestures(
                                onDragStart = {
                                    dragged = k
                                    offset = 0f
                                    tick()
                                },
                                onDragEnd = ::drop,
                                onDragCancel = ::drop,
                            ) { change, dy ->
                                change.consume()
                                val before = current
                                if (k !in before) return@detectVerticalDragGestures
                                val next = dragStep(before, k, offset + dy) { (heights[it] ?: 0) + gap }
                                offset = next.offset
                                if (next.ids != before) {
                                    draft = next.ids
                                    tick()
                                    // The rows it passed slide into their new places.
                                    before.forEachIndexed { i, other ->
                                        val shift = i - next.ids.indexOf(other)
                                        if (other != k && shift != 0)
                                            slides[other]?.let { a ->
                                                scope.launch {
                                                    a.snapTo(shift * ((heights[k] ?: 0) + gap))
                                                    a.animateTo(0f, slideSpec)
                                                }
                                            }
                                    }
                                }
                            }
                        }
                        .semantics {
                            val i = shown.indexOf(k)
                            customActions =
                                listOfNotNull(
                                    if (i > 0)
                                        CustomAccessibilityAction(upLabel) {
                                            onMove(item, byId[shown[i - 1]])
                                            true
                                        }
                                    else null,
                                    if (i < shown.lastIndex)
                                        CustomAccessibilityAction(downLabel) {
                                            onMove(item, shown.getOrNull(i + 2)?.let(byId::get))
                                            true
                                        }
                                    else null,
                                )
                        }
                Box(
                    Modifier.zIndex(if (dragged == k) 1f else 0f)
                        .onSizeChanged { heights[k] = it.height }
                        .graphicsLayer {
                            val held = dragged == k
                            translationY = if (held) offset else slide.value
                            if (held) {
                                scaleX = 1.02f
                                scaleY = 1.02f
                            }
                        }
                ) {
                    row(item, handle)
                }
            }
        }
    }
}
