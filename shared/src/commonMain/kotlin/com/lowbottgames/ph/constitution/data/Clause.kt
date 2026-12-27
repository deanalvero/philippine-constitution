package com.lowbottgames.ph.constitution.data

data class Clause(
    val text: String,
    val textStart: Int = 0,
    val marker: String? = null,
    val level: Int = 0,
    val reference: String = "",
)

private val markerPattern = Regex("""^(\((?:\d{1,2}|[a-z])\))\s+""")

fun Section.paragraphAt(reference: String): Int? =
    toClauses().indexOfFirst { it.reference == reference }.takeIf { it >= 0 }

fun Section.toClauses(): List<Clause> {
    val markers = paragraphs.map { markerPattern.find(it)?.groupValues?.get(1) }
    var numberedMarker: String? = null

    return paragraphs.mapIndexed { index, paragraph ->
        val marker = markers[index]
        val isNumbered = marker != null && marker[1].isDigit()
        if (isNumbered) numberedMarker = marker

        when {
            marker == null -> {
                val continuesClause = numberedMarker != null &&
                    markers.drop(index + 1).any { it != null }
                Clause(
                    text = paragraph,
                    level = if (continuesClause) 1 else 0,
                    reference = numberedMarker.takeIf { continuesClause }.orEmpty(),
                )
            }
            else -> {
                val textStart = markerPattern.find(paragraph)?.value.orEmpty().length
                Clause(
                    text = paragraph.substring(textStart),
                    textStart = textStart,
                    marker = marker,
                    level = if (isNumbered || numberedMarker == null) 1 else 2,
                    reference = if (isNumbered) marker else numberedMarker.orEmpty() + marker,
                )
            }
        }
    }
}
