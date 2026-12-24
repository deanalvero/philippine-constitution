package com.lowbottgames.ph.constitution.ui.study

import androidx.compose.ui.text.AnnotatedString
import com.lowbottgames.ph.constitution.data.Clause
import com.lowbottgames.ph.constitution.data.Passage
import com.lowbottgames.ph.constitution.search.tokenize

private const val WORD_TAG = "word"
private const val SEPARATOR = '/'

fun AnnotatedString.Builder.addWordAnnotations(sectionId: String, paragraph: Int, clause: Clause) {
    clause.text.tokenize().forEach { word ->
        val start = clause.textStart + word.start
        val end = clause.textStart + word.end
        addStringAnnotation(
            tag = WORD_TAG,
            annotation = listOf(sectionId, paragraph, start, end).joinToString("$SEPARATOR"),
            start = word.start,
            end = word.end,
        )
    }
}

fun AnnotatedString.toPassage(): Passage? {
    val words = getStringAnnotations(WORD_TAG, start = 0, end = length)
        .filter { it.start < it.end }
        .map { it.item.toPassage() }
    val first = words.minByOrNull { it.start } ?: return null
    return first.copy(end = words.maxOf { it.end })
}

private fun String.toPassage(): Passage {
    val (sectionId, paragraph, start, end) = split(SEPARATOR)
    return Passage(sectionId, paragraph.toInt(), start.toInt(), end.toInt())
}
