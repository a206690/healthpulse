package com.example.a206690_subozihao_rimaniza_project2.ui

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.SystemClock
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.sqrt

/**
 * Project 2 - Screen 9 of 9: Hardware sensor (accelerometer).
 *
 * SensorManager delivers x/y/z acceleration. The magnitude is smoothed with a
 * low-pass filter (0.7 old + 0.3 new) to remove the 9.8 m/s2 gravity part,
 * and a step is counted when the smoothed value rises above 11.5 m/s2 and then
 * falls below 10.0 m/s2, with at least 300 ms between two steps.
 *
 * The listener is registered in a DisposableEffect and removed in onDispose, so
 * it stops when the user leaves the screen.
 */
@Composable
fun MotionScreen(viewModel: TrackerViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val sensorManager = remember {
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    }
    val accelerometer = remember {
        sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    }

    var magnitude by remember { mutableStateOf(9.81f) }
    var steps by remember { mutableStateOf(0) }
    var listening by remember { mutableStateOf(true) }
    var message by remember { mutableStateOf("") }

    // Shared step rule. The real sensor listener and the demo button both feed
    // magnitudes through this, so the demo does not bypass the filter.
    val filteredState = remember { mutableStateOf(9.81f) }
    val lastStepAtState = remember { mutableStateOf(0L) }
    val armedState = remember { mutableStateOf(true) }

    fun feedMagnitude(raw: Float, now: Long) {
        val filtered = 0.7f * filteredState.value + 0.3f * raw
        filteredState.value = filtered
        magnitude = filtered
        if (filtered > 11.5f && armedState.value && now - lastStepAtState.value > 300) {
            steps += 1
            lastStepAtState.value = now
            armedState.value = false
        } else if (filtered < 10.0f) {
            armedState.value = true
        }
    }

    DisposableEffect(accelerometer, listening) {
        if (accelerometer == null || !listening) {
            onDispose { }
        } else {
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    val x = event.values[0]
                    val y = event.values[1]
                    val z = event.values[2]
                    feedMagnitude(
                        sqrt(x * x + y * y + z * z),
                        SystemClock.elapsedRealtime()
                    )
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            }
            sensorManager.registerListener(
                listener, accelerometer, SensorManager.SENSOR_DELAY_UI
            )
            onDispose { sensorManager.unregisterListener(listener) }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ScreenHeader(title = "Motion Sensor", onBack = onBack)

        if (accelerometer == null) {
            Text(
                text = "This device has no accelerometer.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.error
            )
            return@Column
        }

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
                    text = "Accelerometer (TYPE_ACCELEROMETER)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "%.2f".format(magnitude) + " m/s\u00b2",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Sensor status: " + if (listening) "listening" else "paused",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Steps counted",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "$steps",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = "Shake or walk with the phone",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        OutlinedButton(
            onClick = { listening = !listening },
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (listening) "Pause sensor" else "Resume sensor")
        }

        OutlinedButton(
            onClick = {
                // Demo helper: feed a synthetic shake (high then low) through the same rule.
                val base = SystemClock.elapsedRealtime()
                repeat(3) { i -> feedMagnitude(16f, base + i * 50L) }
                repeat(10) { i -> feedMagnitude(9.81f, base + (3 + i) * 50L) }
            },
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Simulate a shake (demo)")
        }

        Button(
            onClick = {
                if (steps > 0) {
                    viewModel.addRecord(
                        day = "Today (motion sensor)",
                        steps = steps,
                        note = "Counted by the accelerometer"
                    )
                    message = "Saved $steps steps to Room."
                    steps = 0
                }
            },
            enabled = steps > 0,
            shape = MaterialTheme.shapes.small,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.tertiary,
                contentColor = MaterialTheme.colorScheme.onTertiary),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save steps to Room")
        }

        OutlinedButton(
            onClick = {
                steps = 0
                message = ""
            },
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Reset counter")
        }

        if (message.isNotEmpty()) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Text(
            text = "Counting rule: a step is counted when the smoothed magnitude rises above "
                + "11.5 m/s\u00b2 and falls below 10.0 m/s\u00b2, at least 300 ms apart. "
                + "Saving adds one row to the Room table, so it appears in History and can then "
                + "be synced to Firestore on the Cloud screen.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
