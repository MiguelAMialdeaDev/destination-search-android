package com.miguelmialdea.destinationsearch.feature.detail

import com.miguelmialdea.destinationsearch.R
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

class WeatherDescriptionTest {
    @Test
    fun `code 0 is clear sky`() {
        assertEquals(R.string.weather_clear, weatherDescriptionRes(0))
    }

    @ParameterizedTest
    @ValueSource(ints = [61, 63, 65, 80, 82])
    fun `rain and rain showers share the rain text`(code: Int) {
        assertEquals(R.string.weather_rain, weatherDescriptionRes(code))
    }

    @ParameterizedTest
    @ValueSource(ints = [71, 75, 77, 85, 86])
    fun `snow and snow showers share the snow text`(code: Int) {
        assertEquals(R.string.weather_snow, weatherDescriptionRes(code))
    }

    @ParameterizedTest
    @ValueSource(ints = [95, 96, 99])
    fun `thunderstorm codes map to thunderstorm`(code: Int) {
        assertEquals(R.string.weather_thunderstorm, weatherDescriptionRes(code))
    }

    @ParameterizedTest
    @ValueSource(ints = [-1, 4, 50, 100])
    fun `unknown codes fall back to the unknown text`(code: Int) {
        assertEquals(R.string.weather_unknown, weatherDescriptionRes(code))
    }
}
