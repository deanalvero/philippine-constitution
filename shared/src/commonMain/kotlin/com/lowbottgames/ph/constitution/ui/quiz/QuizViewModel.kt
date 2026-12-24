package com.lowbottgames.ph.constitution.ui.quiz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lowbottgames.ph.constitution.data.Constitution
import com.lowbottgames.ph.constitution.data.ContentItem
import com.lowbottgames.ph.constitution.data.QuizDeck
import com.lowbottgames.ph.constitution.data.QuizQuestion
import com.lowbottgames.ph.constitution.data.QuizRepository
import com.lowbottgames.ph.constitution.data.toContentItems
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface QuizUiState {
    data object Loading : QuizUiState

    data object Error : QuizUiState

    data class Ready(
        val question: QuizQuestion,
        val sectionId: String?,
        val selectedChoice: String? = null,
    ) : QuizUiState {
        val isAnswered: Boolean
            get() = selectedChoice != null

        val isCorrect: Boolean
            get() = selectedChoice == question.answer
    }
}

class QuizViewModel(
    constitution: Constitution,
    private val repository: QuizRepository,
) : ViewModel() {

    private val sectionIds = constitution.toContentItems()
        .filterIsInstance<ContentItem.SectionBody>()
        .associate { it.citation to it.id }

    private var deck: QuizDeck? = null

    private val _uiState = MutableStateFlow<QuizUiState>(QuizUiState.Loading)
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = QuizUiState.Loading
            try {
                deck = QuizDeck(repository.getQuestions())
                onNextClick()
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Throwable) {
                _uiState.value = QuizUiState.Error
            }
        }
    }

    fun onChoiceClick(choice: String) = _uiState.update { state ->
        if (state is QuizUiState.Ready && !state.isAnswered) {
            state.copy(selectedChoice = choice)
        } else {
            state
        }
    }

    fun onNextClick() {
        val question = deck?.next() ?: return
        _uiState.value = QuizUiState.Ready(question, sectionIds[question.citation])
    }
}
