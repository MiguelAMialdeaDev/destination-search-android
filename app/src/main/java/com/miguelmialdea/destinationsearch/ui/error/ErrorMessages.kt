package com.miguelmialdea.destinationsearch.ui.error

import androidx.annotation.StringRes
import com.miguelmialdea.destinationsearch.R
import com.miguelmialdea.domain.error.DomainError

@StringRes
fun Throwable.toMessageRes(): Int = when (this) {
    is DomainError.Network -> R.string.error_network
    is DomainError.Server -> R.string.error_server
    is DomainError.NotFound -> R.string.error_not_found
    else -> R.string.error_unknown
}
