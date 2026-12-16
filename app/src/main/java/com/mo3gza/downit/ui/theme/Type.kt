@file:OptIn(ExperimentalTextApi::class)

package com.mo3gza.downit.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.sp

/** IBM Plex Sans Arabic (OFL, see docs/IBMPlexSansArabic-OFL.txt): covers Arabic and Latin. */
val PlexArabic =
    FontFamily(
        Font(com.mo3gza.downit.R.font.plex_arabic_regular, FontWeight.Normal),
        Font(com.mo3gza.downit.R.font.plex_arabic_medium, FontWeight.Medium),
        Font(com.mo3gza.downit.R.font.plex_arabic_semibold, FontWeight.SemiBold),
        Font(com.mo3gza.downit.R.font.plex_arabic_bold, FontWeight.Bold),
    )

/** App font, chosen in Appearance: the system font (Kept's default) or IBM Plex Sans Arabic. */
object AppFont {
    const val SYSTEM = 0
    const val PLEX = 1

    var choice by androidx.compose.runtime.mutableIntStateOf(
        runCatching { with(com.mo3gza.downit.util.PreferenceUtil) { com.mo3gza.downit.util.APP_FONT.getInt() } }
            .getOrDefault(SYSTEM)
    )
        private set

    fun set(value: Int) {
        choice = value
        with(com.mo3gza.downit.util.PreferenceUtil) { com.mo3gza.downit.util.APP_FONT.updateInt(value) }
    }

    val family: FontFamily
        get() = if (choice == PLEX) PlexArabic else FontFamily.Default
}

/**
 * Downit type scale = Kept 0.7.9 (docs/KEPT-DESIGN.md §2), on the font the
 * user picked; text direction follows the content.
 */
private fun TextStyle.slot(family: FontFamily, lineBreakParagraph: Boolean = false): TextStyle =
    copy(
        fontFamily = family,
        lineBreak = if (lineBreakParagraph) LineBreak.Paragraph else lineBreak,
        textDirection = TextDirection.Content,
    )

fun downitTypography(family: FontFamily = AppFont.family) =
    Typography().run {
        // Kept 0.7.9 custom slots: headlineSmall 26/36 700 · titleMedium 16/24 600 · bodyLarge 15/24 · bodyMedium 14/22 · labelMedium 12/18 500.
        copy(
            displayLarge = displayLarge.copy(fontSize = 26.sp, lineHeight = 36.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp).slot(family),
            displayMedium = displayMedium.copy(fontSize = 26.sp, lineHeight = 36.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp).slot(family),
            displaySmall = displaySmall.copy(fontSize = 26.sp, lineHeight = 36.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp).slot(family),
            headlineLarge = headlineLarge.copy(fontSize = 26.sp, lineHeight = 36.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp).slot(family),
            headlineMedium = headlineMedium.copy(fontSize = 26.sp, lineHeight = 36.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp).slot(family),
            headlineSmall = headlineSmall.copy(fontSize = 26.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp).slot(family),
            titleLarge = titleLarge.copy(fontSize = 26.sp, lineHeight = 36.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp).slot(family),
            titleMedium = titleMedium.copy(fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp).slot(family),
            titleSmall = titleSmall.copy(fontSize = 15.sp, lineHeight = 24.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.sp).slot(family),
            bodyLarge = bodyLarge.copy(fontSize = 15.sp, lineHeight = 24.sp, fontWeight = FontWeight.Normal, letterSpacing = 0.sp).slot(family, lineBreakParagraph = true),
            bodyMedium = bodyMedium.copy(fontSize = 14.sp, lineHeight = 22.sp, fontWeight = FontWeight.Normal, letterSpacing = 0.sp).slot(family, lineBreakParagraph = true),
            bodySmall = bodySmall.copy(fontSize = 12.sp, lineHeight = 18.sp, fontWeight = FontWeight.Normal, letterSpacing = 0.sp).slot(family, lineBreakParagraph = true),
            labelLarge = labelLarge.copy(fontSize = 14.sp, lineHeight = 22.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.sp).slot(family),
            labelMedium = labelMedium.copy(fontSize = 12.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.sp).slot(family),
            labelSmall = labelSmall.copy(fontSize = 12.sp, lineHeight = 18.sp, fontWeight = FontWeight.Normal, letterSpacing = 0.sp).slot(family),
        )
    }
