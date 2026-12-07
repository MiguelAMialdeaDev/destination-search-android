package com.miguelmialdea.domain.util

import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

suspend inline fun <T> suspendRunCatching(block: () -> T): Result<T> = try {
    Result.success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: Exception) {
    currentCoroutineContext().ensureActive()
    Result.failure(e)
}

inline fun <T> Result<T>.mapFailure(transform: (Throwable) -> Throwable): Result<T> = fold(
    onSuccess = { Result.success(it) },
    onFailure = { Result.failure(transform(it)) }
)
