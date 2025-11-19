package com.dpconde.weathertracker.core.domain.usecase

import com.dpconde.weathertracker.core.domain.repository.LocationRepository
import com.dpconde.weathertracker.core.domain.repository.WeatherRepository
import com.dpconde.weathertracker.core.model.DailyForecast
import com.dpconde.weathertracker.core.model.Location
import com.dpconde.weathertracker.core.model.DailyForecastTestData
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class GetWeeklyForecastUseCaseTest {

    private lateinit var useCase: GetWeeklyForecastUseCase
    private lateinit var weatherRepository: WeatherRepository
    private lateinit var locationRepository: LocationRepository

    private val testLocation = Location(latitude = 40.4983, longitude = -3.5676)

    @Before
    fun setUp() {
        weatherRepository = mockk()
        locationRepository = mockk()
        useCase = GetWeeklyForecastUseCase(weatherRepository, locationRepository)
    }

    @Test
    fun `invoke should return weekly forecast when repositories provide valid data`() = runTest {
        val expectedForecast = DailyForecastTestData.createWeeklyForecast()

        every { locationRepository.getCurrentLocation() } returns flowOf(testLocation)
        every {
            weatherRepository.getWeeklyForecast(
                latitude = testLocation.latitude,
                longitude = testLocation.longitude,
                forceRefresh = false
            )
        } returns flowOf(expectedForecast)

        val result = useCase.invoke(
            forceRefresh = false
        ).first()

        assertEquals(expectedForecast, result)

        verify {
            locationRepository.getCurrentLocation()
            weatherRepository.getWeeklyForecast(
                latitude = testLocation.latitude,
                longitude = testLocation.longitude,
                forceRefresh = false
            )
        }
    }

    @Test
    fun `invoke should return empty list when weather repository returns empty list`() = runTest {
        every { locationRepository.getCurrentLocation() } returns flowOf(testLocation)
        every {
            weatherRepository.getWeeklyForecast(
                latitude = testLocation.latitude,
                longitude = testLocation.longitude,
                forceRefresh = false
            )
        } returns flowOf(emptyList())

        val result = useCase.invoke(
            forceRefresh = false
        ).first()

        assertTrue(result.isEmpty())
    }

    @Test
    fun `invoke should pass forceRefresh parameter correctly`() = runTest {
        val expectedForecast = DailyForecastTestData.createWeeklyForecast()

        every { locationRepository.getCurrentLocation() } returns flowOf(testLocation)
        every {
            weatherRepository.getWeeklyForecast(
                latitude = testLocation.latitude,
                longitude = testLocation.longitude,
                forceRefresh = true
            )
        } returns flowOf(expectedForecast)

        val result = useCase.invoke(
            forceRefresh = true
        ).first()

        assertEquals(expectedForecast, result)

        verify {
            weatherRepository.getWeeklyForecast(
                latitude = testLocation.latitude,
                longitude = testLocation.longitude,
                forceRefresh = true
            )
        }
    }

    @Test
    fun `invoke should work with different locations`() = runTest {
        val differentLocation = Location(latitude = 51.5074, longitude = -0.1278) // London
        val expectedForecast = DailyForecastTestData.createWeeklyForecast()

        every { locationRepository.getCurrentLocation() } returns flowOf(differentLocation)
        every {
            weatherRepository.getWeeklyForecast(
                latitude = differentLocation.latitude,
                longitude = differentLocation.longitude,
                forceRefresh = false
            )
        } returns flowOf(expectedForecast)

        val result = useCase.invoke(
            forceRefresh = false
        ).first()

        assertEquals(expectedForecast, result)

        verify {
            weatherRepository.getWeeklyForecast(
                latitude = differentLocation.latitude,
                longitude = differentLocation.longitude,
                forceRefresh = false
            )
        }
    }

    @Test
    fun `refresh should call repository refresh with correct parameters`() = runTest {
        every { locationRepository.getCurrentLocation() } returns flowOf(testLocation)
        coEvery {
            weatherRepository.refreshWeeklyForecast(
                latitude = testLocation.latitude,
                longitude = testLocation.longitude
            )
        } returns Result.success(Unit)

        val result = useCase.refresh()

        assertTrue(result.isSuccess)

        coVerify {
            locationRepository.getCurrentLocation()
            weatherRepository.refreshWeeklyForecast(
                latitude = testLocation.latitude,
                longitude = testLocation.longitude
            )
        }
    }

    @Test
    fun `refresh should return failure when repository returns failure`() = runTest {
        val exception = Exception("Network error")
        every { locationRepository.getCurrentLocation() } returns flowOf(testLocation)
        coEvery {
            weatherRepository.refreshWeeklyForecast(
                latitude = testLocation.latitude,
                longitude = testLocation.longitude
            )
        } returns Result.failure(exception)

        val result = useCase.refresh()

        assertTrue(result.isFailure)
        assertEquals(exception, result.exceptionOrNull())
    }

    @Test
    fun `refresh should use first location when location repository emits multiple values`() = runTest {
        val location1 = Location(latitude = 40.4983, longitude = -3.5676)
        val location2 = Location(latitude = 51.5074, longitude = -0.1278)

        every { locationRepository.getCurrentLocation() } returns flowOf(location1, location2)
        coEvery {
            weatherRepository.refreshWeeklyForecast(
                latitude = location1.latitude,
                longitude = location1.longitude
            )
        } returns Result.success(Unit)

        val result = useCase.refresh()

        assertTrue(result.isSuccess)

        coVerify {
            weatherRepository.refreshWeeklyForecast(
                latitude = location1.latitude,
                longitude = location1.longitude
            )
        }

        coVerify(exactly = 0) {
            weatherRepository.refreshWeeklyForecast(
                latitude = location2.latitude,
                longitude = location2.longitude
            )
        }
    }

    @Test
    fun `invoke should handle multiple emissions from location repository`() = runTest {
        val location1 = Location(latitude = 40.4983, longitude = -3.5676) // Madrid
        val location2 = Location(latitude = 51.5074, longitude = -0.1278) // London
        val forecast1 = DailyForecastTestData.createWeeklyForecast()
        val forecast2 = DailyForecastTestData.createWeeklyForecast()

        every { locationRepository.getCurrentLocation() } returns flowOf(location1, location2)
        every {
            weatherRepository.getWeeklyForecast(
                latitude = location1.latitude,
                longitude = location1.longitude,
                forceRefresh = false
            )
        } returns flowOf(forecast1)
        every {
            weatherRepository.getWeeklyForecast(
                latitude = location2.latitude,
                longitude = location2.longitude,
                forceRefresh = false
            )
        } returns flowOf(forecast2)

        val results = mutableListOf<List<DailyForecast>>()
        useCase.invoke(
            forceRefresh = false
        ).collect { results.add(it) }

        assertEquals(2, results.size)
        assertEquals(forecast1, results[0])
        assertEquals(forecast2, results[1])
    }

}