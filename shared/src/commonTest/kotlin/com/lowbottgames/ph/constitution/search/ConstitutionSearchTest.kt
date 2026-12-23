package com.lowbottgames.ph.constitution.search

import com.lowbottgames.ph.constitution.data.toContentItems
import com.lowbottgames.ph.constitution.testConstitution
import kotlin.test.Test
import kotlin.test.assertEquals

class ConstitutionSearchTest {

    private val search = ConstitutionSearch(testConstitution)

    private fun idsFor(query: String) = search.search(query).items.map { it.id }

    @Test
    fun blankQueryReturnsEverything() {
        assertEquals(testConstitution.toContentItems(), search.search("  ").items)
    }

    @Test
    fun specialCharactersAreMatchedLiterally() {
        assertEquals(listOf("article-3-section-2"), idsFor("("))
        assertEquals(listOf("article-3-section-2"), idsFor(")"))
        listOf("[", "*", "\\", "+", "?").forEach { assertEquals(emptyList(), idsFor(it)) }
    }

    @Test
    fun extraWhitespaceIsIgnored() {
        assertEquals(listOf("article-3-section-1"), idsFor("  due   process "))
        assertEquals("due process", search.search("  due   process ").highlight)
    }

    @Test
    fun matchingIgnoresCaseAndQuoteStyle() {
        assertEquals(listOf("article-3-section-1"), idsFor("DUE PROCESS"))
        assertEquals(listOf("article-3-section-2"), idsFor("people's"))
    }

    @Test
    fun citationsFindASingleSection() {
        listOf(
            "Article III Section 1",
            "article iii, section 1",
            "ARTICLE III. Section 1.",
            "Art. 3 Sec. 1",
            "art.3 sec.1",
            "Section 1 of Article III",
            "Sec. 1, Art. III",
            "Art. III § 1",
            "Article III, Section 1(2)",
            "Art. III Sec. 1 (2)(a)",
            "Section 1(2), Article III",
        ).forEach { assertEquals(listOf("article-3-section-1"), idsFor(it), it) }
    }

    @Test
    fun citationsSupportLetteredCommissions() {
        listOf(
            "Article IX-B Section 2",
            "Art. IX(B) Sec. 2",
            "Art. 9 B, Sec. 2",
            "Section 2, Article IX-B",
        ).forEach { assertEquals(listOf("article-9-b-section-2"), idsFor(it), it) }
        assertEquals(
            listOf("article-9-a-section-1", "article-9-b-section-1"),
            idsFor("Article IX Section 1"),
        )
    }

    @Test
    fun articleCitationReturnsTheWholeArticle() {
        assertEquals(
            listOf("article-3", "article-3-section-1", "article-3-section-2"),
            idsFor("Article III"),
        )
    }

    @Test
    fun unknownCitationReturnsNothing() {
        assertEquals(emptyList(), idsFor("Article III Section 99"))
    }

    @Test
    fun articleTitlesAndGroupHeadingsAreSearchable() {
        assertEquals(listOf("article-3"), idsFor("bill of rights"))
        assertEquals(listOf("article-9-a-section-1-heading"), idsFor("common provisions"))
    }

    @Test
    fun highlightRangesCoverEveryMatch() {
        assertEquals(listOf(0..2, 8..10), highlightRanges("Law and law", "law"))
        assertEquals(listOf(4..11), highlightRanges("The people’s right", "people's"))
        assertEquals(emptyList(), highlightRanges("Law", ""))
    }
}
