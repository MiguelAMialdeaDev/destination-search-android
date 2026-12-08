package com.miguelmialdea.destinationsearch.feature.detail

import androidx.annotation.StringRes

sealed interface DetailUiState {
    data object Loading : DetailUiState

    data class Success(val detail: DetailUi) : DetailUiState

    data class Error(@StringRes val messageRes: Int) : DetailUiState
}
