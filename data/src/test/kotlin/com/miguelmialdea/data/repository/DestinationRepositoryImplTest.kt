package com.miguelmialdea.data.repository

import com.miguelmialdea.data.cache.SearchCache
import com.miguelmialdea.domain.error.DomainError
import java.io.IOException
import kotlin.time.Duration.Companion.minutes
import kotlin.time.TestTimeSource
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import retrofit2.HttpException
import retrofit2.Response

class DestinationRepositoryImplTest {
    private val timeSource = TestTimeSource()
    private val geocodingApi = FakeGeocodingApi()
    private val forecastApi = FakeForecastApi()
    private val repository =
        DestinationRepositoryImpl(geocodingApi, forecastApi, SearchCache(timeSource))

    private fun httpException(code: Int) =
        HttpException(Response.error<Any>(code, "".toResponseBody()))

    @Test
    fun `cache miss calls remote once and returns mapped results`() = runTest {
        val result = repository.search("madrid")

        assertEquals(listOf("Madrid"), result.getOrThrow().map { it.name })
        assertEquals(1, geocodingApi.searchCalls)
    }

    @Test
    fun `same query within ttl is served from cache`() = runTest {
        repository.search("madrid")
        repository.search("madrid")

        assertEquals(1, geocodingApi.searchCalls)
    }

    @Test
    fun `query is normalized for cache and remote`() = runTest {
        repository.search("  Madrid ")
        repository.search("madrid")

        assertEquals(1, geocodingApi.searchCalls)
        assertEquals("madrid", geocodingApi.lastSearchedName)
    }

    @Test
    fun `expired cache goes to remote again`() = runTest {
        repository.search("madrid")
        timeSource += 5.minutes
        repository.search("madrid")

        assertEquals(2, geocodingApi.searchCalls)
    }

    @Test
    fun `failures are not cached`() = runTest {
        geocodingApi.searchError = IOException("no internet")
        val first = repository.search("madrid")

        geocodingApi.searchError = null
        val second = repository.search("madrid")

        assertTrue(first.exceptionOrNull() is DomainError.Network)
        assertTrue(second.isSuccess)
        assertEquals(2, geocodingApi.searchCalls)
    }

    @Test
    fun `detail returns destination with current weather`() = runTest {
        val detail = repository.detail(3117735).getOrThrow()

        assertEquals("Madrid", detail.destination.name)
        assertEquals(12.9, detail.weather?.temperatureCelsius)
    }

    @Test
    fun `detail is returned without weather when forecast fails`() = runTest {
        forecastApi.error = IOException("forecast down")

        val detail = repository.detail(3117735).getOrThrow()

        assertEquals("Madrid", detail.destination.name)
        assertNull(detail.weather)
    }

    @Test
    fun `unknown id answered with 400 maps to NotFound`() = runTest {
        geocodingApi.getError = httpException(400)

        val result = repository.detail(1)

        assertTrue(result.exceptionOrNull() is DomainError.NotFound)
    }

    @Test
    fun `server error in detail maps to Server`() = runTest {
        geocodingApi.getError = httpException(500)

        val result = repository.detail(1)

        assertEquals(500, (result.exceptionOrNull() as DomainError.Server).code)
    }
}
