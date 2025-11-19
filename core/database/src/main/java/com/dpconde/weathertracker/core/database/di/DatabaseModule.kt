package com.dpconde.weathertracker.core.database.di

import android.content.Context
import androidx.room.Room
import com.dpconde.weathertracker.core.database.WeatherDatabase
import com.dpconde.weathertracker.core.database.dao.DailyForecastDao
import com.dpconde.weathertracker.core.database.datasource.WeatherLocalDataSource
import com.dpconde.weathertracker.core.database.datasource.WeatherLocalDataSourceImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideWeatherDatabase(@ApplicationContext context: Context): WeatherDatabase {
        return Room.databaseBuilder(
            context = context,
            klass = WeatherDatabase::class.java,
            name = WeatherDatabase.DATABASE_NAME
        ).build()
    }

    @Provides
    fun provideDailyForecastDao(database: WeatherDatabase): DailyForecastDao {
        return database.dailyForecastDao()
    }

    @Provides
    @Singleton
    fun provideWeatherLocalDataSource(
        dailyForecastDao: DailyForecastDao
    ): WeatherLocalDataSource {
        return WeatherLocalDataSourceImpl(dailyForecastDao)
    }
}