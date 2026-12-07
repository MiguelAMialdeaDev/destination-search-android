package com.miguelmialdea.data.remote

import com.miguelmialdea.data.remote.dto.ForecastResponseDto
import com.miguelmialdea.data.remote.dto.GeocodingSearchResponseDto
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class DtoParsingTest {
    private fun readJson(name: String): String =
        requireNotNull(javaClass.getResource("/json/$name")) { "Missing fixture $name" }.readText()

    @Test
    fun `Search response maps fields and ignores unknown keys`() {
        val dto = OpenMeteoJson.decodeFromString<GeocodingSearchResponseDto>(
            readJson("search_madrid.json")
        )

        val madrid = dto.results!!.single()
        assertEquals(3117735L, madrid.id)
        assertEquals("Madrid", madrid.name)
        assertEquals("ES", madrid.countryCode)
        assertEquals("Comunidad Autónoma de Madrid", madrid.admin1)
        assertEquals(3255944L, madrid.population)
    }

    @Test
    fun `Search response without results field parses as null`() {
        val dto = OpenMeteoJson.decodeFromString<GeocodingSearchResponseDto>(
            readJson("search_empty.json")
        )

        assertNull(dto.results)
    }

    @Test
    fun `Search result without optional fields parses with nulls`() {
        val dto = OpenMeteoJson.decodeFromString<GeocodingSearchResponseDto>(
            readJson("search_minimal_fields.json")
        )

        val result = dto.results!!.single()
        assertNull(result.population)
        assertNull(result.admin1)
        assertNull(result.countryCode)
    }

    @Test
    fun `Search result with missing required fields still parses`() {
        val json = """{"results":[{"name":"Sin coordenadas"}]}"""

        val dto = OpenMeteoJson.decodeFromString<GeocodingSearchResponseDto>(json)

        assertNull(dto.results!!.single().latitude)
    }

    @Test
    fun `Forecast response maps current weather`() {
        val dto = OpenMeteoJson.decodeFromString<ForecastResponseDto>(
            readJson("forecast_madrid.json")
        )

        val current = dto.current!!
        assertEquals(12.9, current.temperature)
        assertEquals(4.3, current.windSpeed)
        assertEquals(0, current.weatherCode)
        assertEquals("2026-12-07T16:30", current.time)
    }
}
