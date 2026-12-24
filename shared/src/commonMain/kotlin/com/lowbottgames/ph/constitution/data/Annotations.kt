package com.lowbottgames.ph.constitution.data

import kotlinx.serialization.Serializable

enum class HighlightColor { Yellow, Green, Blue, Pink }

@Serializable
data class Passage(
    val sectionId: String,
    val paragraph: Int,
    val start: Int,
    val end: Int,
) {
    fun overlaps(other: Passage): Boolean = sectionId == other.sectionId &&
        paragraph == other.paragraph &&
        start < other.end &&
        other.start < end
}

@Serializable
data class Highlight(
    val passage: Passage,
    val color: HighlightColor = HighlightColor.Yellow,
)

@Serializable
data class Annotations(
    val bookmarks: Set<String> = emptySet(),
    val highlights: List<Highlight> = emptyList(),
    val notes: Map<String, String> = emptyMap(),
) {
    fun highlightsIn(sectionId: String): List<Highlight> =
        highlights.filter { it.passage.sectionId == sectionId }

    fun withHighlight(highlight: Highlight): Annotations {
        val (merged, others) = highlights.partition {
            it.color == highlight.color && it.passage.overlaps(highlight.passage)
        }
        val passages = merged.map { it.passage } + highlight.passage
        val passage = highlight.passage.copy(
            start = passages.minOf { it.start },
            end = passages.maxOf { it.end },
        )
        return copy(
            highlights = others.flatMap { it.without(passage) } + highlight.copy(passage = passage),
        )
    }

    fun withoutHighlights(passages: List<Passage>): Annotations = copy(
        highlights = highlights.filterNot { highlight ->
            passages.any(highlight.passage::overlaps)
        },
    )

    private fun Highlight.without(other: Passage): List<Highlight> =
        if (passage.overlaps(other)) {
            listOf(passage.copy(end = other.start), passage.copy(start = other.end))
                .filter { it.start < it.end }
                .map { copy(passage = it) }
        } else {
            listOf(this)
        }
}
