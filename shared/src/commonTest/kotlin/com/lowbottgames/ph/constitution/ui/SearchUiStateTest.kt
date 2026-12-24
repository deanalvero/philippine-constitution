package com.lowbottgames.ph.constitution.ui

import com.lowbottgames.ph.constitution.search.ConstitutionSearch
import com.lowbottgames.ph.constitution.search.snippetOf
import com.lowbottgames.ph.constitution.testConstitution
import com.lowbottgames.ph.constitution.ui.search.SearchResult
import com.lowbottgames.ph.constitution.ui.search.SearchUiState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SearchUiStateTest {

    private fun stateFor(query: String): SearchUiState {
        val results = ConstitutionSearch(testConstitution).search(query)
        return SearchUiState(
            results = results.items.map { SearchResult(it, results.matcher.snippetOf(emptyList())) },
            matcher = results.matcher,
        )
    }

    @Test
    fun findsTheParagraphWithTheFirstMatch() {
        assertEquals(1, stateFor("another").firstMatchingParagraph("article-3-section-2"))
        assertEquals(0, stateFor("secure").firstMatchingParagraph("article-3-section-2"))
    }

    @Test
    fun headingsAndUnknownItemsHaveNoMatchingParagraph() {
        assertNull(stateFor("rights").firstMatchingParagraph("article-3"))
        assertNull(stateFor("secure").firstMatchingParagraph("article-3-section-1"))
    }
}
