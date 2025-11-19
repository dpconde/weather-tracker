package com.dpconde.weathertracker.core.domain.usecase

import com.dpconde.weathertracker.core.domain.repository.LocationRepository
import com.dpconde.weathertracker.core.domain.repository.WeatherRepository
import com.dpconde.weathertracker.core.model.DailyForecast
import com.dpconde.weathertracker.core.model.DailyForecastTestData
import com.dpconde.weathertracker.core.model.Location
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import java.time.LocalDate

class GetDailyForecastUseCaseTest {

    private lateinit var useCase: GetDailyForecastUseCase
    private lateinit var weatherRepository: WeatherRepository
    private lateinit var locationRepository: LocationRepository

    private val testLocation = Location(latitude = 40.4983, longitude = -3.5676)
    private val testDate = LocalDate.of(2024, 1, 1)

    @Before
    fun setUp() {
        weatherRepository = mockk()
        locationRepository = mockk()
        useCase = GetDailyForecastUseCase(weatherRepository, locationRepository)
    }

    @Test
    fun `invoke should return forecast when repositories provide valid data`() = runTest {
        val expectedForecast = DailyForecastTestData.createDefault()

        every { locationRepository.getCurrentLocation() } returns flowOf(testLocation)
        every {
            weatherRepository.getForecastByDate(
                date = testDate,
                latitude = testLocation.latitude,
                longitude = testLocation.longitude,
                forceRefresh = false
            )
        } returns flowOf(expectedForecast)

        val result = useCase.invoke(
            date = testDate,
            forceRefresh = false
        ).first()

        assertEquals(expectedForecast, result)

        verify {
            locationRepository.getCurrentLocation()
            weatherRepository.getForecastByDate(
                date = testDate,
                latitude = testLocation.latitude,
                longitude = testLocation.longitude,
                forceRefresh = false
            )
        }
    }

    @Test
    fun `invoke should return null when weather repository returns null`() = runTest {
        every { locationRepository.getCurrentLocation() } returns flowOf(testLocation)
        every {
            weatherRepository.getForecastByDate(
                date = testDate,
                latitude = testLocation.latitude,
                longitude = testLocation.longitude,
                forceRefresh = false
            )
        } returns flowOf(null)

        val result = useCase.invoke(
            date = testDate,
            forceRefresh = false
        ).first()

        assertNull(result)
    }

    @Test
    fun `invoke should pass forceRefresh parameter correctly`() = runTest {
        val expectedForecast = DailyForecastTestData.createDefault()

        every { locationRepository.getCurrentLocation() } returns flowOf(testLocation)
        every {
            weatherRepository.getForecastByDate(
                date = testDate,
                latitude = testLocation.latitude,
                longitude = testLocation.longitude,
                forceRefresh = true
            )
        } returns flowOf(expectedForecast)

        val result = useCase.invoke(
            date = testDate,
            forceRefresh = true
        ).first()

        assertEquals(expectedForecast, result)

        verify {
            weatherRepository.getForecastByDate(
                date = testDate,
                latitude = testLocation.latitude,
                longitude = testLocation.longitude,
                forceRefresh = true
            )
        }
    }

    @Test
    fun `invoke should work with different locations`() = runTest {
        val differentLocation = Location(latitude = 51.5074, longitude = -0.1278) // London
        val expectedForecast = DailyForecastTestData.createDefault()

        every { locationRepository.getCurrentLocation() } returns flowOf(differentLocation)
        every {
            weatherRepository.getForecastByDate(
                date = testDate,
                latitude = differentLocation.latitude,
                longitude = differentLocation.longitude,
                forceRefresh = false
            )
        } returns flowOf(expectedForecast)

        val result = useCase.invoke(
            date = testDate,
            forceRefresh = false
        ).first()

        assertEquals(expectedForecast, result)

        verify {
            weatherRepository.getForecastByDate(
                date = testDate,
                latitude = differentLocation.latitude,
                longitude = differentLocation.longitude,
                forceRefresh = false
            )
        }
    }

    @Test
    fun `invoke should work with different dates`() = runTest {
        val differentDate = LocalDate.of(2024, 12, 31)
        val expectedForecast = DailyForecastTestData.createDefault(differentDate)

        every { locationRepository.getCurrentLocation() } returns flowOf(testLocation)
        every {
            weatherRepository.getForecastByDate(
                date = differentDate,
                latitude = testLocation.latitude,
                longitude = testLocation.longitude,
                forceRefresh = false
            )
        } returns flowOf(expectedForecast)

        val result = useCase.invoke(
            date = differentDate,
            forceRefresh = false
        ).first()

        assertEquals(expectedForecast, result)
    }

    @Test
    fun `invoke should handle multiple emissions from location repository`() = runTest {
        val location1 = Location(latitude = 40.4983, longitude = -3.5676) // Madrid
        val location2 = Location(latitude = 51.5074, longitude = -0.1278) // London
        val forecast1 = DailyForecastTestData.createDefault()
        val forecast2 = DailyForecastTestData.createDefault()

        every { locationRepository.getCurrentLocation() } returns flowOf(location1, location2)
        every {
            weatherRepository.getForecastByDate(
                date = testDate,
                latitude = location1.latitude,
                longitude = location1.longitude,
                forceRefresh = false
            )
        } returns flowOf(forecast1)
        every {
            weatherRepository.getForecastByDate(
                date = testDate,
                latitude = location2.latitude,
                longitude = location2.longitude,
                forceRefresh = false
            )
        } returns flowOf(forecast2)

        val results = mutableListOf<DailyForecast?>()
        useCase.invoke(
            date = testDate,
            forceRefresh = false
        ).collect { results.add(it) }

        assertEquals(2, results.size)
        assertEquals(forecast1, results[0])
        assertEquals(forecast2, results[1])
    }

}