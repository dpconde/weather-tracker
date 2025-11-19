package com.dpconde.weathertracker.core.data.repository

import com.dpconde.weathertracker.core.domain.repository.LocationRepository
import com.dpconde.weathertracker.core.model.Location
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocationRepositoryImpl @Inject constructor() : LocationRepository {

    override fun getCurrentLocation(): Flow<Location> {
        return flowOf(
            Location(
                latitude = 40.4983,
                longitude = -3.5676
            )
        )
    }
}