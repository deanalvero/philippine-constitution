package com.lowbottgames.ph.constitution.search

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SnippetTest {

    private val filler = "word ".repeat(60).trim()

    @Test
    fun shortTextIsKeptWhole() {
        val snippet = "suffrage".toSearchMatcher().snippetOf(listOf("Suffrage may be exercised."))

        assertEquals(Snippet("Suffrage may be exercised.", listOf(0..7)), snippet)
    }

    @Test
    fun longTextIsCutAroundTheMatch() {
        val snippet = "suffrage".toSearchMatcher()
            .snippetOf(listOf(filler, "$filler suffrage $filler"))

        assertTrue(snippet.text.startsWith("…word"))
        assertTrue(snippet.text.endsWith("word…"))
        assertTrue(snippet.text.length <= 170)
        assertEquals("suffrage", snippet.text.substring(snippet.matches.single()))
    }

    @Test
    fun textWithoutMatchesStartsAtTheBeginning() {
        val snippet = SearchMatcher.None.snippetOf(listOf("Start $filler"))

        assertTrue(snippet.text.startsWith("Start word"))
        assertEquals(emptyList(), snippet.matches)
    }
}
