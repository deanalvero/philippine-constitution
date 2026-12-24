package com.lowbottgames.ph.constitution.data

import com.lowbottgames.ph.constitution.testConstitution
import kotlin.test.Test
import kotlin.test.assertEquals

class QuoteTest {

    private val sections = testConstitution.toContentItems()
        .filterIsInstance<ContentItem.SectionBody>()
        .associateBy { it.id }

    @Test
    fun wholeSectionsCarryTheirCitation() {
        assertEquals(
            "No person shall be deprived without due process of law.\n\n" +
                "— 1987 Philippine Constitution, Article III, Section 1",
            sections.getValue("article-3-section-1").toQuote(),
        )
    }

    @Test
    fun aPassageInOneClauseCitesTheClause() {
        assertEquals(
            "Another paragraph\n\n— 1987 Philippine Constitution, Article III, Section 2(2)",
            listOf(Passage("article-3-section-2", 1, 4, 21)).toQuote(sections),
        )
    }

    @Test
    fun passagesFromSeveralSectionsCiteEachSection() {
        val passages = listOf(
            Passage("article-3-section-1", 0, 0, 9),
            Passage("article-3-section-2", 0, 4, 10),
            Passage("article-3-section-2", 1, 4, 11),
        )

        assertEquals(
            "No person\nThe pe\nAnother\n\n" +
                "— 1987 Philippine Constitution, Article III, Section 1; Article III, Section 2",
            passages.toQuote(sections),
        )
    }

    @Test
    fun passagesOutsideTheTextAreClipped() {
        val section = sections.getValue("article-3-section-1")

        assertEquals("law.", Passage(section.id, 0, 51, 900).textIn(section))
        assertEquals("", Passage(section.id, 7, 0, 5).textIn(section))
    }
}
