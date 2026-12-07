package com.miguelmialdea.domain.usecase

import com.miguelmialdea.domain.destination
import com.miguelmialdea.domain.error.DomainError
import com.miguelmialdea.domain.repository.DestinationRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import java.io.IOException
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class SearchDestinationsUseCaseTest {
    private val repository: DestinationRepository = mockk()
    private val searchDestinations = SearchDestinationsUseCase(repository)

    @Test
    fun `query shorter than 3 chars returns empty without calling repository`() = runTest {
        val result = searchDestinations("ma")

        assertTrue(result.getOrThrow().isEmpty())
        coVerify(exactly = 0) { repository.search(any()) }
    }

    @Test
    fun `blank padded query shorter than 3 chars does not call repository`() = runTest {
        val result = searchDestinations("  ma  ")

        assertTrue(result.getOrThrow().isEmpty())
        coVerify(exactly = 0) { repository.search(any()) }
    }

    @Test
    fun `query is trimmed before calling repository`() = runTest {
        coEvery { repository.search("madrid") } returns Result.success(emptyList())

        searchDestinations("  madrid  ")

        coVerify(exactly = 1) { repository.search("madrid") }
    }

    @Test
    fun `returns destinations from repository`() = runTest {
        val destinations = listOf(destination())
        coEvery { repository.search("madrid") } returns Result.success(destinations)

        val result = searchDestinations("madrid")

        assertEquals(destinations, result.getOrThrow())
    }

    @Test
    fun `propagates repository failure`() = runTest {
        val error = DomainError.Network(IOException("timeout"))
        coEvery { repository.search("madrid") } returns Result.failure(error)

        val result = searchDestinations("madrid")

        assertSame(error, result.exceptionOrNull())
    }
}
