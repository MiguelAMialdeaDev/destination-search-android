package com.miguelmialdea.data.repository

import com.miguelmialdea.data.cache.SearchCache
import com.miguelmialdea.data.remote.api.ForecastApi
import com.miguelmialdea.data.remote.api.GeocodingApi
import com.miguelmialdea.data.remote.mapper.toDomain
import com.miguelmialdea.data.remote.mapper.toDomainError
import com.miguelmialdea.data.remote.mapper.toDomainOrNull
import com.miguelmialdea.domain.error.DomainError
import com.miguelmialdea.domain.model.Destination
import com.miguelmialdea.domain.model.DestinationDetail
import com.miguelmialdea.domain.repository.DestinationRepository
import com.miguelmialdea.domain.util.mapFailure
import com.miguelmialdea.domain.util.suspendRunCatching
import javax.inject.Inject
import retrofit2.HttpException

class DestinationRepositoryImpl @Inject constructor(
    private val geocodingApi: GeocodingApi,
    private val forecastApi: ForecastApi,
    private val searchCache: SearchCache
) : DestinationRepository {

    override suspend fun search(query: String): Result<List<Destination>> {
        val key = SearchCache.normalize(query)
        searchCache.get(key)?.let { return Result.success(it) }

        return suspendRunCatching { geocodingApi.search(name = key).toDomain() }
            .onSuccess { searchCache.put(key, it) }
            .mapFailure { it.toDomainError() }
    }

    override suspend fun detail(id: Long): Result<DestinationDetail> = suspendRunCatching {
        val destination = geocodingApi.get(id).toDomainOrNull() ?: throw DomainError.NotFound()
        val weather = suspendRunCatching {
            forecastApi.current(destination.latitude, destination.longitude)
        }
            .getOrNull()
            ?.current
            ?.toDomainOrNull()
        DestinationDetail(destination, weather)
    }.mapFailure { error ->
        if (error is HttpException && error.code() == HTTP_BAD_REQUEST) {
            DomainError.NotFound()
        } else {
            error.toDomainError()
        }
    }

    private companion object {
        const val HTTP_BAD_REQUEST = 400
    }
}
