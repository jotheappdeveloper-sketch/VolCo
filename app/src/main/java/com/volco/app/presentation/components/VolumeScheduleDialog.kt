package com.volco.app.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.volco.app.domain.model.VolumeState
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VolumeScheduleDialog(
    volumeState: VolumeState,
    onDismiss: () -> Unit,
    onSchedule: (startTime: LocalTime, endTime: LocalTime, lockVolume: Int, endVolume: Int) -> Unit
) {
    var startTime by remember { mutableStateOf(LocalTime.now().plusMinutes(1)) }
    var endTime by remember { mutableStateOf(LocalTime.now().plusHours(1)) }
    var endVolume by remember { mutableStateOf(volumeState.maxVolume.toFloat()) }
    
    var showStartTimePicker by remember { mutableStateOf(false) }
    var showEndTimePicker by remember { mutableStateOf(false) }

    val formatter = DateTimeFormatter.ofPattern("HH:mm")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Schedule Lock") },
        text = {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Start Time")
                    TextButton(onClick = { showStartTimePicker = true }) {
                        Text(startTime.format(formatter))
                    }
                }
                
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("End Time")
                    TextButton(onClick = { showEndTimePicker = true }) {
                        Text(endTime.format(formatter))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                
                Text("Restore Volume Level", style = MaterialTheme.typography.labelMedium)
                Slider(
                    value = endVolume,
                    onValueChange = { endVolume = it },
                    valueRange = volumeState.minVolume.toFloat()..volumeState.maxVolume.toFloat(),
                    steps = if (volumeState.maxVolume - volumeState.minVolume > 0) volumeState.maxVolume - volumeState.minVolume - 1 else 0
                )
                Text(
                    text = "${endVolume.toInt()}/${volumeState.maxVolume}",
                    style = MaterialTheme.typography.labelSmall
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSchedule(startTime, endTime, volumeState.currentVolume, endVolume.toInt())
            }) {
                Text("Schedule")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )

    if (showStartTimePicker) {
        val state = rememberTimePickerState(
            initialHour = startTime.hour,
            initialMinute = startTime.minute,
            is24Hour = true
        )
        TimePickerDialog(
            onDismissRequest = { showStartTimePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    startTime = LocalTime.of(state.hour, state.minute)
                    showStartTimePicker = false
                }) {
                    Text("OK")
                }
            }
        ) {
            TimePicker(state = state)
        }
    }

    if (showEndTimePicker) {
        val state = rememberTimePickerState(
            initialHour = endTime.hour,
            initialMinute = endTime.minute,
            is24Hour = true
        )
        TimePickerDialog(
            onDismissRequest = { showEndTimePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    endTime = LocalTime.of(state.hour, state.minute)
                    showEndTimePicker = false
                }) {
                    Text("OK")
                }
            }
        ) {
            TimePicker(state = state)
        }
    }
}

@Composable
fun TimePickerDialog(
    title: String = "Select Time",
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    dismissButton: @Composable (() -> Unit)? = null,
    containerColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.surface,
    content: @Composable () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        modifier = Modifier.fillMaxWidth(),
        containerColor = containerColor,
        title = { Text(title) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                content()
            }
        },
        confirmButton = confirmButton,
        dismissButton = dismissButton
    )
}
