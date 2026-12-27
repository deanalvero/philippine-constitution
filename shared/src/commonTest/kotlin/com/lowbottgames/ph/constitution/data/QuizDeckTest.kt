package com.lowbottgames.ph.constitution.data

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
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

    private fun deck(seed: Int, questions: List<QuizQuestion> = this.questions) =
        QuizDeck(Random(seed)) { questions }

    private fun QuizDeck.nextQuestion(): QuizQuestion = checkNotNull(next())

    @Test
    fun everyQuestionIsShownBeforeAnyRepeats() {
        val deck = deck(seed = 1)

        repeat(20) {
            val round = List(questions.size) { deck.nextQuestion().question }
            assertEquals(questions.map { it.question }.toSet(), round.toSet())
        }
    }

    @Test
    fun theSameQuestionIsNeverShownTwiceInARow() {
        val deck = deck(seed = 2)

        List(200) { deck.nextQuestion().question }
            .zipWithNext()
            .forEach { (current, next) -> assertNotEquals(current, next) }
    }

    @Test
    fun choicesAreShownInDifferentOrders() {
        val deck = deck(seed = 3)
        val orders = List(200) { deck.nextQuestion().choices }

        orders.forEach { assertEquals(setOf("A", "B", "C", "D"), it.toSet()) }
        assertTrue(orders.toSet().size > 20)
        assertEquals(setOf(0, 1, 2, 3), orders.map { it.indexOf("A") }.toSet())
    }

    @Test
    fun aSingleQuestionCanRepeat() {
        val deck = deck(seed = 4, questions = questions.take(1))

        assertEquals(deck.nextQuestion().question, deck.nextQuestion().question)
    }

    @Test
    fun questionsAreChosenAgainForEveryRound() {
        val available = questions.take(2).toMutableList()
        val deck = QuizDeck(Random(5)) { available }
        repeat(2) { deck.next() }

        available.clear()

        assertNull(deck.next())
    }
}
