package com.lowbottgames.ph.constitution.ui

import com.lowbottgames.ph.constitution.data.CrossReference
import com.lowbottgames.ph.constitution.data.ReadingPosition
import com.lowbottgames.ph.constitution.testConstitution
import com.lowbottgames.ph.constitution.ui.components.ParagraphTarget
import com.lowbottgames.ph.constitution.ui.components.ReaderState
import com.lowbottgames.ph.constitution.ui.components.ReaderTarget
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ReaderStateTest {

    private val reader = ReaderState(testConstitution)

    private fun itemIds() = reader.items.map { it.id }

    @Test
    fun collapsedArticlesKeepOnlyTheirHeading() {
        reader.toggleArticle("article-3")

        assertEquals(
            listOf("preamble", "preamble-text", "article-3", "article-9"),
            itemIds().take(4),
        )
    }

    @Test
    fun togglingTwiceShowsTheArticleAgain() {
        val before = itemIds()

        repeat(2) { reader.toggleArticle("article-3") }

        assertEquals(before, itemIds())
    }

    @Test
    fun collapsingEverythingStaysAtTheCurrentArticle() {
        reader.collapseAll("article-9")

        assertTrue(reader.isEverythingCollapsed)
        assertEquals(listOf("preamble", "article-3", "article-9"), itemIds())
        assertEquals(ReaderTarget("article-9"), reader.target)

        reader.expandAll("article-9")

        assertFalse(reader.isEverythingCollapsed)
        assertEquals(ReaderTarget("article-9"), reader.target)
    }

    @Test
    fun openingASectionExpandsItsArticle() {
        reader.collapseAll("preamble")

        reader.open("article-3-section-2")

        assertEquals("article-3-section-2", reader.itemAt(3).id)
        assertEquals(3, reader.indexOf("article-3-section-2"))
    }

    @Test
    fun paragraphIsFocusedAfterItsSectionIsReached() {
        reader.open("article-3-section-2", paragraph = 1)
        assertEquals(ReaderTarget("article-3-section-2", paragraph = 1), reader.target)
        assertNull(reader.focusedParagraph)

        reader.onTargetReached()
        assertNull(reader.target)
        assertEquals(ParagraphTarget("article-3-section-2", 1), reader.focusedParagraph)

        reader.onParagraphFocused()
        assertNull(reader.focusedParagraph)
    }

    @Test
    fun goingBackReturnsToWhereTheReferenceWas() {
        val reference = CrossReference(0, 0..1, "article-3-section-2", targetParagraph = 1)
        reader.collapseAll("article-9")

        reader.follow(reference, from = ReadingPosition("article-9-b-section-2", offset = 30))

        assertTrue(reader.canGoBack)
        assertEquals(ReaderTarget("article-3-section-2", paragraph = 1), reader.target)

        reader.goBack()

        assertFalse(reader.canGoBack)
        assertEquals(ReaderTarget("article-9-b-section-2", offset = 30), reader.target)
        assertTrue(reader.items.any { it.id == "article-9-b-section-2" })
    }

    @Test
    fun openingAnItemForgetsTheWayBack() {
        val reference = CrossReference(0, 0..1, "article-3-section-2")
        reader.follow(reference, from = ReadingPosition("article-3-section-1"))

        reader.open("article-9")

        assertFalse(reader.canGoBack)
    }

    @Test
    fun unknownItemsAreNotOpened() {
        reader.open("article-99")

        assertNull(reader.target)
    }
}
