package com.lowbottgames.ph.constitution.search

import com.lowbottgames.ph.constitution.testConstitution
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ConstitutionSearchTest {

    private val search = ConstitutionSearch(testConstitution)

    private fun idsFor(query: String) = search.search(query).items.map { it.id }

    @Test
    fun blankQueryReturnsNothing() {
        assertEquals(emptyList(), idsFor("  "))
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
            "art3 sec1",
            "3.1",
            "III.1",
            "3:1",
        ).forEach { assertEquals(listOf("article-3-section-1"), idsFor(it), it) }
    }

    @Test
    fun citationsSupportLetteredCommissions() {
        listOf(
            "Article IX-B Section 2",
            "Art. IX(B) Sec. 2",
            "Art. 9 B, Sec. 2",
            "Section 2, Article IX-B",
            "9B.2",
            "IX-B.2",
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
        assertEquals(emptyList(), idsFor("3.99"))
    }

    @Test
    fun articleTitlesAndGroupHeadingsAreSearchable() {
        assertEquals(listOf("article-3"), idsFor("bill of rights"))
        assertEquals(
            listOf("article-9-a-section-1-heading", "article-9-a-section-1"),
            idsFor("common provisions"),
        )
    }

    @Test
    fun citationsCanNameAParagraph() {
        listOf(
            "Article 3, Section 2, paragraph 2",
            "Section 2 Article 3 paragraph 2",
            "paragraph (2), Section 2 of Article III",
            "par. 2, sec. 2, art. III",
            "Art. III Sec. 2(2)",
        ).forEach {
            val results = search.search(it)
            assertEquals(listOf("article-3-section-2"), results.items.map { item -> item.id }, it)
            assertEquals("(2)", results.citedParagraph, it)
        }
    }

    @Test
    fun citationsCanUseTheTitleOfAnArticle() {
        assertEquals(listOf("article-3-section-1"), idsFor("bill of rights sec 1"))
        assertEquals(listOf("article-3-section-1"), idsFor("Section 1 of the Bill of Rights"))
        assertEquals(emptyList(), idsFor("unicorn sec 1").filter { it == "article-3" })
    }

    @Test
    fun commonNamesFindTheirSection() {
        assertEquals(listOf("article-3-section-1"), idsFor("due process").take(1))
        assertEquals("article-3-section-2", idsFor("illegal search").first())
    }

    @Test
    fun abbreviationsAreExpanded() {
        assertEquals("article-9-b-section-1-heading", idsFor("csc").first())
        assertEquals(idsFor("\"civil service commission\""), idsFor("CSC"))
    }

    @Test
    fun misspelledWordsAreCorrected() {
        val results = search.search("Comission provisoins")

        assertEquals("commission provisions", results.correctedQuery)
        assertEquals(listOf("article-9-a-section-1"), results.items.map { it.id })
        assertNull(search.search("commission").correctedQuery)
        assertNull(search.search("depriv").correctedQuery)
        assertNull(search.search("\"comission\"").correctedQuery)
    }

    @Test
    fun editDistanceCountsSwappedLettersOnce() {
        assertEquals(0, editDistance("law", "law"))
        assertEquals(1, editDistance("impeachement", "impeachment"))
        assertEquals(1, editDistance("habeus", "habeas"))
        assertEquals(1, editDistance("sufrfage", "suffrage"))
        assertEquals(3, editDistance("", "law"))
    }

    @Test
    fun everyWordMustMatchInAnyOrder() {
        assertEquals(listOf("article-3-section-1"), idsFor("law process deprived"))
        assertFalse(search.search("law process deprived").isPartialMatch)
    }

    @Test
    fun fallsBackToTheClosestMatches() {
        val results = search.search("branches embraces unicorn")

        assertTrue(results.isPartialMatch)
        assertEquals(listOf("article-9-b-section-2"), results.items.map { it.id })
        assertEquals(emptyList(), idsFor("unicorn"))
    }

    @Test
    fun headingsAndPhrasesRankFirst() {
        assertEquals("article-9-b-section-1-heading", idsFor("civil service commission").first())
        assertEquals(
            listOf("article-9-b-section-1-heading", "article-9-b-section-1", "article-9-b-section-2"),
            idsFor("civil service"),
        )
    }

    @Test
    fun quotedPhrasesMatchExactly() {
        assertEquals(listOf("article-3-section-1"), idsFor("\"due process\""))
        assertEquals(emptyList(), idsFor("\"process due\""))
        assertEquals(listOf("article-3-section-1"), idsFor("“due process” law"))
    }

    @Test
    fun singularAndPluralWordsMatchEachOther() {
        assertEquals(idsFor("commission"), idsFor("commissions"))
        assertEquals(listOf("article-3-section-2"), idsFor("paragraphs"))
    }

    @Test
    fun matchesAreHighlighted() {
        val matcher = search.search("due process of law").matcher

        assertEquals(listOf(8..25, 28..30), matcher.ranges("without due process of law. Law"))
        assertEquals(listOf(4..11), search.search("people's").matcher.ranges("The people’s right"))
        assertEquals(listOf(4..4), search.search("(").matcher.ranges("The (a)"))
        assertEquals(emptyList(), SearchMatcher.None.ranges("Law"))
    }
}
