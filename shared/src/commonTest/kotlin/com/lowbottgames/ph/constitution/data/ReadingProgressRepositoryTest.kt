package com.lowbottgames.ph.constitution.data

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ReadingProgressRepositoryTest {

    private val store = InMemoryStore()

    @Test
    fun hasNoPositionBeforeReading() {
        assertNull(ReadingProgressRepository(store).getPosition())
        assertEquals(emptySet(), ReadingProgressRepository(store).getCollapsedArticleIds())
    }

    @Test
    fun restoresPositionAndCollapsedArticles() {
        val position = ReadingPosition("article-3-section-1", offset = 120)
        ReadingProgressRepository(store).run {
            setPosition(position)
            setCollapsedArticleIds(setOf("article-9"))
        }

        assertEquals(position, ReadingProgressRepository(store).getPosition())
        assertEquals(setOf("article-9"), ReadingProgressRepository(store).getCollapsedArticleIds())
    }

    @Test
    fun ignoresUnreadableValues() {
        store.values["reading_position"] = "{broken"

        assertNull(ReadingProgressRepository(store).getPosition())
    }
}
