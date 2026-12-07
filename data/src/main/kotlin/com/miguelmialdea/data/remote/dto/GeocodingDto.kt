package com.miguelmialdea.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GeocodingSearchResponseDto(
    @SerialName("results") val results: List<GeocodingResultDto>? = null
)

@Serializable
data class GeocodingResultDto(
    @SerialName("id") val id: Long? = null,
    @SerialName("name") val name: String? = null,
    @SerialName("latitude") val latitude: Double? = null,
    @SerialName("longitude") val longitude: Double? = null,
    @SerialName("elevation") val elevation: Double? = null,
    @SerialName("country_code") val countryCode: String? = null,
    @SerialName("country") val country: String? = null,
    @SerialName("admin1") val admin1: String? = null,
    @SerialName("timezone") val timezone: String? = null,
    @SerialName("population") val population: Long? = null
)
