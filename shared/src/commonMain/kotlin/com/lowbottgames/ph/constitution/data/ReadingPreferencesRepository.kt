package com.lowbottgames.ph.constitution.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ReadingPreferencesRepository(private val store: KeyValueStore) {

    private val _preferences = MutableStateFlow(read())
    val preferences: StateFlow<ReadingPreferences> = _preferences.asStateFlow()

    fun update(transform: (ReadingPreferences) -> ReadingPreferences) {
        val updated = transform(preferences.value).withValidTextSizes()
        if (updated == preferences.value) return
        _preferences.value = updated
        write(updated)
    }

    private fun read() = ReadingPreferences(
        articleTextSize = store.getInt(ARTICLE_TEXT_SIZE_KEY, ReadingPreferences.DEFAULT_TEXT_SIZE),
        sectionTextSize = store.getInt(SECTION_TEXT_SIZE_KEY, ReadingPreferences.DEFAULT_TEXT_SIZE),
        theme = store.getEnum(THEME_KEY, ThemeMode.System),
        font = store.getEnum(FONT_KEY, ReadingFont.Sans),
        lineSpacing = store.getEnum(LINE_SPACING_KEY, LineSpacing.Normal),
    ).withValidTextSizes()

    private fun write(preferences: ReadingPreferences) {
        store.putInt(ARTICLE_TEXT_SIZE_KEY, preferences.articleTextSize)
        store.putInt(SECTION_TEXT_SIZE_KEY, preferences.sectionTextSize)
        store.putString(THEME_KEY, preferences.theme.name)
        store.putString(FONT_KEY, preferences.font.name)
        store.putString(LINE_SPACING_KEY, preferences.lineSpacing.name)
    }

    private fun ReadingPreferences.withValidTextSizes() = copy(
        articleTextSize = articleTextSize.coerceIn(ReadingPreferences.TextSizeRange),
        sectionTextSize = sectionTextSize.coerceIn(ReadingPreferences.TextSizeRange),
    )

    private companion object {
        const val ARTICLE_TEXT_SIZE_KEY = "article_text_size_preference"
        const val SECTION_TEXT_SIZE_KEY = "section_text_size_preference"
        const val THEME_KEY = "theme_preference"
        const val FONT_KEY = "font_preference"
        const val LINE_SPACING_KEY = "line_spacing_preference"
    }
}
