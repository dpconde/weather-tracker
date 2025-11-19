package com.dpconde.weathertracker.feature.dailyforecast

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dpconde.weathertracker.core.model.DailyForecast
import com.dpconde.weathertracker.core.model.FeelsLikeTemperature
import com.dpconde.weathertracker.core.model.TemperatureRange
import com.dpconde.weathertracker.core.model.WeatherCondition
import com.dpconde.weathertracker.core.ui.theme.WeatherTrackerTheme
import com.dpconde.weathertracker.core.ui.R as UiR
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyForecastScreen(
    modifier: Modifier = Modifier,
    onBackClick: (() -> Unit)? = null,
    viewModel: DailyForecastViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { },
                navigationIcon = {
                    if (onBackClick != null) {
                        IconButton(onClick = onBackClick) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.back)
                            )
                        }
                    }
                }
            )
        },
        modifier = modifier
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
        when {
            !uiState.errorMessage.isNullOrEmpty() -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(dimensionResource(UiR.dimen.padding_large)),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.error_loading_forecast),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.height(dimensionResource(UiR.dimen.spacing_small)))
                    Text(
                        text = uiState.errorMessage ?: stringResource(R.string.unknown_error),
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                }
            }

            uiState.dailyForecast != null -> {
                DailyForecastContent(
                    forecast = uiState.dailyForecast!!
                )
            }

            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(dimensionResource(UiR.dimen.padding_large)),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.no_forecast_data_available),
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
        }
    }
}

@Composable
fun DailyForecastContent(
    forecast: DailyForecast,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(dimensionResource(UiR.dimen.padding_large))
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(UiR.dimen.spacing_large))
    ) {
        // Header with date and weather description
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(UiR.dimen.elevation_medium))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(UiR.dimen.padding_extra_large)),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = formatDetailedDate(forecast.date),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(dimensionResource(UiR.dimen.spacing_small)))
                Text(
                    text = forecast.weather.description.replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Spacer(modifier = Modifier.height(dimensionResource(UiR.dimen.spacing_large)))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    TemperatureDisplay(
                        label = stringResource(R.string.temperature_high),
                        temperature = forecast.temperature.max,
                        isLarge = true
                    )
                    TemperatureDisplay(
                        label = stringResource(R.string.temperature_low),
                        temperature = forecast.temperature.min,
                        isLarge = true
                    )
                }
            }
        }

        // Temperature details
        DetailCard(title = stringResource(R.string.temperature_details)) {
            TemperatureGrid(forecast = forecast)
        }

        // Weather details
        DetailCard(title = stringResource(R.string.weather_conditions)) {
            WeatherDetailsGrid(forecast = forecast)
        }

        // Wind and precipitation
        DetailCard(title = stringResource(R.string.wind_precipitation)) {
            WindPrecipitationGrid(forecast = forecast)
        }

        // Sun times
        DetailCard(title = stringResource(R.string.sun_times)) {
            SunTimesRow(forecast = forecast)
        }
    }
}

@Composable
fun DetailCard(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(UiR.dimen.elevation_small))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(UiR.dimen.padding_large))
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(dimensionResource(UiR.dimen.spacing_medium)))
            content()
        }
    }
}

@Composable
fun TemperatureDisplay(
    modifier: Modifier = Modifier,
    label: String,
    temperature: Double,
    isLarge: Boolean = false
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "${temperature.roundToInt()}°",
            style = if (isLarge) MaterialTheme.typography.displaySmall else MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun TemperatureGrid(forecast: DailyForecast) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        TemperatureDisplay(label = stringResource(R.string.time_morning), temperature = forecast.temperature.morning)
        TemperatureDisplay(label = stringResource(R.string.time_day), temperature = forecast.temperature.day)
        TemperatureDisplay(label = stringResource(R.string.time_evening), temperature = forecast.temperature.evening)
        TemperatureDisplay(label = stringResource(R.string.time_night), temperature = forecast.temperature.night)
    }

    Spacer(modifier = Modifier.height(12.dp))

    Text(
        text = stringResource(R.string.feels_like),
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.Medium
    )
    Spacer(modifier = Modifier.height(8.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        DetailItem(label = stringResource(R.string.time_morning), value = "${forecast.feelsLike.morning.roundToInt()}°")
        DetailItem(label = stringResource(R.string.time_day), value = "${forecast.feelsLike.day.roundToInt()}°")
        DetailItem(label = stringResource(R.string.time_evening), value = "${forecast.feelsLike.evening.roundToInt()}°")
        DetailItem(label = stringResource(R.string.time_night), value = "${forecast.feelsLike.night.roundToInt()}°")
    }
}

@Composable
fun WeatherDetailsGrid(forecast: DailyForecast) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        DetailItem(label = stringResource(R.string.humidity_label), value = "${forecast.humidity}%")
        DetailItem(label = stringResource(R.string.pressure_label), value = "${forecast.pressure} hPa")
    }
    Spacer(modifier = Modifier.height(12.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        DetailItem(label = stringResource(R.string.cloud_cover_label), value = "${forecast.cloudCover}%")
        DetailItem(label = stringResource(R.string.uv_index_label), value = forecast.uvIndex.toString())
    }
}

@Composable
fun WindPrecipitationGrid(forecast: DailyForecast) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        DetailItem(label = stringResource(R.string.wind_speed_label), value = "${forecast.windSpeed.roundToInt()} m/s")
        DetailItem(label = stringResource(R.string.wind_direction_label), value = "${forecast.windDirection}°")
    }
    Spacer(modifier = Modifier.height(12.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        DetailItem(
            label = stringResource(R.string.precipitation_label),
            value = "${(forecast.precipitationProbability * 100).roundToInt()}%"
        )
        DetailItem(
            label = stringResource(R.string.wind_gust_label),
            value = forecast.windGust?.let { "${it.roundToInt()} m/s" } ?: stringResource(R.string.na)
        )
    }
}

@Composable
fun SunTimesRow(forecast: DailyForecast) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        DetailItem(
            label = stringResource(R.string.sunrise_label),
            value = forecast.sunrise.format(DateTimeFormatter.ofPattern("HH:mm"))
        )
        DetailItem(
            label = stringResource(R.string.sunset_label),
            value = forecast.sunset.format(DateTimeFormatter.ofPattern("HH:mm"))
        )
    }
}

@Composable
fun DetailItem(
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
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

fun formatDetailedDate(date: LocalDate): String {
    val formatter = DateTimeFormatter.ofPattern("EEEE, MMMM dd, yyyy", Locale.getDefault())
    return date.format(formatter)
}

private fun createSampleDailyForecast(): DailyForecast {
    return DailyForecast(
        date = LocalDate.of(2024, 3, 15),
        sunrise = LocalTime.of(6, 30),
        sunset = LocalTime.of(18, 45),
        temperature = TemperatureRange(
            min = 8.0,
            max = 22.0,
            day = 20.0,
            night = 12.0,
            evening = 18.0,
            morning = 10.0
        ),
        feelsLike = FeelsLikeTemperature(
            day = 22.0,
            night = 10.0,
            evening = 16.0,
            morning = 8.0
        ),
        pressure = 1013,
        humidity = 65,
        windSpeed = 3.5,
        windDirection = 180,
        windGust = 5.2,
        weather = WeatherCondition(
            id = 800,
            main = "Clear",
            description = "clear sky",
            iconCode = "01d"
        ),
        cloudCover = 10,
        precipitationProbability = 0.15,
        rainAmount = null,
        snowAmount = null,
        uvIndex = 6.5
    )
}

@Preview(showBackground = true, widthDp = 320, heightDp = 568)
@Composable
private fun DailyForecastScreenCompactPreview() {
    WeatherTrackerTheme {
        DailyForecastContent(
            forecast = createSampleDailyForecast()
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun DailyForecastContentPreview() {
    WeatherTrackerTheme {
        DailyForecastContent(
            forecast = createSampleDailyForecast()
        )
    }
}