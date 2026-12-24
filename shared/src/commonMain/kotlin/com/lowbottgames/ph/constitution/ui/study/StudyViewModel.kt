package com.lowbottgames.ph.constitution.ui.study

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.lowbottgames.ph.constitution.data.Annotations
import com.lowbottgames.ph.constitution.data.Constitution
import com.lowbottgames.ph.constitution.data.ContentItem
import com.lowbottgames.ph.constitution.data.Highlight
import com.lowbottgames.ph.constitution.data.HighlightColor
import com.lowbottgames.ph.constitution.data.Passage
import com.lowbottgames.ph.constitution.data.StudyRepository
import com.lowbottgames.ph.constitution.data.toContentItems
import kotlinx.coroutines.flow.StateFlow

sealed interface StudyDialog {
    val item: ContentItem.SectionBody

    data class Note(override val item: ContentItem.SectionBody) : StudyDialog

    data class Image(override val item: ContentItem.SectionBody) : StudyDialog
}

class StudyViewModel(
    constitution: Constitution,
    private val repository: StudyRepository,
) : ViewModel() {

    val sections: Map<String, ContentItem.SectionBody> = constitution.toContentItems()
        .filterIsInstance<ContentItem.SectionBody>()
        .associateBy { it.id }

    val annotations: StateFlow<Annotations> = repository.annotations

    var dialog: StudyDialog? by mutableStateOf(null)
        private set

    fun openDialog(newDialog: StudyDialog) {
        dialog = newDialog
    }

    fun closeDialog() {
        dialog = null
    }

    fun toggleBookmark(sectionId: String) =
        repository.setBookmarked(sectionId, sectionId !in annotations.value.bookmarks)

    fun saveNote(sectionId: String, text: String) = repository.setNote(sectionId, text)

    fun highlight(passages: List<Passage>, color: HighlightColor) =
        repository.addHighlights(passages.map { Highlight(it, color) })

    fun removeHighlights(passages: List<Passage>) = repository.removeHighlights(passages)

    fun toggleSectionHighlight(item: ContentItem.SectionBody) {
        val highlights = annotations.value.highlightsIn(item.id)
        if (highlights.isEmpty()) {
            val passages = item.section.paragraphs.mapIndexed { index, paragraph ->
                Passage(item.id, index, start = 0, end = paragraph.length)
            }
            highlight(passages, HighlightColor.Yellow)
        } else {
            removeHighlights(highlights.map { it.passage })
        }
    }
}
