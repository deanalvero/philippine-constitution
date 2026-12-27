package com.lowbottgames.ph.constitution.ui.quiz

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lowbottgames.ph.constitution.data.Article
import com.lowbottgames.ph.constitution.data.Constitution
import com.lowbottgames.ph.constitution.data.ContentItem
import com.lowbottgames.ph.constitution.data.QuizDeck
import com.lowbottgames.ph.constitution.data.QuizProgressRepository
import com.lowbottgames.ph.constitution.data.QuizQuestion
import com.lowbottgames.ph.constitution.data.QuizRepository
import com.lowbottgames.ph.constitution.data.QuizResults
import com.lowbottgames.ph.constitution.data.QuizScore
import com.lowbottgames.ph.constitution.data.missedIn
import com.lowbottgames.ph.constitution.data.scoreIn
import com.lowbottgames.ph.constitution.data.toContentItems
import com.lowbottgames.ph.constitution.ui.components.ReaderState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface QuizPractice {
    data object All : QuizPractice

    data object Missed : QuizPractice

    data class OfArticle(val article: Article) : QuizPractice
}

data class PracticeOption(val practice: QuizPractice, val questionCount: Int)

sealed interface QuizUiState {
    data object Loading : QuizUiState

    data object Error : QuizUiState

    data class Ready(
        val options: List<PracticeOption>,
        val practice: QuizPractice,
        val score: QuizScore,
        val question: QuizQuestion?,
        val selectedChoice: String? = null,
    ) : QuizUiState
}

class QuizViewModel(
    constitution: Constitution,
    private val repository: QuizRepository,
    private val progressRepository: QuizProgressRepository,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    val reader = ReaderState(constitution)

    private val articles = constitution.articles
    private val sections = constitution.toContentItems()
        .filterIsInstance<ContentItem.SectionBody>()
        .associateBy { it.citation }

    private var questions: List<QuizQuestion> = emptyList()
    private var questionsByArticleId: Map<String, List<QuizQuestion>> = emptyMap()
    private var deck = QuizDeck { questions }

    private val session = MutableStateFlow<Session>(Session.Loading)

    val uiState: StateFlow<QuizUiState> = combine(
        session,
        progressRepository.results,
        ::createUiState,
    ).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000),
        initialValue = QuizUiState.Loading,
    )

    init {
        savedStateHandle.get<String>(OPENED_SECTION_KEY)?.let { reader.open(it) }
        load()
    }

    fun load() {
        viewModelScope.launch {
            session.value = Session.Loading
            try {
                questions = repository.getQuestions().filter { it.citation in sections }
                questionsByArticleId =
                    questions.groupBy { sections.getValue(it.citation).article.id }
                start(QuizPractice.All)
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Throwable) {
                session.value = Session.Error
            }
        }
    }

    fun onPracticeClick(practice: QuizPractice) {
        if (practice != activeSession?.practice) start(practice)
    }

    fun onChoiceClick(choice: String) {
        val active = activeSession?.takeIf { it.selectedChoice == null } ?: return
        val question = active.question ?: return
        session.value = active.copy(selectedChoice = choice)
        progressRepository.record(question, isCorrect = choice == question.answer)
    }

    fun onNextClick() {
        activeSession?.let { session.value = Session.Active(it.practice, deck.next()) }
    }

    fun onReadClick(question: QuizQuestion) {
        val sectionId = sections.getValue(question.citation).id
        savedStateHandle[OPENED_SECTION_KEY] = sectionId
        reader.open(sectionId)
    }

    fun onScoreReset() {
        progressRepository.clear()
        if (activeSession?.practice == QuizPractice.Missed) start(QuizPractice.Missed)
    }

    private val activeSession: Session.Active?
        get() = session.value as? Session.Active

    private fun start(practice: QuizPractice) {
        deck = QuizDeck { questionsFor(practice, progressRepository.results.value) }
        session.value = Session.Active(practice, deck.next())
    }

    private fun questionsFor(practice: QuizPractice, results: QuizResults): List<QuizQuestion> =
        when (practice) {
            QuizPractice.All -> questions
            QuizPractice.Missed -> questions.missedIn(results)
            is QuizPractice.OfArticle -> questionsByArticleId[practice.article.id].orEmpty()
        }

    private fun createUiState(session: Session, results: QuizResults): QuizUiState = when (session) {
        Session.Loading -> QuizUiState.Loading
        Session.Error -> QuizUiState.Error
        is Session.Active -> {
            val practices = listOf(QuizPractice.All, QuizPractice.Missed) +
                articles.filter { it.id in questionsByArticleId }.map(QuizPractice::OfArticle)
            val scoredQuestions = (session.practice as? QuizPractice.OfArticle)
                ?.let { questionsFor(it, results) }
                ?: questions
            QuizUiState.Ready(
                options = practices.map { PracticeOption(it, questionsFor(it, results).size) },
                practice = session.practice,
                score = scoredQuestions.scoreIn(results),
                question = session.question,
                selectedChoice = session.selectedChoice,
            )
        }
    }

    private sealed interface Session {
        data object Loading : Session

        data object Error : Session

        data class Active(
            val practice: QuizPractice,
            val question: QuizQuestion?,
            val selectedChoice: String? = null,
        ) : Session
    }

    private companion object {
        const val OPENED_SECTION_KEY = "openedSectionId"
    }
}
