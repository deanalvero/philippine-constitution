package com.lowbottgames.ph.constitution.data

import kotlin.test.Test
import kotlin.test.assertEquals

class ClauseTest {

    private fun clauses(vararg paragraphs: String) =
        Section(id = "section", paragraphs = paragraphs.toList()).toClauses()

    @Test
    fun separatesMarkersFromText() {
        val clause = clauses("(11) Perform such other duties.").single()

        assertEquals("(11)", clause.marker)
        assertEquals("Perform such other duties.", clause.text)
        assertEquals(5, clause.textStart)
    }

    @Test
    fun nestsLetteredClausesUnderNumberedOnes() {
        val clauses = clauses("Powers:", "(1) First.", "(2) Second:", "(a) Part.", "(3) Third.")

        assertEquals(listOf(0, 1, 1, 2, 1), clauses.map { it.level })
        assertEquals(listOf("", "(1)", "(2)", "(2)(a)", "(3)"), clauses.map { it.reference })
    }

    @Test
    fun indentsParagraphsThatContinueAClause() {
        val clauses = clauses("(1) First.", "Continued.", "(2) Second.", "Closing.")

        assertEquals(listOf(1, 1, 1, 0), clauses.map { it.level })
        assertEquals(listOf("(1)", "(1)", "(2)", ""), clauses.map { it.reference })
    }

    @Test
    fun leavesInlineParenthesesAlone() {
        val clause = clauses("I do solemnly swear (or affirm) that I will.").single()

        assertEquals(null, clause.marker)
        assertEquals(0, clause.level)
    }
}
