package com.lowbottgames.ph.constitution

import com.lowbottgames.ph.constitution.data.Article
import com.lowbottgames.ph.constitution.data.ConstitutionRepository
import com.lowbottgames.ph.constitution.data.ContentItem
import com.lowbottgames.ph.constitution.data.toClauses
import com.lowbottgames.ph.constitution.data.toContentItems
import com.lowbottgames.ph.constitution.search.ConstitutionSearch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking

class ConstitutionResourceTest {

    private val constitution = runBlocking { ConstitutionRepository().getConstitution() }

    private fun article(number: Int): Article = constitution.articles.single { it.number == number }

    private fun idsFor(query: String) =
        ConstitutionSearch(constitution).search(query).items.map { it.id }

    @Test
    fun containsThePreambleAndEighteenArticles() {
        assertEquals("Preamble", constitution.articles.first().label)
        assertEquals((1..18).toList(), constitution.articles.mapNotNull { it.number })
    }

    @Test
    fun containsEverySection() {
        val sectionCounts = (1..18).associateWith { number ->
            article(number).groups.sumOf { group -> group.sections.count { it.number != null } }
        }
        assertEquals(
            mapOf(
                1 to 0, 2 to 28, 3 to 22, 4 to 5, 5 to 2, 6 to 32, 7 to 23, 8 to 16, 9 to 31,
                10 to 21, 11 to 18, 12 to 22, 13 to 19, 14 to 19, 15 to 4, 16 to 12, 17 to 4, 18 to 27,
            ),
            sectionCounts,
        )
    }

    @Test
    fun sectionsAreNumberedInOrder() {
        constitution.articles.filter { it.number != 9 }.forEach { article ->
            val numbers = article.groups.flatMap { it.sections }.mapNotNull { it.number }
            assertEquals((1..numbers.size).toList(), numbers, article.label)
        }
        article(9).groups.forEach { group ->
            assertEquals((1..group.sections.size).toList(), group.sections.map { it.number }, group.label)
        }
    }

    @Test
    fun contentIdsAreUnique() {
        val ids = constitution.toContentItems().map { it.id }
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test
    fun rightsOfTheFamilyAreNumberedOneToFour() {
        val section = article(15).groups.single().sections.single { it.number == 3 }
        assertEquals(
            listOf("(1)", "(2)", "(3)", "(4)"),
            section.paragraphs.map { it.take(3) }.filter { it.startsWith("(") },
        )
    }

    @Test
    fun endsWithTheRatificationDate() {
        val section = article(18).groups.last().sections.single()
        assertEquals(listOf("Ratified: February 2, 1987"), section.paragraphs)
    }

    @Test
    fun searchHandlesParenthesesAndCitations() {
        assertTrue(idsFor("(").isNotEmpty())
        assertEquals(listOf("article-3-section-1"), idsFor("Article III Section 1"))
        assertEquals(listOf("article-3-section-1"), idsFor("Art. 3   Sec. 1"))
        assertEquals("article-3-section-1", idsFor("due  process").first())
    }

    @Test
    fun rankedSearchFindsTheExpectedSections() {
        assertEquals("article-5", idsFor("suffrage").first())
        assertEquals("article-3-section-4", idsFor("freedom of speech").first())
        assertEquals("article-2-section-16", idsFor("healthful ecology").first())
        assertEquals("article-3-section-14", idsFor("presumed innocent").first())
    }

    @Test
    fun everyParagraphIsRebuiltFromItsClauses() {
        constitution.toContentItems().filterIsInstance<ContentItem.SectionBody>().forEach { item ->
            val paragraphs = item.section.toClauses().map { clause ->
                listOfNotNull(clause.marker, clause.text).joinToString(" ")
            }
            assertEquals(item.section.paragraphs, paragraphs, item.citation)
        }
    }
}
