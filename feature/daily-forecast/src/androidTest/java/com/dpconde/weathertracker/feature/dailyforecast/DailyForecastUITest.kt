package com.dpconde.weathertracker.feature.dailyforecast

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.dpconde.weathertracker.core.ui.theme.WeatherTrackerTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith


@RunWith(AndroidJUnit4::class)
class DailyForecastUITest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun temperatureDisplay_showsCorrectValues() {
        composeTestRule.setContent {
            WeatherTrackerTheme {
                TemperatureDisplay(
                    label = "Test Temp",
                    temperature = 23.7,
                    isLarge = true
                )
            }
        }

        // Verify temperature is rounded and displayed
        composeTestRule
            .onNodeWithText("24°") // Rounded from 23.7
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Test Temp")
            .assertIsDisplayed()
    }

    @Test
    fun detailItem_displaysValueAndLabel() {
        composeTestRule.setContent {
            WeatherTrackerTheme {
                DetailItem(
                    label = "Test Label",
                    value = "Test Value"
                )
            }
        }

        // Verify both value and label are displayed
        composeTestRule
            .onNodeWithText("Test Value")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Test Label")
            .assertIsDisplayed()
    }
}