package com.dpconde.weathertracker

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.espresso.Espresso
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import com.dpconde.weathertracker.feature.dailyforecast.R as DailyForecastR
import com.dpconde.weathertracker.feature.weeklyforecast.R as WeeklyForecastR

@HiltAndroidTest
class NavigationUITest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    // The strings used for matching in these tests
    private val weeklyForecastTitle by composeTestRule.stringResource(WeeklyForecastR.string.weekly_forecast_title)
    private val temperatureDetails by composeTestRule.stringResource(DailyForecastR.string.temperature_details)
    private val formattedDay = "Monday, Jan 01"

    @Before
    fun setup() {
        hiltRule.inject()
    }

    @Test
    fun firstScreen_7DayForecast() {
        composeTestRule.apply {
            composeTestRule
                .onNodeWithText(weeklyForecastTitle)
                .assertIsDisplayed()
        }
    }


    @Test
    fun weeklyForecastToDetailNavigation_worksCorrectly() {
        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithText(weeklyForecastTitle)
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText(formattedDay)
            .performClick()

        composeTestRule
            .onNodeWithText(temperatureDetails)
            .assertIsDisplayed()
    }

    @Test
    fun weeklyForecastDetailBackToWeekly_worksCorrectly() {
        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithText(weeklyForecastTitle)
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText(formattedDay)
            .performClick()

        composeTestRule
            .onNodeWithText(temperatureDetails)
            .assertIsDisplayed()

        Espresso.pressBack()

        composeTestRule
            .onNodeWithText(weeklyForecastTitle)
            .assertIsDisplayed()
    }
}