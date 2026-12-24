package com.lowbottgames.ph.constitution.data

import kotlinx.serialization.Serializable

@Serializable
data class QuizQuestion(
    val question: String,
    val choices: List<String>,
    val answer: String,
    val article: String,
    val section: Int? = null,
) {
    val citation: String
        get() = if (section == null) article else "$article, Section $section"
}
