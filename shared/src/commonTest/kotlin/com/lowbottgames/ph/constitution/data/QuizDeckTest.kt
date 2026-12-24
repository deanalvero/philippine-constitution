package com.lowbottgames.ph.constitution.data

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class QuizDeckTest {

    private val questions = List(5) { index ->
        QuizQuestion(
            question = "Question $index",
            choices = listOf("A", "B", "C", "D"),
            answer = "A",
            article = "Article I",
        )
    }

    @Test
    fun everyQuestionIsShownBeforeAnyRepeats() {
        val deck = QuizDeck(questions, Random(1))

        repeat(20) {
            val round = List(questions.size) { deck.next().question }
            assertEquals(questions.map { it.question }.toSet(), round.toSet())
        }
    }

    @Test
    fun theSameQuestionIsNeverShownTwiceInARow() {
        val deck = QuizDeck(questions, Random(2))

        List(200) { deck.next().question }
            .zipWithNext()
            .forEach { (current, next) -> assertNotEquals(current, next) }
    }

    @Test
    fun choicesAreShownInDifferentOrders() {
        val deck = QuizDeck(questions, Random(3))
        val orders = List(200) { deck.next().choices }

        orders.forEach { assertEquals(setOf("A", "B", "C", "D"), it.toSet()) }
        assertTrue(orders.toSet().size > 20)
        assertEquals(setOf(0, 1, 2, 3), orders.map { it.indexOf("A") }.toSet())
    }

    @Test
    fun aSingleQuestionCanRepeat() {
        val deck = QuizDeck(questions.take(1))

        assertEquals(deck.next().question, deck.next().question)
    }
}
