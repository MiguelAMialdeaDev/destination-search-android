package com.miguelmialdea.data.repository

import com.miguelmialdea.data.remote.api.ForecastApi
import com.miguelmialdea.data.remote.api.GeocodingApi
import com.miguelmialdea.data.remote.dto.CurrentWeatherDto
import com.miguelmialdea.data.remote.dto.ForecastResponseDto
import com.miguelmialdea.data.remote.dto.GeocodingResultDto
import com.miguelmialdea.data.remote.dto.GeocodingSearchResponseDto

val madridDto = GeocodingResultDto(
    id = 3117735,
    name = "Madrid",
    latitude = 40.4165,
    longitude = -3.70256,
    countryCode = "ES",
    country = "España"
)

class FakeGeocodingApi : GeocodingApi {
    var searchCalls = 0
    var lastSearchedName: String? = null
    var searchResponse = GeocodingSearchResponseDto(results = listOf(madridDto))
    var searchError: Throwable? = null

    var getResponse = madridDto
    var getError: Throwable? = null

    override suspend fun search(
        name: String,
        count: Int,
        language: String,
        format: String
    ): GeocodingSearchResponseDto {
        searchCalls++
        lastSearchedName = name
        searchError?.let { throw it }
        return searchResponse
    }

    override suspend fun get(id: Long, language: String): GeocodingResultDto {
        getError?.let { throw it }
        return getResponse
    }
}

class FakeForecastApi : ForecastApi {
    var response = ForecastResponseDto(
        current = CurrentWeatherDto(
            time = "2026-12-07T16:30",
            temperature = 12.9,
            windSpeed = 4.3,
            weatherCode = 0
        )
    )
    var error: Throwable? = null

    override suspend fun current(
        latitude: Double,
        longitude: Double,
        fields: String,
        timezone: String
    ): ForecastResponseDto {
        error?.let { throw it }
        return response
    }
}
