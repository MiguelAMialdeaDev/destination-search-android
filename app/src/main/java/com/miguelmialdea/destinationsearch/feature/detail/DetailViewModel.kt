package com.miguelmialdea.destinationsearch.feature.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.miguelmialdea.destinationsearch.navigation.Route
import com.miguelmialdea.destinationsearch.ui.error.toMessageRes
import com.miguelmialdea.domain.usecase.GetDestinationDetailUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

@HiltViewModel
class DetailViewModel @Inject constructor(
    private val getDestinationDetail: GetDestinationDetailUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val id: Long = checkNotNull(savedStateHandle[Route.Detail.ID_ARG])
    private val retryTrigger = MutableStateFlow(0)

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<DetailUiState> = retryTrigger
        .flatMapLatest { detailFlow() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = DetailUiState.Loading
        )

    fun retry() {
        retryTrigger.update { it + 1 }
    }

    private fun detailFlow(): Flow<DetailUiState> = flow {
        emit(DetailUiState.Loading)
        val state = getDestinationDetail(id).fold(
            onSuccess = { detail -> DetailUiState.Success(detail.toUi()) },
            onFailure = { error -> DetailUiState.Error(error.toMessageRes()) }
        )
        emit(state)
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
