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
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextDirection
import com.google.android.material.color.MaterialColors
import com.mo3gza.downit.ui.common.LocalFixedColorRoles
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme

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
    // Kept palette, value for value (see DownitColors).
    val downitDark =
        darkColorScheme(
            primary = DownitColors.DarkPrimary,
            onPrimary = DownitColors.DarkOnAccent,
            primaryContainer = DownitColors.DarkSoft.compositeOver(DownitColors.DarkCard),
            onPrimaryContainer = DownitColors.DarkPrimary,
            secondary = DownitColors.DarkSecondary,
            onSecondary = DownitColors.DarkBackground,
            secondaryContainer = DownitColors.DarkSecondaryContainer,
            onSecondaryContainer = DownitColors.DarkText,
            tertiary = DownitColors.DarkPrimary,
            onTertiary = DownitColors.DarkOnAccent,
            tertiaryContainer = DownitColors.DarkSoft.compositeOver(DownitColors.DarkCard),
            onTertiaryContainer = DownitColors.DarkPrimary,
            background = DownitColors.DarkBackground,
            onBackground = DownitColors.DarkText,
            surface = DownitColors.DarkBackground,
            onSurface = DownitColors.DarkText,
            surfaceVariant = DownitColors.DarkCard,
            onSurfaceVariant = DownitColors.DarkMuted,
            surfaceTint = Color.Transparent,
            inverseSurface = DownitColors.DarkText,
            inverseOnSurface = DownitColors.DarkBackground,
            inversePrimary = DownitColors.LightPrimary,
            error = DownitColors.DarkError,
            onError = DownitColors.DarkBackground,
            errorContainer = DownitColors.DarkError.copy(alpha = 0.14f).compositeOver(DownitColors.DarkCard),
            onErrorContainer = DownitColors.DarkError,
            outline = DownitColors.DarkMuted,
            outlineVariant = DownitColors.DarkLine,
            scrim = Color.Black,
            surfaceBright = DownitColors.DarkCard,
            surfaceDim = DownitColors.DarkBackground,
            surfaceContainerLowest = DownitColors.DarkBackground,
            surfaceContainerLow = DownitColors.DarkCard,
            surfaceContainer = DownitColors.DarkCard,
            surfaceContainerHigh = DownitColors.DarkLine.compositeOver(DownitColors.DarkCard),
            surfaceContainerHighest = DownitColors.DarkSoft.compositeOver(DownitColors.DarkCard),
        )
    val downitLight =
        lightColorScheme(
            primary = DownitColors.LightPrimary,
            onPrimary = DownitColors.LightOnAccent,
            primaryContainer = DownitColors.LightSoft.compositeOver(DownitColors.LightCard),
            onPrimaryContainer = DownitColors.LightPrimary,
            secondary = DownitColors.LightSecondary,
            onSecondary = Color.White,
            secondaryContainer = DownitColors.LightSecondaryContainer,
            onSecondaryContainer = DownitColors.LightText,
            tertiary = DownitColors.LightPrimary,
            onTertiary = DownitColors.LightOnAccent,
            tertiaryContainer = DownitColors.LightSoft.compositeOver(DownitColors.LightCard),
            onTertiaryContainer = DownitColors.LightPrimary,
            background = DownitColors.LightBackground,
            onBackground = DownitColors.LightText,
            surface = DownitColors.LightBackground,
            onSurface = DownitColors.LightText,
            surfaceVariant = DownitColors.LightCard,
            onSurfaceVariant = DownitColors.LightMuted,
            surfaceTint = Color.Transparent,
            inverseSurface = DownitColors.LightText,
            inverseOnSurface = Color.White,
            inversePrimary = DownitColors.DarkPrimary,
            error = DownitColors.LightError,
            onError = Color.White,
            errorContainer = DownitColors.LightError.copy(alpha = 0.14f).compositeOver(DownitColors.LightCard),
            onErrorContainer = DownitColors.LightError,
            outline = DownitColors.LightMuted,
            outlineVariant = DownitColors.LightLine,
            scrim = Color.Black,
            surfaceBright = DownitColors.LightCard,
            surfaceDim = DownitColors.LightBackground,
            surfaceContainerLowest = DownitColors.LightCard,
            surfaceContainerLow = DownitColors.LightCard,
            surfaceContainer = DownitColors.LightCard,
            surfaceContainerHigh = DownitColors.LightLine.compositeOver(DownitColors.LightCard),
            surfaceContainerHighest = DownitColors.LightSoft.compositeOver(DownitColors.LightCard),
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
            typography = androidx.compose.runtime.remember(AppFont.choice) { downitTypography() },
            shapes = Shapes,
        ) {
            // Text without a colour of its own is readable on any page, also outside a Surface.
            androidx.compose.runtime.CompositionLocalProvider(
                androidx.compose.material3.LocalContentColor provides colorScheme.onSurface,
                content = content,
            )
        }
    }
}

@Composable
@Deprecated("Use DownitTheme instead", replaceWith = ReplaceWith("DownitTheme(content)"))
fun PreviewThemeLight(content: @Composable () -> Unit) {
    DownitTheme(darkTheme = false, content = content)
}
