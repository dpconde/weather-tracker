package com.dpconde.weathertracker.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.dpconde.weathertracker.feature.dailyforecast.DailyForecastScreen
import com.dpconde.weathertracker.feature.weeklyforecast.WeeklyForecastScreen

object Routes {
    const val WEEKLY_FORECAST = "weekly_forecast"
    const val DAILY_FORECAST = "daily_forecast/{date}"
}

@Composable
fun MainNavigationScreen() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.WEEKLY_FORECAST
    ) {
        composable(Routes.WEEKLY_FORECAST) {
            WeeklyForecastScreen(
                onDayClick = { date ->
                    navController.navigate("daily_forecast/${date}")
                }
            )
        }

        composable(
            route = Routes.DAILY_FORECAST,
            arguments = listOf(
                navArgument("date") { type = NavType.StringType }
            )
        ) {
            DailyForecastScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}