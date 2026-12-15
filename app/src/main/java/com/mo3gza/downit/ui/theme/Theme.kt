package com.mo3gza.downit.ui.theme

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
import com.mo3gza.downit.ui.common.LocalFixedColorRoles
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
fun DownitTheme(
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
    // matte-black dark / faintly teal near-white light; colour only in
    // accents, as one teal -> blue direction.
    val downitDark =
        darkColorScheme(
            primary = DownitColors.DarkPrimary,
            onPrimary = DownitColors.DarkBackground,
            primaryContainer = Color(0xFF0F3A3A),
            onPrimaryContainer = Color(0xFFC8FFF6),
            secondary = DownitColors.DarkMuted,
            onSecondary = DownitColors.DarkCard,
            secondaryContainer = Color(0xFF1F1F1F),
            onSecondaryContainer = DownitColors.DarkText,
            tertiary = DownitColors.DarkSecondary,
            onTertiary = DownitColors.DarkBackground,
            tertiaryContainer = Color(0xFF15294A),
            onTertiaryContainer = Color(0xFFD9E6FF),
            background = DownitColors.DarkBackground,
            onBackground = DownitColors.DarkText,
            surface = DownitColors.DarkBackground,
            onSurface = DownitColors.DarkText,
            surfaceVariant = Color(0xFF1F1F1F),
            onSurfaceVariant = DownitColors.DarkMuted,
            surfaceTint = Color.Transparent,
            inverseSurface = DownitColors.DarkText,
            inverseOnSurface = DownitColors.DarkCard,
            inversePrimary = DownitColors.LightPrimary,
            error = DownitColors.DarkError,
            onError = Color(0xFF3A0A0E),
            errorContainer = Color(0xFF4A1519),
            onErrorContainer = Color(0xFFFFD9DC),
            outline = Color(0xFF4A4A4A),
            outlineVariant = DownitColors.DarkLine,
            scrim = Color.Black,
            surfaceBright = Color(0xFF242424),
            surfaceDim = DownitColors.DarkBackground,
            surfaceContainerLowest = DownitColors.DarkBackground,
            surfaceContainerLow = Color(0xFF121212),
            surfaceContainer = DownitColors.DarkCard,
            surfaceContainerHigh = Color(0xFF1C1C1C),
            surfaceContainerHighest = Color(0xFF242424),
        )
    val downitLight =
        lightColorScheme(
            primary = DownitColors.LightPrimary,
            onPrimary = Color.White,
            primaryContainer = Color(0xFFD3EEF0),
            onPrimaryContainer = Color(0xFF00363C),
            secondary = DownitColors.LightMuted,
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFEEF3F6),
            onSecondaryContainer = DownitColors.LightText,
            tertiary = DownitColors.LightSecondary,
            onTertiary = Color.White,
            tertiaryContainer = Color(0xFFDCE5FB),
            onTertiaryContainer = Color(0xFF0B2560),
            background = DownitColors.LightBackground,
            onBackground = DownitColors.LightText,
            surface = DownitColors.LightBackground,
            onSurface = DownitColors.LightText,
            surfaceVariant = Color(0xFFEEF3F6),
            onSurfaceVariant = DownitColors.LightMuted,
            surfaceTint = Color.Transparent,
            inverseSurface = DownitColors.LightText,
            inverseOnSurface = Color.White,
            inversePrimary = DownitColors.DarkPrimary,
            error = DownitColors.LightError,
            onError = Color.White,
            errorContainer = Color(0xFFFBE0E2),
            onErrorContainer = Color(0xFF4A0A12),
            outline = Color(0xFF8A9AA4),
            outlineVariant = DownitColors.LightLine,
            scrim = Color.Black,
            surfaceBright = Color.White,
            surfaceDim = Color(0xFFDDE5EA),
            surfaceContainerLowest = Color.White,
            surfaceContainerLow = Color(0xFFFAFCFD),
            surfaceContainer = DownitColors.LightCard,
            surfaceContainerHigh = Color(0xFFEEF3F6),
            surfaceContainerHighest = Color(0xFFE3E9ED),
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
@Deprecated("Use DownitTheme instead", replaceWith = ReplaceWith("DownitTheme(content)"))
fun PreviewThemeLight(content: @Composable () -> Unit) {
    DownitTheme(darkTheme = false, content = content)
}
