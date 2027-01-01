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
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/**
 * Screen 3 of 6 - Calculation / processing.
 *
 * Everything here is derived from the list in the ViewModel: no extra state is
 * stored, so adding a record on the form screen changes these numbers too.
 */
@Composable
fun StatisticsScreen(viewModel: TrackerViewModel, onBack: () -> Unit) {
    val data by viewModel.data.collectAsState()
    val records by viewModel.records.collectAsState()

    val total = records.sumOf { it.steps }
    val average = if (records.isEmpty()) 0 else total / records.size
    val best = records.maxOfOrNull { it.steps } ?: 0
    val worst = records.minOfOrNull { it.steps } ?: 0
    val goalDays = records.count { it.steps >= data.dailyGoal }
    val allTime = data.totalSteps + total

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ScreenHeader(title = "Statistics", onBack = onBack)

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
                    text = "Computed from ${records.size} records",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                StatRow("Total in list", "$total steps")
                StatRow("Average per record", "$average steps")
                StatRow("Best day", "$best steps")
                StatRow("Worst day", "$worst steps")
                StatRow("Days over goal", "${goalDays} of ${records.size}")
                StatRow("All time (tracker + list)", "$allTime steps")
                StatRow("Goal", "${data.dailyGoal} steps")
                StatRow("Progress", "${(data.progress * 100).roundToInt()} %")
            }
        }

        // a simple bar per record, drawn with widths rather than a chart library
        Text(
            text = "Last records",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        records.take(6).forEach { r ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = r.day,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth(0.42f)
                )
                Text(
                    text = "${r.steps}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun StatRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
