package com.miguelmialdea.destinationsearch.feature.search

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.miguelmialdea.destinationsearch.ui.error.toMessageRes
import com.miguelmialdea.domain.usecase.SearchDestinationsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchDestinations: SearchDestinationsUseCase,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    val query: StateFlow<String> = savedStateHandle.getStateFlow(KEY_QUERY, "")

    private val retryTrigger = MutableStateFlow(0)

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<SearchUiState> =
        combine(
            query.map { it.trim() }.distinctUntilChanged(),
            retryTrigger
        ) { query, _ -> query }
            .flatMapLatest { query -> searchFlow(query) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = SearchUiState.Idle
            )

    fun onQueryChange(value: String) {
        savedStateHandle[KEY_QUERY] = value
    }

    fun retry() {
        retryTrigger.update { it + 1 }
    }

    private fun searchFlow(query: String): Flow<SearchUiState> {
        val tooShort = query.length < SearchDestinationsUseCase.MIN_QUERY_LENGTH
        if (tooShort) return flowOf(SearchUiState.Idle)

        return flow {
            emit(SearchUiState.Loading)
            delay(DEBOUNCE_MS)
            val state = searchDestinations(query).fold(
                onSuccess = { destinations ->
                    if (destinations.isEmpty()) {
                        SearchUiState.Empty(query)
                    } else {
                        SearchUiState.Success(destinations.map { it.toItemUi() })
                    }
                },
                onFailure = { error -> SearchUiState.Error(error.toMessageRes()) }
            )
            emit(state)
        }
    }

    companion object {
        const val DEBOUNCE_MS = 300L
        private const val STOP_TIMEOUT_MS = 5_000L
        private const val KEY_QUERY = "query"
    }
}
