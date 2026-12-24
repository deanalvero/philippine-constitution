package com.lowbottgames.ph.constitution.search

internal data class Token(val text: String, val start: Int, val end: Int)

internal fun String.tokenize(): List<Token> = buildList {
    val source = this@tokenize
    var start = -1
    for (index in 0..source.length) {
        if (index < source.length && source.isWordCharacter(index)) {
            if (start < 0) start = index
        } else if (start >= 0) {
            val word = source.substring(start, index).withPlainQuotes().lowercase()
            add(Token(word, start, index))
            start = -1
        }
    }
}

private fun String.isWordCharacter(index: Int): Boolean {
    val character = this[index]
    return character.isLetterOrDigit() ||
        (character == '\'' || character == '\u2019') &&
        getOrNull(index - 1)?.isLetter() == true &&
        getOrNull(index + 1)?.isLetter() == true
}

internal fun String.withPlainQuotes(): String = this
    .replace('\u2018', '\'')
    .replace('\u2019', '\'')
    .replace('\u201C', '"')
    .replace('\u201D', '"')
