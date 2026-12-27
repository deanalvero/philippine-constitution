package com.lowbottgames.ph.constitution.ui.search

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.SavedStateHandleSaveableApi
import androidx.lifecycle.viewmodel.compose.saveable
import com.lowbottgames.ph.constitution.data.Article
import com.lowbottgames.ph.constitution.data.Constitution
import com.lowbottgames.ph.constitution.data.ContentItem
import com.lowbottgames.ph.constitution.data.RecentSearchesRepository
import com.lowbottgames.ph.constitution.data.paragraphAt
import com.lowbottgames.ph.constitution.search.ConstitutionSearch
import com.lowbottgames.ph.constitution.search.SearchMatcher
import com.lowbottgames.ph.constitution.search.SearchResults
import com.lowbottgames.ph.constitution.search.Snippet
import com.lowbottgames.ph.constitution.search.snippetOf
import com.lowbottgames.ph.constitution.ui.components.ReaderState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn

data class ArticleFilter(val article: Article, val resultCount: Int, val isSelected: Boolean)

data class SearchResult(val item: ContentItem, val snippet: Snippet)

data class SearchUiState(
    val query: String = "",
    val results: List<SearchResult> = emptyList(),
    val matcher: SearchMatcher = SearchMatcher.None,
    val isPartialMatch: Boolean = false,
    val correctedQuery: String? = null,
    val citedParagraph: String? = null,
    val filters: List<ArticleFilter> = emptyList(),
) {
    val isFiltered: Boolean
        get() = filters.any { it.isSelected }

    fun firstMatchingParagraph(itemId: String): Int? {
        val item = results.find { it.item.id == itemId }?.item as? ContentItem.SectionBody
        val section = item?.section ?: return null
        return citedParagraph?.let(section::paragraphAt)
            ?: section.paragraphs.indexOfFirst { matcher.ranges(it).isNotEmpty() }.takeIf { it >= 0 }
    }
}

@OptIn(ExperimentalCoroutinesApi::class, SavedStateHandleSaveableApi::class)
class SearchViewModel(
    constitution: Constitution,
    private val recentSearchesRepository: RecentSearchesRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val search by lazy { ConstitutionSearch(constitution) }

    val query: TextFieldState = savedStateHandle.saveable(
        key = "query",
        saver = TextFieldState.Saver,
        init = { TextFieldState() },
    )

    private var selectedArticleIds: Set<String> by savedStateHandle.saveable(
        key = "articleIds",
        stateSaver = listSaver<Set<String>, String>(save = { it.toList() }, restore = { it.toSet() }),
    ) { mutableStateOf(emptySet()) }

    private val openedItem: MutableState<String?> =
        savedStateHandle.saveable(key = "openedItemId") { mutableStateOf(null) }
    val openedItemId: String?
        get() = openedItem.value

    val reader = ReaderState(constitution)

    val recentSearches: StateFlow<List<String>> = recentSearchesRepository.searches

    val uiState: StateFlow<SearchUiState?> = combine(
        snapshotFlow { query.text.toString() }.mapLatest { search.search(it) },
        snapshotFlow { selectedArticleIds },
        ::createUiState,
    ).flowOn(Dispatchers.Default).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000),
        initialValue = null,
    )

    init {
        openedItemId?.let { reader.open(it) }
    }

    fun onFilterClick(articleId: String) {
        selectedArticleIds = if (articleId in selectedArticleIds) {
            selectedArticleIds - articleId
        } else {
            selectedArticleIds + articleId
        }
    }

    fun onClearFilterClick() {
        selectedArticleIds = emptySet()
    }

    fun onSearch(newQuery: String) {
        query.setTextAndPlaceCursorAtEnd(newQuery)
        onSearchSubmit()
    }

    fun onSearchSubmit() = recentSearchesRepository.add(query.text.toString())

    fun onRecentSearchRemove(recentSearch: String) = recentSearchesRepository.remove(recentSearch)

    fun onRecentSearchesClear() = recentSearchesRepository.clear()

    fun onResultClick(itemId: String) {
        onMatchChange(itemId)
        onSearchSubmit()
    }

    fun onMatchChange(itemId: String) {
        openedItem.value = itemId
        reader.open(itemId, paragraph = uiState.value?.firstMatchingParagraph(itemId))
    }

    private fun createUiState(results: SearchResults, articleIds: Set<String>): SearchUiState {
        val counts = results.items.groupingBy { it.article }.eachCount()
        val articles = search.articles.filter { it in counts || it.id in articleIds }
        return SearchUiState(
            query = results.query,
            results = results.items
                .filter { articleIds.isEmpty() || it.article.id in articleIds }
                .map { SearchResult(it, results.matcher.snippetOf(it.textsFrom(results.citedParagraph))) },
            matcher = results.matcher,
            isPartialMatch = results.isPartialMatch,
            correctedQuery = results.correctedQuery,
            citedParagraph = results.citedParagraph,
            filters = articles.map { article ->
                ArticleFilter(article, counts[article] ?: 0, article.id in articleIds)
            },
        )
    }

    private fun ContentItem.textsFrom(paragraph: String?): List<String> = when (this) {
        is ContentItem.ArticleHeader -> listOf(article.title.orEmpty())
        is ContentItem.GroupHeader -> listOf(label)
        is ContentItem.SectionBody ->
            section.paragraphs.drop(paragraph?.let(section::paragraphAt) ?: 0)
    }
}
