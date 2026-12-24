package com.lowbottgames.ph.constitution.search

data class Snippet(val text: String, val matches: List<IntRange> = emptyList())

fun SearchMatcher.snippetOf(paragraphs: List<String>): Snippet {
    val (text, ranges) = paragraphs
        .map { it to ranges(it) }
        .maxByOrNull { (_, ranges) -> ranges.sumOf { it.last - it.first + 1 } }
        ?: return Snippet("")

    val firstMatch = ranges.firstOrNull()?.first ?: 0
    val start = if (firstMatch <= LEADING_LENGTH) {
        0
    } else {
        text.indexOf(' ', firstMatch - LEADING_LENGTH).let { if (it in 0..<firstMatch) it + 1 else firstMatch }
    }
    val end = if (text.length - start <= SNIPPET_LENGTH) {
        text.length
    } else {
        text.lastIndexOf(' ', start + SNIPPET_LENGTH).takeIf { it > start } ?: (start + SNIPPET_LENGTH)
    }
    val prefix = if (start > 0) "…" else ""
    val suffix = if (end < text.length) "…" else ""
    val shift = prefix.length - start

    return Snippet(
        text = prefix + text.substring(start, end) + suffix,
        matches = ranges.filter { it.first >= start && it.last < end }
            .map { it.first + shift..it.last + shift },
    )
}

private const val LEADING_LENGTH = 50
private const val SNIPPET_LENGTH = 160
