package com.lowbottgames.ph.constitution.data

import com.lowbottgames.ph.constitution.testConstitution
import kotlin.test.Test
import kotlin.test.assertEquals

class ContentItemTest {

    private val items = testConstitution.toContentItems()

    @Test
    fun flattensArticlesInReadingOrder() {
        assertEquals(
            listOf(
                "preamble",
                "preamble-text",
                "article-3",
                "article-3-section-1",
                "article-3-section-2",
                "article-9",
                "article-9-a-section-1-heading",
                "article-9-a-section-1",
                "article-9-b-section-1-heading",
                "article-9-b-section-1",
                "article-9-b-section-2",
            ),
            items.map { it.id },
        )
    }

    @Test
    fun buildsCitations() {
        assertEquals(
            listOf(
                "Preamble",
                "Article III, Section 1",
                "Article III, Section 2",
                "Article IX-A, Section 1",
                "Article IX-B, Section 1",
                "Article IX-B, Section 2",
            ),
            items.filterIsInstance<ContentItem.SectionBody>().map { it.citation },
        )
    }
}
