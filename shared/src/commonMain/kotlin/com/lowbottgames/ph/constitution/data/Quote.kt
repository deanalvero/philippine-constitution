package com.lowbottgames.ph.constitution.data

const val SOURCE_TITLE = "1987 Philippine Constitution"

val ContentItem.SectionBody.sourceCitation: String
    get() = "$SOURCE_TITLE, $citation"

fun ContentItem.SectionBody.toQuote(): String =
    quote(section.paragraphs.joinToString("\n"), citation)

fun List<Passage>.toQuote(sections: Map<String, ContentItem.SectionBody>): String {
    val passages = filter { it.sectionId in sections }
    return quote(
        text = passages.joinToString("\n") { it.textIn(sections.getValue(it.sectionId)) },
        citation = passages.groupBy { it.sectionId }.entries.joinToString("; ") { (id, group) ->
            sections.getValue(id).citationFor(group)
        },
    )
}

fun Passage.textIn(item: ContentItem.SectionBody): String {
    val text = item.section.paragraphs.getOrNull(paragraph).orEmpty()
    val validStart = start.coerceIn(0, text.length)
    return text.substring(validStart, end.coerceIn(validStart, text.length))
}

fun ContentItem.SectionBody.citationFor(passages: List<Passage>): String {
    val paragraph = passages.map { it.paragraph }.distinct().singleOrNull() ?: return citation
    return citation + section.toClauses().getOrNull(paragraph)?.reference.orEmpty()
}

private fun quote(text: String, citation: String): String = "$text\n\n— $SOURCE_TITLE, $citation"
