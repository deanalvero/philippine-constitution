package com.lowbottgames.ph.constitution.ui.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lowbottgames.ph.constitution.data.Constitution
import com.lowbottgames.ph.constitution.data.ContentItem
import com.lowbottgames.ph.constitution.data.ReadingPreferences
import com.lowbottgames.ph.constitution.data.RecentSearchesRepository
import com.lowbottgames.ph.constitution.search.SearchMatcher
import com.lowbottgames.ph.constitution.ui.components.CenteredMessage
import com.lowbottgames.ph.constitution.ui.components.ListDetailLayout
import com.lowbottgames.ph.constitution.ui.components.MatchedText
import com.lowbottgames.ph.constitution.ui.components.ReaderPane
import com.lowbottgames.ph.constitution.ui.components.ReaderTargetEffect
import com.lowbottgames.ph.constitution.ui.components.fillAboveKeyboard
import com.lowbottgames.ph.constitution.ui.components.isSinglePane
import com.lowbottgames.ph.constitution.ui.components.rememberListDetailNavigator
import com.lowbottgames.ph.constitution.ui.study.StudyState
import com.lowbottgames.ph.constitution.ui.theme.sectionTextStyle
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import philippineconstitution.shared.generated.resources.Res
import philippineconstitution.shared.generated.resources.action_clear
import philippineconstitution.shared.generated.resources.filter_count
import philippineconstitution.shared.generated.resources.ic_close
import philippineconstitution.shared.generated.resources.ic_history
import philippineconstitution.shared.generated.resources.ic_search
import philippineconstitution.shared.generated.resources.search_clear_filter
import philippineconstitution.shared.generated.resources.search_corrected
import philippineconstitution.shared.generated.resources.search_empty
import philippineconstitution.shared.generated.resources.search_hint
import philippineconstitution.shared.generated.resources.search_no_results
import philippineconstitution.shared.generated.resources.search_partial_match
import philippineconstitution.shared.generated.resources.search_recent
import philippineconstitution.shared.generated.resources.search_recent_clear
import philippineconstitution.shared.generated.resources.search_recent_remove
import philippineconstitution.shared.generated.resources.search_result_count
import philippineconstitution.shared.generated.resources.search_select_result

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun SearchScreen(
    constitution: Constitution,
    recentSearchesRepository: RecentSearchesRepository,
    preferences: ReadingPreferences,
    study: StudyState,
    onZoom: (Float) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = viewModel {
        SearchViewModel(constitution, recentSearchesRepository, createSavedStateHandle())
    },
) {
    val reader = viewModel.reader
    val readerListState = rememberLazyListState()
    val navigator = rememberListDetailNavigator()
    val scope = rememberCoroutineScope()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val recentSearches by viewModel.recentSearches.collectAsStateWithLifecycle()

    ReaderTargetEffect(reader, readerListState)

    ListDetailLayout(
        navigator = navigator,
        modifier = modifier,
        listPane = {
            SearchPane(
                query = viewModel.query,
                uiState = uiState,
                recentSearches = recentSearches,
                preferences = preferences,
                openedItemId = viewModel.openedItemId,
                onSearch = viewModel::onSearch,
                onSearchSubmit = viewModel::onSearchSubmit,
                onRecentSearchRemove = viewModel::onRecentSearchRemove,
                onRecentSearchesClear = viewModel::onRecentSearchesClear,
                onFilterClick = viewModel::onFilterClick,
                onClearFilterClick = viewModel::onClearFilterClick,
                onResultClick = { item ->
                    viewModel.onResultClick(item.id)
                    scope.launch { navigator.navigateTo(ListDetailPaneScaffoldRole.Detail) }
                },
            )
        },
        detailPane = {
            val itemId = viewModel.openedItemId
            if (itemId == null) {
                CenteredMessage(stringResource(Res.string.search_select_result))
            } else {
                ReaderPane(
                    reader = reader,
                    listState = readerListState,
                    preferences = preferences,
                    study = study,
                    showBackButton = navigator.isSinglePane,
                    onBackClick = { scope.launch { navigator.navigateBack() } },
                    onZoom = onZoom,
                    matcher = uiState?.matcher ?: SearchMatcher.None,
                    bottomBar = {
                        MatchNavigator(
                            itemId = itemId,
                            matchIds = uiState?.results.orEmpty().map { it.item.id },
                            onMatchChange = viewModel::onMatchChange,
                        )
                    },
                )
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SearchPane(
    query: TextFieldState,
    uiState: SearchUiState?,
    recentSearches: List<String>,
    preferences: ReadingPreferences,
    openedItemId: String?,
    onSearch: (String) -> Unit,
    onSearchSubmit: () -> Unit,
    onRecentSearchRemove: (String) -> Unit,
    onRecentSearchesClear: () -> Unit,
    onFilterClick: (String) -> Unit,
    onClearFilterClick: () -> Unit,
    onResultClick: (ContentItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            SearchField(
                query = query,
                onSubmit = onSearchSubmit,
                modifier = Modifier
                    .windowInsetsPadding(TopAppBarDefaults.windowInsets)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            )
        },
    ) { innerPadding ->
        val contentModifier = Modifier.fillAboveKeyboard()
        when {
            uiState == null -> Unit
            uiState.query.isBlank() && recentSearches.isEmpty() -> CenteredMessage(
                text = stringResource(Res.string.search_empty),
                modifier = contentModifier.padding(innerPadding),
            )
            uiState.query.isBlank() -> RecentSearches(
                searches = recentSearches,
                contentPadding = innerPadding,
                onSearchClick = onSearch,
                onRemoveClick = onRecentSearchRemove,
                onClearClick = onRecentSearchesClear,
                modifier = contentModifier,
            )
            else -> SearchResultList(
                uiState = uiState,
                preferences = preferences,
                openedItemId = openedItemId,
                contentPadding = innerPadding,
                onFilterClick = onFilterClick,
                onClearFilterClick = onClearFilterClick,
                onResultClick = onResultClick,
                modifier = contentModifier,
            )
        }
    }
}

@Composable
private fun SearchField(
    query: TextFieldState,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val keyboard = LocalSoftwareKeyboardController.current

    TextField(
        state = query,
        modifier = modifier,
        placeholder = {
            Text(
                text = stringResource(Res.string.search_hint),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        leadingIcon = { Icon(painterResource(Res.drawable.ic_search), contentDescription = null) },
        trailingIcon = {
            if (query.text.isNotEmpty()) {
                IconButton(onClick = { query.clearText() }) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_close),
                        contentDescription = stringResource(Res.string.action_clear),
                    )
                }
            }
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        onKeyboardAction = {
            onSubmit()
            keyboard?.hide()
        },
        lineLimits = TextFieldLineLimits.SingleLine,
        shape = CircleShape,
        colors = TextFieldDefaults.colors(
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
        ),
    )
}

@Composable
private fun RecentSearches(
    searches: List<String>,
    contentPadding: PaddingValues,
    onSearchClick: (String) -> Unit,
    onRemoveClick: (String) -> Unit,
    onClearClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(modifier = modifier, contentPadding = contentPadding) {
        item(key = "header") {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(Res.string.search_recent),
                    modifier = Modifier.weight(1f).semantics { heading() },
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.titleSmall,
                )
                TextButton(onClick = onClearClick) {
                    Text(stringResource(Res.string.search_recent_clear))
                }
            }
        }
        items(searches, key = { "search-$it" }) { search ->
            ListItem(
                onClick = { onSearchClick(search) },
                modifier = Modifier.animateItem(),
                leadingContent = {
                    Icon(painterResource(Res.drawable.ic_history), contentDescription = null)
                },
                trailingContent = {
                    IconButton(onClick = { onRemoveClick(search) }) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_close),
                            contentDescription = stringResource(Res.string.search_recent_remove, search),
                        )
                    }
                },
            ) {
                Text(text = search, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun SearchResultList(
    uiState: SearchUiState,
    preferences: ReadingPreferences,
    openedItemId: String?,
    contentPadding: PaddingValues,
    onFilterClick: (String) -> Unit,
    onClearFilterClick: () -> Unit,
    onResultClick: (ContentItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberSaveable(uiState.query, saver = LazyListState.Saver) { LazyListState() }

    Column(modifier = modifier.padding(contentPadding)) {
        if (uiState.filters.isNotEmpty()) {
            ArticleFilters(filters = uiState.filters, onFilterClick = onFilterClick)
        }
        if (uiState.results.isEmpty()) {
            NoResults(isFiltered = uiState.isFiltered, onClearFilterClick = onClearFilterClick)
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize(), state = listState) {
                item(key = "count") {
                    ResultCount(
                        count = uiState.results.size,
                        isPartialMatch = uiState.isPartialMatch,
                        correctedQuery = uiState.correctedQuery,
                    )
                }
                items(
                    items = uiState.results,
                    key = { it.item.id },
                    contentType = { "result" },
                ) { result ->
                    SearchResultItem(
                        result = result,
                        uiState = uiState,
                        preferences = preferences,
                        selected = result.item.id == openedItemId,
                        onClick = { onResultClick(result.item) },
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
private fun ArticleFilters(
    filters: List<ArticleFilter>,
    onFilterClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(filters, key = { it.article.id }) { filter ->
            FilterChip(
                selected = filter.isSelected,
                onClick = { onFilterClick(filter.article.id) },
                label = {
                    Text(
                        stringResource(
                            Res.string.filter_count,
                            filter.article.label,
                            filter.resultCount,
                        ),
                    )
                },
            )
        }
    }
}

@Composable
private fun ResultCount(
    count: Int,
    isPartialMatch: Boolean,
    correctedQuery: String?,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
    ) {
        Text(
            text = pluralStringResource(Res.plurals.search_result_count, count, count),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelLarge,
        )
        correctedQuery?.let {
            Text(
                text = stringResource(Res.string.search_corrected, it),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
            )
        }
        if (isPartialMatch) {
            Text(
                text = stringResource(Res.string.search_partial_match),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun NoResults(
    isFiltered: Boolean,
    onClearFilterClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(Res.string.search_no_results),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyLarge,
        )
        if (isFiltered) {
            TextButton(onClick = onClearFilterClick) {
                Text(stringResource(Res.string.search_clear_filter))
            }
        }
    }
}

@Composable
private fun SearchResultItem(
    result: SearchResult,
    uiState: SearchUiState,
    preferences: ReadingPreferences,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val style = sectionTextStyle(preferences)
    val heading = result.item.heading

    ListItem(selected = selected, onClick = onClick, modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            MatchedText(
                text = heading,
                matches = uiState.matcher.ranges(heading),
                style = style,
                fontWeight = FontWeight.Bold,
            )
            if (result.snippet.text.isNotEmpty()) {
                MatchedText(
                    text = result.snippet.text,
                    matches = result.snippet.matches,
                    style = style,
                )
            }
        }
    }
}

private val ContentItem.heading: String
    get() = when (this) {
        is ContentItem.ArticleHeader, is ContentItem.GroupHeader -> article.label
        is ContentItem.SectionBody -> citation
    }
