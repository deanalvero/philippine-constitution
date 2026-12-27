package com.lowbottgames.ph.constitution.data

import kotlin.test.Test
import kotlin.test.assertEquals

class QuizProgressRepositoryTest {

    private val store = InMemoryStore()
    private val repository = QuizProgressRepository(store)
    private val questions = List(4) { index ->
        QuizQuestion("Question $index", listOf("A", "B"), answer = "A", article = "Article I")
    }

    @Test
    fun scoreCountsTheLatestAnswerToEachQuestion() {
        repository.record(questions[0], isCorrect = true)
        repository.record(questions[1], isCorrect = false)
        repository.record(questions[2], isCorrect = false)
        repository.record(questions[2], isCorrect = true)

        val saved = QuizProgressRepository(store).results.value

        assertEquals(QuizScore(correct = 2, answered = 3), questions.scoreIn(saved))
        assertEquals(listOf(questions[1]), questions.missedIn(saved))
    }

    @Test
    fun answersToRemovedQuestionsAreIgnored() {
        repository.record(questions[0], isCorrect = false)

        val remaining = questions.drop(1)

        assertEquals(QuizScore(correct = 0, answered = 0), remaining.scoreIn(repository.results.value))
        assertEquals(emptyList(), remaining.missedIn(repository.results.value))
    }

    @Test
    fun clearingRemovesTheScore() {
        repository.record(questions[0], isCorrect = true)

        repository.clear()

        assertEquals(emptyMap(), QuizProgressRepository(store).results.value)
    }
}
