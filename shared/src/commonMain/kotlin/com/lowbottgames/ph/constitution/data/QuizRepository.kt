package com.lowbottgames.ph.constitution.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import philippineconstitution.shared.generated.resources.Res

class QuizRepository(
    private val readJson: suspend () -> String = {
        Res.readBytes("files/quiz.json").decodeToString()
    },
) {
    suspend fun getQuestions(): List<QuizQuestion> = withContext(Dispatchers.Default) {
        Json.decodeFromString<List<QuizQuestion>>(readJson())
    }
}
