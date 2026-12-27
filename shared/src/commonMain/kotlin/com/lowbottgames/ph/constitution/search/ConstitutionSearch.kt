package com.lowbottgames.ph.constitution.search

import com.lowbottgames.ph.constitution.data.Article
import com.lowbottgames.ph.constitution.data.Constitution
import com.lowbottgames.ph.constitution.data.ContentItem
import com.lowbottgames.ph.constitution.data.toContentItems
import kotlin.math.abs
import kotlin.math.ln

data class SearchResults(
    val query: String = "",
    val items: List<ContentItem> = emptyList(),
    val matcher: SearchMatcher = SearchMatcher.None,
    val isPartialMatch: Boolean = false,
    val correctedQuery: String? = null,
    val citedParagraph: String? = null,
)

class ConstitutionSearch(constitution: Constitution) {

    val articles: List<Article> = constitution.articles

    private val documents = constitution.toContentItems().map(::SearchDocument)
    private val averageLength = documents.map { it.length }.average()
    private val vocabulary: Map<String, Int> = documents.flatMap { it.vocabulary }
        .groupingBy { it }
        .eachCount()

    fun search(query: String): SearchResults {
        val text = query.normalized()
        if (text.isEmpty()) return SearchResults(query)

        Citation.parse(text)?.let { citation ->
            val items = documents.map { it.item }.filter(citation::matches)
            if (items.isNotEmpty() || citation.isCertain) {
                return SearchResults(query, items, citedParagraph = citation.paragraph)
            }
        }

        val correctedText = text.replaceLooseWords(::correctionFor)
        val matcher = correctedText.withoutAbbreviations().toSearchMatcher()
        if (matcher.literal != null) {
            return SearchResults(
                query = query,
                items = documents.filter { it.contains(matcher) }.map { it.item },
                matcher = matcher,
            )
        }

        val candidates = documents.filter { document -> matcher.phrases.all(document::contains) }
        val exactMatches = candidates.filter { document -> matcher.terms.all(document::matches) }
        val isPartialMatch = exactMatches.isEmpty() && matcher.terms.size > 1
        val matches = if (isPartialMatch) {
            candidates.filter { document -> matcher.terms.any(document::matches) }
        } else {
            exactMatches
        }
        return SearchResults(
            query = query,
            items = matches.rankedBy(matcher),
            matcher = matcher,
            isPartialMatch = isPartialMatch && matches.isNotEmpty(),
            correctedQuery = correctedText.takeIf { it != text },
        )
    }

    private fun correctionFor(word: String): String? {
        val maxDistance = when (word.length) {
            in 0..<MIN_CORRECTED_LENGTH -> return null
            in MIN_CORRECTED_LENGTH..<LONG_WORD_LENGTH -> 1
            else -> 2
        }
        val term = SearchTerm(word)
        if (word in abbreviations || documents.any { it.matches(term) }) return null

        return vocabulary.entries
            .filter { (candidate, _) ->
                candidate.first() == word.first() && abs(candidate.length - word.length) <= maxDistance
            }
            .map { (candidate, count) -> Triple(candidate, editDistance(word, candidate), count) }
            .filter { (_, distance, _) -> distance <= maxDistance }
            .minWithOrNull(compareBy({ it.second }, { -it.third }))
            ?.first
    }

    private fun List<SearchDocument>.rankedBy(matcher: SearchMatcher): List<ContentItem> {
        val terms = matcher.terms + matcher.phrases.flatten()
        val weights = terms.associateWith { term ->
            val frequency = documents.count { it.matches(term) }
            ln(1 + (documents.size - frequency + 0.5) / (frequency + 0.5))
        }
        return map { document -> document.item to document.score(matcher, weights) }
            .sortedByDescending { (_, score) -> score }
            .map { (item, _) -> item }
    }

    private fun SearchDocument.score(
        matcher: SearchMatcher,
        weights: Map<SearchTerm, Double>,
    ): Double {
        val lengthFactor = 1 - LENGTH_INFLUENCE + LENGTH_INFLUENCE * length / averageLength
        val score = weights.entries.sumOf { (term, weight) ->
            val frequency = frequency(term)
            weight * frequency * (SATURATION + 1) / (frequency + SATURATION * lengthFactor)
        }
        val coverage = matcher.terms.count(::matches).toDouble() / matcher.terms.size.coerceAtLeast(1)
        val phraseBoost = if (contains(matcher.wholeQuery)) PHRASE_BOOST else 1.0
        return score * phraseBoost * if (matcher.terms.isEmpty()) 1.0 else coverage
    }

    private companion object {
        const val SATURATION = 1.2
        const val LENGTH_INFLUENCE = 0.5
        const val PHRASE_BOOST = 2.0
        const val MIN_CORRECTED_LENGTH = 4
        const val LONG_WORD_LENGTH = 9
    }
}

private class SearchDocument(val item: ContentItem) {

    private val texts: List<String> = when (item) {
        is ContentItem.ArticleHeader -> listOf(item.article.label, item.article.title.orEmpty())
        is ContentItem.GroupHeader -> listOf(item.label)
        is ContentItem.SectionBody -> item.section.paragraphs
    }
    private val fields: List<List<String>> = texts.map { it.words() }
    private val citation: List<String> =
        if (item is ContentItem.SectionBody) item.citation.words() else emptyList()
    private val topics: List<List<String>> = searchTopics[item.id].orEmpty().map { it.words() }
    private val commission: List<String> = (item as? ContentItem.SectionBody)?.group
        ?.takeIf { it.code != null }?.heading?.words().orEmpty()
    private val searchableFields: List<List<String>> = fields + topics + listOf(commission)
    private val fieldWeight = if (item is ContentItem.SectionBody) 1.0 else HEADING_WEIGHT

    val length: Int = fields.sumOf { it.size }

    val vocabulary: Set<String> = (fields + topics).flatten().toSet()

    fun matches(term: SearchTerm): Boolean =
        citation.any(term::matches) || searchableFields.any { it.any(term::matches) }

    fun frequency(term: SearchTerm): Double =
        fieldWeight * fields.sumOf { field -> field.sumOf(term::weight) } +
            TOPIC_WEIGHT * topics.sumOf { topic -> topic.sumOf(term::weight) } +
            COMMISSION_WEIGHT * commission.sumOf(term::weight) +
            citation.sumOf(term::weight)

    fun contains(phrase: List<SearchTerm>): Boolean =
        phrase.isNotEmpty() && searchableFields.any { it.indicesOf(phrase).isNotEmpty() }

    fun contains(matcher: SearchMatcher): Boolean = texts.any { matcher.ranges(it).isNotEmpty() }

    private fun String.words(): List<String> = tokenize().map { it.text }

    private companion object {
        const val HEADING_WEIGHT = 2.0
        const val TOPIC_WEIGHT = 2.0
        const val COMMISSION_WEIGHT = 0.5
    }
}
