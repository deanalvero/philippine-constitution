package com.lowbottgames.ph.constitution.ui.search

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import com.lowbottgames.ph.constitution.data.Constitution
import com.lowbottgames.ph.constitution.data.TextSizes
import com.lowbottgames.ph.constitution.data.toContentItems
import com.lowbottgames.ph.constitution.ui.components.BackButton
import com.lowbottgames.ph.constitution.ui.components.ContentList
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArticlePagerPane(
    constitution: Constitution,
    itemId: String,
    textSizes: TextSizes,
    showBackButton: Boolean,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val articles = constitution.articles
    val initialArticle = remember(constitution, itemId) {
        constitution.toContentItems().first { it.id == itemId }.article
    }
    val pagerState = rememberPagerState(initialPage = articles.indexOf(initialArticle)) {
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
                    textSizes = textSizes,
                    state = rememberLazyListState(
                        initialFirstVisibleItemIndex =
                            items.indexOfFirst { it.id == itemId }.coerceAtLeast(0),
                    ),
                )
            }
        }
    }
}
