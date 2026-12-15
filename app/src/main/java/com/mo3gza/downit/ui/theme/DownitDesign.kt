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
 * Palette: white #FFFFFF, brand blue #1A6BFF, soft blue #A9C6FF, and the
 * dark banner tones #0B0E14 / #182242. Nothing outside it is allowed.
 * Brand blue fills buttons/icon (white content on top); soft blue is the
 * accent used for text, icons and washes on the dark theme.
 */
object DownitColors {
    // Brand (theme-independent)
    val Brand = Color(0xFF1A6BFF)
    val BrandSoft = Color(0xFFA9C6FF)
    val BrandStart = Brand
    val BrandEnd = Color(0xFF3D85FF)
    val NavyDeep = Color(0xFF0B0E14)
    val Navy = Color(0xFF182242)

    // Light theme
    val LightBackground = Color(0xFFFFFFFF)
    val LightCard = Color(0xFFF4F6FC)
    val LightLine = Color(0xFFDDE3F3)
    val LightText = Color(0xFF0B0E14)
    val LightMuted = Color(0xFF55608A)
    val LightPrimary = Brand
    val LightSecondary = BrandSoft
    val LightError = Color(0xFFC22F3D)
    val LightSuccess = Color(0xFF1E8E5A)

    // Dark theme
    val DarkBackground = NavyDeep
    val DarkCard = Color(0xFF111729)
    val DarkLine = Color(0xFF232E54)
    val DarkText = Color(0xFFEEF1FA)
    val DarkMuted = Color(0xFF9AA5C8)
    val DarkPrimary = BrandSoft
    val DarkSecondary = Brand
    val DarkError = Color(0xFFFF7A85)
    val DarkSuccess = Color(0xFF5BD69A)

    /** Accent for text/icons for the current theme. */
    val Primary: Color
        @Composable @ReadOnlyComposable get() = if (isDownitDark) DarkPrimary else LightPrimary

    /** Secondary accent for the current theme. */
    val Secondary: Color
        @Composable @ReadOnlyComposable get() = if (isDownitDark) DarkSecondary else LightSecondary

    /** Content drawn on top of the brand-blue fill (always white). */
    val OnAccent: Color
        @Composable @ReadOnlyComposable get() = Color.White

    val Success: Color
        @Composable @ReadOnlyComposable get() = if (isDownitDark) DarkSuccess else LightSuccess

    // Older names, kept so every screen follows the one palette.
    val Blue: Color
        @Composable @ReadOnlyComposable get() = Brand
    val BlueLight: Color
        @Composable @ReadOnlyComposable get() = Primary
    val Violet: Color
        @Composable @ReadOnlyComposable get() = Secondary

    /** The one fill: brand blue, gently shaded 135°. Same on both themes. */
    val gradient: Brush
        @Composable @ReadOnlyComposable get() = Brush.linearGradient(listOf(Brand, BrandEnd))

    val gradientDiagonal: Brush
        @Composable @ReadOnlyComposable get() = gradient

    /** The brand tile fill, the same on both themes. */
    val brandGradient: Brush
        get() = Brush.linearGradient(listOf(Brand, BrandEnd))

    @Composable
    @ReadOnlyComposable
    fun gradientAlpha(alpha: Float): Brush =
        Brush.linearGradient(listOf(Brand.copy(alpha = alpha), BrandEnd.copy(alpha = alpha)))
}

object DownitShapes {
    /** The one corner radius of the whole app (same as the tab bar). */
    val Radius = 32.dp
    private val shape = RoundedCornerShape(Radius)

    val capsule = shape
    val capsuleSmall = shape
    val row = shape
    val card = shape
    val cardLarge = shape
    val iconTile = shape
    val thumb = shape
    val navBar = shape
    val navItem = shape
    val sheet = RoundedCornerShape(topStart = Radius, topEnd = Radius)

    /** Nested corner: [Radius] minus the padding between the two surfaces. */
    fun inner(padding: Dp) = RoundedCornerShape((Radius - padding).coerceAtLeast(8.dp))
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
        if (isDownitDark) Color(0xFF1C212C).copy(alpha = 0.95f)
        else Color.White.copy(alpha = 0.96f)

/** Single place to tune the frosted tab bar. */
object NavGlass {
    const val LightAlpha = 0.30f
    const val DarkAlpha = 0.38f
    val HazeBlur = 28.dp
    val ShaderBlur = 16.dp
    const val Noise = 0.04f
}

/** Fill of the floating tab bar: lighter than [glassFill] so the blurred content shows through. */
val navGlassFill: Color
    @Composable
    @ReadOnlyComposable
    get() =
        if (isDownitDark) Color(0xFF1C212C).copy(alpha = NavGlass.DarkAlpha)
        else Color.White.copy(alpha = NavGlass.LightAlpha)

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
    get() = if (isDownitDark) Color(0xFF182242) else Color(0xFFEBEFFA)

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
            ambientColor = DownitColors.Brand.copy(alpha = 0.06f),
            spotColor = DownitColors.Brand.copy(alpha = 0.08f),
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
            ambientColor = DownitColors.Brand.copy(alpha = 0.25f),
            spotColor = DownitColors.Brand.copy(alpha = 0.30f),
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
