package com.lowbottgames.ph.constitution.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.lowbottgames.ph.constitution.data.Article
import com.lowbottgames.ph.constitution.data.ContentItem
import com.lowbottgames.ph.constitution.data.Section
import com.lowbottgames.ph.constitution.data.TextSizes

@Composable
fun ContentItemView(
    item: ContentItem,
    textSizes: TextSizes,
    modifier: Modifier = Modifier,
) {
    when (item) {
        is ContentItem.ArticleHeader -> ArticleHeading(item.article, textSizes.article, modifier)
        is ContentItem.GroupHeader -> GroupHeading(item.label, textSizes.article, modifier)
        is ContentItem.SectionBody -> SectionCard(item.section, textSizes.section, modifier)
    }
}

@Composable
private fun ArticleHeading(article: Article, textSize: Int, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .semantics(mergeDescendants = true) { heading() },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = article.label,
            style = readingTextStyle(textSize),
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        article.title?.let {
            Text(text = it, style = readingTextStyle(textSize), textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun GroupHeading(label: String, textSize: Int, modifier: Modifier = Modifier) {
    Text(
        text = label,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .semantics { heading() },
        color = MaterialTheme.colorScheme.primary,
        style = readingTextStyle(textSize),
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun SectionCard(section: Section, textSize: Int, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            section.label?.let {
                Text(text = it, style = readingTextStyle(textSize), fontWeight = FontWeight.Bold)
            }
            section.paragraphs.forEach { paragraph ->
                Text(text = paragraph, style = readingTextStyle(textSize))
            }
        }
    }
}

@Composable
fun readingTextStyle(size: Int): TextStyle =
    MaterialTheme.typography.bodyMedium.copy(fontSize = size.sp, lineHeight = 1.5.em)
