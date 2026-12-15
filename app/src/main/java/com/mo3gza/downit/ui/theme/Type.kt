@file:OptIn(ExperimentalTextApi::class)

package com.mo3gza.downit.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.sp

/**
 * Downit type scale (from design-v1's documented tokens): one scale on the
 * platform font family only — no bundled font, Arabic renders in the
 * system's Noto Sans Arabic.
 */
private fun TextStyle.slot(lineBreakParagraph: Boolean = false): TextStyle =
    copy(
        fontFamily = FontFamily.Default,
        lineBreak = if (lineBreakParagraph) LineBreak.Paragraph else lineBreak,
        textDirection = TextDirection.Content,
    )

val Typography =
    Typography().run {
        // Kept scale: 26/36 600 · 16/24 500 · 15/24 · 14/22 · 12/18.
        copy(
            displayLarge = displayLarge.copy(fontSize = 26.sp, lineHeight = 36.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp).slot(),
            displayMedium = displayMedium.copy(fontSize = 26.sp, lineHeight = 36.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp).slot(),
            displaySmall = displaySmall.copy(fontSize = 26.sp, lineHeight = 36.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp).slot(),
            headlineLarge = headlineLarge.copy(fontSize = 26.sp, lineHeight = 36.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp).slot(),
            headlineMedium = headlineMedium.copy(fontSize = 26.sp, lineHeight = 36.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp).slot(),
            headlineSmall = headlineSmall.copy(fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.sp).slot(),
            titleLarge = titleLarge.copy(fontSize = 26.sp, lineHeight = 36.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp).slot(),
            titleMedium = titleMedium.copy(fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.sp).slot(),
            titleSmall = titleSmall.copy(fontSize = 15.sp, lineHeight = 24.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.sp).slot(),
            bodyLarge = bodyLarge.copy(fontSize = 15.sp, lineHeight = 24.sp, fontWeight = FontWeight.Normal, letterSpacing = 0.sp).slot(lineBreakParagraph = true),
            bodyMedium = bodyMedium.copy(fontSize = 14.sp, lineHeight = 22.sp, fontWeight = FontWeight.Normal, letterSpacing = 0.sp).slot(lineBreakParagraph = true),
            bodySmall = bodySmall.copy(fontSize = 12.sp, lineHeight = 18.sp, fontWeight = FontWeight.Normal, letterSpacing = 0.sp).slot(lineBreakParagraph = true),
            labelLarge = labelLarge.copy(fontSize = 14.sp, lineHeight = 22.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.sp).slot(),
            labelMedium = labelMedium.copy(fontSize = 12.sp, lineHeight = 18.sp, fontWeight = FontWeight.Normal, letterSpacing = 0.sp).slot(),
            labelSmall = labelSmall.copy(fontSize = 12.sp, lineHeight = 18.sp, fontWeight = FontWeight.Normal, letterSpacing = 0.sp).slot(),
        )
    }
