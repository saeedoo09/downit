package com.junkfood.seal.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Downit design tokens — the single visual language for every screen,
 * dialog and sheet (from the approved mockup):
 * matte-black dark / blue-tinted near-white light, colour only in accents
 * as a blue -> violet gradient, soft-glass capsules at one degree,
 * moderate corners, borderless tinted rows, large-radius cards.
 */
object DownitColors {
    val Blue = Color(0xFF4F7CFF)
    val Violet = Color(0xFF8B5CF6)
    val BlueLight = Color(0xFF6B93FF)
    val Success = Color(0xFF22C55E)
    val DarkBackground = Color(0xFF0D0D0D)
    val DarkCard = Color(0xFF161616)
    val DarkText = Color(0xFFEDEDED)
    val DarkMuted = Color(0xFFA3A3A3)
    val LightBackground = Color(0xFFF4F7FF)
    val LightText = Color(0xFF101828)
    val LightMuted = Color(0xFF5B6B82)

    val gradient: Brush
        get() = Brush.horizontalGradient(listOf(Blue, Violet))

    val gradientDiagonal: Brush
        get() = Brush.linearGradient(listOf(Blue, Violet))

    fun gradientAlpha(alpha: Float): Brush =
        Brush.horizontalGradient(listOf(Blue.copy(alpha = alpha), Violet.copy(alpha = alpha)))
}

object DownitShapes {
    val capsule = RoundedCornerShape(10.dp)
    val capsuleSmall = RoundedCornerShape(9.dp)
    val row = RoundedCornerShape(16.dp)
    val card = RoundedCornerShape(22.dp)
    val cardLarge = RoundedCornerShape(28.dp)
    val iconTile = RoundedCornerShape(11.dp)
    val navBar = RoundedCornerShape(24.dp)
    val navItem = RoundedCornerShape(18.dp)
}

/** True when the current scheme is the matte-black dark one. */
val isDownitDark: Boolean
    @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.background == DownitColors.DarkBackground

/** Soft-glass capsule fill at the one approved degree. */
val glassFill: Color
    @Composable
    @ReadOnlyComposable
    get() =
        if (isDownitDark) Color.White.copy(alpha = 0.06f)
        else DownitColors.LightText.copy(alpha = 0.04f)

/** Soft-glass capsule hairline at the one approved degree. */
val glassLine: Color
    @Composable
    @ReadOnlyComposable
    get() =
        if (isDownitDark) Color.White.copy(alpha = 0.17f)
        else DownitColors.LightText.copy(alpha = 0.15f)

/** Tinted row surface (rows are areas, not capsules: no outline). */
val rowTint: Color
    @Composable
    @ReadOnlyComposable
    get() =
        if (isDownitDark) Color.White.copy(alpha = 0.05f)
        else DownitColors.LightText.copy(alpha = 0.035f)

/** Card surface: #161616 dark, white light. */
val cardSurface: Color
    @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.surfaceContainer

@Composable
fun Modifier.glassCapsule(shape: RoundedCornerShape = DownitShapes.capsule): Modifier =
    this.clip(shape).background(glassFill).border(1.dp, glassLine, shape)

@Composable
fun Modifier.downitCard(shape: RoundedCornerShape = DownitShapes.card): Modifier =
    this.clip(shape)
        .background(cardSurface)
        .border(
            1.dp,
            if (isDownitDark) Color.White.copy(alpha = 0.07f)
            else DownitColors.LightText.copy(alpha = 0.07f),
            shape,
        )

@Composable
fun Modifier.tintedRow(shape: RoundedCornerShape = DownitShapes.row): Modifier =
    this.clip(shape).background(rowTint)

@Composable
fun Modifier.gradientBackground(shape: RoundedCornerShape = DownitShapes.capsule): Modifier =
    this.clip(shape).background(DownitColors.gradient)

/** Height reserved at the bottom of top-level screens for the floating nav. */
val FloatingNavReservedHeight: Dp = 104.dp
