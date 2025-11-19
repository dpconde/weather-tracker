package com.dpconde.weathertracker.core.database.datasource

import com.dpconde.weathertracker.core.database.dao.DailyForecastDao
import com.dpconde.weathertracker.core.database.entity.toDomainModel
import com.dpconde.weathertracker.core.database.entity.toDomainModelList
import com.dpconde.weathertracker.core.database.entity.toEntityList
import com.dpconde.weathertracker.core.model.DailyForecast
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WeatherLocalDataSourceImpl @Inject constructor(
    private val dailyForecastDao: DailyForecastDao
) : WeatherLocalDataSource {

    override fun getWeeklyForecast(startDate: LocalDate): Flow<List<DailyForecast>> {
        return dailyForecastDao.getWeeklyForecast(startDate).map { entities ->
            entities.toDomainModelList()
        }
    }

    override fun getForecastByDate(date: LocalDate): Flow<DailyForecast?> {
        return dailyForecastDao.getForecastByDate(date).map { entity ->
            entity?.toDomainModel()
        }
    }

    override suspend fun insertForecasts(forecasts: List<DailyForecast>) {
        dailyForecastDao.insertForecasts(forecasts.toEntityList())
    }

    override suspend fun deleteOldForecasts(date: LocalDate) {
        dailyForecastDao.deleteOldForecasts(date)
    }

    override suspend fun hasDataForDateRange(startDate: LocalDate, endDate: LocalDate): Boolean {
        return dailyForecastDao.hasDataForDateRange(startDate, endDate)
    }

    override suspend fun getLastUpdatedForDateRange(
        startDate: LocalDate,
        endDate: LocalDate
    ): Long? {
        return dailyForecastDao.getLastUpdatedForDateRange(startDate, endDate)
    }

    override suspend fun clearAllForecasts() {
        dailyForecastDao.deleteAllForecasts()
    }
}