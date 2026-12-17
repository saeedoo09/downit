package com.mo3gza.downit.ui.page.downloadv2

import androidx.compose.runtime.setValue
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import com.mo3gza.downit.ui.component.KeptChip
import com.mo3gza.downit.ui.theme.isDownitDark

/**
 * The "more" menu as a water drop: it grows out of the button (×0.12 → ×1.035
 * → ×1 in about 0.28 s, its corners going from a circle to 22dp) and shrinks
 * back into it faster (0.16 s). Glass look: a see-through card, a thin shine
 * along the top edge and a soft shadow. A tap outside or Back closes it.
 *
 * Place it in a Box that fills the page; [top] is where it hangs from.
 */
@Composable
fun DropMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val state = remember { MutableTransitionState(false) }
    state.targetState = expanded
    if (!state.currentState && !state.targetState && state.isIdle) return
    BackHandler(expanded, onDismiss)
    val transition = rememberTransition(state, label = "drop")
    val t by
        transition.animateFloat(
            transitionSpec = {
                if (targetState)
                    keyframes {
                        durationMillis = 280
                        0f at 0
                        1.04f at 190
                        1f at 280
                    }
                else tween(160)
            },
            label = "t",
        ) { if (it) 1f else 0f }
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val dark = isDownitDark
    Box(Modifier.fillMaxSize()) {
        // Catches the tap outside.
        Box(
            Modifier.fillMaxSize()
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onDismiss)
        )
        val scale = 0.12f + 0.88f * t // peak 1.04 → ×1.035
        val corner = lerp(140.dp, 22.dp, t.coerceIn(0f, 1f))
        val shape = RoundedCornerShape(corner)
        val glass = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = if (dark) 0.93f else 0.95f)
        val shine = Color.White.copy(alpha = if (dark) 0.18f else 0.6f)
        Column(
            modifier =
                modifier
                    .align(Alignment.TopEnd)
                    .width(264.dp)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        alpha = t.coerceIn(0f, 1f)
                        transformOrigin = TransformOrigin(if (rtl) 0.08f else 0.92f, 0f)
                    }
                    .shadow(18.dp, shape, ambientColor = Color.Black.copy(alpha = 0.25f), spotColor = Color.Black.copy(alpha = 0.25f))
                    .clip(shape)
                    .background(glass)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), shape)
                    .drawWithContent {
                        drawContent()
                        // The shine: a thin bright line just inside the top edge, fading at the ends.
                        val inset = 18.dp.toPx()
                        drawLine(
                            Brush.horizontalGradient(
                                listOf(Color.Transparent, shine, Color.Transparent),
                                startX = inset,
                                endX = size.width - inset,
                            ),
                            Offset(inset, 1.5.dp.toPx()),
                            Offset(size.width - inset, 1.5.dp.toPx()),
                            strokeWidth = 1.dp.toPx(),
                        )
                    }
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
                    .padding(vertical = 8.dp),
            content = content,
        )
    }
}

/** One line of [DropMenu]: an icon and a label. */
@Composable
fun DropMenuItem(icon: ImageVector, text: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        Text(text, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
    }
}

/**
 * One line of [DropMenu] for a choice (sort by, show): the icon, the title and the current
 * value. A tap opens the options under it as short lines; picking one closes them again.
 */
@Composable
fun <T> DropMenuChips(icon: ImageVector, title: String, options: List<Pair<T, String>>, selected: T, onSelect: (T) -> Unit) {
    var open by androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableStateOf(false) }
    val current = options.firstOrNull { it.first == selected }?.second.orEmpty()
    val turn by androidx.compose.animation.core.animateFloatAsState(if (open) 180f else 0f, label = "chevron")
    Column(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().clickable { open = !open }.padding(horizontal = 18.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            Text(title, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
            androidx.compose.foundation.layout.Spacer(Modifier.weight(1f))
            Text(
                current,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
            )
            Icon(
                com.mo3gza.downit.ui.icon.DownitIcons.ExpandMore,
                null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp).graphicsLayer { rotationZ = turn },
            )
        }
        androidx.compose.animation.AnimatedVisibility(visible = open) {
            Column(Modifier.fillMaxWidth().padding(start = 34.dp, end = 10.dp, bottom = 4.dp)) {
                options.forEach { (value, label) ->
                    val on = value == selected
                    Row(
                        modifier =
                            Modifier.fillMaxWidth()
                                .clip(com.mo3gza.downit.ui.theme.DownitShapes.row)
                                .clickable {
                                    onSelect(value)
                                    open = false
                                }
                                .padding(horizontal = 10.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            label,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (on) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        if (on)
                            Icon(com.mo3gza.downit.ui.icon.DownitIcons.Check, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

/** The thin line between groups in [DropMenu]. */
@Composable
fun DropMenuDivider() {
    Box(
        Modifier.padding(horizontal = 18.dp, vertical = 6.dp)
            .fillMaxWidth()
            .height(1.dp)
            .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
    )
}
