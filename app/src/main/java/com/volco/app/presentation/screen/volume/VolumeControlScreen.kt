package com.volco.app.presentation.screen.volume

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.volco.app.core.constants.AudioStreamType
import com.volco.app.presentation.components.VolumeSliderCard
import com.volco.app.presentation.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VolumeControlScreen(
    onNavigateBack: () -> Unit,
    viewModel: VolumeControlViewModel = hiltViewModel()
) {
    val volumeState by viewModel.volumeState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(volumeState?.streamType?.displayName ?: "Volume Control") 
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            volumeState?.let { state ->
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
                    onVolumeChange = viewModel::setVolume,
                    onLockToggle = viewModel::toggleLock,
                    onMuteToggle = viewModel::toggleMute
                )
                
                // Here we can add the Schedule section for this specific stream
                // since user requested setting active time period for the functioning
            }
        }
    }
}
