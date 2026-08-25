package com.volco.app.presentation.screen.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.volco.app.core.constants.AudioStreamType
import com.volco.app.presentation.components.BatteryIndicator
import com.volco.app.presentation.components.PermissionRequestCard
import com.volco.app.presentation.components.SectionHeader
import com.volco.app.presentation.components.VolumeSliderCard
import com.volco.app.presentation.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToVolumeControl: (Int) -> Unit,
    onNavigateToSettings: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val volumeStates by viewModel.volumeStates.collectAsStateWithLifecycle()
    val batteryState by viewModel.batteryState.collectAsStateWithLifecycle()
    val permissionsGranted by viewModel.permissionsGranted.collectAsStateWithLifecycle()
    
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var scheduleVolumeState by remember { 
        mutableStateOf<com.volco.app.domain.model.VolumeState?>(null) 
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.checkPermissions()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "VolCo",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    ) 
                },
                actions = {
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Settings",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            
            if (!permissionsGranted) {
                item {
                    PermissionRequestCard(
                        title = "Permissions Required",
                        description = "VolCo needs Do Not Disturb access to lock volume streams, and notification permissions to keep services running.",
                        onRequestClick = onNavigateToSettings
                    )
                }
            }

            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    SectionHeader("Battery Status")
                    BatteryIndicator(
                        batteryState = batteryState,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                }
            }

            item {
                SectionHeader("Volume Controls", "Manage individual audio streams")
            }

            items(volumeStates) { state ->
                val accentColor = when (state.streamType) {
                    AudioStreamType.MEDIA -> MediaColor
                    AudioStreamType.RING -> RingColor
                    AudioStreamType.NOTIFICATION -> NotificationColor
                    AudioStreamType.ALARM -> AlarmColor
                    AudioStreamType.VOICE_CALL -> CallColor
                    AudioStreamType.SYSTEM -> SystemColor
                    AudioStreamType.BLUETOOTH -> BluetoothColor
                }
                
                VolumeSliderCard(
                    volumeState = state,
                    accentColor = accentColor,
                    onVolumeChange = { volume ->
                        viewModel.setVolume(state.streamType, volume)
                    },
                    onLockToggle = { 
                        viewModel.toggleLock(state) 
                    },
                    onMuteToggle = { 
                        viewModel.toggleMute(state) 
                    },
                    onScheduleClick = {
                        scheduleVolumeState = state
                    }
                )
            }
        }

        scheduleVolumeState?.let { state ->
            com.volco.app.presentation.components.VolumeScheduleDialog(
                volumeState = state,
                onDismiss = { scheduleVolumeState = null },
                onSchedule = { startTime, endTime, lockVolume, endVolume ->
                    viewModel.scheduleVolume(
                        streamType = state.streamType,
                        startTime = startTime,
                        endTime = endTime,
                        lockVolume = lockVolume,
                        endVolume = endVolume
                    )
                    scheduleVolumeState = null
                }
            )
        }
    }
}
