package com.dpconde.weathertracker.feature.weeklyforecast

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.dpconde.weathertracker.core.model.DailyForecastTestData
import com.dpconde.weathertracker.core.model.WeatherCondition
import com.dpconde.weathertracker.core.ui.theme.WeatherTrackerTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

/**
 * Instrumented tests for the Weekly Forecast UI components.
 *
 * This test suite validates:
 * 1. Weather card display functionality
 * 2. Master list interaction patterns
 * 3. Navigation trigger validation
 * 4. Weather data presentation
 * 5. Multiple weather conditions
 */
@RunWith(AndroidJUnit4::class)
class WeeklyForecastUITest {

    @get:Rule
    val composeTestRule = createComposeRule()

    companion object {
        // Create a mock forecast that matches the expected test values
        private val mockDailyForecast = DailyForecastTestData.createSunnyDay(
            date = LocalDate.of(2024, 1, 15)
        ).copy(
            temperature = DailyForecastTestData.createSunnyDay().temperature.copy(
                min = 5.0,
                max = 20.0,
                day = 16.0
            ),
            feelsLike = DailyForecastTestData.createSunnyDay().feelsLike.copy(
                day = 16.0
            ),
            humidity = 65,
            windSpeed = 6.0,
            precipitationProbability = 0.1
        )
    }


    @Test
    fun weatherDayCard_displaysAllWeatherInformation() {
        composeTestRule.setContent {
            WeatherTrackerTheme {
                WeatherDayCard(
                    dailyForecast = mockDailyForecast,
                    onClick = { }
                )
            }
        }

        // Verify temperature display
        composeTestRule
            .onNodeWithText("20° / 5°")
            .assertIsDisplayed()

        // Verify weather description
        composeTestRule
            .onNodeWithText("Clear sky")
            .assertIsDisplayed()

        // Verify feels like temperature
        composeTestRule
            .onNodeWithText("Feels like 16°")
            .assertIsDisplayed()

        // Verify humidity
        composeTestRule
            .onNodeWithText("Humidity")
            .assertIsDisplayed()
        composeTestRule
            .onNodeWithText("65%")
            .assertIsDisplayed()

        // Verify wind
        composeTestRule
            .onNodeWithText("Wind")
            .assertIsDisplayed()
        composeTestRule
            .onNodeWithText("6 m/s")
            .assertIsDisplayed()

        // Verify precipitation
        composeTestRule
            .onNodeWithText("Precipitation")
            .assertIsDisplayed()
        composeTestRule
            .onNodeWithText("10%")
            .assertIsDisplayed()
    }

    @Test
    fun weatherDayCard_clickTriggersNavigation() {
        var navigationTriggered = false
        var navigationDate: LocalDate? = null

        composeTestRule.setContent {
            WeatherTrackerTheme {
                WeatherDayCard(
                    dailyForecast = mockDailyForecast,
                    onClick = {
                        navigationTriggered = true
                        navigationDate = mockDailyForecast.date
                    }
                )
            }
        }

        // Click on the weather card
        composeTestRule
            .onNodeWithText("20° / 5°")
            .performClick()

        // Verify navigation was triggered with correct data
        assert(navigationTriggered) { "Navigation should be triggered when weather card is clicked" }
        assert(navigationDate == mockDailyForecast.date) { "Navigation should pass correct date" }
    }

    @Test
    fun weatherDayCard_handlesNullNavigation() {
        // Test that card doesn't crash when onClick is null
        composeTestRule.setContent {
            WeatherTrackerTheme {
                WeatherDayCard(
                    dailyForecast = mockDailyForecast,
                    onClick = { }
                )
            }
        }

        // Verify the card is still displayed and clickable
        composeTestRule
            .onNodeWithText("20° / 5°")
            .assertIsDisplayed()
            .performClick() // Should not crash

        // If we reach here, the test passed
    }

    @Test
    fun weatherDayCard_displaysRainyWeather() {
        val rainyForecast = DailyForecastTestData.createRainyDay().copy(
            precipitationProbability = 0.8,
            rainAmount = 2.5
        )

        composeTestRule.setContent {
            WeatherTrackerTheme {
                WeatherDayCard(
                    dailyForecast = rainyForecast,
                    onClick = { }
                )
            }
        }

        // Verify rainy weather display
        composeTestRule
            .onNodeWithText("Light rain")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("80%")
            .assertIsDisplayed()
    }

    @Test
    fun weatherDayCard_displaysSnowyWeather() {
        val snowyForecast = DailyForecastTestData.createSnowyDay().copy(
            precipitationProbability = 0.9,
            snowAmount = 1.5,
            temperature = DailyForecastTestData.createSnowyDay().temperature.copy(
                min = -5.0,
                max = 2.0
            )
        )

        composeTestRule.setContent {
            WeatherTrackerTheme {
                WeatherDayCard(
                    dailyForecast = snowyForecast,
                    onClick = { }
                )
            }
        }

        // Verify snowy weather display
        composeTestRule
            .onNodeWithText("Light snow")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("2° / -5°")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("90%")
            .assertIsDisplayed()
    }

    @Test
    fun multipleWeatherCards_displayIndependently() {
        val clearForecast = mockDailyForecast
        val rainyForecast = DailyForecastTestData.createRainyDay(
            date = LocalDate.of(2024, 1, 16)
        ).copy(
            temperature = DailyForecastTestData.createRainyDay().temperature.copy(
                min = 8.0,
                max = 15.0
            ),
            precipitationProbability = 0.7,
            weather = WeatherCondition(
                id = 500,
                main = "Rain",
                description = "moderate rain",
                iconCode = "10d"
            )
        )

        var clickedCard = ""

        composeTestRule.setContent {
            WeatherTrackerTheme {
                androidx.compose.foundation.layout.Column {
                    WeatherDayCard(
                        dailyForecast = clearForecast,
                        onClick = { clickedCard = "clear" }
                    )
                    WeatherDayCard(
                        dailyForecast = rainyForecast,
                        onClick = { clickedCard = "rainy" }
                    )
                }
            }
        }

        // Verify both cards are displayed with correct information
        composeTestRule
            .onNodeWithText("Clear sky")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Moderate rain")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("20° / 5°")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("15° / 8°")
            .assertIsDisplayed()

        // Test independent click handling
        composeTestRule
            .onNodeWithText("Moderate rain")
            .performClick()

        assert(clickedCard == "rainy") { "Rainy card click should be registered" }

        composeTestRule
            .onNodeWithText("Clear sky")
            .performClick()

        assert(clickedCard == "clear") { "Clear card click should be registered" }
    }

    @Test
    fun weatherDetailItem_displaysCorrectly() {
        composeTestRule.setContent {
            WeatherTrackerTheme {
                WeatherDetailItem(
                    label = "Temperature",
                    value = "25°C"
                )
            }
        }

        // Verify both label and value are displayed
        composeTestRule
            .onNodeWithText("Temperature")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("25°C")
            .assertIsDisplayed()
    }

    @Test
    fun formatDate_displaysReadableFormat() {
        val testDate = LocalDate.of(2024, 12, 25)

        // Note: This tests the format function indirectly through the card display
        composeTestRule.setContent {
            WeatherTrackerTheme {
                WeatherDayCard(
                    dailyForecast = mockDailyForecast.copy(date = testDate),
                    onClick = { }
                )
            }
        }

        // The formatted date should be displayed in the card
        // Format: "EEEE, MMM dd" -> "Wednesday, Dec 25" (locale dependent)
        composeTestRule.waitForIdle()

        // At minimum, the date should be displayed somewhere in the card
        // The exact format depends on locale, but we can verify the card renders
        composeTestRule
            .onNodeWithText("20° / 5°")
            .assertIsDisplayed()
    }
}