package com.lowbottgames.ph.constitution.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.text.selection.DisableSelection
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lowbottgames.ph.constitution.data.ContentItem
import com.lowbottgames.ph.constitution.data.Highlight
import com.lowbottgames.ph.constitution.data.HighlightColor
import com.lowbottgames.ph.constitution.data.Passage
import com.lowbottgames.ph.constitution.data.ReadingPreferences
import com.lowbottgames.ph.constitution.data.ThemeMode
import com.lowbottgames.ph.constitution.data.toClauses
import com.lowbottgames.ph.constitution.search.SearchMatcher
import com.lowbottgames.ph.constitution.ui.study.SectionAction
import com.lowbottgames.ph.constitution.ui.theme.ConstitutionTheme
import com.lowbottgames.ph.constitution.ui.theme.sectionTextStyle
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import philippineconstitution.shared.generated.resources.Res
import philippineconstitution.shared.generated.resources.ic_bookmark
import philippineconstitution.shared.generated.resources.ic_bookmark_border
import philippineconstitution.shared.generated.resources.ic_copy
import philippineconstitution.shared.generated.resources.ic_highlight
import philippineconstitution.shared.generated.resources.ic_highlight_remove
import philippineconstitution.shared.generated.resources.ic_image
import philippineconstitution.shared.generated.resources.ic_more_vert
import philippineconstitution.shared.generated.resources.ic_note
import philippineconstitution.shared.generated.resources.ic_share
import philippineconstitution.shared.generated.resources.section_bookmark
import philippineconstitution.shared.generated.resources.section_copy
import philippineconstitution.shared.generated.resources.section_highlight
import philippineconstitution.shared.generated.resources.section_highlight_remove
import philippineconstitution.shared.generated.resources.section_more
import philippineconstitution.shared.generated.resources.section_note_add
import philippineconstitution.shared.generated.resources.section_note_edit
import philippineconstitution.shared.generated.resources.section_save_image
import philippineconstitution.shared.generated.resources.section_share
import philippineconstitution.shared.generated.resources.section_share_image

@Composable
fun SectionCard(
    item: ContentItem.SectionBody,
    preferences: ReadingPreferences,
    isBookmarked: Boolean,
    highlights: List<Highlight>,
    note: String?,
    canShareText: Boolean,
    canShareImages: Boolean,
    onBookmarkClick: () -> Unit,
    onAction: (SectionAction) -> Unit,
    modifier: Modifier = Modifier,
    matcher: SearchMatcher = SearchMatcher.None,
    focusedParagraph: Int? = null,
    onParagraphFocused: () -> Unit = {},
) {
    val clauses = remember(item) { item.section.toClauses() }
    val style = sectionTextStyle(preferences)

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        DisableSelection {
            Row(
                modifier = Modifier.padding(start = 16.dp, top = 4.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = item.section.label.orEmpty(),
                    modifier = Modifier.weight(1f).semantics { heading() },
                    fontWeight = FontWeight.Bold,
                    style = style,
                )
                IconToggleButton(checked = isBookmarked, onCheckedChange = { onBookmarkClick() }) {
                    Icon(
                        painter = painterResource(
                            if (isBookmarked) Res.drawable.ic_bookmark else Res.drawable.ic_bookmark_border,
                        ),
                        contentDescription = stringResource(Res.string.section_bookmark),
                    )
                }
                SectionMenu(
                    citation = item.citation,
                    hasNote = note != null,
                    hasHighlights = highlights.isNotEmpty(),
                    canShareText = canShareText,
                    canShareImages = canShareImages,
                    onAction = onAction,
                )
            }
        }
        Column(
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            clauses.forEachIndexed { index, clause ->
                ClauseText(
                    clause = clause,
                    sectionId = item.id,
                    paragraph = index,
                    highlights = highlights,
                    matcher = matcher,
                    style = style,
                    modifier = if (index == focusedParagraph) {
                        Modifier.bringIntoViewOnce(onParagraphFocused)
                    } else {
                        Modifier
                    },
                )
            }
            note?.let { SectionNote(text = it, onClick = { onAction(SectionAction.Note) }) }
        }
    }
}

@Composable
private fun Modifier.bringIntoViewOnce(onFinished: () -> Unit): Modifier {
    val requester = remember { BringIntoViewRequester() }
    LaunchedEffect(requester) {
        requester.bringIntoView()
        onFinished()
    }
    return bringIntoViewRequester(requester)
}

@Composable
private fun SectionNote(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    DisableSelection {
        Surface(
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.secondaryContainer,
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_note),
                    contentDescription = stringResource(Res.string.section_note_edit),
                )
                Text(text = text, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun SectionMenu(
    citation: String,
    hasNote: Boolean,
    hasHighlights: Boolean,
    canShareText: Boolean,
    canShareImages: Boolean,
    onAction: (SectionAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    var isExpanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        IconButton(onClick = { isExpanded = true }) {
            Icon(
                painter = painterResource(Res.drawable.ic_more_vert),
                contentDescription = stringResource(Res.string.section_more, citation),
            )
        }
        DropdownMenu(expanded = isExpanded, onDismissRequest = { isExpanded = false }) {
            SectionAction.entries.filter { it != SectionAction.Share || canShareText }.forEach { action ->
                val (label, icon) = when (action) {
                    SectionAction.Note ->
                        (if (hasNote) Res.string.section_note_edit else Res.string.section_note_add) to
                            Res.drawable.ic_note
                    SectionAction.Highlight -> if (hasHighlights) {
                        Res.string.section_highlight_remove to Res.drawable.ic_highlight_remove
                    } else {
                        Res.string.section_highlight to Res.drawable.ic_highlight
                    }
                    SectionAction.Copy -> Res.string.section_copy to Res.drawable.ic_copy
                    SectionAction.Share -> Res.string.section_share to Res.drawable.ic_share
                    SectionAction.Image ->
                        (if (canShareImages) Res.string.section_share_image else Res.string.section_save_image) to
                            Res.drawable.ic_image
                }
                DropdownMenuItem(
                    text = { Text(stringResource(label)) },
                    onClick = {
                        isExpanded = false
                        onAction(action)
                    },
                    leadingIcon = { Icon(painterResource(icon), contentDescription = null) },
                )
            }
        }
    }
}

@Composable
private fun SectionCardPreview(theme: ThemeMode) {
    ConstitutionTheme(theme) {
        Surface {
            SectionCard(
                item = previewItems.filterIsInstance<ContentItem.SectionBody>().first(),
                preferences = ReadingPreferences(),
                isBookmarked = true,
                highlights = listOf(
                    Highlight(Passage("article-3-section-3", 0, 8, 47), HighlightColor.Green),
                ),
                note = "Compare with the Data Privacy Act.",
                canShareText = true,
                canShareImages = true,
                onBookmarkClick = {},
                onAction = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}

@Preview
@Composable
private fun SectionCardLightPreview() = SectionCardPreview(ThemeMode.Light)

@Preview
@Composable
private fun SectionCardSepiaPreview() = SectionCardPreview(ThemeMode.Sepia)

@Preview
@Composable
private fun SectionCardBlackPreview() = SectionCardPreview(ThemeMode.Black)
