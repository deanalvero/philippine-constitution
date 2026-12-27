package com.lowbottgames.ph.constitution.data

import kotlin.test.Test
import kotlin.test.assertEquals

class StudyRepositoryTest {

    private val store = InMemoryStore()
    private val repository = StudyRepository(store)

    private fun passage(start: Int, end: Int, paragraph: Int = 0) =
        Passage("article-3-section-1", paragraph, start, end)

    private fun highlight(range: IntRange, color: HighlightColor = HighlightColor.Yellow) =
        repository.addHighlights(listOf(Highlight(passage(range.first, range.last), color)))

    private fun highlights() = repository.annotations.value.highlights
        .map { Triple(it.passage.start, it.passage.end, it.color) }
        .sortedBy { it.first }

    @Test
    fun savesBookmarksNotesAndHighlights() {
        repository.setBookmarked("article-3-section-1", bookmarked = true)
        repository.setNote("article-3-section-1", "  Remember “this” ñ 🇵🇭 ")
        highlight(0..9, HighlightColor.Pink)

        val saved = StudyRepository(store).annotations.value
        assertEquals(repository.annotations.value, saved)
        assertEquals(setOf("article-3-section-1"), saved.bookmarks)
        assertEquals("Remember “this” ñ 🇵🇭", saved.notes["article-3-section-1"])
    }

    @Test
    fun removesBookmarksAndBlankNotes() {
        repository.setBookmarked("article-3-section-1", bookmarked = true)
        repository.setNote("article-3-section-1", "Note")

        repository.setBookmarked("article-3-section-1", bookmarked = false)
        repository.setNote("article-3-section-1", " ")

        assertEquals(Annotations(), StudyRepository(store).annotations.value)
    }

    @Test
    fun restoringANoteKeepsANewerOne() {
        repository.setNote("article-3-section-1", "New")
        repository.restoreNote("article-3-section-1", "Old")
        repository.restoreNote("article-3-section-2", "Old")

        assertEquals(
            mapOf("article-3-section-1" to "New", "article-3-section-2" to "Old"),
            repository.annotations.value.notes,
        )
    }

    @Test
    fun restoringAHighlightKeepsANewerOne() {
        highlight(0..10, HighlightColor.Green)

        repository.restoreHighlight(Highlight(passage(5, 20), HighlightColor.Pink))
        repository.restoreHighlight(Highlight(passage(20, 30), HighlightColor.Blue))

        assertEquals(
            listOf(Triple(0, 10, HighlightColor.Green), Triple(20, 30, HighlightColor.Blue)),
            highlights(),
        )
    }

    @Test
    fun overlappingHighlightsOfOneColorAreMerged() {
        highlight(0..10)
        highlight(20..30)
        highlight(5..25)

        assertEquals(listOf(Triple(0, 30, HighlightColor.Yellow)), highlights())
    }

    @Test
    fun aNewColorReplacesOnlyTheSelectedPart() {
        highlight(0..30)
        highlight(10..20, HighlightColor.Blue)

        assertEquals(
            listOf(
                Triple(0, 10, HighlightColor.Yellow),
                Triple(10, 20, HighlightColor.Blue),
                Triple(20, 30, HighlightColor.Yellow),
            ),
            highlights(),
        )
    }

    @Test
    fun removesOnlyHighlightsTouchedByThePassage() {
        highlight(0..10)
        highlight(20..30)
        repository.addHighlights(listOf(Highlight(passage(0, 10, paragraph = 1))))

        repository.removeHighlights(listOf(passage(8, 12)))

        assertEquals(
            listOf(passage(20, 30), passage(0, 10, paragraph = 1)),
            repository.annotations.value.highlights.map { it.passage },
        )
    }
}
