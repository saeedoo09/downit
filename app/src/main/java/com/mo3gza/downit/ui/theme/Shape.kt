package com.mo3gza.downit.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Downit corner scale (from design-v1's documented tokens):
 * tile 11, field 18, group 20, card 24, sheet 30 — mapped onto the
 * Material shape slots. Capsule controls keep their moderate ~9-10dp
 * corners via DownitShapes.
 */
val Shapes =
    Shapes(
        extraSmall = RoundedCornerShape(11.dp),
        small = RoundedCornerShape(18.dp),
        medium = RoundedCornerShape(20.dp),
        large = RoundedCornerShape(24.dp),
        extraLarge = RoundedCornerShape(30.dp),
    )
