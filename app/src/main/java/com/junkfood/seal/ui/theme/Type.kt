@file:OptIn(ExperimentalTextApi::class)

package com.junkfood.seal.ui.theme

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
        copy(
            displayLarge = displayLarge.copy(fontSize = 36.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.6).sp).slot(),
            displayMedium = displayMedium.copy(fontSize = 32.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp).slot(),
            displaySmall = displaySmall.copy(fontSize = 30.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp).slot(),
            headlineLarge = headlineLarge.copy(fontSize = 28.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.4).sp).slot(),
            headlineMedium = headlineMedium.copy(fontSize = 24.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.3).sp).slot(),
            headlineSmall = headlineSmall.copy(fontSize = 20.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.2).sp).slot(),
            titleLarge = titleLarge.copy(fontSize = 24.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.3).sp).slot(),
            titleMedium = titleMedium.copy(fontSize = 17.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.1).sp).slot(),
            titleSmall = titleSmall.copy(fontSize = 15.sp, fontWeight = FontWeight.SemiBold).slot(),
            bodyLarge = bodyLarge.copy(fontSize = 16.sp, fontWeight = FontWeight.Normal, lineHeight = 23.sp).slot(lineBreakParagraph = true),
            bodyMedium = bodyMedium.copy(fontSize = 14.sp, fontWeight = FontWeight.Normal, lineHeight = 20.sp).slot(lineBreakParagraph = true),
            bodySmall = bodySmall.copy(fontSize = 13.sp, fontWeight = FontWeight.Normal, lineHeight = 18.sp).slot(lineBreakParagraph = true),
            labelLarge = labelLarge.copy(fontSize = 13.5.sp, fontWeight = FontWeight.Medium).slot(),
            labelMedium = labelMedium.copy(fontSize = 12.sp, fontWeight = FontWeight.Medium).slot(),
            labelSmall = labelSmall.copy(fontSize = 11.5.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.4.sp).slot(),
        )
    }
