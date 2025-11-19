package com.dpconde.weathertracker.core.network.datasource

import com.dpconde.weathertracker.core.network.api.OpenWeatherApiService
import com.dpconde.weathertracker.core.network.config.ApiConfiguration
import com.dpconde.weathertracker.core.network.model.DailyWeather
import com.dpconde.weathertracker.core.network.model.FeelsLike
import com.dpconde.weathertracker.core.network.model.Temperature
import com.dpconde.weathertracker.core.network.model.Weather
import com.dpconde.weathertracker.core.network.model.WeatherResponse
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class WeatherNetworkDataSourceImplTest {

    private lateinit var dataSource: WeatherNetworkDataSourceImpl
    private lateinit var apiService: OpenWeatherApiService
    private lateinit var apiConfiguration: ApiConfiguration

    private val testLatitude = 40.4983
    private val testLongitude = -3.5676
    private val testApiKey = "test_api_key"

    @Before
    fun setUp() {
        apiService = mockk()
        apiConfiguration = mockk()
        every { apiConfiguration.getOpenWeatherApiKey() } returns testApiKey
        dataSource = WeatherNetworkDataSourceImpl(apiService, apiConfiguration)
    }

    @Test
    fun `getWeeklyForecast should return response from API service`() = runTest {
        val expectedResponse = createMockWeatherResponse()

        coEvery {
            apiService.getWeeklyForecast(
                latitude = testLatitude,
                longitude = testLongitude,
                apiKey = testApiKey
            )
        } returns expectedResponse

        val result = dataSource.getWeeklyForecast(
            latitude = testLatitude,
            longitude = testLongitude
        )

        assertEquals(expectedResponse, result)
    }

    @Test
    fun `getWeeklyForecast should propagate exceptions from API service`() = runTest {
        val expectedException = RuntimeException("Network error")

        coEvery {
            apiService.getWeeklyForecast(
                latitude = testLatitude,
                longitude = testLongitude,
                apiKey = testApiKey
            )
        } throws expectedException

        try {
            dataSource.getWeeklyForecast(
                latitude = testLatitude,
                longitude = testLongitude
            )
            assert(false) { "Expected exception was not thrown" }
        } catch (e: Exception) {
            assertEquals(expectedException, e)
        }
    }

    private fun createMockWeatherResponse(): WeatherResponse {
        return WeatherResponse(
            latitude = testLatitude,
            longitude = testLongitude,
            timezone = "UTC",
            timezoneOffset = 0,
            daily = listOf(createMockDailyWeather())
        )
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