package com.lowbottgames.ph.constitution.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import com.lowbottgames.ph.constitution.data.Clause
import com.lowbottgames.ph.constitution.data.CrossReference
import com.lowbottgames.ph.constitution.data.Highlight
import com.lowbottgames.ph.constitution.search.SearchMatcher
import com.lowbottgames.ph.constitution.ui.study.addWordAnnotations
import com.lowbottgames.ph.constitution.ui.theme.highlight

private const val MARKER_WIDTH = 2.2f

@Composable
fun ClauseText(
    clause: Clause,
    sectionId: String,
    paragraph: Int,
    highlights: List<Highlight>,
    matcher: SearchMatcher,
    style: TextStyle,
    modifier: Modifier = Modifier,
    crossReferences: List<CrossReference> = emptyList(),
    onCrossReferenceClick: (CrossReference) -> Unit = {},
) {
    val currentOnCrossReferenceClick by rememberUpdatedState(onCrossReferenceClick)
    val colors = MaterialTheme.colorScheme
    val matchStyle = matchStyle()
    val text = remember(
        clause, sectionId, paragraph, highlights, matcher, colors, crossReferences,
    ) {
        buildAnnotatedString {
            append(clause.text)
            addWordAnnotations(sectionId, paragraph, clause)
            highlights.filter { it.passage.paragraph == paragraph }.forEach { (passage, color) ->
                addClippedStyle(
                    style = SpanStyle(background = colors.highlight(color)),
                    start = passage.start - clause.textStart,
                    end = passage.end - clause.textStart,
                )
            }
            matcher.ranges(clause.text).forEach { addStyle(matchStyle, it.first, it.last + 1) }
            crossReferences.filter { it.paragraph == paragraph }.forEach { reference ->
                addLink(
                    clickable = LinkAnnotation.Clickable(
                        tag = reference.sectionId,
                        styles = linkStyles(colors),
                        linkInteractionListener = { currentOnCrossReferenceClick(reference) },
                    ),
                    start = reference.range.first - clause.textStart,
                    end = reference.range.last + 1 - clause.textStart,
                )
            }
        }
    }
    val markerWidth = with(LocalDensity.current) { (style.fontSize * MARKER_WIDTH).toDp() }
    val indent = if (clause.marker == null) {
        markerWidth * clause.level
    } else {
        markerWidth * (clause.level - 1)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = indent)
            .semantics(mergeDescendants = true) {},
    ) {
        clause.marker?.let {
            Text(text = it, modifier = Modifier.width(markerWidth), softWrap = false, style = style)
        }
        Text(text = text, modifier = Modifier.weight(1f), style = style)
    }
}

@Composable
fun MatchedText(
    text: String,
    matches: List<IntRange>,
    style: TextStyle,
    modifier: Modifier = Modifier,
    fontWeight: FontWeight? = null,
) {
    val matchStyle = matchStyle()
    val annotatedText = remember(text, matches, matchStyle) {
        buildAnnotatedString {
            append(text)
            matches.forEach { addStyle(matchStyle, it.first, it.last + 1) }
        }
    }
    Text(text = annotatedText, modifier = modifier, fontWeight = fontWeight, style = style)
}

@Composable
private fun matchStyle(): SpanStyle = SpanStyle(
    color = MaterialTheme.colorScheme.onTertiaryContainer,
    background = MaterialTheme.colorScheme.tertiaryContainer,
    fontWeight = FontWeight.Bold,
)

private fun linkStyles(colors: ColorScheme) = TextLinkStyles(
    style = SpanStyle(color = colors.primary, textDecoration = TextDecoration.Underline),
)

private fun AnnotatedString.Builder.addClippedStyle(style: SpanStyle, start: Int, end: Int) {
    val validStart = start.coerceIn(0, length)
    val validEnd = end.coerceIn(validStart, length)
    if (validStart < validEnd) addStyle(style, validStart, validEnd)
}
