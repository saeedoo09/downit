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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Downit design tokens = Kept 0.7.9's design language, value for value
 * (docs/KEPT-DESIGN.md): flat blue accent, neutral surfaces, alpha lines,
 * 72/76% glass, 20dp cards, 14dp rows and tiles, 64dp capsule bar.
 */
object DownitColors {
    // Light theme
    val LightBackground = Color(0xFFF2F4F8)
    val LightCard = Color(0xFFFFFFFF)
    val LightLine = Color(0x14000000)
    val LightText = Color(0xFF12161F)
    val LightMuted = Color(0xFF5B6475)
    val LightPrimary = Color(0xFF175DDC)
    val LightOnAccent = Color(0xFFFFFFFF)
    val LightSoft = Color(0x1A175DDC)
    val LightGlass = Color(0xB8FFFFFF)
    val LightGlassBorder = Color(0xE6FFFFFF)
    val LightError = Color(0xFFD93A3A)
    val LightSuccess = Color(0xFF1E8E5A)
    val LightSecondary = Color(0xFF2F8F9D)
    val LightSecondaryContainer = Color(0xFFE3F3F4)
    val LightNavFill = Color(0xF5FFFFFF)
    val LightNavHighlight = Color(0x40FFFFFF)
    val LightNavBorder = Color.White.copy(alpha = 0.95f)

    // Dark theme
    val DarkBackground = Color(0xFF0B0E14)
    val DarkCard = Color(0xFF161B25)
    val DarkLine = Color(0x14FFFFFF)
    val DarkText = Color(0xFFE8ECF4)
    val DarkMuted = Color(0xFF98A2B3)
    val DarkPrimary = Color(0xFF175DDC)
    val DarkOnAccent = Color(0xFFFFFFFF)
    val DarkSoft = Color(0x33175DDC)
    val DarkGlass = Color(0xC21C212C)
    val DarkGlassBorder = Color(0x1FFFFFFF)
    val DarkError = Color(0xFFFF6B6B)
    val DarkSuccess = Color(0xFF5BD69A)
    val DarkSecondary = Color(0xFF6CC3CC)
    val DarkSecondaryContainer = Color(0xFF16292D)
    val DarkNavFill = Color(0xF21C212C)
    val DarkNavHighlight = Color(0x3328303C)
    val DarkNavBorder = Color.White.copy(alpha = 0.30f)

    // Theme-independent aliases (accent in each theme) for fixed-colour uses.
    val Brand = LightPrimary
    val BrandSoft = DarkPrimary
    val BrandStart = Brand
    val BrandEnd = Brand
    val Navy = DarkCard
    val NavyDeep = DarkBackground

    /** Accent for text/icons/fills for the current theme. */
    val Primary: Color
        @Composable @ReadOnlyComposable get() = if (isDownitDark) DarkPrimary else LightPrimary

    /** Kept teal secondary. */
    val Secondary: Color
        @Composable @ReadOnlyComposable get() = if (isDownitDark) DarkSecondary else LightSecondary

    /** Content drawn on top of an accent fill. */
    val OnAccent: Color
        @Composable @ReadOnlyComposable get() = if (isDownitDark) DarkOnAccent else LightOnAccent

    val Success: Color
        @Composable @ReadOnlyComposable get() = if (isDownitDark) DarkSuccess else LightSuccess

    val Soft: Color
        @Composable @ReadOnlyComposable get() = if (isDownitDark) DarkSoft else LightSoft

    // Older names, all pointing at the one flat accent.
    val Blue: Color
        @Composable @ReadOnlyComposable get() = Primary
    val BlueLight: Color
        @Composable @ReadOnlyComposable get() = Primary
    val Violet: Color
        @Composable @ReadOnlyComposable get() = Primary

    /** Flat accent fill (Kept has no gradients). */
    val gradient: Brush
        @Composable @ReadOnlyComposable get() = SolidColor(Primary)

    val gradientDiagonal: Brush
        @Composable @ReadOnlyComposable get() = gradient

    val brandGradient: Brush
        get() = SolidColor(Brand)

    @Composable
    @ReadOnlyComposable
    fun gradientAlpha(alpha: Float): Brush = SolidColor(Primary.copy(alpha = alpha))
}

object DownitShapes {
    /** Kept 0.7.9 KCard / list item card: 20dp on all four corners. */
    val Radius = 20.dp
    /** Kept setting row clip and icon tile: 14dp. */
    val RowRadius = 14.dp
    /** Kept pill button: 16dp. */
    val PillRadius = 16.dp
    val NavRadius = 20.dp
    private val shape = RoundedCornerShape(Radius)

    val capsule = RoundedCornerShape(percent = 50)
    val capsuleSmall = capsule
    val row = RoundedCornerShape(RowRadius)
    val card = shape
    val cardLarge = shape
    val iconTile = RoundedCornerShape(RowRadius)
    val thumb = RoundedCornerShape(RowRadius)
    val pill = RoundedCornerShape(PillRadius)
    /** Kept: full capsule bar (32dp = half of 64) with a 28dp bubble. */
    val navBar = RoundedCornerShape(32.dp)
    val navItem = RoundedCornerShape(28.dp)
    /** Kept icon button: 14dp corners. */
    val iconButton = RoundedCornerShape(RowRadius)
    val sheet = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)

    /** Nested corner: [Radius] minus the padding between the two surfaces. */
    fun inner(padding: Dp) = RoundedCornerShape((Radius - padding).coerceAtLeast(6.dp))
}

/** Kept motion values (docs/KEPT-DESIGN.md §4). */
object KeptMotion {
    const val Fast = 150
    const val Medium = 200
    const val Select = 180
    const val Slow = 300
    const val CardPress = 0.98f
    const val PillPress = 0.97f
}

/** True when the current scheme is the dark one. */
val isDownitDark: Boolean
    @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.background == DownitColors.DarkBackground

/** Kept `line`: black/white at 8%, used for borders and dividers. */
val hairline: Color
    @Composable @ReadOnlyComposable get() = if (isDownitDark) DownitColors.DarkLine else DownitColors.LightLine

/** Kept `glass`: 72% light / 76% dark. */
val glassFill: Color
    @Composable @ReadOnlyComposable get() = if (isDownitDark) DownitColors.DarkGlass else DownitColors.LightGlass

/** Kept `glass border`. */
val glassBorder: Color
    @Composable @ReadOnlyComposable get() = if (isDownitDark) DownitColors.DarkGlassBorder else DownitColors.LightGlassBorder

/** Floating bar spec, straight from Kept 0.7.4: 64dp tall, 32dp capsule, 14/12dp margins, 4dp inner padding, 18dp shadow. */
object NavSpec {
    val Height = 64.dp
    val HorizontalMargin = 14.dp
    val BottomMargin = 12.dp
    val Shadow = 18.dp
    val FullBlur = 3.dp
    val BlurBlur = 10.dp
    val InnerPadding = 4.dp
    val BorderBase = 0.95f
    val BorderBaseDark = 0.30f
}

/** Floating bar fill: 96% white / 95% #1C212C. */
val navFill: Color
    @Composable @ReadOnlyComposable get() = if (isDownitDark) DownitColors.DarkNavFill else DownitColors.LightNavFill

/** Extra highlight layer on the bar: white 25% / #28303C 20%. */
val navHighlight: Color
    @Composable @ReadOnlyComposable get() = if (isDownitDark) DownitColors.DarkNavHighlight else DownitColors.LightNavHighlight

val navBorder: Color
    @Composable @ReadOnlyComposable get() = if (isDownitDark) DownitColors.DarkNavBorder else DownitColors.LightNavBorder

/** Kept translucent glass bar tint (Full / Blur modes): glass colour under the highlight. */
val navGlassFill: Color
    @Composable @ReadOnlyComposable get() = glassFill

/** Sheets: near-opaque bar fill so text stays readable. */
val glassSheetFill: Color
    @Composable @ReadOnlyComposable get() = navFill

val glassRim: Color
    @Composable @ReadOnlyComposable get() = navBorder

val glassLine: Color
    @Composable @ReadOnlyComposable get() = hairline

/** Neutral tile behind icons and inside segmented controls: Kept `line` over the card. */
val rowTint: Color
    @Composable
    @ReadOnlyComposable
    get() = if (isDownitDark) DownitColors.DarkLine.compositeOver(DownitColors.DarkCard)
            else DownitColors.LightLine.compositeOver(DownitColors.LightCard)

/** Kept `accent soft` wash for selected rows and status pills. */
val accentWash: Color
    @Composable @ReadOnlyComposable get() = DownitColors.Soft

/** Card surface: Kept `card`. */
val cardSurface: Color
    @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.surfaceContainer

@Composable
fun Modifier.glassCapsule(shape: RoundedCornerShape = DownitShapes.capsule): Modifier =
    this.clip(shape).background(glassFill).border(1.dp, glassBorder, shape)

/** Kept KCard: 20dp, 1dp `line` border, no shadow. */
@Composable
fun Modifier.downitCard(shape: RoundedCornerShape = DownitShapes.card): Modifier =
    this.clip(shape).background(cardSurface).border(1.dp, hairline, shape)

@Composable
fun Modifier.tintedRow(shape: RoundedCornerShape = DownitShapes.row): Modifier =
    this.clip(shape).background(rowTint)

/** Kept primary button: flat accent capsule. */
@Composable
fun Modifier.gradientBackground(shape: RoundedCornerShape = DownitShapes.capsule): Modifier =
    this.clip(shape).background(DownitColors.Primary)

/** Height reserved at the bottom of top-level screens for the floating nav. */
val FloatingNavReservedHeight: Dp = NavSpec.Height + NavSpec.BottomMargin + 20.dp
