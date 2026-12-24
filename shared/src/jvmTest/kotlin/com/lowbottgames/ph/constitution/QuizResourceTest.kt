package com.lowbottgames.ph.constitution

import com.lowbottgames.ph.constitution.data.ConstitutionRepository
import com.lowbottgames.ph.constitution.data.ContentItem
import com.lowbottgames.ph.constitution.data.QuizRepository
import com.lowbottgames.ph.constitution.data.toContentItems
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking

class QuizResourceTest {

    private val questions = runBlocking { QuizRepository().getQuestions() }

    @Test
    fun containsAtLeastOneHundredFiftyQuestions() {
        assertTrue(questions.size >= 150)
        assertEquals(questions.size, questions.distinctBy { it.question }.size)
    }

    @Test
    fun everyQuestionHasFourDifferentChoicesIncludingTheAnswer() {
        questions.forEach { question ->
            assertEquals(4, question.choices.distinct().size, question.question)
            assertTrue(question.answer in question.choices, question.question)
        }
    }

    @Test
    fun everyQuestionCitesAnExistingSection() {
        val citations = runBlocking { ConstitutionRepository().getConstitution() }
            .toContentItems()
            .filterIsInstance<ContentItem.SectionBody>()
            .map { it.citation }
            .toSet()

        questions.forEach { assertTrue(it.citation in citations, "${it.citation}: ${it.question}") }
    }
}
