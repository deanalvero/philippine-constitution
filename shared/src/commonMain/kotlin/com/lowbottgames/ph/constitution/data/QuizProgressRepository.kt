package com.lowbottgames.ph.constitution.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

typealias QuizResults = Map<String, Boolean>

data class QuizScore(val correct: Int, val answered: Int)

fun List<QuizQuestion>.scoreIn(results: QuizResults): QuizScore {
    val answers = mapNotNull { results[it.question] }
    return QuizScore(correct = answers.count { it }, answered = answers.size)
}

fun List<QuizQuestion>.missedIn(results: QuizResults): List<QuizQuestion> =
    filter { results[it.question] == false }

class QuizProgressRepository(private val store: KeyValueStore) {

    private val _results = MutableStateFlow<QuizResults>(store.getJson(RESULTS_KEY, emptyMap()))
    val results: StateFlow<QuizResults> = _results.asStateFlow()

    fun record(question: QuizQuestion, isCorrect: Boolean) =
        save(results.value + (question.question to isCorrect))

    fun clear() = save(emptyMap())

    private fun save(results: QuizResults) {
        _results.value = results
        store.putJson(RESULTS_KEY, results)
    }

    private companion object {
        const val RESULTS_KEY = "quiz_results"
    }
}
