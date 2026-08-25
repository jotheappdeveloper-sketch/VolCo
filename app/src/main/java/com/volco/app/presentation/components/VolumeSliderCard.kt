package com.volco.app.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.volco.app.domain.model.VolumeState

import androidx.compose.material.icons.rounded.Schedule

@Composable
fun VolumeSliderCard(
    volumeState: VolumeState,
    accentColor: Color,
    onVolumeChange: (Int) -> Unit,
    onLockToggle: (Boolean) -> Unit,
    onMuteToggle: () -> Unit,
    onScheduleClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val lockColor by animateColorAsState(
        targetValue = if (volumeState.isLocked) accentColor else MaterialTheme.colorScheme.outline,
        label = "lockColor"
    )

    var localVolume by androidx.compose.runtime.remember { 
        androidx.compose.runtime.mutableFloatStateOf(volumeState.currentVolume.toFloat()) 
    }
    var isDragging by androidx.compose.runtime.remember { 
        androidx.compose.runtime.mutableStateOf(false) 
    }

    androidx.compose.runtime.LaunchedEffect(volumeState.currentVolume) {
        if (!isDragging) {
            localVolume = volumeState.currentVolume.toFloat()
        }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Header row: icon, name, lock toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = volumeState.streamType.icon,
                    contentDescription = volumeState.streamType.displayName,
                    tint = accentColor,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = volumeState.streamType.displayName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onScheduleClick, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = "Schedule Lock",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                Icon(
                    imageVector = if (volumeState.isLocked) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                    contentDescription = if (volumeState.isLocked) "Locked" else "Unlocked",
                    tint = lockColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Switch(
                    checked = volumeState.isLocked,
                    onCheckedChange = onLockToggle,
                    colors = SwitchDefaults.colors(
                        checkedTrackColor = accentColor.copy(alpha = 0.5f),
                        checkedThumbColor = accentColor
                    )
                )
            }

            // Slider row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onMuteToggle,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = if (volumeState.currentVolume == 0)
                            Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "Mute toggle",
                        tint = if (volumeState.currentVolume == 0)
                            MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Slider(
                    value = localVolume,
                    onValueChange = { 
                        isDragging = true
                        localVolume = it
                        onVolumeChange(it.toInt()) 
                    },
                    onValueChangeFinished = {
                        isDragging = false
                    },
                    valueRange = volumeState.minVolume.toFloat()..volumeState.maxVolume.toFloat(),
                    steps = if (volumeState.maxVolume - volumeState.minVolume > 0) volumeState.maxVolume - volumeState.minVolume - 1 else 0,
                    enabled = !volumeState.isLocked,
                    modifier = Modifier.weight(1f),
                    colors = SliderDefaults.colors(
                        thumbColor = accentColor,
                        activeTrackColor = accentColor
                    )
                )

                Text(
                    text = "${localVolume.toInt()}/${volumeState.maxVolume}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.width(40.dp)
                )
            }
        }
    }
}
