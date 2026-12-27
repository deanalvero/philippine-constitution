package com.lowbottgames.ph.constitution.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.selection.DisableSelection
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.text.selection.rememberSelectionState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lowbottgames.ph.constitution.data.ContentItem
import com.lowbottgames.ph.constitution.data.Passage
import com.lowbottgames.ph.constitution.data.ReadingPreferences
import com.lowbottgames.ph.constitution.search.SearchMatcher
import com.lowbottgames.ph.constitution.ui.study.StudyState
import com.lowbottgames.ph.constitution.ui.study.toPassage

val ReadingMaxWidth = 720.dp

@Composable
fun ContentList(
    reader: ReaderState,
    state: LazyListState,
    preferences: ReadingPreferences,
    study: StudyState,
    onZoom: (Float) -> Unit,
    modifier: Modifier = Modifier,
    matcher: SearchMatcher = SearchMatcher.None,
) {
    val selection = rememberSelectionState()
    val passages by remember(selection) {
        derivedStateOf { selection.selectedTexts.mapNotNull { it.toPassage() } }
    }

    SelectionContainer(state = selection, modifier = modifier.fillMaxSize()) {
        Box {
            LazyColumn(
                modifier = Modifier.fillMaxSize().pinchToZoom(onZoom),
                state = state,
                contentPadding = PaddingValues(
                    start = 8.dp,
                    top = 8.dp,
                    end = FastScrollerWidth,
                    bottom = 96.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                items(reader.items, key = { it.id }, contentType = { it::class }) { item ->
                    val itemModifier = Modifier.widthIn(max = ReadingMaxWidth)
                    when (item) {
                        is ContentItem.ArticleHeader -> DisableSelection {
                            ArticleHeading(
                                article = item.article,
                                preferences = preferences,
                                isCollapsed = item.article.id in reader.collapsedArticleIds,
                                onClick = { reader.toggleArticle(item.article.id) },
                                modifier = itemModifier,
                            )
                        }
                        is ContentItem.GroupHeader ->
                            DisableSelection { GroupHeading(item.label, preferences, itemModifier) }
                        is ContentItem.SectionBody -> SectionCard(
                            item = item,
                            preferences = preferences,
                            isBookmarked = item.id in study.annotations.bookmarks,
                            highlights = study.annotations.highlightsIn(item.id),
                            note = study.annotations.notes[item.id],
                            canShareText = study.canShareText,
                            canShareImages = study.canShareImages,
                            onBookmarkClick = { study.toggleBookmark(item) },
                            onAction = { study.perform(it, item) },
                            modifier = itemModifier,
                            matcher = matcher,
                            focusedParagraph = reader.focusedParagraph
                                ?.takeIf { it.sectionId == item.id }?.paragraph,
                            onParagraphFocused = reader::onParagraphFocused,
                            crossReferences = remember(reader, item) {
                                reader.crossReferencesIn(item)
                            },
                            onCrossReferenceClick = {
                                reader.follow(it, from = state.positionIn(reader))
                            },
                        )
                    }
                }
            }
            if (passages.isNotEmpty()) {
                DisableSelection {
                    PassageToolbar(
                        passages = passages,
                        study = study,
                        onFinished = selection::clear,
                        modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun PassageToolbar(
    passages: List<Passage>,
    study: StudyState,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(study) { study.dismissMessage() }

    SelectionToolbar(
        hasHighlights = study.annotations.highlights.any { highlight ->
            passages.any(highlight.passage::overlaps)
        },
        canShareText = study.canShareText,
        onHighlightClick = {
            study.highlight(passages, it)
            onFinished()
        },
        onRemoveHighlightClick = {
            study.removeHighlights(passages)
            onFinished()
        },
        onCopyClick = {
            study.copy(passages)
            onFinished()
        },
        onShareClick = {
            study.share(passages)
            onFinished()
        },
        modifier = modifier,
    )
}
