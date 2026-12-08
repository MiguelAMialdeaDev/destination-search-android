package com.miguelmialdea.destinationsearch.testing

import com.miguelmialdea.domain.error.DomainError
import com.miguelmialdea.domain.model.Destination
import com.miguelmialdea.domain.model.DestinationDetail
import com.miguelmialdea.domain.repository.DestinationRepository
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.delay

class FakeDestinationRepository : DestinationRepository {
    val results = mutableMapOf<String, List<Destination>>()
    val errors = mutableMapOf<String, Throwable>()
    val delays = mutableMapOf<String, Long>()

    val searchedQueries = mutableListOf<String>()
    val cancelledQueries = mutableListOf<String>()
    val requestedDetailIds = mutableListOf<Long>()

    var detailResult: Result<DestinationDetail> = Result.failure(DomainError.NotFound())

    override suspend fun search(query: String): Result<List<Destination>> {
        searchedQueries += query
        try {
            delay(delays[query] ?: 0)
        } catch (e: CancellationException) {
            cancelledQueries += query
            throw e
        }
        errors[query]?.let { return Result.failure(it) }
        return Result.success(results[query].orEmpty())
    }

    override suspend fun detail(id: Long): Result<DestinationDetail> {
        requestedDetailIds += id
        return detailResult
    }
}

fun destination(id: Long, name: String) = Destination(
    id = id,
    name = name,
    country = "España",
    countryCode = "ES",
    region = null,
    latitude = 40.4,
    longitude = -3.7,
    timezone = "Europe/Madrid",
    population = null,
    elevation = null
)
