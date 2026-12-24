package com.lowbottgames.ph.constitution.data

enum class ThemeMode { System, Light, Dark, Sepia, Black }

enum class ReadingFont { Sans, Serif, Mono }

enum class LineSpacing(val multiplier: Float) {
    Compact(1.25f),
    Normal(1.5f),
    Relaxed(1.8f),
}

data class ReadingPreferences(
    val articleTextSize: Int = DEFAULT_TEXT_SIZE,
    val sectionTextSize: Int = DEFAULT_TEXT_SIZE,
    val theme: ThemeMode = ThemeMode.System,
    val font: ReadingFont = ReadingFont.Sans,
    val lineSpacing: LineSpacing = LineSpacing.Normal,
) {
    companion object {
        const val DEFAULT_TEXT_SIZE = 14
        val TextSizeRange = 10..36
    }
}
