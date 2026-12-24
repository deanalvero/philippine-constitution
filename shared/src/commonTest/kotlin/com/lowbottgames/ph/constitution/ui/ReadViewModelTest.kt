package com.lowbottgames.ph.constitution.ui

import com.lowbottgames.ph.constitution.data.InMemoryStore
import com.lowbottgames.ph.constitution.data.ReadingPosition
import com.lowbottgames.ph.constitution.data.ReadingPreferencesRepository
import com.lowbottgames.ph.constitution.data.ReadingProgressRepository
import com.lowbottgames.ph.constitution.testConstitution
import com.lowbottgames.ph.constitution.ui.read.ReadViewModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ReadViewModelTest {

    private val store = InMemoryStore()

    private fun createViewModel() =
        ReadViewModel(testConstitution, ReadingProgressRepository(store))

    private fun ReadViewModel.itemIds() = uiState.value.items.map { it.id }

    @Test
    fun collapsedArticlesKeepOnlyTheirHeading() {
        createViewModel().onArticleHeadingClick("article-3")

        assertEquals(
            listOf("preamble", "preamble-text", "article-3", "article-9"),
            createViewModel().itemIds().take(4),
        )
    }

    @Test
    fun collapsingEverythingStaysAtTheCurrentArticle() {
        val viewModel = createViewModel()

        viewModel.onCollapseAllClick("article-9")

        assertEquals(listOf("preamble", "article-3", "article-9"), viewModel.itemIds())
        assertEquals("article-9", viewModel.uiState.value.target?.itemId)
    }

    @Test
    fun openingASectionExpandsItsArticle() {
        val viewModel = createViewModel()
        viewModel.onCollapseAllClick("preamble")

        viewModel.open("article-3-section-2", paragraph = 1)

        assertEquals(3, viewModel.uiState.value.indexOf("article-3-section-2"))
        assertEquals(1, viewModel.uiState.value.target?.paragraph?.paragraph)
        viewModel.onTargetReached()
        assertNull(viewModel.uiState.value.target)
    }

    @Test
    fun savedPositionInACollapsedArticleBecomesItsHeading() {
        val viewModel = createViewModel()
        viewModel.onPositionChange(ReadingPosition("article-3-section-2", offset = 40))
        assertEquals(ReadingPosition("article-3-section-2", offset = 40), viewModel.savedPosition)

        viewModel.onArticleHeadingClick("article-3")

        assertEquals(ReadingPosition("article-3"), viewModel.savedPosition)
    }

    @Test
    fun unknownSavedPositionIsIgnored() {
        createViewModel().onPositionChange(ReadingPosition("article-99"))

        assertNull(createViewModel().savedPosition)
    }

    @Test
    fun zoomChangesBothTextSizesTogether() {
        val repository = ReadingPreferencesRepository(store)
        val viewModel = MainViewModel(repository)

        repeat(10) { viewModel.onZoom(1.02f) }
        assertEquals(17, repository.preferences.value.sectionTextSize)
        assertEquals(17, repository.preferences.value.articleTextSize)

        repeat(50) { viewModel.onZoom(0.9f) }
        assertEquals(10, repository.preferences.value.sectionTextSize)

        repeat(50) { viewModel.onZoom(1.1f) }
        assertEquals(36, repository.preferences.value.sectionTextSize)
    }
}
