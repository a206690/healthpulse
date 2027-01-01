package com.example.a206690_subozihao_rimaniza_project2.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color

/**
 * Project 2 - Screen 7 of 9: Data from the Internet (REST API).
 *
 * The ViewModel calls Open-Meteo Air Quality with Retrofit (GET
 * /v1/air-quality?latitude=..&longitude=..&current=pm2_5,pm10,us_aqi,european_aqi).
 * Gson maps the JSON to AirQualityCurrent; this screen only draws the state.
 */
@Composable
fun EnvironmentScreen(viewModel: TrackerViewModel, onBack: () -> Unit) {
    val state by viewModel.airState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ScreenHeader(title = "Environment", onBack = onBack)

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Live air quality",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Open-Meteo Air Quality API \u00b7 Bangi, Selangor "
                        + "(${TrackerViewModel.BANGI_LAT}\u00b0 N, ${TrackerViewModel.BANGI_LON}\u00b0 E)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "GET /v1/air-quality  \u00b7  free, no API key  \u00b7  Retrofit + Gson",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        when (val s = state) {
            AirUiState.Idle -> {
                Text(
                    text = "Tap the button below to fetch the current values from the internet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AirUiState.Loading -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                    Text(
                        text = "Fetching live data ...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            is AirUiState.Success -> {
                val c = s.current
                val aqiTone = aqiColor(c.usAqi)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "US AQI  ${c.usAqi ?: "\u2014"}",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = aqiTone
                        )
                        Text(
                            text = aqiLabel(c.usAqi),
                            style = MaterialTheme.typography.titleMedium,
                            color = aqiTone
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        DataRow("PM2.5", "${c.pm25 ?: "\u2014"} \u00b5g/m\u00b3")
                        DataRow("PM10", "${c.pm10 ?: "\u2014"} \u00b5g/m\u00b3")
                        DataRow("European AQI", "${c.europeanAqi ?: "\u2014"}")
                        DataRow("Measured", c.time ?: "\u2014")
                    }
                }
                Text(
                    text = "US AQI is a 0\u2013500 index: 0\u201350 good, 51\u2013100 moderate, "
                        + "101\u2013150 unhealthy for sensitive groups, 151\u2013200 unhealthy. "
                        + "PM2.5 are fine particles small enough to reach the lungs.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            is AirUiState.Error -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "Could not fetch the data",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = s.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Check the emulator/device internet connection and try again.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }
        }

        Button(
            onClick = { viewModel.refreshAirQuality() },
            enabled = state !is AirUiState.Loading,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (state is AirUiState.Loading) "Fetching ..." else "Refresh live data")
        }

        Text(
            text = "Online source: Open-Meteo. No patient data leaves the phone from this screen.",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun aqiLabel(aqi: Int?): String = when {
    aqi == null -> "No value"
    aqi <= 50 -> "Good"
    aqi <= 100 -> "Moderate"
    aqi <= 150 -> "Unhealthy for sensitive groups"
    aqi <= 200 -> "Unhealthy"
    aqi <= 300 -> "Very unhealthy"
    else -> "Hazardous"
}

/** Colour for the AQI number: green -> amber -> orange -> red -> purple. */
private fun aqiColor(aqi: Int?): Color = when {
    aqi == null -> Color(0xFF5D6B60)
    aqi <= 50 -> Color(0xFF2E7D32)
    aqi <= 100 -> Color(0xFFB26A00)
    aqi <= 150 -> Color(0xFFC2410C)
    aqi <= 200 -> Color(0xFFB91C1C)
    aqi <= 300 -> Color(0xFF6D28D9)
    else -> Color(0xFF7F1D1D)
}
