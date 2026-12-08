package com.miguelmialdea.destinationsearch.feature.detail

import androidx.lifecycle.SavedStateHandle
import com.miguelmialdea.destinationsearch.R
import com.miguelmialdea.destinationsearch.navigation.Route
import com.miguelmialdea.destinationsearch.testing.FakeDestinationRepository
import com.miguelmialdea.destinationsearch.testing.MainDispatcherExtension
import com.miguelmialdea.destinationsearch.testing.destination
import com.miguelmialdea.domain.error.DomainError
import com.miguelmialdea.domain.model.CurrentWeather
import com.miguelmialdea.domain.model.DestinationDetail
import com.miguelmialdea.domain.usecase.GetDestinationDetailUseCase
import java.io.IOException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith

@OptIn(ExperimentalCoroutinesApi::class)
@ExtendWith(MainDispatcherExtension::class)
class DetailViewModelTest {
    private val repository = FakeDestinationRepository()
    private val viewModel by lazy {
        DetailViewModel(
            GetDestinationDetailUseCase(repository),
            SavedStateHandle(mapOf(Route.Detail.ID_ARG to MADRID_ID))
        )
    }

    private val madrid = destination(MADRID_ID, "Madrid")
    private val sunny = CurrentWeather(
        temperatureCelsius = 21.5,
        windSpeedKmh = 8.0,
        weatherCode = 0,
        time = "2026-12-08T12:00"
    )

    private fun TestScope.collectStates(): List<DetailUiState> {
        val states = mutableListOf<DetailUiState>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.toList(states)
        }
        runCurrent()
        return states
    }

    @Test
    fun `loads the detail for the id in the route`() = runTest {
        repository.detailResult = Result.success(DestinationDetail(madrid, sunny))
        val states = collectStates()

        advanceUntilIdle()

        assertEquals(listOf(MADRID_ID), repository.requestedDetailIds)
        assertEquals(DetailUiState.Loading, states.first())
        val detail = (states.last() as DetailUiState.Success).detail
        assertEquals("Madrid", detail.name)
        assertEquals(21.5, detail.weather?.temperatureCelsius)
        assertEquals(R.string.weather_clear, detail.weather?.descriptionRes)
    }

    @Test
    fun `missing weather still shows the destination`() = runTest {
        repository.detailResult = Result.success(DestinationDetail(madrid, weather = null))
        val states = collectStates()

        advanceUntilIdle()

        val detail = (states.last() as DetailUiState.Success).detail
        assertEquals("Madrid", detail.name)
        assertNull(detail.weather)
    }

    @Test
    fun `unknown id emits Error with the not found message`() = runTest {
        repository.detailResult = Result.failure(DomainError.NotFound())
        val states = collectStates()

        advanceUntilIdle()

        assertEquals(DetailUiState.Error(R.string.error_not_found), states.last())
    }

    @Test
    fun `retry loads the detail again after a failure`() = runTest {
        repository.detailResult = Result.failure(DomainError.Network(IOException("no internet")))
        val states = collectStates()
        advanceUntilIdle()
        assertEquals(DetailUiState.Error(R.string.error_network), states.last())

        repository.detailResult = Result.success(DestinationDetail(madrid, sunny))
        viewModel.retry()
        advanceUntilIdle()

        assertEquals(listOf(MADRID_ID, MADRID_ID), repository.requestedDetailIds)
        assertEquals("Madrid", (states.last() as DetailUiState.Success).detail.name)
    }

    @Test
    fun `subtitle joins region and country and skips the missing ones`() {
        val withRegion = madrid.copy(region = "Comunidad de Madrid")
        val withoutAny = madrid.copy(region = null, country = null)

        assertEquals(
            "Comunidad de Madrid, España",
            DestinationDetail(withRegion, null).toUi().subtitle
        )
        assertNull(DestinationDetail(withoutAny, null).toUi().subtitle)
    }

    private companion object {
        const val MADRID_ID = 3117735L
    }
}
