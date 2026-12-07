package com.miguelmialdea.data.remote.api

import com.miguelmialdea.data.remote.dto.ForecastResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

interface ForecastApi {

    @GET("v1/forecast")
    suspend fun current(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") fields: String = CURRENT_FIELDS,
        @Query("timezone") timezone: String = "auto"
    ): ForecastResponseDto

    companion object {
        const val BASE_URL = "https://api.open-meteo.com/"
        const val CURRENT_FIELDS = "temperature_2m,wind_speed_10m,weather_code"
    }
}
