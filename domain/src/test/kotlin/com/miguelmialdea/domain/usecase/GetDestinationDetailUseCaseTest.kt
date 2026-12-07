package com.miguelmialdea.domain.usecase

import com.miguelmialdea.domain.destination
import com.miguelmialdea.domain.error.DomainError
import com.miguelmialdea.domain.model.DestinationDetail
import com.miguelmialdea.domain.repository.DestinationRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class GetDestinationDetailUseCaseTest {
    private val repository: DestinationRepository = mockk()
    private val getDestinationDetail = GetDestinationDetailUseCase(repository)

    @Test
    fun `returns detail from repository`() = runTest {
        val detail = DestinationDetail(destination(), weather = null)
        coEvery { repository.detail(3117735) } returns Result.success(detail)

        val result = getDestinationDetail(3117735)

        assertEquals(detail, result.getOrThrow())
        coVerify(exactly = 1) { repository.detail(3117735) }
    }

    @Test
    fun `propagates NotFound from repository`() = runTest {
        coEvery { repository.detail(any()) } returns Result.failure(DomainError.NotFound())

        val result = getDestinationDetail(1)

        assertTrue(result.exceptionOrNull() is DomainError.NotFound)
    }
}
