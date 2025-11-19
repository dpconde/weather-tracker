package com.dpconde.weathertracker.core.database.entity

import com.dpconde.weathertracker.core.model.DailyForecast
import com.dpconde.weathertracker.core.model.FeelsLikeTemperature
import com.dpconde.weathertracker.core.model.TemperatureRange
import com.dpconde.weathertracker.core.model.WeatherCondition
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

class EntityMappersTest {

    @Test
    fun `DailyForecast toEntity should map all fields correctly`() {
        val domainModel = createMockDailyForecast()

        val entity = domainModel.toEntity()

        assertEquals(domainModel.date, entity.date)
        assertEquals(domainModel.sunrise, entity.sunrise)
        assertEquals(domainModel.sunset, entity.sunset)
        assertEquals(domainModel.temperature, entity.temperature)
        assertEquals(domainModel.feelsLike, entity.feelsLike)
        assertEquals(domainModel.pressure, entity.pressure)
        assertEquals(domainModel.humidity, entity.humidity)
        assertEquals(domainModel.windSpeed, entity.windSpeed, 0.001)
        assertEquals(domainModel.windDirection, entity.windDirection)
        assertEquals(domainModel.windGust, entity.windGust)
        assertEquals(domainModel.weather, entity.weather)
        assertEquals(domainModel.cloudCover, entity.cloudCover)
        assertEquals(domainModel.precipitationProbability, entity.precipitationProbability, 0.001)
        assertEquals(domainModel.rainAmount, entity.rainAmount)
        assertEquals(domainModel.snowAmount, entity.snowAmount)
        assertEquals(domainModel.uvIndex, entity.uvIndex, 0.001)
    }

    @Test
    fun `DailyForecastEntity toDomainModel should map all fields correctly`() {
        val entity = createMockDailyForecastEntity()

        val domainModel = entity.toDomainModel()

        assertEquals(entity.date, domainModel.date)
        assertEquals(entity.sunrise, domainModel.sunrise)
        assertEquals(entity.sunset, domainModel.sunset)
        assertEquals(entity.temperature, domainModel.temperature)
        assertEquals(entity.feelsLike, domainModel.feelsLike)
        assertEquals(entity.pressure, domainModel.pressure)
        assertEquals(entity.humidity, domainModel.humidity)
        assertEquals(entity.windSpeed, domainModel.windSpeed, 0.001)
        assertEquals(entity.windDirection, domainModel.windDirection)
        assertEquals(entity.windGust, domainModel.windGust)
        assertEquals(entity.weather, domainModel.weather)
        assertEquals(entity.cloudCover, domainModel.cloudCover)
        assertEquals(entity.precipitationProbability, domainModel.precipitationProbability, 0.001)
        assertEquals(entity.rainAmount, domainModel.rainAmount)
        assertEquals(entity.snowAmount, domainModel.snowAmount)
        assertEquals(entity.uvIndex, domainModel.uvIndex, 0.001)
    }

    @Test
    fun `DailyForecast toEntity and back toDomainModel should preserve data integrity`() {
        val originalDomainModel = createMockDailyForecast()

        val entity = originalDomainModel.toEntity()
        val convertedDomainModel = entity.toDomainModel()

        assertEquals(originalDomainModel.date, convertedDomainModel.date)
        assertEquals(originalDomainModel.sunrise, convertedDomainModel.sunrise)
        assertEquals(originalDomainModel.sunset, convertedDomainModel.sunset)
        assertEquals(originalDomainModel.temperature, convertedDomainModel.temperature)
        assertEquals(originalDomainModel.feelsLike, convertedDomainModel.feelsLike)
        assertEquals(originalDomainModel.pressure, convertedDomainModel.pressure)
        assertEquals(originalDomainModel.humidity, convertedDomainModel.humidity)
        assertEquals(originalDomainModel.windSpeed, convertedDomainModel.windSpeed, 0.001)
        assertEquals(originalDomainModel.windDirection, convertedDomainModel.windDirection)
        assertEquals(originalDomainModel.windGust, convertedDomainModel.windGust)
        assertEquals(originalDomainModel.weather, convertedDomainModel.weather)
        assertEquals(originalDomainModel.cloudCover, convertedDomainModel.cloudCover)
        assertEquals(originalDomainModel.precipitationProbability, convertedDomainModel.precipitationProbability, 0.001)
        assertEquals(originalDomainModel.rainAmount, convertedDomainModel.rainAmount)
        assertEquals(originalDomainModel.snowAmount, convertedDomainModel.snowAmount)
        assertEquals(originalDomainModel.uvIndex, convertedDomainModel.uvIndex, 0.001)
    }

    @Test
    fun `List of DailyForecast toEntityList should map all items correctly`() {
        val domainModels = listOf(
            createMockDailyForecast(LocalDate.of(2024, 1, 1)),
            createMockDailyForecast(LocalDate.of(2024, 1, 2)),
            createMockDailyForecast(LocalDate.of(2024, 1, 3))
        )

        val entities = domainModels.toEntityList()

        assertEquals(3, entities.size)
        assertEquals(domainModels[0].date, entities[0].date)
        assertEquals(domainModels[1].date, entities[1].date)
        assertEquals(domainModels[2].date, entities[2].date)
    }

    @Test
    fun `List of DailyForecastEntity toDomainModelList should map all items correctly`() {
        val entities = listOf(
            createMockDailyForecastEntity(LocalDate.of(2024, 1, 1)),
            createMockDailyForecastEntity(LocalDate.of(2024, 1, 2)),
            createMockDailyForecastEntity(LocalDate.of(2024, 1, 3))
        )

        val domainModels = entities.toDomainModelList()

        assertEquals(3, domainModels.size)
        assertEquals(entities[0].date, domainModels[0].date)
        assertEquals(entities[1].date, domainModels[1].date)
        assertEquals(entities[2].date, domainModels[2].date)
    }

    @Test
    fun `empty list toEntityList should return empty list`() {
        val emptyDomainList = emptyList<DailyForecast>()

        val entities = emptyDomainList.toEntityList()

        assertEquals(0, entities.size)
    }

    @Test
    fun `empty list toDomainModelList should return empty list`() {
        val emptyEntityList = emptyList<DailyForecastEntity>()

        val domainModels = emptyEntityList.toDomainModelList()

        assertEquals(0, domainModels.size)
    }

    @Test
    fun `toEntity should handle null values correctly`() {
        val domainModelWithNulls = createMockDailyForecast().copy(
            rainAmount = null,
            snowAmount = null,
            windGust = null
        )

        val entity = domainModelWithNulls.toEntity()

        assertNull(entity.rainAmount)
        assertNull(entity.snowAmount)
        assertNull(entity.windGust)
    }

    @Test
    fun `toDomainModel should handle null values correctly`() {
        val entityWithNulls = createMockDailyForecastEntity().copy(
            rainAmount = null,
            snowAmount = null,
            windGust = null
        )

        val domainModel = entityWithNulls.toDomainModel()

        assertNull(domainModel.rainAmount)
        assertNull(domainModel.snowAmount)
        assertNull(domainModel.windGust)
    }

    @Test
    fun `toEntity should handle edge case values`() {
        val domainModel = createMockDailyForecast().copy(
            pressure = 0,
            humidity = 0,
            windSpeed = 0.0,
            windDirection = 0,
            cloudCover = 0,
            precipitationProbability = 0.0,
            uvIndex = 0.0
        )

        val entity = domainModel.toEntity()

        assertEquals(0, entity.pressure)
        assertEquals(0, entity.humidity)
        assertEquals(0.0, entity.windSpeed, 0.001)
        assertEquals(0, entity.windDirection)
        assertEquals(0, entity.cloudCover)
        assertEquals(0.0, entity.precipitationProbability, 0.001)
        assertEquals(0.0, entity.uvIndex, 0.001)
    }

    private fun createMockDailyForecast(date: LocalDate = LocalDate.of(2024, 1, 1)): DailyForecast {
        return DailyForecast(
            date = date,
            sunrise = LocalTime.of(7, 0),
            sunset = LocalTime.of(18, 0),
            temperature = TemperatureRange(
                min = 5.0,
                max = 15.0,
                day = 12.0,
                night = 8.0,
                evening = 10.0,
                morning = 6.0
            ),
            feelsLike = FeelsLikeTemperature(
                day = 10.0,
                night = 6.0,
                evening = 8.0,
                morning = 4.0
            ),
            pressure = 1013,
            humidity = 65,
            windSpeed = 5.5,
            windDirection = 180,
            windGust = 8.0,
            weather = WeatherCondition(
                id = 800,
                main = "Clear",
                description = "clear sky",
                iconCode = "01d"
            ),
            cloudCover = 10,
            precipitationProbability = 0.1,
            rainAmount = 2.5,
            snowAmount = 1.0,
            uvIndex = 5.0
        )
    }

    private fun createMockDailyForecastEntity(date: LocalDate = LocalDate.of(2024, 1, 1)): DailyForecastEntity {
        return DailyForecastEntity(
            date = date,
            sunrise = LocalTime.of(7, 0),
            sunset = LocalTime.of(18, 0),
            temperature = TemperatureRange(
                min = 5.0,
                max = 15.0,
                day = 12.0,
                night = 8.0,
                evening = 10.0,
                morning = 6.0
            ),
            feelsLike = FeelsLikeTemperature(
                day = 10.0,
                night = 6.0,
                evening = 8.0,
                morning = 4.0
            ),
            pressure = 1013,
            humidity = 65,
            windSpeed = 5.5,
            windDirection = 180,
            windGust = 8.0,
            weather = WeatherCondition(
                id = 800,
                main = "Clear",
                description = "clear sky",
                iconCode = "01d"
            ),
            cloudCover = 10,
            precipitationProbability = 0.1,
            rainAmount = 2.5,
            snowAmount = 1.0,
            uvIndex = 5.0
        )
    }
}