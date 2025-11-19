package com.dpconde.weathertracker.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.dpconde.weathertracker.core.database.entity.DailyForecastEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface DailyForecastDao {

    @Query("SELECT * FROM daily_forecasts WHERE date = :date")
    fun getForecastByDate(date: LocalDate): Flow<DailyForecastEntity?>

    @Query("SELECT * FROM daily_forecasts WHERE date >= :startDate ORDER BY date ASC LIMIT 7")
    fun getWeeklyForecast(startDate: LocalDate = LocalDate.now()): Flow<List<DailyForecastEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertForecasts(forecasts: List<DailyForecastEntity>)

    @Query("DELETE FROM daily_forecasts WHERE date < :date")
    suspend fun deleteOldForecasts(date: LocalDate)

    @Query("DELETE FROM daily_forecasts")
    suspend fun deleteAllForecasts()

    @Query("SELECT COUNT(*) > 0 FROM daily_forecasts WHERE date >= :startDate AND date <= :endDate")
    suspend fun hasDataForDateRange(startDate: LocalDate, endDate: LocalDate): Boolean

    @Query("SELECT MAX(lastUpdated) FROM daily_forecasts WHERE date >= :startDate AND date <= :endDate")
    suspend fun getLastUpdatedForDateRange(startDate: LocalDate, endDate: LocalDate): Long?
}