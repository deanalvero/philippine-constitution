package com.lowbottgames.ph.constitution.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class StudyRepository(private val store: KeyValueStore) {

    private val _annotations = MutableStateFlow(store.getJson(ANNOTATIONS_KEY, Annotations()))
    val annotations: StateFlow<Annotations> = _annotations.asStateFlow()

    fun setBookmarked(sectionId: String, bookmarked: Boolean) = update {
        it.copy(bookmarks = if (bookmarked) it.bookmarks + sectionId else it.bookmarks - sectionId)
    }

    fun setNote(sectionId: String, text: String) = update {
        val note = text.trim()
        it.copy(notes = if (note.isEmpty()) it.notes - sectionId else it.notes + (sectionId to note))
    }

    fun addHighlights(highlights: List<Highlight>) = update {
        highlights.fold(it) { annotations, highlight -> annotations.withHighlight(highlight) }
    }

    fun removeHighlights(passages: List<Passage>) = update { it.withoutHighlights(passages) }

    fun restoreNote(sectionId: String, text: String) {
        if (sectionId !in annotations.value.notes) setNote(sectionId, text)
    }

    fun restoreHighlight(highlight: Highlight) {
        val isReplaced = annotations.value.highlights.any { it.passage.overlaps(highlight.passage) }
        if (!isReplaced) addHighlights(listOf(highlight))
    }

    private fun update(transform: (Annotations) -> Annotations) {
        val updated = transform(annotations.value)
        if (updated == annotations.value) return
        _annotations.value = updated
        store.putJson(ANNOTATIONS_KEY, updated)
    }

    private companion object {
        const val ANNOTATIONS_KEY = "study_annotations"
    }
}
