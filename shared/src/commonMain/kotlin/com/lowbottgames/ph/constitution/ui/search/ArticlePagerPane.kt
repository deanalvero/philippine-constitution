package com.lowbottgames.ph.constitution.ui.search

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.BottomAppBarDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lowbottgames.ph.constitution.data.Constitution
import com.lowbottgames.ph.constitution.data.ContentItem
import com.lowbottgames.ph.constitution.data.ReadingPreferences
import com.lowbottgames.ph.constitution.data.toContentItems
import com.lowbottgames.ph.constitution.search.SearchMatcher
import com.lowbottgames.ph.constitution.ui.components.BackButton
import com.lowbottgames.ph.constitution.ui.components.ContentList
import com.lowbottgames.ph.constitution.ui.components.ParagraphTarget
import com.lowbottgames.ph.constitution.ui.study.StudyState
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import philippineconstitution.shared.generated.resources.Res
import philippineconstitution.shared.generated.resources.ic_expand_less
import philippineconstitution.shared.generated.resources.ic_expand_more
import philippineconstitution.shared.generated.resources.search_match_next
import philippineconstitution.shared.generated.resources.search_match_position
import philippineconstitution.shared.generated.resources.search_match_previous

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArticlePagerPane(
    constitution: Constitution,
    itemId: String,
    matchIds: List<String>,
    matcher: SearchMatcher?,
    preferences: ReadingPreferences,
    study: StudyState,
    showBackButton: Boolean,
    onBackClick: () -> Unit,
    onMatchChange: (String) -> Unit,
    onZoom: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val articles = constitution.articles
    val initialItem = remember(constitution, itemId) {
        constitution.toContentItems().first { it.id == itemId }
    }
    val target = remember(initialItem, matcher) { initialItem.firstMatch(matcher) }
    val pagerState = rememberPagerState(initialPage = articles.indexOf(initialItem.article)) {
        articles.size
    }
    val currentArticle = articles[pagerState.currentPage]

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = currentArticle.title ?: currentArticle.label,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                navigationIcon = { if (showBackButton) BackButton(onClick = onBackClick) },
            )
        },
        bottomBar = {
            MatchNavigator(
                position = matchIds.indexOf(itemId),
                matchIds = matchIds,
                onMatchChange = onMatchChange,
            )
        },
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            PrimaryScrollableTabRow(selectedTabIndex = pagerState.currentPage) {
                articles.forEachIndexed { index, article ->
                    Tab(
                        selected = index == pagerState.currentPage,
                        onClick = { scope.launch { pagerState.animateScrollToPage(index) } },
                        text = { Text(article.label) },
                    )
                }
            }
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f),
                key = { articles[it].id },
            ) { page ->
                val items = remember(constitution, page) { articles[page].toContentItems() }
                ContentList(
                    items = items,
                    preferences = preferences,
                    study = study,
                    state = rememberLazyListState(
                        initialFirstVisibleItemIndex =
                            items.indexOfFirst { it.id == itemId }.coerceAtLeast(0),
                    ),
                    onZoom = onZoom,
                    matcher = matcher ?: SearchMatcher.None,
                    target = target,
                )
            }
        }
    }
}

@Composable
private fun MatchNavigator(
    position: Int,
    matchIds: List<String>,
    onMatchChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (position < 0 || matchIds.size < 2) return

    Surface(modifier = modifier, color = MaterialTheme.colorScheme.surfaceContainer) {
        Row(
            modifier = Modifier
                .windowInsetsPadding(BottomAppBarDefaults.windowInsets)
                .padding(start = 16.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(Res.string.search_match_position, position + 1, matchIds.size),
                modifier = Modifier
                    .weight(1f)
                    .semantics { liveRegion = LiveRegionMode.Polite },
                style = MaterialTheme.typography.labelLarge,
            )
            IconButton(
                onClick = { onMatchChange(matchIds[position - 1]) },
                enabled = position > 0,
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_expand_less),
                    contentDescription = stringResource(Res.string.search_match_previous),
                )
            }
            IconButton(
                onClick = { onMatchChange(matchIds[position + 1]) },
                enabled = position < matchIds.lastIndex,
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_expand_more),
                    contentDescription = stringResource(Res.string.search_match_next),
                )
            }
        }
    }
}

private fun ContentItem.firstMatch(matcher: SearchMatcher?): ParagraphTarget? {
    if (this !is ContentItem.SectionBody || matcher == null) return null
    val paragraph = section.paragraphs.indexOfFirst { matcher.ranges(it).isNotEmpty() }
    return if (paragraph < 0) null else ParagraphTarget(id, paragraph)
}
