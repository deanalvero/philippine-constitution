package com.lowbottgames.ph.constitution.data

import kotlin.test.Test
import kotlin.test.assertEquals

class TextSizeRepositoryTest {

    private val store = object : KeyValueStore {
        val values = mutableMapOf<String, Int>()

        override fun getInt(key: String, defaultValue: Int): Int = values[key] ?: defaultValue

        override fun putInt(key: String, value: Int) {
            values[key] = value
        }
    }

    @Test
    fun startsWithDefaults() {
        assertEquals(TextSizes(article = 14, section = 14), TextSizeRepository(store).textSizes.value)
    }

    @Test
    fun restoresSizesSavedByTheLegacyApp() {
        store.values["article_text_size_preference"] = 18
        store.values["section_text_size_preference"] = 20

        assertEquals(TextSizes(article = 18, section = 20), TextSizeRepository(store).textSizes.value)
    }

    @Test
    fun persistsChangesWithinRange() {
        val repository = TextSizeRepository(store)

        repository.setArticleTextSize(22)
        repository.setSectionTextSize(99)

        assertEquals(TextSizes(article = 22, section = 24), repository.textSizes.value)
        assertEquals(TextSizes(article = 22, section = 24), TextSizeRepository(store).textSizes.value)
    }
}
