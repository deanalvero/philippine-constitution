package com.lowbottgames.ph.constitution.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lowbottgames.ph.constitution.data.Article
import com.lowbottgames.ph.constitution.data.ReadingPreferences
import com.lowbottgames.ph.constitution.ui.theme.articleTextStyle
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import philippineconstitution.shared.generated.resources.Res
import philippineconstitution.shared.generated.resources.article_collapse
import philippineconstitution.shared.generated.resources.article_expand
import philippineconstitution.shared.generated.resources.ic_expand_less
import philippineconstitution.shared.generated.resources.ic_expand_more

@Composable
fun ArticleHeading(
    article: Article,
    preferences: ReadingPreferences,
    modifier: Modifier = Modifier,
) {
    ArticleHeadingText(
        article = article,
        preferences = preferences,
        modifier = modifier.semantics(mergeDescendants = true) { heading() },
    )
}

@Composable
private fun ArticleHeadingText(
    article: Article,
    preferences: ReadingPreferences,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 48.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val style = articleTextStyle(preferences)
        Text(
            text = article.label,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            style = style,
        )
        article.title?.let { Text(text = it, textAlign = TextAlign.Center, style = style) }
    }
}

@Composable
fun CollapsibleArticleHeading(
    article: Article,
    preferences: ReadingPreferences,
    isCollapsed: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val action = stringResource(
        if (isCollapsed) Res.string.article_expand else Res.string.article_collapse,
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClickLabel = action, onClick = onClick)
            .semantics {
                heading()
                val toggle = {
                    onClick()
                    true
                }
                if (isCollapsed) expand(action = toggle) else collapse(action = toggle)
            },
    ) {
        ArticleHeadingText(article = article, preferences = preferences)
        Icon(
            painter = painterResource(
                if (isCollapsed) Res.drawable.ic_expand_more else Res.drawable.ic_expand_less,
            ),
            contentDescription = null,
            modifier = Modifier.align(Alignment.CenterEnd).padding(end = 16.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun GroupHeading(
    label: String,
    preferences: ReadingPreferences,
    modifier: Modifier = Modifier,
) {
    Text(
        text = label,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .semantics { heading() },
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        style = articleTextStyle(preferences),
    )
}
