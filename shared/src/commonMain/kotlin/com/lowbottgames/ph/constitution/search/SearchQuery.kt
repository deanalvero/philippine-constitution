package com.lowbottgames.ph.constitution.search

private val whitespace = Regex("""\s+""")
private val quotedPhrase = Regex(""""([^"]+)"""")

private val stopWords = setOf(
    "a", "an", "and", "as", "at", "be", "by", "for", "from", "in", "is", "it", "its", "of", "on",
    "or", "that", "the", "their", "this", "to", "with",
)

internal fun String.normalized(): String = trim().replace(whitespace, " ").withPlainQuotes()

internal fun String.toSearchMatcher(): SearchMatcher {
    val words = tokenize().map { it.text }
    if (words.isEmpty()) return SearchMatcher(literal = this)

    val phrases = quotedPhrase.findAll(this)
        .map { match -> match.groupValues[1].tokenize().map { SearchTerm(it.text) } }
        .filter { it.isNotEmpty() }
        .toList()
    val looseWords = replace(quotedPhrase, " ").tokenize().map { it.text }
    val terms = looseWords.filterNot { it in stopWords }
        .ifEmpty { if (phrases.isEmpty()) looseWords else emptyList() }

    return SearchMatcher(
        terms = terms.distinct().map(::SearchTerm),
        phrases = phrases,
        wholeQuery = if (words.size > 1 && phrases.isEmpty()) words.map(::SearchTerm) else emptyList(),
    )
}
