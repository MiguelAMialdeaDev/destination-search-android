package com.miguelmialdea.domain.util

import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class SuspendRunCatchingTest {
    @Test
    fun `returns success when block succeeds`() = runTest {
        val result = suspendRunCatching { 42 }

        assertEquals(42, result.getOrThrow())
    }

    @Test
    fun `returns failure when block throws`() = runTest {
        val result = suspendRunCatching { throw IOException("boom") }

        assertTrue(result.exceptionOrNull() is IOException)
    }

    @Test
    fun `rethrows CancellationException instead of returning failure`() = runTest {
        val thrown = runCatching {
            suspendRunCatching { throw CancellationException("cancelled") }
        }.exceptionOrNull()

        assertTrue(thrown is CancellationException)
    }

    @Test
    fun `mapFailure transforms the error and keeps success`() {
        val failure = Result.failure<Int>(IOException("boom")).mapFailure {
            IllegalStateException(it)
        }
        val success = Result.success(1).mapFailure { IllegalStateException(it) }

        assertTrue(failure.exceptionOrNull() is IllegalStateException)
        assertEquals(1, success.getOrThrow())
    }
}
