package com.volco.app.core.constants

import android.media.AudioManager
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.BluetoothAudio
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PhoneInTalk
import androidx.compose.material.icons.rounded.SettingsApplications
import androidx.compose.ui.graphics.vector.ImageVector

enum class AudioStreamType(
    val streamInt: Int,
    val displayName: String,
    val icon: ImageVector
) {
    MEDIA(
        streamInt = AudioManager.STREAM_MUSIC,
        displayName = "Media Volume",
        icon = Icons.Rounded.MusicNote
    ),
    RING(
        streamInt = AudioManager.STREAM_RING,
        displayName = "Ring Volume",
        icon = Icons.Rounded.PhoneInTalk
    ),
    NOTIFICATION(
        streamInt = AudioManager.STREAM_NOTIFICATION,
        displayName = "Notification",
        icon = Icons.Rounded.Notifications
    ),
    ALARM(
        streamInt = AudioManager.STREAM_ALARM,
        displayName = "Alarm Volume",
        icon = Icons.Rounded.Alarm
    ),
    VOICE_CALL(
        streamInt = AudioManager.STREAM_VOICE_CALL,
        displayName = "Call Volume",
        icon = Icons.Rounded.Call
    ),
    SYSTEM(
        streamInt = AudioManager.STREAM_SYSTEM,
        displayName = "System Volume",
        icon = Icons.Rounded.SettingsApplications
    ),
    BLUETOOTH(
        streamInt = AudioManager.STREAM_MUSIC,
        displayName = "Bluetooth Volume",
        icon = Icons.Rounded.BluetoothAudio
    );

    companion object {
        fun fromStreamInt(streamInt: Int): AudioStreamType? =
            entries.firstOrNull { it.streamInt == streamInt && it != BLUETOOTH }

        val standardStreams: List<AudioStreamType>
            get() = entries.filter { it != BLUETOOTH }
    }
}
