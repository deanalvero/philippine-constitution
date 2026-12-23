package com.lowbottgames.ph.constitution.search

import com.lowbottgames.ph.constitution.data.Constitution
import com.lowbottgames.ph.constitution.data.ContentItem
import com.lowbottgames.ph.constitution.data.toContentItems

data class SearchResults(
    val query: String,
    val items: List<ContentItem>,
    val highlight: String = "",
)

class ConstitutionSearch(constitution: Constitution) {

    private val items = constitution.toContentItems()

    fun search(query: String): SearchResults {
        val phrase = query.normalized()
        if (phrase.isEmpty()) return SearchResults(query, items)

        Citation.parse(phrase)?.let { citation ->
            return SearchResults(query, items.filter(citation::matches))
        }
        return SearchResults(query, items.filter { it.contains(phrase) }, highlight = phrase)
    }

    private fun ContentItem.contains(phrase: String): Boolean = when (this) {
        is ContentItem.ArticleHeader ->
            article.label.containsPhrase(phrase) || article.title.orEmpty().containsPhrase(phrase)
        is ContentItem.GroupHeader -> label.containsPhrase(phrase)
        is ContentItem.SectionBody ->
            section.label.orEmpty().containsPhrase(phrase) ||
                section.paragraphs.any { it.containsPhrase(phrase) }
    }
}

fun highlightRanges(text: String, phrase: String): List<IntRange> {
    if (phrase.isEmpty()) return emptyList()
    val source = text.withPlainQuotes()
    return generateSequence(source.indexOf(phrase, ignoreCase = true)) { start ->
        source.indexOf(phrase, startIndex = start + phrase.length, ignoreCase = true)
    }.takeWhile { it >= 0 }
        .map { it until it + phrase.length }
        .toList()
}

private val whitespace = Regex("""\s+""")

private fun String.normalized(): String = trim().replace(whitespace, " ").withPlainQuotes()

private fun String.containsPhrase(phrase: String): Boolean =
    withPlainQuotes().contains(phrase, ignoreCase = true)

private fun String.withPlainQuotes(): String = this
    .replace('\u2018', '\'')
    .replace('\u2019', '\'')
    .replace('\u201C', '"')
    .replace('\u201D', '"')
