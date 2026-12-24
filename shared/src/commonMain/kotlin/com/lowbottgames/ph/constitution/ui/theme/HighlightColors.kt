package com.lowbottgames.ph.constitution.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.lowbottgames.ph.constitution.data.HighlightColor

fun ColorScheme.highlight(color: HighlightColor): Color {
    val isDark = surface.luminance() < 0.5f
    return when (color) {
        HighlightColor.Yellow -> if (isDark) Color(0xFF5C4B00) else Color(0xFFFFE58A)
        HighlightColor.Green -> if (isDark) Color(0xFF1E5231) else Color(0xFFBDEBC4)
        HighlightColor.Blue -> if (isDark) Color(0xFF174B75) else Color(0xFFBFDFFF)
        HighlightColor.Pink -> if (isDark) Color(0xFF6E2C49) else Color(0xFFFFCCDD)
    }
}
