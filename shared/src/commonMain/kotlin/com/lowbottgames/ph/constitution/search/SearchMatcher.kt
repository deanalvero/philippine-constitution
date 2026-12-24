package com.lowbottgames.ph.constitution.search

internal class SearchTerm(private val word: String) {

    private val inflections: Set<String> = buildSet {
        add(word)
        add("${word}s")
        add("$word's")
        if (word.length > MIN_STEM_LENGTH) {
            when {
                word.endsWith("ies") -> add(word.dropLast(3) + "y")
                word.endsWith("s") && !word.endsWith("ss") -> add(word.dropLast(1))
                word.endsWith("y") -> add(word.dropLast(1) + "ies")
            }
        }
    }

    fun weight(token: String): Double = when {
        token in inflections -> 1.0
        token.startsWith(word) -> PREFIX_WEIGHT
        else -> 0.0
    }

    fun matches(token: String): Boolean = token in inflections || token.startsWith(word)

    private companion object {
        const val MIN_STEM_LENGTH = 3
        const val PREFIX_WEIGHT = 0.4
    }
}

class SearchMatcher internal constructor(
    internal val terms: List<SearchTerm> = emptyList(),
    internal val phrases: List<List<SearchTerm>> = emptyList(),
    internal val wholeQuery: List<SearchTerm> = emptyList(),
    internal val literal: String? = null,
) {
    fun ranges(text: String): List<IntRange> {
        if (literal != null) return text.rangesOf(literal)
        if (terms.isEmpty() && phrases.isEmpty()) return emptyList()

        val tokens = text.tokenize()
        val words = tokens.map { it.text }
        val termRanges = tokens
            .filter { token -> terms.any { it.matches(token.text) } }
            .map { it.start until it.end }
        val phraseRanges = (phrases + listOf(wholeQuery)).flatMap { phrase ->
            words.indicesOf(phrase).map { index ->
                tokens[index].start until tokens[index + phrase.size - 1].end
            }
        }
        return (termRanges + phraseRanges).merged(text)
    }

    private fun String.rangesOf(literal: String): List<IntRange> {
        val source = withPlainQuotes()
        return generateSequence(source.indexOf(literal, ignoreCase = true)) { start ->
            source.indexOf(literal, startIndex = start + literal.length, ignoreCase = true)
        }.takeWhile { it >= 0 }
            .map { it until it + literal.length }
            .toList()
    }

    private fun List<IntRange>.merged(text: String): List<IntRange> =
        sortedBy { it.first }.fold(mutableListOf()) { merged, range ->
            val previous = merged.lastOrNull()
            if (previous != null && text.isBlankBetween(previous.last + 1, range.first)) {
                merged[merged.lastIndex] = previous.first..maxOf(previous.last, range.last)
            } else {
                merged += range
            }
            merged
        }

    private fun String.isBlankBetween(start: Int, end: Int): Boolean =
        start >= end || substring(start, end).isBlank()

    companion object {
        val None = SearchMatcher()
    }
}

internal fun List<String>.indicesOf(phrase: List<SearchTerm>): List<Int> =
    if (phrase.isEmpty()) {
        emptyList()
    } else {
        (0..size - phrase.size).filter { start ->
            phrase.indices.all { phrase[it].matches(this[start + it]) }
        }
    }
