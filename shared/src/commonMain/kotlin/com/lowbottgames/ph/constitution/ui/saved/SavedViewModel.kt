package com.lowbottgames.ph.constitution.ui.saved

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lowbottgames.ph.constitution.data.Annotations
import com.lowbottgames.ph.constitution.data.Constitution
import com.lowbottgames.ph.constitution.data.ContentItem
import com.lowbottgames.ph.constitution.data.Highlight
import com.lowbottgames.ph.constitution.data.StudyRepository
import com.lowbottgames.ph.constitution.data.citationFor
import com.lowbottgames.ph.constitution.data.textIn
import com.lowbottgames.ph.constitution.data.toContentItems
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

sealed interface SavedEntry {
    val id: String
    val item: ContentItem.SectionBody
    val citation: String
    val text: String

    data class Bookmark(override val item: ContentItem.SectionBody) : SavedEntry {
        override val id: String = item.id
        override val citation: String = item.citation
        override val text: String = item.section.paragraphs.first()
    }

    data class HighlightedText(
        override val item: ContentItem.SectionBody,
        val highlight: Highlight,
    ) : SavedEntry {
        override val id: String = highlight.passage.run { "$sectionId/$paragraph/$start" }
        override val citation: String = item.citationFor(listOf(highlight.passage))
        override val text: String = highlight.passage.textIn(item)
    }

    data class Note(
        override val item: ContentItem.SectionBody,
        override val text: String,
    ) : SavedEntry {
        override val id: String = item.id
        override val citation: String = item.citation
    }
}

data class SavedUiState(
    val bookmarks: List<SavedEntry.Bookmark>,
    val highlights: List<SavedEntry.HighlightedText>,
    val notes: List<SavedEntry.Note>,
)

class SavedViewModel(
    constitution: Constitution,
    private val repository: StudyRepository,
) : ViewModel() {

    private val sections =
        constitution.toContentItems().filterIsInstance<ContentItem.SectionBody>()

    val uiState: StateFlow<SavedUiState> = repository.annotations
        .map { createUiState(it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000),
            initialValue = createUiState(repository.annotations.value),
        )

    fun delete(entry: SavedEntry) = when (entry) {
        is SavedEntry.Bookmark -> repository.setBookmarked(entry.item.id, bookmarked = false)
        is SavedEntry.HighlightedText -> repository.removeHighlights(listOf(entry.highlight.passage))
        is SavedEntry.Note -> repository.setNote(entry.item.id, text = "")
    }

    fun restore(entry: SavedEntry) = when (entry) {
        is SavedEntry.Bookmark -> repository.setBookmarked(entry.item.id, bookmarked = true)
        is SavedEntry.HighlightedText -> repository.addHighlights(listOf(entry.highlight))
        is SavedEntry.Note -> repository.setNote(entry.item.id, entry.text)
    }

    private fun createUiState(annotations: Annotations) = SavedUiState(
        bookmarks = sections.filter { it.id in annotations.bookmarks }.map(SavedEntry::Bookmark),
        highlights = sections.flatMap { section ->
            annotations.highlightsIn(section.id)
                .sortedWith(compareBy({ it.passage.paragraph }, { it.passage.start }))
                .map { SavedEntry.HighlightedText(section, it) }
        },
        notes = sections.mapNotNull { section ->
            annotations.notes[section.id]?.let { SavedEntry.Note(section, it) }
        },
    )
}
