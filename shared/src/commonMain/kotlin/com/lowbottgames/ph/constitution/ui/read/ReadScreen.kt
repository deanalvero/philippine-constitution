package com.lowbottgames.ph.constitution.ui.read

import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lowbottgames.ph.constitution.data.Article
import com.lowbottgames.ph.constitution.data.Constitution
import com.lowbottgames.ph.constitution.data.ReadingPosition
import com.lowbottgames.ph.constitution.data.ReadingPreferences
import com.lowbottgames.ph.constitution.data.ReadingProgressRepository
import com.lowbottgames.ph.constitution.ui.components.ListDetailLayout
import com.lowbottgames.ph.constitution.ui.components.ReaderPane
import com.lowbottgames.ph.constitution.ui.components.ReaderState
import com.lowbottgames.ph.constitution.ui.components.ReaderTargetEffect
import com.lowbottgames.ph.constitution.ui.components.isSinglePane
import com.lowbottgames.ph.constitution.ui.components.positionIn
import com.lowbottgames.ph.constitution.ui.components.rememberCurrentItem
import com.lowbottgames.ph.constitution.ui.components.rememberListDetailNavigator
import com.lowbottgames.ph.constitution.ui.study.StudyState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import philippineconstitution.shared.generated.resources.Res
import philippineconstitution.shared.generated.resources.app_name

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun ReadScreen(
    constitution: Constitution,
    readingProgressRepository: ReadingProgressRepository,
    preferences: ReadingPreferences,
    study: StudyState,
    onZoom: (Float) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ReadViewModel = viewModel {
        ReadViewModel(constitution, readingProgressRepository)
    },
) {
    val reader = viewModel.reader
    val initialPosition = remember(viewModel) { viewModel.savedPosition }
    val navigator = rememberListDetailNavigator(startsAtDetail = initialPosition != null)
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = initialPosition?.let { reader.indexOf(it.itemId) } ?: 0,
        initialFirstVisibleItemScrollOffset = initialPosition?.offset ?: 0,
    )
    val currentItem by rememberCurrentItem(reader, listState)

    ReaderTargetEffect(
        reader = reader,
        listState = listState,
        onTarget = {
            scope.launch { navigator.navigateTo(ListDetailPaneScaffoldRole.Detail) }
        },
    )

    SavePositionEffect(reader, listState, viewModel::onPositionChange)

    ListDetailLayout(
        navigator = navigator,
        modifier = modifier,
        listPane = {
            ArticleListPane(
                articles = constitution.articles,
                currentArticleId = currentItem.article.id,
                onArticleClick = { reader.open(it.id) },
            )
        },
        detailPane = {
            ReaderPane(
                reader = reader,
                listState = listState,
                preferences = preferences,
                study = study,
                showBackButton = navigator.isSinglePane,
                onBackClick = { scope.launch { navigator.navigateBack() } },
                onZoom = onZoom,
            )
        },
    )
}

@Composable
private fun SavePositionEffect(
    reader: ReaderState,
    listState: LazyListState,
    onPositionChange: (ReadingPosition) -> Unit,
) {
    val currentOnPositionChange by rememberUpdatedState(onPositionChange)
    val currentPosition = { listState.positionIn(reader) }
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
