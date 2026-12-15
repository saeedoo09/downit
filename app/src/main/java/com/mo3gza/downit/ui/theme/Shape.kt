package com.mo3gza.downit.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes

/** One corner radius everywhere: every Material slot maps to [DownitShapes.Radius]. */
val Shapes =
    Shapes(
        extraSmall = RoundedCornerShape(DownitShapes.Radius),
        small = RoundedCornerShape(DownitShapes.Radius),
        medium = RoundedCornerShape(DownitShapes.Radius),
        large = RoundedCornerShape(DownitShapes.Radius),
        extraLarge = RoundedCornerShape(DownitShapes.Radius),
    )
