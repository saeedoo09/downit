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

// Kept roles outside the Material scale. Screens use these by name instead of
// picking their own sizes, so every title, row and button lines up across the app.

/** Sheet and dialog titles, card headings. */
val Typography.sheetTitle: TextStyle
    get() = titleLarge.copy(fontSize = 20.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold)

/** The one big title at the top of a page or sheet. */
val Typography.pageTitle: TextStyle
    get() = titleLarge.copy(fontSize = 22.sp, lineHeight = 30.sp, fontWeight = FontWeight.Bold)

/** The app name with its version (About, Credits, update dialog). */
val Typography.brandTitle: TextStyle
    get() = titleLarge.copy(fontSize = 20.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold)

/** A list row's main line: a download's or a video's title. */
val Typography.rowTitle: TextStyle
    get() = bodyLarge.copy(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold)

/** Plain row text and what is typed in fields. */
val Typography.rowText: TextStyle
    get() = bodyLarge.copy(fontSize = 16.sp, lineHeight = 22.sp)

/** Text on pill buttons and chips. */
val Typography.action: TextStyle
    get() = labelLarge.copy(fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold)

/** Tiny overlays on thumbnails, such as a video's length. */
val Typography.micro: TextStyle
    get() = labelSmall.copy(fontSize = 11.sp, lineHeight = 14.sp, textDirection = TextDirection.Ltr)

/** The live speed on the Downloads hero. */
val Typography.heroNumber: TextStyle
    get() =
        headlineMedium.copy(
            fontSize = 30.sp,
            lineHeight = 36.sp,
            fontWeight = FontWeight.Medium,
            textDirection = TextDirection.Ltr,
            // Every digit the same width: a rolling "1" -> "8" doesn't push its neighbours.
            fontFeatureSettings = "tnum",
        )

/** The headline of an empty screen. */
val Typography.heroTitle: TextStyle
    get() = headlineSmall.copy(fontSize = 34.sp, lineHeight = 42.sp, fontWeight = FontWeight.Bold)
