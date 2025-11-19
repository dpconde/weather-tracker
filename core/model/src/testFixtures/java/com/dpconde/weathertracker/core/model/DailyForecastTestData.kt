package com.dpconde.weathertracker.core.model

import java.time.LocalDate
import java.time.LocalTime

/**
 * Test data factory for creating DailyForecast objects in unit tests.
 * Provides consistent test data with customization options.
 *
 * This class is in the testFixtures source set to allow proper sharing across modules' test suites.
 */
object DailyForecastTestData {

    /**
     * Default test date used when no specific date is provided
     */
    val DEFAULT_TEST_DATE: LocalDate = LocalDate.of(2024, 1, 1)

    /**
     * Creates a single DailyForecast with default values
     */
    fun createDefault(date: LocalDate = DEFAULT_TEST_DATE): DailyForecast {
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
            rainAmount = null,
            snowAmount = null,
            uvIndex = 5.0
        )
    }

    /**
     * Creates a weekly forecast (7 days) starting from the given date
     */
    fun createWeeklyForecast(startDate: LocalDate = DEFAULT_TEST_DATE): List<DailyForecast> {
        return (0..6).map { dayOffset ->
            createDefault(startDate.plusDays(dayOffset.toLong()))
        }
    }

    /**
     * Creates a varied weekly forecast with different weather conditions for more realistic testing
     */
    fun createVariedWeeklyForecast(startDate: LocalDate = DEFAULT_TEST_DATE): List<DailyForecast> {
        val weatherConditions = listOf(
            WeatherCondition(800, "Clear", "clear sky", "01d"),
            WeatherCondition(801, "Clouds", "few clouds", "02d"),
            WeatherCondition(500, "Rain", "light rain", "10d"),
            WeatherCondition(802, "Clouds", "scattered clouds", "03d"),
            WeatherCondition(800, "Clear", "clear sky", "01d"),
            WeatherCondition(600, "Snow", "light snow", "13d"),
            WeatherCondition(803, "Clouds", "broken clouds", "04d")
        )

        return (0..6).map { dayOffset ->
            val date = startDate.plusDays(dayOffset.toLong())
            DailyForecast(
                date = date,
                sunrise = LocalTime.of(7, dayOffset),
                sunset = LocalTime.of(18, dayOffset),
                temperature = TemperatureRange(
                    min = 5.0 + dayOffset * 2,
                    max = 15.0 + dayOffset * 2,
                    day = 12.0 + dayOffset * 2,
                    night = 8.0 + dayOffset,
                    evening = 10.0 + dayOffset,
                    morning = 6.0 + dayOffset
                ),
                feelsLike = FeelsLikeTemperature(
                    day = 10.0 + dayOffset * 2,
                    night = 6.0 + dayOffset,
                    evening = 8.0 + dayOffset,
                    morning = 4.0 + dayOffset
                ),
                pressure = 1013 + dayOffset * 2,
                humidity = 65 - dayOffset * 3,
                windSpeed = 5.5 + dayOffset * 0.5,
                windDirection = 180 + dayOffset * 10,
                windGust = 8.0 + dayOffset * 0.3,
                weather = weatherConditions[dayOffset],
                cloudCover = 10 + dayOffset * 10,
                precipitationProbability = 0.1 + dayOffset * 0.05,
                rainAmount = if (dayOffset == 2) 0.5 else null,
                snowAmount = if (dayOffset == 5) 1.2 else null,
                uvIndex = 5.0 - dayOffset * 0.2
            )
        }
    }

    /**
     * Builder for customizing DailyForecast properties
     */
    class Builder(private val date: LocalDate = DEFAULT_TEST_DATE) {
        private var sunrise = LocalTime.of(7, 0)
        private var sunset = LocalTime.of(18, 0)
        private var temperatureRange = TemperatureRange(5.0, 15.0, 12.0, 8.0, 10.0, 6.0)
        private var feelsLike = FeelsLikeTemperature(10.0, 6.0, 8.0, 4.0)
        private var pressure = 1013
        private var humidity = 65
        private var windSpeed = 5.5
        private var windDirection = 180
        private var windGust: Double? = 8.0
        private var weather = WeatherCondition(800, "Clear", "clear sky", "01d")
        private var cloudCover = 10
        private var precipitationProbability = 0.1
        private var rainAmount: Double? = null
        private var snowAmount: Double? = null
        private var uvIndex = 5.0

        fun withSunrise(sunrise: LocalTime) = apply { this.sunrise = sunrise }
        fun withSunset(sunset: LocalTime) = apply { this.sunset = sunset }
        fun withTemperature(min: Double, max: Double, day: Double, night: Double, evening: Double, morning: Double) = apply {
            this.temperatureRange = TemperatureRange(min, max, day, night, evening, morning)
        }
        fun withFeelsLike(day: Double, night: Double, evening: Double, morning: Double) = apply {
            this.feelsLike = FeelsLikeTemperature(day, night, evening, morning)
        }
        fun withPressure(pressure: Int) = apply { this.pressure = pressure }
        fun withHumidity(humidity: Int) = apply { this.humidity = humidity }
        fun withWind(speed: Double, direction: Int, gust: Double? = null) = apply {
            this.windSpeed = speed
            this.windDirection = direction
            this.windGust = gust
        }
        fun withWeather(id: Int, main: String, description: String, iconCode: String) = apply {
            this.weather = WeatherCondition(id, main, description, iconCode)
        }
        fun withCloudCover(cloudCover: Int) = apply { this.cloudCover = cloudCover }
        fun withPrecipitation(probability: Double, rainAmount: Double? = null, snowAmount: Double? = null) = apply {
            this.precipitationProbability = probability
            this.rainAmount = rainAmount
            this.snowAmount = snowAmount
        }
        fun withUvIndex(uvIndex: Double) = apply { this.uvIndex = uvIndex }

        fun build() = DailyForecast(
            date = date,
            sunrise = sunrise,
            sunset = sunset,
            temperature = temperatureRange,
            feelsLike = feelsLike,
            pressure = pressure,
            humidity = humidity,
            windSpeed = windSpeed,
            windDirection = windDirection,
            windGust = windGust,
            weather = weather,
            cloudCover = cloudCover,
            precipitationProbability = precipitationProbability,
            rainAmount = rainAmount,
            snowAmount = snowAmount,
            uvIndex = uvIndex
        )
    }

    /**
     * Creates a builder for customizing DailyForecast properties
     */
    fun builder(date: LocalDate = DEFAULT_TEST_DATE) = Builder(date)

    // Predefined weather scenarios for testing specific conditions

    fun createSunnyDay(date: LocalDate = DEFAULT_TEST_DATE): DailyForecast = builder(date)
        .withWeather(800, "Clear", "clear sky", "01d")
        .withTemperature(15.0, 25.0, 22.0, 18.0, 20.0, 16.0)
        .withCloudCover(0)
        .withPrecipitation(0.0)
        .build()

    fun createRainyDay(date: LocalDate = DEFAULT_TEST_DATE): DailyForecast = builder(date)
        .withWeather(500, "Rain", "light rain", "10d")
        .withTemperature(8.0, 15.0, 12.0, 10.0, 11.0, 9.0)
        .withCloudCover(75)
        .withPrecipitation(0.8, rainAmount = 5.0)
        .withHumidity(85)
        .build()

    fun createSnowyDay(date: LocalDate = DEFAULT_TEST_DATE): DailyForecast = builder(date)
        .withWeather(600, "Snow", "light snow", "13d")
        .withTemperature(-2.0, 3.0, 1.0, -1.0, 2.0, -2.0)
        .withCloudCover(90)
        .withPrecipitation(0.9, snowAmount = 10.0)
        .withHumidity(90)
        .build()

    fun createCloudyDay(date: LocalDate = DEFAULT_TEST_DATE): DailyForecast = builder(date)
        .withWeather(803, "Clouds", "broken clouds", "04d")
        .withTemperature(10.0, 18.0, 15.0, 12.0, 14.0, 11.0)
        .withCloudCover(60)
        .withPrecipitation(0.2)
        .build()
}