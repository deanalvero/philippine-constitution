package com.lowbottgames.ph.constitution.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lowbottgames.ph.constitution.data.Constitution
import com.lowbottgames.ph.constitution.data.ConstitutionRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface AppUiState {
    data object Loading : AppUiState

    data object Error : AppUiState

    data class Ready(val constitution: Constitution) : AppUiState
}

class AppViewModel(private val repository: ConstitutionRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<AppUiState>(AppUiState.Loading)
    val uiState: StateFlow<AppUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = AppUiState.Loading
            _uiState.value = try {
                AppUiState.Ready(repository.getConstitution())
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Throwable) {
                AppUiState.Error
            }
        }
    }
}
