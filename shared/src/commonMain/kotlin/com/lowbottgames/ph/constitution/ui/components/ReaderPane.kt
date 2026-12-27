package com.lowbottgames.ph.constitution.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.style.TextOverflow
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.lowbottgames.ph.constitution.data.ContentItem
import com.lowbottgames.ph.constitution.data.ReadingPosition
import com.lowbottgames.ph.constitution.data.ReadingPreferences
import com.lowbottgames.ph.constitution.search.SearchMatcher
import com.lowbottgames.ph.constitution.ui.study.StudyState
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import philippineconstitution.shared.generated.resources.Res
import philippineconstitution.shared.generated.resources.article_collapse_all
import philippineconstitution.shared.generated.resources.article_expand_all
import philippineconstitution.shared.generated.resources.ic_unfold_less
import philippineconstitution.shared.generated.resources.ic_unfold_more

@Composable
fun rememberCurrentItem(reader: ReaderState, listState: LazyListState): State<ContentItem> =
    remember(reader, listState) {
        derivedStateOf { reader.itemAt(listState.firstVisibleItemIndex) }
    }

fun LazyListState.positionIn(reader: ReaderState): ReadingPosition =
    ReadingPosition(reader.itemAt(firstVisibleItemIndex).id, firstVisibleItemScrollOffset)

@Composable
fun ReaderTargetEffect(
    reader: ReaderState,
    listState: LazyListState,
    onTarget: () -> Unit = {},
) {
    val currentOnTarget by rememberUpdatedState(onTarget)

    LaunchedEffect(reader, listState, reader.target) {
        val target = reader.target ?: return@LaunchedEffect
        listState.requestScrollToItem(reader.indexOf(target.itemId), target.offset)
        currentOnTarget()
        reader.onTargetReached()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderPane(
    reader: ReaderState,
    listState: LazyListState,
    preferences: ReadingPreferences,
    study: StudyState,
    showBackButton: Boolean,
    onBackClick: () -> Unit,
    onZoom: (Float) -> Unit,
    modifier: Modifier = Modifier,
    matcher: SearchMatcher = SearchMatcher.None,
    bottomBar: @Composable () -> Unit = {},
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val currentItem by rememberCurrentItem(reader, listState)
    val article = currentItem.article

    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = reader.canGoBack,
        onBackCompleted = reader::goBack,
    )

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
                navigationIcon = {
                    if (showBackButton || reader.canGoBack) {
                        BackButton(onClick = if (reader.canGoBack) reader::goBack else onBackClick)
                    }
                },
                actions = {
                    CollapseAllButton(
                        isEverythingCollapsed = reader.isEverythingCollapsed,
                        onCollapseAllClick = { reader.collapseAll(article.id) },
                        onExpandAllClick = { reader.expandAll(article.id) },
                    )
                },
                scrollBehavior = scrollBehavior,
            )
        },
        bottomBar = bottomBar,
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            ContentList(
                reader = reader,
                state = listState,
                preferences = preferences,
                study = study,
                onZoom = onZoom,
                matcher = matcher,
            )
            FastScroller(
                state = listState,
                label = (currentItem as? ContentItem.SectionBody)?.citation ?: article.label,
                modifier = Modifier.align(Alignment.CenterEnd),
            )
        }
    }
}

@Composable
private fun CollapseAllButton(
    isEverythingCollapsed: Boolean,
    onCollapseAllClick: () -> Unit,
    onExpandAllClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    IconButton(
        onClick = if (isEverythingCollapsed) onExpandAllClick else onCollapseAllClick,
        modifier = modifier,
    ) {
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
