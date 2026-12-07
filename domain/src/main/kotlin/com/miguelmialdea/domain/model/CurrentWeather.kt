package com.miguelmialdea.domain.model

data class CurrentWeather(
    val temperatureCelsius: Double,
    val windSpeedKmh: Double,
    val weatherCode: Int,
    val time: String
)
