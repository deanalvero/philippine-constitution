package com.lowbottgames.ph.constitution.data

import kotlin.test.Test
import kotlin.test.assertEquals

class CrossReferencesTest {

    private fun referencesIn(text: String): List<Pair<String, CrossReference>> {
        val article = testArticle("article-4", "Article IV", section("article-4-section-1", 1, text))
        val items = listOf(
            testArticle(
                "article-3",
                "Article III",
                section("article-3-section-1", 1, "First."),
                section("article-3-section-2", 2, "(1) One.", "(2) Two."),
            ),
            article,
        ).flatMap { it.toContentItems() }.filterIsInstance<ContentItem.SectionBody>()

        return CrossReferences(items).findIn(items.last())
            .map { text.substring(it.range) to it }
    }

    private fun section(id: String, number: Int, vararg paragraphs: String) =
        Section(id, number, paragraphs.toList())

    private fun testArticle(id: String, label: String, vararg sections: Section) =
        Article(id = id, label = label, groups = listOf(SectionGroup(sections = sections.toList())))

    @Test
    fun findsSectionsOfOtherArticles() {
        val (text, reference) =
            referencesIn("As in paragraph (2), Section 2 of Article III of this Constitution.").single()

        assertEquals("paragraph (2), Section 2 of Article III", text)
        assertEquals("article-3-section-2", reference.sectionId)
        assertEquals(1, reference.targetParagraph)
    }

    @Test
    fun findsSectionsOfTheSameArticle() {
        assertEquals(
            listOf("Section 1 hereof", "Section 1 of this Article"),
            referencesIn("Under Section 1 hereof or Section 1 of this Article.").map { it.first },
        )
    }

    @Test
    fun ignoresSectionsThatDoNotExist() {
        assertEquals(emptyList(), referencesIn("Under Section 9 hereof, Section 7, or Article III."))
        assertEquals(emptyList(), referencesIn("Under the preceding section."))
    }
}
