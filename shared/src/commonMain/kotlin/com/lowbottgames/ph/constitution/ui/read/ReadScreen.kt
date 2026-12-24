package com.lowbottgames.ph.constitution.ui.read

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lowbottgames.ph.constitution.data.Article
import com.lowbottgames.ph.constitution.data.Constitution
import com.lowbottgames.ph.constitution.data.ContentItem
import com.lowbottgames.ph.constitution.data.ReadingPosition
import com.lowbottgames.ph.constitution.data.ReadingPreferences
import com.lowbottgames.ph.constitution.ui.components.BackButton
import com.lowbottgames.ph.constitution.ui.components.CollapsibleArticleHeading
import com.lowbottgames.ph.constitution.ui.components.ContentList
import com.lowbottgames.ph.constitution.ui.components.FastScroller
import com.lowbottgames.ph.constitution.ui.components.FastScrollerWidth
import com.lowbottgames.ph.constitution.ui.components.ListDetailLayout
import com.lowbottgames.ph.constitution.ui.components.isSinglePane
import com.lowbottgames.ph.constitution.ui.components.rememberListDetailNavigator
import com.lowbottgames.ph.constitution.ui.study.StudyState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import philippineconstitution.shared.generated.resources.Res
import philippineconstitution.shared.generated.resources.app_name
import philippineconstitution.shared.generated.resources.article_collapse_all
import philippineconstitution.shared.generated.resources.article_expand_all
import philippineconstitution.shared.generated.resources.ic_unfold_less
import philippineconstitution.shared.generated.resources.ic_unfold_more

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun ReadScreen(
    constitution: Constitution,
    viewModel: ReadViewModel,
    preferences: ReadingPreferences,
    study: StudyState,
    onZoom: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val initialPosition = remember(viewModel) { viewModel.savedPosition }
    val navigator = rememberListDetailNavigator(startsAtDetail = initialPosition != null)
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = initialPosition?.let { uiState.indexOf(it.itemId) } ?: 0,
        initialFirstVisibleItemScrollOffset = initialPosition?.offset ?: 0,
    )
    val items by rememberUpdatedState(uiState.items)
    val currentItem by remember(listState) {
        derivedStateOf { items[listState.firstVisibleItemIndex.coerceAtMost(items.lastIndex)] }
    }
    var paragraphTarget by remember { mutableStateOf(uiState.target?.paragraph) }

    LaunchedEffect(uiState.target) {
        val target = uiState.target ?: return@LaunchedEffect
        paragraphTarget = target.paragraph
        listState.requestScrollToItem(uiState.indexOf(target.itemId))
        scope.launch { navigator.navigateTo(ListDetailPaneScaffoldRole.Detail) }
        viewModel.onTargetReached()
    }

    SavePositionEffect(listState, { currentItem }, viewModel::onPositionChange)

    ListDetailLayout(
        navigator = navigator,
        modifier = modifier,
        listPane = {
            ArticleListPane(
                articles = constitution.articles,
                currentArticleId = currentItem.article.id,
                onArticleClick = { viewModel.open(it.id) },
            )
        },
        detailPane = {
            ReaderPane(
                currentItem = currentItem,
                listState = listState,
                isEverythingCollapsed = uiState.items.size == constitution.articles.size,
                showBackButton = navigator.isSinglePane,
                onBackClick = { scope.launch { navigator.navigateBack() } },
                onCollapseAllClick = { viewModel.onCollapseAllClick(currentItem.article.id) },
                onExpandAllClick = { viewModel.onExpandAllClick(currentItem.article.id) },
            ) {
                ContentList(
                    items = uiState.items,
                    preferences = preferences,
                    study = study,
                    state = listState,
                    onZoom = onZoom,
                    contentPadding = PaddingValues(
                        start = 8.dp,
                        top = 8.dp,
                        end = FastScrollerWidth,
                        bottom = 96.dp,
                    ),
                    target = paragraphTarget,
                    articleHeading = { article, headingModifier ->
                        CollapsibleArticleHeading(
                            article = article,
                            preferences = preferences,
                            isCollapsed = article.id in uiState.collapsedArticleIds,
                            onClick = { viewModel.onArticleHeadingClick(article.id) },
                            modifier = headingModifier,
                        )
                    },
                )
            }
        },
    )
}

@Composable
private fun SavePositionEffect(
    listState: LazyListState,
    currentItem: () -> ContentItem,
    onPositionChange: (ReadingPosition) -> Unit,
) {
    val currentOnPositionChange by rememberUpdatedState(onPositionChange)
    val currentPosition = {
        ReadingPosition(currentItem().id, listState.firstVisibleItemScrollOffset)
    }
    val initialPosition = remember(listState) { currentPosition() }

    LaunchedEffect(listState) {
        snapshotFlow(currentPosition).drop(1).collectLatest { position ->
            delay(SAVE_DELAY_MILLIS)
            currentOnPositionChange(position)
        }
    }
    LifecycleStartEffect(listState) {
        onStopOrDispose {
            val position = currentPosition()
            if (position != initialPosition) currentOnPositionChange(position)
        }
    }
}

private const val SAVE_DELAY_MILLIS = 500L

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ArticleListPane(
    articles: List<Article>,
    currentArticleId: String,
    onArticleClick: (Article) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.app_name)) },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { innerPadding ->
        LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = innerPadding) {
            items(articles, key = { it.id }) { article ->
                ListItem(
                    selected = article.id == currentArticleId,
                    onClick = { onArticleClick(article) },
                    supportingContent = article.title?.let { title -> { Text(title) } },
                ) {
                    Text(article.label)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReaderPane(
    currentItem: ContentItem,
    listState: LazyListState,
    isEverythingCollapsed: Boolean,
    showBackButton: Boolean,
    onBackClick: () -> Unit,
    onCollapseAllClick: () -> Unit,
    onExpandAllClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val article = currentItem.article

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text(article.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                subtitle = {
                    article.title?.let {
                        Text(it, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                },
                navigationIcon = { if (showBackButton) BackButton(onClick = onBackClick) },
                actions = {
                    CollapseAllButton(
                        isEverythingCollapsed = isEverythingCollapsed,
                        onClick = if (isEverythingCollapsed) onExpandAllClick else onCollapseAllClick,
                    )
                },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            content()
            FastScroller(
                state = listState,
                label = when (currentItem) {
                    is ContentItem.SectionBody -> currentItem.citation
                    else -> article.label
                },
                modifier = Modifier.align(Alignment.CenterEnd),
            )
        }
    }
}

@Composable
private fun CollapseAllButton(
    isEverythingCollapsed: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    IconButton(onClick = onClick, modifier = modifier) {
        if (isEverythingCollapsed) {
            Icon(
                painter = painterResource(Res.drawable.ic_unfold_more),
                contentDescription = stringResource(Res.string.article_expand_all),
            )
        } else {
            Icon(
                painter = painterResource(Res.drawable.ic_unfold_less),
                contentDescription = stringResource(Res.string.article_collapse_all),
            )
        }
    }
}
