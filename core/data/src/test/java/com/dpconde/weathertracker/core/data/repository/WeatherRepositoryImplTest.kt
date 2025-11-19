package com.dpconde.weathertracker.core.data.repository

import com.dpconde.weathertracker.core.database.datasource.WeatherLocalDataSource
import com.dpconde.weathertracker.core.model.DailyForecastTestData
import com.dpconde.weathertracker.core.network.datasource.WeatherNetworkDataSource
import com.dpconde.weathertracker.core.network.model.DailyWeather
import com.dpconde.weathertracker.core.network.model.FeelsLike
import com.dpconde.weathertracker.core.network.model.Temperature
import com.dpconde.weathertracker.core.network.model.Weather
import com.dpconde.weathertracker.core.network.model.WeatherResponse
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate

class WeatherRepositoryImplTest {

    private lateinit var repository: WeatherRepositoryImpl
    private lateinit var networkDataSource: WeatherNetworkDataSource
    private lateinit var localDataSource: WeatherLocalDataSource

    private val testLatitude = 40.4983
    private val testLongitude = -3.5676
    private val testDate = LocalDate.of(2024, 1, 1)

    @Before
    fun setUp() {
        networkDataSource = mockk()
        localDataSource = mockk()
        repository = WeatherRepositoryImpl(networkDataSource, localDataSource)
    }

    @Test
    fun `getWeeklyForecast should return local data when cache is fresh`() = runTest {
        val expectedForecast = DailyForecastTestData.createWeeklyForecast()

        every { localDataSource.getWeeklyForecast(any()) } returns flowOf(expectedForecast)
        coEvery { localDataSource.hasDataForDateRange(any(), any()) } returns true
        coEvery { localDataSource.getLastUpdatedForDateRange(any(), any()) } returns System.currentTimeMillis()

        val result = repository.getWeeklyForecast(
            latitude = testLatitude,
            longitude = testLongitude,
            forceRefresh = false
        ).first()

        assertEquals(expectedForecast, result)
    }

    @Test
    fun `refreshWeeklyForecast should return success when network call succeeds`() = runTest {
        val networkResponse = createMockWeatherResponse()

        coEvery { networkDataSource.getWeeklyForecast(testLatitude, testLongitude) } returns networkResponse
        coEvery { localDataSource.deleteOldForecasts(any()) } returns Unit
        coEvery { localDataSource.insertForecasts(any()) } returns Unit

        val result = repository.refreshWeeklyForecast(
            latitude = testLatitude,
            longitude = testLongitude
        )

        assertTrue(result.isSuccess)

        coVerify {
            networkDataSource.getWeeklyForecast(testLatitude, testLongitude)
            localDataSource.deleteOldForecasts(any())
            localDataSource.insertForecasts(any())
        }
    }

    @Test
    fun `refreshWeeklyForecast should return failure when network call fails`() = runTest {
        val exception = Exception("Network error")

        coEvery { networkDataSource.getWeeklyForecast(testLatitude, testLongitude) } throws exception

        val result = repository.refreshWeeklyForecast(
            latitude = testLatitude,
            longitude = testLongitude
        )

        assertTrue(result.isFailure)
        assertEquals(exception, result.exceptionOrNull())
    }

    @Test
    fun `clearCachedData should call local data source clearAllForecasts`() = runTest {
        coEvery { localDataSource.clearAllForecasts() } returns Unit

        repository.clearCachedData()

        coVerify { localDataSource.clearAllForecasts() }
    }


    private fun createMockWeatherResponse(): WeatherResponse {
        return WeatherResponse(
            latitude = testLatitude,
            longitude = testLongitude,
            timezone = "UTC",
            timezoneOffset = 0,
            daily = listOf(
                DailyWeather(
                    dt = 1640995200, // 2022-01-01 00:00:00 UTC
                    sunrise = 1641020400, // 7:00 AM UTC
                    sunset = 1641056400, // 6:00 PM UTC
                    moonrise = 1641030000, // 9:40 AM UTC
                    moonset = 1641070000, // 9:33 PM UTC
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
            )
        )
    }
}