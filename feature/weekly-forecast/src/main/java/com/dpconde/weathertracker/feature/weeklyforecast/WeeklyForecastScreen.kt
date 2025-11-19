package com.dpconde.weathertracker.feature.weeklyforecast

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshContainer
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dpconde.weathertracker.core.model.DailyForecast
import com.dpconde.weathertracker.core.model.FeelsLikeTemperature
import com.dpconde.weathertracker.core.model.TemperatureRange
import com.dpconde.weathertracker.core.model.WeatherCondition
import com.dpconde.weathertracker.core.ui.theme.WeatherTrackerTheme
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt
import com.dpconde.weathertracker.core.ui.R as UiR

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeeklyForecastScreen(
    onDayClick: (LocalDate) -> Unit,
    viewModel: WeeklyForecastViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val pullToRefreshState = rememberPullToRefreshState()

    // Handle pull-to-refresh
    LaunchedEffect(pullToRefreshState.isRefreshing) {
        if (pullToRefreshState.isRefreshing) {
            viewModel.refreshData()
        }
    }

    // Update refresh state based on loading state
    LaunchedEffect(uiState.isLoading) {
        if (!uiState.isLoading) {
            pullToRefreshState.endRefresh()
        }
    }

    Scaffold { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .nestedScroll(pullToRefreshState.nestedScrollConnection)
        ) {
            when {
                uiState.isLoading -> LoadingState()
                !uiState.errorMessage.isNullOrEmpty() -> ErrorState(uiState.errorMessage, viewModel::refreshData)
                else -> WeatherWeekForecast(uiState.dailyForecastList, onDayClick)
            }

            PullToRefreshContainer(
                state = pullToRefreshState,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    }
}

@Composable
fun LoadingState(){
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

@Composable
fun ErrorState(
    errorMessage: String?,
    refreshData: () -> Unit
){
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(dimensionResource(UiR.dimen.padding_large)),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.error_loading_weather_data),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.error
        )
        Spacer(modifier = Modifier.height(dimensionResource(UiR.dimen.spacing_small)))
        Text(
            text = errorMessage ?: stringResource(R.string.unknown_error),
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.height(dimensionResource(UiR.dimen.spacing_large)))
        Button(
            onClick = { refreshData() }
        ) {
            Text(stringResource(R.string.retry))
        }
    }
}

@Composable
fun WeatherWeekForecast(
    forecast: List<DailyForecast>,
    onDayClick: (LocalDate) -> Unit
){
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(dimensionResource(UiR.dimen.padding_large)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(UiR.dimen.spacing_small))
    ) {
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally)
            {
                Text(
                    text = stringResource(R.string.weekly_forecast_title),
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.padding(bottom = dimensionResource(UiR.dimen.spacing_large))
                )
            }
        }

        items(
            items = forecast,
            key = { dailyForecast -> dailyForecast.date }
        ) { dailyForecast ->
            WeatherDayCard(
                dailyForecast = dailyForecast,
                onClick = { onDayClick(dailyForecast.date) }
            )
        }
    }
}

@Composable
fun WeatherDayCard(
    modifier: Modifier = Modifier,
    dailyForecast: DailyForecast,
    onClick: () -> Unit,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(UiR.dimen.elevation_small)),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(UiR.dimen.padding_large))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = formatDate(dailyForecast.date),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = dailyForecast.weather.description.replaceFirstChar {
                            it.uppercase()
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "${dailyForecast.temperature.max.roundToInt()}° / ${dailyForecast.temperature.min.roundToInt()}°",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Feels like ${dailyForecast.feelsLike.day.roundToInt()}°",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(dimensionResource(UiR.dimen.spacing_medium)))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                WeatherDetailItem(
                    label = stringResource(R.string.humidity_label),
                    value = "${dailyForecast.humidity}%"
                )
                WeatherDetailItem(
                    label = stringResource(R.string.wind_label),
                    value = "${dailyForecast.windSpeed.roundToInt()} m/s"
                )
                WeatherDetailItem(
                    label = stringResource(R.string.precipitation_label),
                    value = "${(dailyForecast.precipitationProbability * 100).roundToInt()}%"
                )
            }
        }
    }
}

@Composable
fun WeatherDetailItem(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun formatDate(date: LocalDate): String {
    val formatter = DateTimeFormatter.ofPattern("EEEE, MMM dd", Locale.getDefault())
    return date.format(formatter)
}

private fun createSampleWeeklyForecast(): List<DailyForecast> {
    val baseDate = LocalDate.of(2024, 3, 15)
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
        DailyForecast(
            date = baseDate.plusDays(dayOffset.toLong()),
            sunrise = LocalTime.of(6, 30 + dayOffset),
            sunset = LocalTime.of(18, 45 + dayOffset),
            temperature = TemperatureRange(
                min = 8.0 + dayOffset,
                max = 22.0 + dayOffset,
                day = 20.0 + dayOffset,
                night = 12.0 + dayOffset,
                evening = 18.0 + dayOffset,
                morning = 10.0 + dayOffset
            ),
            feelsLike = FeelsLikeTemperature(
                day = 22.0 + dayOffset,
                night = 10.0 + dayOffset,
                evening = 16.0 + dayOffset,
                morning = 8.0 + dayOffset
            ),
            pressure = 1013 + dayOffset,
            humidity = 65 - dayOffset * 2,
            windSpeed = 3.5 + dayOffset * 0.5,
            windDirection = 180 + dayOffset * 10,
            windGust = 5.2 + dayOffset * 0.3,
            weather = weatherConditions[dayOffset],
            cloudCover = 10 + dayOffset * 10,
            precipitationProbability = 0.15 + dayOffset * 0.05,
            rainAmount = if (dayOffset == 2) 2.5 else null,
            snowAmount = if (dayOffset == 5) 1.2 else null,
            uvIndex = 6.5 - dayOffset * 0.2
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun WeatherDayCardPreview() {
    WeatherTrackerTheme {
        WeatherDayCard(
            dailyForecast = createSampleWeeklyForecast().first(),
            onClick = { }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun WeatherWeekForecastPreview() {
    WeatherTrackerTheme {
        WeatherWeekForecast(
            forecast = createSampleWeeklyForecast(),
            onDayClick = { }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ErrorStatePreview() {
    WeatherTrackerTheme {
        ErrorState(
            errorMessage = "Failed to fetch weather data. Please check your internet connection.",
            refreshData = { }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun LoadingStatePreview() {
    WeatherTrackerTheme {
        LoadingState()
    }
}

