package com.dpconde.weathertracker.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.dpconde.weathertracker.core.database.converters.DateTimeConverters
import com.dpconde.weathertracker.core.database.converters.WeatherConverters
import com.dpconde.weathertracker.core.database.dao.DailyForecastDao
import com.dpconde.weathertracker.core.database.entity.DailyForecastEntity

@Database(
    entities = [DailyForecastEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(
    DateTimeConverters::class,
    WeatherConverters::class
)
abstract class WeatherDatabase : RoomDatabase() {

    abstract fun dailyForecastDao(): DailyForecastDao

    companion object {
        const val DATABASE_NAME = "weather_database"
    }
}