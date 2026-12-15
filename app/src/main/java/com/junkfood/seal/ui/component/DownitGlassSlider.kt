package com.junkfood.seal.ui.component

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Apple-style glass slider knob (from design-v1's DownItSliderThumb,
 * extended): a white round knob with a soft shadow and hairline rim that
 * grows into a clear lens while pressed/dragged, then shrinks back.
 */
@Composable
fun DownitGlassSliderThumb(
    interactionSource: MutableInteractionSource,
    enabled: Boolean = true,
) {
    val pressed by interactionSource.collectIsPressedAsState()
    val dragged by interactionSource.collectIsDraggedAsState()
    val size by animateDpAsState(
        targetValue = if (pressed || dragged) 30.dp else 22.dp,
        label = "glassKnob",
    )
    Box(
        modifier =
            Modifier.size(size)
                .alpha(if (enabled) 1f else 0.5f)
                .shadow(elevation = 4.dp, shape = CircleShape, clip = false)
                .background(
                    if (pressed || dragged) Color.White.copy(alpha = 0.55f) else Color.White,
                    CircleShape,
                )
                .border(
                    1.dp,
                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.18f),
                    CircleShape,
                )
    )
}
