package com.miguelmialdea.destinationsearch.feature.search

import androidx.lifecycle.SavedStateHandle
import com.miguelmialdea.destinationsearch.R
import com.miguelmialdea.destinationsearch.feature.search.SearchViewModel.Companion.DEBOUNCE_MS
import com.miguelmialdea.destinationsearch.testing.FakeDestinationRepository
import com.miguelmialdea.destinationsearch.testing.MainDispatcherExtension
import com.miguelmialdea.destinationsearch.testing.destination
import com.miguelmialdea.domain.error.DomainError
import com.miguelmialdea.domain.usecase.SearchDestinationsUseCase
import java.io.IOException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith

@OptIn(ExperimentalCoroutinesApi::class)
@ExtendWith(MainDispatcherExtension::class)
class SearchViewModelTest {
    private val repository = FakeDestinationRepository()
    private val viewModel by lazy {
        SearchViewModel(SearchDestinationsUseCase(repository), SavedStateHandle())
    }

    private val madrid = destination(1, "Madrid")
    private val madridejos = destination(2, "Madridejos")

    private fun TestScope.collectStates(): List<SearchUiState> {
        val states = mutableListOf<SearchUiState>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.toList(states)
        }
        runCurrent()
        return states
    }

    @Test
    fun `initial state is Idle`() = runTest {
        val states = collectStates()

        assertEquals(listOf(SearchUiState.Idle), states)
    }

    @Test
    fun `query shorter than 3 chars stays Idle without searching`() = runTest {
        val states = collectStates()

        viewModel.onQueryChange("ma")
        advanceUntilIdle()

        assertEquals(SearchUiState.Idle, states.last())
        assertTrue(repository.searchedQueries.isEmpty())
    }

    @Test
    fun `emits Loading at once and searches only after the debounce`() = runTest {
        repository.results["madrid"] = listOf(madrid)
        val states = collectStates()

        viewModel.onQueryChange("madrid")
        runCurrent()
        assertEquals(SearchUiState.Loading, states.last())

        advanceTimeBy(DEBOUNCE_MS - 1)
        runCurrent()
        assertTrue(repository.searchedQueries.isEmpty())

        advanceTimeBy(1)
        runCurrent()
        assertEquals(listOf("madrid"), repository.searchedQueries)
        assertEquals(SearchUiState.Success(listOf(madrid.toItemUi())), states.last())
    }

    @Test
    fun `empty result emits Empty with the query`() = runTest {
        val states = collectStates()

        viewModel.onQueryChange("zzzz")
        advanceUntilIdle()

        assertEquals(SearchUiState.Empty("zzzz"), states.last())
    }

    @Test
    fun `failure emits Error with the network message`() = runTest {
        repository.errors["madrid"] = DomainError.Network(IOException("no internet"))
        val states = collectStates()

        viewModel.onQueryChange("madrid")
        advanceUntilIdle()

        assertEquals(SearchUiState.Error(R.string.error_network), states.last())
    }

    @Test
    fun `trailing space does not trigger a second search`() = runTest {
        repository.results["madrid"] = listOf(madrid)
        collectStates()

        viewModel.onQueryChange("madrid")
        advanceUntilIdle()
        viewModel.onQueryChange("madrid ")
        advanceUntilIdle()

        assertEquals(listOf("madrid"), repository.searchedQueries)
    }

    @Test
    fun `typing during the debounce never sends the old query`() = runTest {
        collectStates()

        viewModel.onQueryChange("mad")
        advanceTimeBy(DEBOUNCE_MS / 2)
        viewModel.onQueryChange("madr")
        advanceUntilIdle()

        assertEquals(listOf("madr"), repository.searchedQueries)
    }

    @Test
    fun `new query cancels the request in flight and its result is never shown`() = runTest {
        repository.delays["mad"] = 1_000
        repository.results["mad"] = listOf(madrid)
        repository.results["madr"] = listOf(madrid, madridejos)
        val states = collectStates()

        viewModel.onQueryChange("mad")
        advanceTimeBy(DEBOUNCE_MS + 400)
        runCurrent()
        assertEquals(listOf("mad"), repository.searchedQueries)

        viewModel.onQueryChange("madr")
        runCurrent()
        assertEquals(SearchUiState.Loading, states.last())

        advanceUntilIdle()

        val successes = states.filterIsInstance<SearchUiState.Success>()
        assertEquals(1, successes.size)
        assertEquals(listOf("Madrid", "Madridejos"), successes.single().items.map { it.title })
        assertEquals(listOf("mad"), repository.cancelledQueries)
    }

    @Test
    fun `retry searches the same query again`() = runTest {
        repository.errors["madrid"] = DomainError.Network(IOException("no internet"))
        repository.results["madrid"] = listOf(madrid)
        val states = collectStates()

        viewModel.onQueryChange("madrid")
        advanceUntilIdle()
        assertTrue(states.last() is SearchUiState.Error)

        repository.errors.clear()
        viewModel.retry()
        advanceUntilIdle()

        assertEquals(SearchUiState.Success(listOf(madrid.toItemUi())), states.last())
        assertEquals(listOf("madrid", "madrid"), repository.searchedQueries)
    }

    @Test
    fun `query is restored from SavedStateHandle`() {
        val restored = SearchViewModel(
            SearchDestinationsUseCase(repository),
            SavedStateHandle(mapOf("query" to "valencia"))
        )

        assertEquals("valencia", restored.query.value)
    }
}
