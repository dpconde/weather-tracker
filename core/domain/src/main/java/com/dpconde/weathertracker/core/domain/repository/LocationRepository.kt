package com.dpconde.weathertracker.core.domain.repository

import com.dpconde.weathertracker.core.model.Location
import kotlinx.coroutines.flow.Flow

interface LocationRepository {
    fun getCurrentLocation(): Flow<Location>
}