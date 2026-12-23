package com.lowbottgames.ph.constitution.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import com.lowbottgames.ph.constitution.search.highlightRanges

@Composable
fun HighlightedText(
    text: String,
    phrase: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    fontWeight: FontWeight? = null,
) {
    val colors = MaterialTheme.colorScheme
    val highlight = SpanStyle(
        color = colors.onTertiaryContainer,
        background = colors.tertiaryContainer,
        fontWeight = FontWeight.Bold,
    )
    val annotatedText = remember(text, phrase, highlight) {
        buildAnnotatedString {
            append(text)
            highlightRanges(text, phrase).forEach { range ->
                addStyle(highlight, range.first, range.last + 1)
            }
        }
    }
    Text(text = annotatedText, modifier = modifier, fontWeight = fontWeight, style = style)
}
