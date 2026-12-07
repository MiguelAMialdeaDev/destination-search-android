package com.miguelmialdea.destinationsearch.feature.search

import androidx.annotation.StringRes

sealed interface SearchUiState {
    data object Idle : SearchUiState

    data object Loading : SearchUiState

    data class Success(val items: List<DestinationItemUi>) : SearchUiState

    data class Empty(val query: String) : SearchUiState

    data class Error(@StringRes val messageRes: Int) : SearchUiState
}
