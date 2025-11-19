package com.dpconde.weathertracker.core.data.repository

import com.dpconde.weathertracker.core.model.Location
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class LocationRepositoryImplTest {

    private lateinit var repository: LocationRepositoryImpl

    @Before
    fun setUp() {
        repository = LocationRepositoryImpl()
    }

    @Test
    fun `getCurrentLocation should return Madrid coordinates`() = runTest {
        val result = repository.getCurrentLocation().first()

        val expectedLocation = Location(
            latitude = 40.4983,
            longitude = -3.5676
        )

        assertEquals(expectedLocation.latitude, result.latitude, 0.0001)
        assertEquals(expectedLocation.longitude, result.longitude, 0.0001)
    }

    @Test
    fun `getCurrentLocation should always return the same location`() = runTest {
        val location1 = repository.getCurrentLocation().first()
        val location2 = repository.getCurrentLocation().first()

        assertEquals(location1.latitude, location2.latitude, 0.0001)
        assertEquals(location1.longitude, location2.longitude, 0.0001)
    }
}