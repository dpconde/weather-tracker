package com.dpconde.weathertracker.core.network.model

import com.dpconde.weathertracker.core.model.DailyForecast
import com.dpconde.weathertracker.core.model.FeelsLikeTemperature
import com.dpconde.weathertracker.core.model.TemperatureRange
import com.dpconde.weathertracker.core.model.WeatherCondition
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

class WeatherMappersTest {

    private val testZone = ZoneId.of("UTC")

    @Test
    fun `WeatherResponse toDomainModel should map correctly`() {
        val networkResponse = WeatherResponse(
            latitude = 40.4983,
            longitude = -3.5676,
            timezone = "Europe/Madrid",
            timezoneOffset = 3600,
            daily = listOf(
                createMockDailyWeather(1640995200), // 2022-01-01 00:00:00 UTC
                createMockDailyWeather(1641081600)  // 2022-01-02 00:00:00 UTC
            )
        )

        val domainModels = networkResponse.toDomainModel(testZone)

        assertEquals(2, domainModels.size)
        assertEquals(LocalDate.of(2022, 1, 1), domainModels[0].date)
        assertEquals(LocalDate.of(2022, 1, 2), domainModels[1].date)
    }

    @Test
    fun `WeatherResponse toDomainModel should handle empty daily list`() {
        val networkResponse = WeatherResponse(
            latitude = 40.4983,
            longitude = -3.5676,
            timezone = "Europe/Madrid",
            timezoneOffset = 3600,
            daily = emptyList()
        )

        val domainModels = networkResponse.toDomainModel(testZone)

        assertEquals(0, domainModels.size)
    }

    @Test
    fun `DailyWeather toDomainModel should map all fields correctly`() {
        val dailyWeather = createMockDailyWeather()

        val domainModel = dailyWeather.toDomainModel(testZone)

        assertEquals(LocalDate.of(2022, 1, 1), domainModel.date)
        assertEquals(LocalTime.of(7, 0), domainModel.sunrise)
        assertEquals(LocalTime.of(17, 0), domainModel.sunset)

        assertEquals(12.0, domainModel.temperature.day, 0.001)
        assertEquals(5.0, domainModel.temperature.min, 0.001)
        assertEquals(15.0, domainModel.temperature.max, 0.001)
        assertEquals(8.0, domainModel.temperature.night, 0.001)
        assertEquals(10.0, domainModel.temperature.evening, 0.001)
        assertEquals(6.0, domainModel.temperature.morning, 0.001)

        assertEquals(10.0, domainModel.feelsLike.day, 0.001)
        assertEquals(6.0, domainModel.feelsLike.night, 0.001)
        assertEquals(8.0, domainModel.feelsLike.evening, 0.001)
        assertEquals(4.0, domainModel.feelsLike.morning, 0.001)

        assertEquals(1013, domainModel.pressure)
        assertEquals(65, domainModel.humidity)
        assertEquals(5.5, domainModel.windSpeed, 0.001)
        assertEquals(180, domainModel.windDirection)
        assertEquals(8.0, domainModel.windGust!!, 0.001)

        assertEquals(800, domainModel.weather.id)
        assertEquals("Clear", domainModel.weather.main)
        assertEquals("clear sky", domainModel.weather.description)
        assertEquals("01d", domainModel.weather.iconCode)

        assertEquals(10, domainModel.cloudCover)
        assertEquals(0.1, domainModel.precipitationProbability, 0.001)
        assertNull(domainModel.rainAmount)
        assertNull(domainModel.snowAmount)
        assertEquals(5.0, domainModel.uvIndex, 0.001)
    }

    @Test
    fun `DailyWeather toDomainModel should handle different timezone`() {
        val madridZone = ZoneId.of("Europe/Madrid")
        val dailyWeather = createMockDailyWeather(1640995200) // 2022-01-01 00:00:00 UTC

        val domainModel = dailyWeather.toDomainModel(madridZone)

        assertEquals(LocalDate.of(2022, 1, 1), domainModel.date)
        // Sunrise: 1641020400 UTC = 2022-01-01 07:00:00 UTC = 2022-01-01 08:00:00 Madrid (UTC+1)
        assertEquals(LocalTime.of(8, 0), domainModel.sunrise)
        // Sunset: 1641056400 UTC = 2022-01-01 17:00:00 UTC = 2022-01-01 18:00:00 Madrid (UTC+1)
        assertEquals(LocalTime.of(18, 0), domainModel.sunset)
    }

    @Test
    fun `DailyWeather toDomainModel should handle empty weather list`() {
        val dailyWeather = createMockDailyWeather().copy(weather = emptyList())

        val domainModel = dailyWeather.toDomainModel(testZone)

        assertEquals(0, domainModel.weather.id)
        assertEquals("Unknown", domainModel.weather.main)
        assertEquals("Unknown weather", domainModel.weather.description)
        assertEquals("01d", domainModel.weather.iconCode)
    }

    @Test
    fun `DailyWeather toDomainModel should use first weather when multiple exist`() {
        val dailyWeather = createMockDailyWeather().copy(
            weather = listOf(
                Weather(id = 800, main = "Clear", description = "clear sky", icon = "01d"),
                Weather(id = 801, main = "Clouds", description = "few clouds", icon = "02d")
            )
        )

        val domainModel = dailyWeather.toDomainModel(testZone)

        assertEquals(800, domainModel.weather.id)
        assertEquals("Clear", domainModel.weather.main)
        assertEquals("clear sky", domainModel.weather.description)
        assertEquals("01d", domainModel.weather.iconCode)
    }

    @Test
    fun `DailyWeather toDomainModel should handle rain and snow values`() {
        val dailyWeather = createMockDailyWeather().copy(rain = 2.5, snow = 1.0)

        val domainModel = dailyWeather.toDomainModel(testZone)

        assertEquals(2.5, domainModel.rainAmount)
        assertEquals(1.0, domainModel.snowAmount)
    }

    @Test
    fun `Temperature toDomainModel should map all fields correctly`() {
        val temperature = Temperature(
            day = 20.5,
            min = 15.0,
            max = 25.0,
            night = 18.0,
            eve = 22.0,
            morn = 16.0
        )

        val domainModel = temperature.toDomainModel()

        assertEquals(15.0, domainModel.min, 0.001)
        assertEquals(25.0, domainModel.max, 0.001)
        assertEquals(20.5, domainModel.day, 0.001)
        assertEquals(18.0, domainModel.night, 0.001)
        assertEquals(22.0, domainModel.evening, 0.001)
        assertEquals(16.0, domainModel.morning, 0.001)
    }

    @Test
    fun `FeelsLike toDomainModel should map all fields correctly`() {
        val feelsLike = FeelsLike(
            day = 18.5,
            night = 16.0,
            eve = 20.0,
            morn = 14.0
        )

        val domainModel = feelsLike.toDomainModel()

        assertEquals(18.5, domainModel.day, 0.001)
        assertEquals(16.0, domainModel.night, 0.001)
        assertEquals(20.0, domainModel.evening, 0.001)
        assertEquals(14.0, domainModel.morning, 0.001)
    }

    @Test
    fun `Weather toDomainModel should map all fields correctly`() {
        val weather = Weather(
            id = 500,
            main = "Rain",
            description = "light rain",
            icon = "10d"
        )

        val domainModel = weather.toDomainModel()

        assertEquals(500, domainModel.id)
        assertEquals("Rain", domainModel.main)
        assertEquals("light rain", domainModel.description)
        assertEquals("10d", domainModel.iconCode)
    }

    @Test
    fun `toDomainModel should handle edge case values`() {
        val dailyWeather = createMockDailyWeather().copy(
            dt = 0,
            sunrise = 0,
            sunset = 0,
            pressure = 0,
            humidity = 0,
            windSpeed = 0.0,
            windDirection = 0,
            windGust = null,
            clouds = 0,
            pop = 0.0,
            uvi = 0.0
        )

        val domainModel = dailyWeather.toDomainModel(testZone)

        assertEquals(LocalDate.of(1970, 1, 1), domainModel.date) // Unix epoch
        assertEquals(LocalTime.of(0, 0), domainModel.sunrise)
        assertEquals(LocalTime.of(0, 0), domainModel.sunset)
        assertEquals(0, domainModel.pressure)
        assertEquals(0, domainModel.humidity)
        assertEquals(0.0, domainModel.windSpeed, 0.001)
        assertEquals(0, domainModel.windDirection)
        assertEquals(0.0, domainModel.windGust ?: 0.0, 0.001)
        assertEquals(0, domainModel.cloudCover)
        assertEquals(0.0, domainModel.precipitationProbability, 0.001)
        assertEquals(0.0, domainModel.uvIndex, 0.001)
    }

    private fun createMockDailyWeather(timestamp: Long = 1640995200): DailyWeather {
        return DailyWeather(
            dt = timestamp,
            sunrise = timestamp + 25200, // 7 hours later
            sunset = timestamp + 61200,  // 17 hours later
            moonrise = timestamp + 43200, // 12 hours later
            moonset = timestamp + 82800,  // 23 hours later
            moonPhase = 0.5,
            temp = Temperature(
                day = 12.0,
                min = 5.0,
                max = 15.0,
                night = 8.0,
                eve = 10.0,
                morn = 6.0
            ),
            feelsLike = FeelsLike(
                day = 10.0,
                night = 6.0,
                eve = 8.0,
                morn = 4.0
            ),
            pressure = 1013,
            humidity = 65,
            dewPoint = 8.0,
            windSpeed = 5.5,
            windDirection = 180,
            windGust = 8.0,
            weather = listOf(
                Weather(
                    id = 800,
                    main = "Clear",
                    description = "clear sky",
                    icon = "01d"
                )
            ),
            clouds = 10,
            pop = 0.1,
            rain = null,
            snow = null,
            uvi = 5.0
        )
    }
}