package com.dpconde.weathertracker.core.data.di

import com.dpconde.weathertracker.core.domain.repository.WeatherRepository
import com.dpconde.weathertracker.core.domain.repository.LocationRepository
import com.dpconde.weathertracker.core.data.repository.WeatherRepositoryImpl
import com.dpconde.weathertracker.core.data.repository.LocationRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindWeatherRepository(
        weatherRepositoryImpl: WeatherRepositoryImpl
    ): WeatherRepository

    @Binds
    @Singleton
    abstract fun bindLocationRepository(
        locationRepositoryImpl: LocationRepositoryImpl
    ): LocationRepository
}