package com.miguelmialdea.destinationsearch.feature.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.miguelmialdea.destinationsearch.R
import com.miguelmialdea.destinationsearch.ui.components.ErrorContent
import com.miguelmialdea.destinationsearch.ui.components.LoadingContent
import com.miguelmialdea.destinationsearch.ui.theme.DestinationSearchTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    state: DetailUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    if (state is DetailUiState.Success) {
                        Text(state.detail.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                }
            )
        }
    ) { padding ->
        val contentModifier = Modifier.padding(padding)
        when (state) {
            DetailUiState.Loading -> LoadingContent(
                description = stringResource(R.string.detail_loading),
                modifier = contentModifier
            )

            is DetailUiState.Error -> ErrorContent(
                messageRes = state.messageRes,
                onRetry = onRetry,
                modifier = contentModifier
            )

            is DetailUiState.Success -> DetailContent(state.detail, contentModifier)
        }
    }
}

@Composable
private fun DetailContent(detail: DetailUi, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        detail.subtitle?.let { subtitle ->
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        WeatherCard(detail.weather)

        Text(
            text = stringResource(R.string.detail_info_title),
            style = MaterialTheme.typography.titleMedium
        )
        Column {
            InfoRow(
                label = stringResource(R.string.detail_latitude),
                value = stringResource(R.string.detail_degrees_value, detail.latitude)
            )
            InfoRow(
                label = stringResource(R.string.detail_longitude),
                value = stringResource(R.string.detail_degrees_value, detail.longitude)
            )
            detail.population?.let { population ->
                InfoRow(
                    label = stringResource(R.string.detail_population),
                    value = stringResource(R.string.detail_population_value, population)
                )
            }
            detail.elevation?.let { elevation ->
                InfoRow(
                    label = stringResource(R.string.detail_elevation),
                    value = stringResource(R.string.detail_elevation_value, elevation)
                )
            }
            detail.timezone?.let { timezone ->
                InfoRow(label = stringResource(R.string.detail_timezone), value = timezone)
            }
        }
    }
}

@Composable
private fun WeatherCard(weather: WeatherUi?) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .semantics(mergeDescendants = true) {},
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = stringResource(R.string.detail_weather_title),
                style = MaterialTheme.typography.labelLarge
            )
            if (weather == null) {
                Text(
                    text = stringResource(R.string.weather_unknown),
                    style = MaterialTheme.typography.bodyLarge
                )
            } else {
                Text(
                    text = stringResource(R.string.detail_temperature, weather.temperatureCelsius),
                    style = MaterialTheme.typography.displaySmall
                )
                Text(
                    text = stringResource(weather.descriptionRes),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = stringResource(R.string.detail_wind, weather.windSpeedKmh),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
            .semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(text = value, style = MaterialTheme.typography.bodyLarge)
    }
    HorizontalDivider()
}

@PreviewLightDark
@Composable
private fun DetailScreenSuccessPreview() {
    DestinationSearchTheme {
        DetailScreen(
            state = DetailUiState.Success(
                DetailUi(
                    name = "Madrid",
                    subtitle = "Comunidad de Madrid, España",
                    latitude = 40.4165,
                    longitude = -3.7026,
                    population = 3_255_944,
                    elevation = 667.0,
                    timezone = "Europe/Madrid",
                    weather = WeatherUi(
                        temperatureCelsius = 12.4,
                        windSpeedKmh = 9.0,
                        descriptionRes = R.string.weather_partly_cloudy
                    )
                )
            ),
            onBack = {},
            onRetry = {}
        )
    }
}

@PreviewLightDark
@Composable
private fun DetailScreenWithoutWeatherPreview() {
    DestinationSearchTheme {
        DetailScreen(
            state = DetailUiState.Success(
                DetailUi(
                    name = "Madridejos",
                    subtitle = "Castilla-La Mancha, España",
                    latitude = 39.4682,
                    longitude = -3.5320,
                    population = null,
                    elevation = null,
                    timezone = "Europe/Madrid",
                    weather = null
                )
            ),
            onBack = {},
            onRetry = {}
        )
    }
}

@PreviewLightDark
@Composable
private fun DetailScreenErrorPreview() {
    DestinationSearchTheme {
        DetailScreen(
            state = DetailUiState.Error(R.string.error_not_found),
            onBack = {},
            onRetry = {}
        )
    }
}
