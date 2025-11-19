package com.dpconde.weathertracker.core.database.datasource

import com.dpconde.weathertracker.core.database.dao.DailyForecastDao
import com.dpconde.weathertracker.core.database.entity.DailyForecastEntity
import com.dpconde.weathertracker.core.model.DailyForecast
import com.dpconde.weathertracker.core.model.FeelsLikeTemperature
import com.dpconde.weathertracker.core.model.TemperatureRange
import com.dpconde.weathertracker.core.model.WeatherCondition
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

class WeatherLocalDataSourceImplTest {

    private lateinit var dataSource: WeatherLocalDataSourceImpl
    private lateinit var dailyForecastDao: DailyForecastDao

    private val testDate = LocalDate.of(2024, 1, 1)
    private val testStartDate = LocalDate.of(2024, 1, 1)
    private val testEndDate = LocalDate.of(2024, 1, 7)

    @Before
    fun setUp() {
        dailyForecastDao = mockk()
        dataSource = WeatherLocalDataSourceImpl(dailyForecastDao)
    }

    @Test
    fun `getForecastByDate should call DAO with correct date`() = runTest {
        val entity = createMockDailyForecastEntity()

        every { dailyForecastDao.getForecastByDate(testDate) } returns flowOf(entity)

        dataSource.getForecastByDate(testDate).first()

        io.mockk.verify { dailyForecastDao.getForecastByDate(testDate) }
    }

    @Test
    fun `getForecastByDate should return null when DAO returns null`() = runTest {
        every { dailyForecastDao.getForecastByDate(testDate) } returns flowOf(null)

        val result = dataSource.getForecastByDate(testDate).first()

        assertNull(result)
    }

    @Test
    fun `deleteOldForecasts should call DAO with correct date`() = runTest {
        coEvery { dailyForecastDao.deleteOldForecasts(testDate) } returns Unit

        dataSource.deleteOldForecasts(testDate)

        coVerify { dailyForecastDao.deleteOldForecasts(testDate) }
    }

    @Test
    fun `hasDataForDateRange should return DAO result`() = runTest {
        coEvery { dailyForecastDao.hasDataForDateRange(testStartDate, testEndDate) } returns true

        val result = dataSource.hasDataForDateRange(testStartDate, testEndDate)

        assertTrue(result)

        coVerify { dailyForecastDao.hasDataForDateRange(testStartDate, testEndDate) }
    }

    @Test
    fun `hasDataForDateRange should return false when DAO returns false`() = runTest {
        coEvery { dailyForecastDao.hasDataForDateRange(testStartDate, testEndDate) } returns false

        val result = dataSource.hasDataForDateRange(testStartDate, testEndDate)

        assertFalse(result)
    }

    @Test
    fun `getLastUpdatedForDateRange should return DAO result`() = runTest {
        val expectedTimestamp = System.currentTimeMillis()
        coEvery { dailyForecastDao.getLastUpdatedForDateRange(testStartDate, testEndDate) } returns expectedTimestamp

        val result = dataSource.getLastUpdatedForDateRange(testStartDate, testEndDate)

        assertEquals(expectedTimestamp, result)

        coVerify { dailyForecastDao.getLastUpdatedForDateRange(testStartDate, testEndDate) }
    }

    @Test
    fun `getLastUpdatedForDateRange should return null when DAO returns null`() = runTest {
        coEvery { dailyForecastDao.getLastUpdatedForDateRange(testStartDate, testEndDate) } returns null

        val result = dataSource.getLastUpdatedForDateRange(testStartDate, testEndDate)

        assertNull(result)
    }

    @Test
    fun `clearAllForecasts should call DAO deleteAllForecasts`() = runTest {
        coEvery { dailyForecastDao.deleteAllForecasts() } returns Unit

        dataSource.clearAllForecasts()

        coVerify { dailyForecastDao.deleteAllForecasts() }
    }

    private fun createMockDailyForecast(date: LocalDate = testDate): DailyForecast {
        return DailyForecast(
            date = date,
            sunrise = LocalTime.of(7, 0),
            sunset = LocalTime.of(18, 0),
            temperature = TemperatureRange(
                min = 5.0,
                max = 15.0,
                day = 12.0,
                night = 8.0,
                evening = 10.0,
                morning = 6.0
            ),
            feelsLike = FeelsLikeTemperature(
                day = 10.0,
                night = 6.0,
                evening = 8.0,
                morning = 4.0
            ),
            pressure = 1013,
            humidity = 65,
            windSpeed = 5.5,
            windDirection = 180,
            windGust = 8.0,
            weather = WeatherCondition(
                id = 800,
                main = "Clear",
                description = "clear sky",
                iconCode = "01d"
            ),
            cloudCover = 10,
            precipitationProbability = 0.1,
            rainAmount = null,
            snowAmount = null,
            uvIndex = 5.0
        )
    }

    private fun createMockDailyForecastEntity(date: LocalDate = testDate): DailyForecastEntity {
        return DailyForecastEntity(
            date = date,
            sunrise = LocalTime.of(7, 0),
            sunset = LocalTime.of(18, 0),
            temperature = TemperatureRange(
                min = 5.0,
                max = 15.0,
                day = 12.0,
                night = 8.0,
                evening = 10.0,
                morning = 6.0
            ),
            feelsLike = FeelsLikeTemperature(
                day = 10.0,
                night = 6.0,
                evening = 8.0,
                morning = 4.0
            ),
            pressure = 1013,
            humidity = 65,
            windSpeed = 5.5,
            windDirection = 180,
            windGust = 8.0,
            weather = WeatherCondition(
                id = 800,
                main = "Clear",
                description = "clear sky",
                iconCode = "01d"
            ),
            cloudCover = 10,
            precipitationProbability = 0.1,
            rainAmount = null,
            snowAmount = null,
            uvIndex = 5.0
        )
    }
}