package com.junkfood.seal.ui.theme

import android.os.Build
import android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextDirection
import com.google.android.material.color.MaterialColors
import com.junkfood.seal.ui.common.LocalFixedColorRoles
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme

fun Color.applyOpacity(enabled: Boolean): Color {
    return if (enabled) this else this.copy(alpha = 0.62f)
}

@Composable
@ReadOnlyComposable
fun Color.harmonizeWith(other: Color) =
    Color(MaterialColors.harmonize(this.toArgb(), other.toArgb()))

@Composable
@ReadOnlyComposable
fun Color.harmonizeWithPrimary(): Color =
    this.harmonizeWith(other = MaterialTheme.colorScheme.primary)

@Composable
fun SealTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    isHighContrastModeEnabled: Boolean = false,
    content: @Composable () -> Unit,
) {
    val view = LocalView.current

    LaunchedEffect(darkTheme) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (darkTheme) {
                view.windowInsetsController?.setSystemBarsAppearance(
                    0,
                    APPEARANCE_LIGHT_STATUS_BARS,
                )
            } else {
                view.windowInsetsController?.setSystemBarsAppearance(
                    APPEARANCE_LIGHT_STATUS_BARS,
                    APPEARANCE_LIGHT_STATUS_BARS,
                )
            }
        }
    }

    // Downit palette, explicit for every role (no dynamic colour):
    // matte-black dark / blue-tinted near-white light, colour only in
    // accents (blue #4F7CFF -> violet #8B5CF6).
    val downitDark =
        darkColorScheme(
            primary = DownitColors.BlueLight,
            onPrimary = Color.White,
            primaryContainer = Color(0xFF1D2B52),
            onPrimaryContainer = Color(0xFFD6E2FF),
            secondary = Color(0xFFA3A3A3),
            onSecondary = Color(0xFF161616),
            secondaryContainer = Color(0xFF232326),
            onSecondaryContainer = DownitColors.DarkText,
            tertiary = Color(0xFFB79CFF),
            onTertiary = Color(0xFF241047),
            tertiaryContainer = Color(0xFF33215E),
            onTertiaryContainer = Color(0xFFE7DEFF),
            background = DownitColors.DarkBackground,
            onBackground = DownitColors.DarkText,
            surface = DownitColors.DarkBackground,
            onSurface = DownitColors.DarkText,
            surfaceVariant = Color(0xFF1C1C1E),
            onSurfaceVariant = DownitColors.DarkMuted,
            surfaceTint = Color.Transparent,
            inverseSurface = DownitColors.DarkText,
            inverseOnSurface = Color(0xFF161616),
            inversePrimary = DownitColors.Blue,
            error = Color(0xFFFF8A80),
            onError = Color(0xFF3A0A06),
            errorContainer = Color(0xFF4A1712),
            onErrorContainer = Color(0xFFFFDAD4),
            outline = Color(0xFF4A4A4E),
            outlineVariant = Color(0x2BFFFFFF),
            scrim = Color.Black,
            surfaceBright = Color(0xFF232326),
            surfaceDim = DownitColors.DarkBackground,
            surfaceContainerLowest = DownitColors.DarkBackground,
            surfaceContainerLow = Color(0xFF121212),
            surfaceContainer = DownitColors.DarkCard,
            surfaceContainerHigh = Color(0xFF1C1C1E),
            surfaceContainerHighest = Color(0xFF232326),
        )
    val downitLight =
        lightColorScheme(
            primary = DownitColors.Blue,
            onPrimary = Color.White,
            primaryContainer = Color(0xFFDCE7FF),
            onPrimaryContainer = Color(0xFF0B2A6B),
            secondary = DownitColors.LightMuted,
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFE6EDFF),
            onSecondaryContainer = DownitColors.LightText,
            tertiary = DownitColors.Violet,
            onTertiary = Color.White,
            tertiaryContainer = Color(0xFFE9E1FF),
            onTertiaryContainer = Color(0xFF2E1065),
            background = DownitColors.LightBackground,
            onBackground = DownitColors.LightText,
            surface = DownitColors.LightBackground,
            onSurface = DownitColors.LightText,
            surfaceVariant = Color(0xFFE6EDFF),
            onSurfaceVariant = DownitColors.LightMuted,
            surfaceTint = Color.Transparent,
            inverseSurface = DownitColors.LightText,
            inverseOnSurface = Color.White,
            inversePrimary = DownitColors.BlueLight,
            error = Color(0xFFB3261E),
            onError = Color.White,
            errorContainer = Color(0xFFF9DEDC),
            onErrorContainer = Color(0xFF410E0B),
            outline = Color(0xFF8A97AB),
            outlineVariant = Color(0x26101828),
            scrim = Color.Black,
            surfaceBright = Color.White,
            surfaceDim = Color(0xFFDCE6F7),
            surfaceContainerLowest = Color.White,
            surfaceContainerLow = Color(0xFFFAFCFF),
            surfaceContainer = Color.White,
            surfaceContainerHigh = Color(0xFFEEF3FF),
            surfaceContainerHighest = Color(0xFFE6EDFF),
        )
    val colorScheme = if (darkTheme) downitDark else downitLight

    val textStyle =
        LocalTextStyle.current.copy(
            lineBreak = LineBreak.Paragraph,
            textDirection = TextDirection.Content,
        )

    CompositionLocalProvider(
        LocalFixedColorRoles provides
            FixedColorRoles.fromColorSchemes(downitLight, downitDark),
        LocalTextStyle provides textStyle,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = Shapes,
            content = content,
        )
    }
}

@Composable
@Deprecated("Use SealTheme instead", replaceWith = ReplaceWith("SealTheme(content)"))
fun PreviewThemeLight(content: @Composable () -> Unit) {
    SealTheme(darkTheme = false, content = content)
}
