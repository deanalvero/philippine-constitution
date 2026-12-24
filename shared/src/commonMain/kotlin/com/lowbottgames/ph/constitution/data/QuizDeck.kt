package com.lowbottgames.ph.constitution.data

import kotlin.random.Random

class QuizDeck(
    private val questions: List<QuizQuestion>,
    private val random: Random = Random.Default,
) {
    private val remaining = ArrayDeque<QuizQuestion>()
    private var previous: QuizQuestion? = null

    init {
        require(questions.isNotEmpty())
    }

    fun next(): QuizQuestion {
        if (remaining.isEmpty()) {
            remaining += questions.shuffled(random).sortedBy { it == previous }
        }
        val question = remaining.removeFirst()
        previous = question
        return question.copy(choices = question.choices.shuffled(random))
    }
}
