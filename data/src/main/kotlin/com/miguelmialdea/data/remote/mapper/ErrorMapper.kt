package com.miguelmialdea.data.remote.mapper

import com.miguelmialdea.domain.error.DomainError
import java.io.IOException
import retrofit2.HttpException

fun Throwable.toDomainError(): DomainError = when (this) {
    is DomainError -> this
    is IOException -> DomainError.Network(this)
    is HttpException -> DomainError.Server(code())
    else -> DomainError.Unknown(this)
}
