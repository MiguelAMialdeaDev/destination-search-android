package com.miguelmialdea.data.remote.api

import com.miguelmialdea.data.remote.dto.GeocodingResultDto
import com.miguelmialdea.data.remote.dto.GeocodingSearchResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

interface GeocodingApi {

    @GET("v1/search")
    suspend fun search(
        @Query("name") name: String,
        @Query("count") count: Int = 20,
        @Query("language") language: String = "es",
        @Query("format") format: String = "json"
    ): GeocodingSearchResponseDto

    @GET("v1/get")
    suspend fun get(
        @Query("id") id: Long,
        @Query("language") language: String = "es"
    ): GeocodingResultDto

    companion object {
        const val BASE_URL = "https://geocoding-api.open-meteo.com/"
    }
}
