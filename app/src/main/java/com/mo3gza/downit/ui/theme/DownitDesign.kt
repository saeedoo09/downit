package com.mo3gza.downit.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Downit design tokens — one identity and one colour direction everywhere.
 *
 * Matte-black dark (#0D0D0D) and a faintly teal near-white light (#F4F7F9).
 * Colour lives only in accents, always as the same 135° teal -> blue
 * gradient: #00727F -> #2457D6 on light, #4FE0CF -> #6AA8FF on dark.
 * Body text contrast is at least 4.5:1 in both themes.
 */
object DownitColors {
    // Brand (theme-independent): the app icon tile and brand marks.
    val BrandStart = Color(0xFF00727F)
    val BrandEnd = Color(0xFF2457D6)

    // Light theme
    val LightBackground = Color(0xFFF4F7F9)
    val LightCard = Color(0xFFFFFFFF)
    val LightLine = Color(0xFFE3E9ED)
    val LightText = Color(0xFF0F1B22)
    val LightMuted = Color(0xFF52636E)
    val LightPrimary = Color(0xFF00727F)
    val LightSecondary = Color(0xFF2457D6)
    val LightError = Color(0xFFC22F3D)
    val LightSuccess = Color(0xFF1E8E5A)

    // Dark theme
    val DarkBackground = Color(0xFF0D0D0D)
    val DarkCard = Color(0xFF161616)
    val DarkLine = Color(0xFF262626)
    val DarkText = Color(0xFFEDEDED)
    val DarkMuted = Color(0xFFA3A3A3)
    val DarkPrimary = Color(0xFF4FE0CF)
    val DarkSecondary = Color(0xFF6AA8FF)
    val DarkError = Color(0xFFFF7A85)
    val DarkSuccess = Color(0xFF5BD69A)

    /** Accent start colour for the current theme. */
    val Primary: Color
        @Composable @ReadOnlyComposable get() = if (isDownitDark) DarkPrimary else LightPrimary

    /** Accent end colour for the current theme. */
    val Secondary: Color
        @Composable @ReadOnlyComposable get() = if (isDownitDark) DarkSecondary else LightSecondary

    /** Text and icons drawn on top of the accent gradient. */
    val OnAccent: Color
        @Composable @ReadOnlyComposable get() = if (isDownitDark) DarkBackground else Color.White

    val Success: Color
        @Composable @ReadOnlyComposable get() = if (isDownitDark) DarkSuccess else LightSuccess

    // Older names, kept so every screen follows the one palette.
    val Blue: Color
        @Composable @ReadOnlyComposable get() = Primary
    val BlueLight: Color
        @Composable @ReadOnlyComposable get() = Primary
    val Violet: Color
        @Composable @ReadOnlyComposable get() = Secondary

    /** The one accent gradient, 135° (top-start to bottom-end). */
    val gradient: Brush
        @Composable @ReadOnlyComposable get() = Brush.linearGradient(listOf(Primary, Secondary))

    val gradientDiagonal: Brush
        @Composable @ReadOnlyComposable get() = gradient

    /** The brand tile gradient, the same on both themes. */
    val brandGradient: Brush
        get() = Brush.linearGradient(listOf(BrandStart, BrandEnd))

    @Composable
    @ReadOnlyComposable
    fun gradientAlpha(alpha: Float): Brush =
        Brush.linearGradient(listOf(Primary.copy(alpha = alpha), Secondary.copy(alpha = alpha)))
}

object DownitShapes {
    val capsule = RoundedCornerShape(26.dp)
    val capsuleSmall = RoundedCornerShape(19.dp)
    val row = RoundedCornerShape(16.dp)
    val card = RoundedCornerShape(20.dp)
    val cardLarge = RoundedCornerShape(24.dp)
    val iconTile = RoundedCornerShape(11.dp)
    val thumb = RoundedCornerShape(14.dp)
    val navBar = RoundedCornerShape(24.dp)
    val navItem = RoundedCornerShape(18.dp)
    val sheet = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
}

/** True when the current scheme is the matte-black dark one. */
val isDownitDark: Boolean
    @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.background == DownitColors.DarkBackground

/** Hairline used by cards, rows and thumbnails. */
val hairline: Color
    @Composable @ReadOnlyComposable get() = if (isDownitDark) DownitColors.DarkLine else DownitColors.LightLine

/** Glass tint for the floating tab bar (24dp blur behind it on Android 12+). */
val glassFill: Color
    @Composable
    @ReadOnlyComposable
    get() =
        if (isDownitDark) DownitColors.DarkCard.copy(alpha = 0.66f)
        else Color.White.copy(alpha = 0.62f)

/** Glass tint for sheets (32dp blur). */
val glassSheetFill: Color
    @Composable
    @ReadOnlyComposable
    get() =
        if (isDownitDark) DownitColors.DarkCard.copy(alpha = 0.80f)
        else Color.White.copy(alpha = 0.84f)

/** Bright rim along the top edge of glass. */
val glassRim: Color
    @Composable
    @ReadOnlyComposable
    get() = if (isDownitDark) Color.White.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.85f)

/** Outer hairline of glass. */
val glassLine: Color
    @Composable
    @ReadOnlyComposable
    get() = if (isDownitDark) Color.White.copy(alpha = 0.06f) else DownitColors.LightText.copy(alpha = 0.08f)

/** Neutral tile behind icons and inside segmented controls. */
val rowTint: Color
    @Composable
    @ReadOnlyComposable
    get() = if (isDownitDark) Color(0xFF1F1F1F) else Color(0xFFEEF3F6)

/** Soft accent wash for selected rows and status pills. */
val accentWash: Color
    @Composable @ReadOnlyComposable get() = DownitColors.Primary.copy(alpha = if (isDownitDark) 0.14f else 0.10f)

/** Card surface: #161616 dark, white light. */
val cardSurface: Color
    @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.surfaceContainer

@Composable
fun Modifier.glassCapsule(shape: RoundedCornerShape = DownitShapes.capsule): Modifier =
    this.clip(shape).background(glassFill).border(1.dp, glassLine, shape)

/** Card: hairline border, and on light a very soft lift. */
@Composable
fun Modifier.downitCard(shape: RoundedCornerShape = DownitShapes.card): Modifier {
    val lifted =
        if (isDownitDark) this
        else this.shadow(
            elevation = 6.dp,
            shape = shape,
            ambientColor = DownitColors.LightText.copy(alpha = 0.05f),
            spotColor = DownitColors.LightText.copy(alpha = 0.06f),
        )
    return lifted.clip(shape).background(cardSurface).border(1.dp, hairline, shape)
}

@Composable
fun Modifier.tintedRow(shape: RoundedCornerShape = DownitShapes.row): Modifier =
    this.clip(shape).background(rowTint)

/** Primary button fill: the gradient, with a coloured soft shadow. */
@Composable
fun Modifier.gradientBackground(shape: RoundedCornerShape = DownitShapes.capsule): Modifier =
    this.shadow(
            elevation = if (isDownitDark) 0.dp else 10.dp,
            shape = shape,
            ambientColor = DownitColors.LightPrimary.copy(alpha = 0.25f),
            spotColor = DownitColors.LightPrimary.copy(alpha = 0.30f),
        )
        .clip(shape)
        .background(DownitColors.gradient)
        .border(
            1.dp,
            Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.30f), Color.Transparent)),
            shape,
        )

/** Height reserved at the bottom of top-level screens for the floating nav. */
val FloatingNavReservedHeight: Dp = 104.dp
