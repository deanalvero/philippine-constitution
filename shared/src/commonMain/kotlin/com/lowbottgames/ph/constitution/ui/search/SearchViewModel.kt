package com.lowbottgames.ph.constitution.ui.search

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.SavedStateHandleSaveableApi
import androidx.lifecycle.viewmodel.compose.saveable
import com.lowbottgames.ph.constitution.data.Constitution
import com.lowbottgames.ph.constitution.search.ConstitutionSearch
import com.lowbottgames.ph.constitution.search.SearchResults
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class SearchViewModel(
    constitution: Constitution,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val search = ConstitutionSearch(constitution)

    @OptIn(SavedStateHandleSaveableApi::class)
    val query: TextFieldState = savedStateHandle.saveable(
        key = "query",
        saver = TextFieldState.Saver,
        init = { TextFieldState() },
    )

    val results: StateFlow<SearchResults> = snapshotFlow { query.text.toString() }
        .map(search::search)
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000),
            initialValue = search.search(query.text.toString()),
        )
}
