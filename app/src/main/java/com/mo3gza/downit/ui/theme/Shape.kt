package com.mo3gza.downit.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/** Kept: 12dp for cards and controls, 18dp for floating/large surfaces. */
val Shapes =
    Shapes(
        extraSmall = RoundedCornerShape(8.dp),
        small = RoundedCornerShape(DownitShapes.Radius),
        medium = RoundedCornerShape(DownitShapes.Radius),
        large = RoundedCornerShape(DownitShapes.NavRadius),
        extraLarge = RoundedCornerShape(DownitShapes.NavRadius),
    )
