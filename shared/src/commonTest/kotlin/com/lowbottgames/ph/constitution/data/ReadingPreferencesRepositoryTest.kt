package com.lowbottgames.ph.constitution.data

import kotlin.test.Test
import kotlin.test.assertEquals

class ReadingPreferencesRepositoryTest {

    private val store = InMemoryStore()

    private fun savedPreferences() = ReadingPreferencesRepository(store).preferences.value

    @Test
    fun startsWithDefaults() {
        assertEquals(ReadingPreferences(articleTextSize = 14, sectionTextSize = 14), savedPreferences())
    }

    @Test
    fun restoresSizesSavedByTheLegacyApp() {
        store.values["article_text_size_preference"] = 18
        store.values["section_text_size_preference"] = 20

        assertEquals(ReadingPreferences(articleTextSize = 18, sectionTextSize = 20), savedPreferences())
    }

    @Test
    fun persistsChangesWithinRange() {
        val repository = ReadingPreferencesRepository(store)

        repository.update {
            it.copy(
                articleTextSize = 22,
                sectionTextSize = 99,
                theme = ThemeMode.Sepia,
                font = ReadingFont.Serif,
                lineSpacing = LineSpacing.Relaxed,
            )
        }

        val expected = ReadingPreferences(
            articleTextSize = 22,
            sectionTextSize = 36,
            theme = ThemeMode.Sepia,
            font = ReadingFont.Serif,
            lineSpacing = LineSpacing.Relaxed,
        )
        assertEquals(expected, repository.preferences.value)
        assertEquals(expected, savedPreferences())
    }

    @Test
    fun unknownNamesFallBackToDefaults() {
        store.values["theme_preference"] = "Neon"

        assertEquals(ThemeMode.System, savedPreferences().theme)
    }
}
