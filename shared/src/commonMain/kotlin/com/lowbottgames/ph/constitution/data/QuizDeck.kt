package com.lowbottgames.ph.constitution.data

import kotlin.random.Random

class QuizDeck(
    private val random: Random = Random.Default,
    private val questions: () -> List<QuizQuestion>,
) {
    private val remaining = ArrayDeque<QuizQuestion>()
    private var previous: QuizQuestion? = null

    fun next(): QuizQuestion? {
        if (remaining.isEmpty()) {
            remaining += questions().shuffled(random).sortedBy { it == previous }
        }
        val question = remaining.removeFirstOrNull() ?: return null
        previous = question
        return question.copy(choices = question.choices.shuffled(random))
    }
}
