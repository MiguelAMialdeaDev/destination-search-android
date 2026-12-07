package com.miguelmialdea.data.remote.mapper

import com.miguelmialdea.data.remote.dto.CurrentWeatherDto
import com.miguelmialdea.data.remote.dto.GeocodingResultDto
import com.miguelmialdea.data.remote.dto.GeocodingSearchResponseDto
import com.miguelmialdea.domain.model.CurrentWeather
import com.miguelmialdea.domain.model.Destination

fun GeocodingSearchResponseDto.toDomain(): List<Destination> = results.orEmpty().mapNotNull {
    it.toDomainOrNull()
}

fun GeocodingResultDto.toDomainOrNull(): Destination? {
    val id = id ?: return null
    val name = name?.takeIf { it.isNotBlank() } ?: return null
    val latitude = latitude ?: return null
    val longitude = longitude ?: return null

    return Destination(
        id = id,
        name = name,
        country = country,
        countryCode = countryCode,
        region = admin1,
        latitude = latitude,
        longitude = longitude,
        timezone = timezone,
        population = population,
        elevation = elevation
    )
}

fun CurrentWeatherDto.toDomainOrNull(): CurrentWeather? {
    return CurrentWeather(
        temperatureCelsius = temperature ?: return null,
        windSpeedKmh = windSpeed ?: return null,
        weatherCode = weatherCode ?: return null,
        time = time ?: return null
    )
}
