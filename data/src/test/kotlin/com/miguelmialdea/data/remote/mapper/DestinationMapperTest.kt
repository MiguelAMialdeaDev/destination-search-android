package com.miguelmialdea.data.remote.mapper

import com.miguelmialdea.data.remote.dto.CurrentWeatherDto
import com.miguelmialdea.data.remote.dto.GeocodingResultDto
import com.miguelmialdea.data.remote.dto.GeocodingSearchResponseDto
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class DestinationMapperTest {
    private val madridDto = GeocodingResultDto(
        id = 3117735,
        name = "Madrid",
        latitude = 40.4165,
        longitude = -3.70256,
        elevation = 665.0,
        countryCode = "ES",
        country = "España",
        admin1 = "Comunidad Autónoma de Madrid",
        timezone = "Europe/Madrid",
        population = 3255944
    )

    @Test
    fun `maps every field and renames admin1 to region`() {
        val destination = madridDto.toDomainOrNull()!!

        assertEquals(3117735L, destination.id)
        assertEquals("Madrid", destination.name)
        assertEquals("Comunidad Autónoma de Madrid", destination.region)
        assertEquals("ES", destination.countryCode)
        assertEquals(40.4165, destination.latitude)
        assertEquals(3255944L, destination.population)
    }

    @Test
    fun `missing results field maps to empty list`() {
        val destinations = GeocodingSearchResponseDto(results = null).toDomain()

        assertTrue(destinations.isEmpty())
    }

    @Test
    fun `incomplete results are dropped and valid ones are kept`() {
        val response = GeocodingSearchResponseDto(
            results = listOf(
                madridDto,
                madridDto.copy(id = null),
                madridDto.copy(name = "  "),
                madridDto.copy(latitude = null)
            )
        )

        val destinations = response.toDomain()

        assertEquals(listOf("Madrid"), destinations.map { it.name })
    }

    @Test
    fun `optional fields can be missing`() {
        val destination = GeocodingResultDto(
            id = 1,
            name = "Aldea",
            latitude = 39.4,
            longitude = -0.4
        ).toDomainOrNull()!!

        assertNull(destination.population)
        assertNull(destination.region)
    }

    @Test
    fun `complete current weather is mapped`() {
        val weather = CurrentWeatherDto(
            time = "2026-12-07T16:30",
            temperature = 12.9,
            windSpeed = 4.3,
            weatherCode = 0
        )
            .toDomainOrNull()!!

        assertEquals(12.9, weather.temperatureCelsius)
        assertEquals(4.3, weather.windSpeedKmh)
    }

    @Test
    fun `incomplete current weather maps to null`() {
        val weather = CurrentWeatherDto(
            time = "2026-12-07T16:30",
            temperature = null,
            windSpeed = 4.3,
            weatherCode = 0
        )
            .toDomainOrNull()

        assertNull(weather)
    }
}
