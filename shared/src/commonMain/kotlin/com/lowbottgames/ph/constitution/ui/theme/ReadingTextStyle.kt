package com.lowbottgames.ph.constitution.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.lowbottgames.ph.constitution.data.ReadingFont
import com.lowbottgames.ph.constitution.data.ReadingPreferences

val ReadingFont.fontFamily: FontFamily
    get() = when (this) {
        ReadingFont.Sans -> FontFamily.Default
        ReadingFont.Serif -> FontFamily.Serif
        ReadingFont.Mono -> FontFamily.Monospace
    }

@Composable
fun readingTextStyle(size: Int, preferences: ReadingPreferences): TextStyle =
    MaterialTheme.typography.bodyMedium.copy(
        fontFamily = preferences.font.fontFamily,
        fontSize = size.sp,
        lineHeight = preferences.lineSpacing.multiplier.em,
    )

@Composable
fun articleTextStyle(preferences: ReadingPreferences): TextStyle =
    readingTextStyle(preferences.articleTextSize, preferences)

@Composable
fun sectionTextStyle(preferences: ReadingPreferences): TextStyle =
    readingTextStyle(preferences.sectionTextSize, preferences)
