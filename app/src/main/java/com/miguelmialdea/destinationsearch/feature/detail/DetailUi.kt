package com.miguelmialdea.destinationsearch.feature.detail

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import com.miguelmialdea.domain.model.CurrentWeather
import com.miguelmialdea.domain.model.DestinationDetail

@Immutable
data class DetailUi(
    val name: String,
    val subtitle: String?,
    val latitude: Double,
    val longitude: Double,
    val population: Long?,
    val elevation: Double?,
    val timezone: String?,
    val weather: WeatherUi?
)

@Immutable
data class WeatherUi(
    val temperatureCelsius: Double,
    val windSpeedKmh: Double,
    @StringRes val descriptionRes: Int
)

fun DestinationDetail.toUi(): DetailUi = DetailUi(
    name = destination.name,
    subtitle = listOfNotNull(destination.region, destination.country)
        .joinToString(", ")
        .ifEmpty { null },
    latitude = destination.latitude,
    longitude = destination.longitude,
    population = destination.population,
    elevation = destination.elevation,
    timezone = destination.timezone,
    weather = weather?.toUi()
)

private fun CurrentWeather.toUi(): WeatherUi = WeatherUi(
    temperatureCelsius = temperatureCelsius,
    windSpeedKmh = windSpeedKmh,
    descriptionRes = weatherDescriptionRes(weatherCode)
)
