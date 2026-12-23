package com.lowbottgames.ph.constitution.ui.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.material3.adaptive.navigation.rememberListDetailPaneScaffoldNavigator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lowbottgames.ph.constitution.data.Constitution
import com.lowbottgames.ph.constitution.data.ContentItem
import com.lowbottgames.ph.constitution.data.TextSizes
import com.lowbottgames.ph.constitution.search.SearchResults
import com.lowbottgames.ph.constitution.ui.components.HighlightedText
import com.lowbottgames.ph.constitution.ui.components.ListDetailLayout
import com.lowbottgames.ph.constitution.ui.components.fillAboveKeyboard
import com.lowbottgames.ph.constitution.ui.components.isSinglePane
import com.lowbottgames.ph.constitution.ui.components.readingTextStyle
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import philippineconstitution.shared.generated.resources.Res
import philippineconstitution.shared.generated.resources.action_clear
import philippineconstitution.shared.generated.resources.ic_close
import philippineconstitution.shared.generated.resources.ic_search
import philippineconstitution.shared.generated.resources.search_hint
import philippineconstitution.shared.generated.resources.search_no_results
import philippineconstitution.shared.generated.resources.search_select_result

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun SearchScreen(
    constitution: Constitution,
    textSizes: TextSizes,
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = viewModel {
        SearchViewModel(constitution, createSavedStateHandle())
    },
) {
    val navigator = rememberListDetailPaneScaffoldNavigator<Nothing>()
    val scope = rememberCoroutineScope()
    val results by viewModel.results.collectAsStateWithLifecycle()
    var openedItemId by rememberSaveable { mutableStateOf<String?>(null) }

    ListDetailLayout(
        navigator = navigator,
        modifier = modifier,
        listPane = {
            SearchPane(
                query = viewModel.query,
                results = results,
                textSizes = textSizes,
                openedItemId = openedItemId,
                onResultClick = { item ->
                    openedItemId = item.id
                    scope.launch { navigator.navigateTo(ListDetailPaneScaffoldRole.Detail) }
                },
            )
        },
        detailPane = {
            val itemId = openedItemId
            if (itemId == null) {
                CenteredMessage(stringResource(Res.string.search_select_result))
            } else {
                key(itemId) {
                    ArticlePagerPane(
                        constitution = constitution,
                        itemId = itemId,
                        textSizes = textSizes,
                        showBackButton = navigator.isSinglePane,
                        onBackClick = { scope.launch { navigator.navigateBack() } },
                    )
                }
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SearchPane(
    query: TextFieldState,
    results: SearchResults,
    textSizes: TextSizes,
    openedItemId: String?,
    onResultClick: (ContentItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberSaveable(results.query, saver = LazyListState.Saver) { LazyListState() }

    Scaffold(
        modifier = modifier,
        topBar = {
            SearchField(
                query = query,
                modifier = Modifier
                    .windowInsetsPadding(TopAppBarDefaults.windowInsets)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            )
        },
    ) { innerPadding ->
        if (results.items.isEmpty()) {
            CenteredMessage(
                text = stringResource(Res.string.search_no_results),
                modifier = Modifier.padding(innerPadding),
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillAboveKeyboard(),
                state = listState,
                contentPadding = innerPadding,
            ) {
                items(results.items, key = { it.id }, contentType = { it::class }) { item ->
                    SearchResultItem(
                        item = item,
                        highlight = results.highlight,
                        textSizes = textSizes,
                        selected = item.id == openedItemId,
                        onClick = { onResultClick(item) },
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
private fun SearchField(query: TextFieldState, modifier: Modifier = Modifier) {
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
        onKeyboardAction = { keyboard?.hide() },
        lineLimits = TextFieldLineLimits.SingleLine,
        shape = CircleShape,
        colors = TextFieldDefaults.colors(
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
        ),
    )
}

@Composable
private fun SearchResultItem(
    item: ContentItem,
    highlight: String,
    textSizes: TextSizes,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val style = readingTextStyle(
        if (item is ContentItem.SectionBody) textSizes.section else textSizes.article,
    )

    ListItem(selected = selected, onClick = onClick, modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            HighlightedText(
                text = item.heading,
                phrase = highlight,
                style = style,
                fontWeight = FontWeight.Bold,
            )
            item.body.forEach { HighlightedText(text = it, phrase = highlight, style = style) }
        }
    }
}

private val ContentItem.heading: String
    get() = when (this) {
        is ContentItem.ArticleHeader -> article.label
        is ContentItem.GroupHeader -> article.label
        is ContentItem.SectionBody -> citation
    }

private val ContentItem.body: List<String>
    get() = when (this) {
        is ContentItem.ArticleHeader -> listOfNotNull(article.title)
        is ContentItem.GroupHeader -> listOf(label)
        is ContentItem.SectionBody -> section.paragraphs
    }

@Composable
private fun CenteredMessage(text: String, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Text(
            text = text,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}
