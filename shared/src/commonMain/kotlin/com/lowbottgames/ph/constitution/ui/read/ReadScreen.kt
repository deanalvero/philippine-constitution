package com.lowbottgames.ph.constitution.ui.read

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.material3.adaptive.navigation.rememberListDetailPaneScaffoldNavigator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.style.TextOverflow
import com.lowbottgames.ph.constitution.data.Article
import com.lowbottgames.ph.constitution.data.Constitution
import com.lowbottgames.ph.constitution.data.ContentItem
import com.lowbottgames.ph.constitution.data.TextSizes
import com.lowbottgames.ph.constitution.data.toContentItems
import com.lowbottgames.ph.constitution.ui.components.BackButton
import com.lowbottgames.ph.constitution.ui.components.ContentList
import com.lowbottgames.ph.constitution.ui.components.ListDetailLayout
import com.lowbottgames.ph.constitution.ui.components.isSinglePane
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import philippineconstitution.shared.generated.resources.Res
import philippineconstitution.shared.generated.resources.app_name

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun ReadScreen(
    constitution: Constitution,
    textSizes: TextSizes,
    modifier: Modifier = Modifier,
) {
    val navigator = rememberListDetailPaneScaffoldNavigator<Nothing>()
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val items = remember(constitution) { constitution.toContentItems() }
    val currentArticle by remember(items) {
        derivedStateOf { items[listState.firstVisibleItemIndex].article }
    }

    ListDetailLayout(
        navigator = navigator,
        modifier = modifier,
        listPane = {
            ArticleListPane(
                articles = constitution.articles,
                currentArticleId = currentArticle.id,
                onArticleClick = { article ->
                    listState.requestScrollToItem(items.indexOfFirst { it.id == article.id })
                    scope.launch { navigator.navigateTo(ListDetailPaneScaffoldRole.Detail) }
                },
            )
        },
        detailPane = {
            ReaderPane(
                currentArticle = currentArticle,
                items = items,
                textSizes = textSizes,
                listState = listState,
                showBackButton = navigator.isSinglePane,
                onBackClick = { scope.launch { navigator.navigateBack() } },
            )
        },
    )
}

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
    currentArticle: Article,
    items: List<ContentItem>,
    textSizes: TextSizes,
    listState: LazyListState,
    showBackButton: Boolean,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text(currentArticle.label) },
                subtitle = {
                    currentArticle.title?.let {
                        Text(it, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                },
                navigationIcon = { if (showBackButton) BackButton(onClick = onBackClick) },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { innerPadding ->
        ContentList(
            items = items,
            textSizes = textSizes,
            state = listState,
            modifier = Modifier.padding(innerPadding),
        )
    }
}
