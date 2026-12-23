package com.lowbottgames.ph.constitution.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lowbottgames.ph.constitution.data.Article
import com.lowbottgames.ph.constitution.data.ContentItem
import com.lowbottgames.ph.constitution.data.Section
import com.lowbottgames.ph.constitution.data.SectionGroup
import com.lowbottgames.ph.constitution.data.TextSizes
import com.lowbottgames.ph.constitution.data.toContentItems
import com.lowbottgames.ph.constitution.ui.theme.ConstitutionTheme

val ReadingMaxWidth = 720.dp

@Composable
fun ContentList(
    items: List<ContentItem>,
    textSizes: TextSizes,
    state: LazyListState,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        state = state,
        contentPadding = PaddingValues(start = 8.dp, top = 8.dp, end = 8.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        items(items, key = { it.id }, contentType = { it::class }) { item ->
            ContentItemView(
                item = item,
                textSizes = textSizes,
                modifier = Modifier.widthIn(max = ReadingMaxWidth),
            )
        }
    }
}

private val previewItems = Article(
    id = "article-2",
    label = "Article II",
    number = 2,
    title = "Declaration of Principles and State Policies",
    groups = listOf(
        SectionGroup(
            heading = "State Policies",
            sections = listOf(
                Section(
                    id = "article-2-section-16",
                    number = 16,
                    paragraphs = listOf(
                        "The State shall protect and advance the right of the people to a balanced " +
                            "and healthful ecology in accord with the rhythm and harmony of nature.",
                    ),
                ),
            ),
        ),
    ),
).let { article -> listOf(ContentItem.ArticleHeader(article)) + article.toContentItems() }

@Preview
@Composable
private fun ContentListLightPreview() {
    ConstitutionTheme(darkTheme = false) {
        Surface { ContentList(previewItems, TextSizes(), rememberLazyListState()) }
    }
}

@Preview
@Composable
private fun ContentListDarkPreview() {
    ConstitutionTheme(darkTheme = true) {
        Surface { ContentList(previewItems, TextSizes(), rememberLazyListState()) }
    }
}
