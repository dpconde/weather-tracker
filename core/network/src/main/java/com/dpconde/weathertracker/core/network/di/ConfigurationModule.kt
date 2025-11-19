package com.dpconde.weathertracker.core.network.di

import com.dpconde.weathertracker.core.network.config.ApiConfiguration
import com.dpconde.weathertracker.core.network.config.ApiConfigurationImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class ConfigurationModule {

    @Binds
    abstract fun bindApiConfiguration(
        apiConfigurationImpl: ApiConfigurationImpl
    ): ApiConfiguration
}