package com.volco.app.presentation.screen.settings

import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Switch
import androidx.compose.material3.Slider
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.Alignment

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val hasDnd by viewModel.hasDnd.collectAsStateWithLifecycle()

    val batteryMonitorEnabled by viewModel.batteryMonitorEnabled.collectAsStateWithLifecycle()
    val batteryFullAlarmEnabled by viewModel.batteryFullAlarmEnabled.collectAsStateWithLifecycle()
    val batteryLowTtsEnabled by viewModel.batteryLowTtsEnabled.collectAsStateWithLifecycle()
    val batteryLowThreshold by viewModel.batteryLowThreshold.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text("Permissions", style = androidx.compose.material3.MaterialTheme.typography.titleLarge)

            Button(
                onClick = {
                    val intent = Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
                    context.startActivity(intent)
                },
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                enabled = !hasDnd
            ) {
                Text(if (hasDnd) "Do Not Disturb Granted" else "Grant Do Not Disturb Access")
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                Button(
                    onClick = {
                        val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                        }
                        context.startActivity(intent)
                    },
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                ) {
                    Text("Notification Settings")
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("Battery Monitor", style = androidx.compose.material3.MaterialTheme.typography.titleLarge)

            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Enable Battery Monitor")
                Switch(
                    checked = batteryMonitorEnabled,
                    onCheckedChange = {
                        viewModel.setBatteryMonitorEnabled(it)
                        if (it) {
                            com.volco.app.service.BatteryMonitorService.start(context)
                        } else {
                            com.volco.app.service.BatteryMonitorService.stop(context)
                        }
                    }
                )
            }

            if (batteryMonitorEnabled) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Battery Full Alarm & TTS")
                    Switch(
                        checked = batteryFullAlarmEnabled,
                        onCheckedChange = viewModel::setBatteryFullAlarmEnabled
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Low Battery TTS Warning")
                    Switch(
                        checked = batteryLowTtsEnabled,
                        onCheckedChange = viewModel::setBatteryLowTtsEnabled
                    )
                }

                if (batteryLowTtsEnabled) {
                    Text("Low Battery Threshold: $batteryLowThreshold%")
                    Slider(
                        value = batteryLowThreshold.toFloat(),
                        onValueChange = { viewModel.setBatteryLowThreshold(it.toInt()) },
                        valueRange = 5f..50f,
                        steps = 44
                    )
                }
            }
        }
    }
}
