package com.volco.app.data.source

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.content.Context
import android.database.ContentObserver
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import com.volco.app.core.constants.AudioStreamType
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AudioDataSource @Inject constructor(
    @ApplicationContext private val context: Context,
    private val audioManager: AudioManager
) {
    fun getStreamVolume(streamType: AudioStreamType): Int =
        audioManager.getStreamVolume(streamType.streamInt)

    fun setStreamVolume(streamType: AudioStreamType, volume: Int) {
        audioManager.setStreamVolume(streamType.streamInt, volume, 0)
    }

    fun getStreamMaxVolume(streamType: AudioStreamType): Int =
        audioManager.getStreamMaxVolume(streamType.streamInt)

    fun getStreamMinVolume(streamType: AudioStreamType): Int =
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
            audioManager.getStreamMinVolume(streamType.streamInt)
        } else {
            0
        }

    fun observeVolumeChanges(): Flow<Unit> = callbackFlow {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                trySend(Unit)
            }
        }
        context.contentResolver.registerContentObserver(
            Settings.System.CONTENT_URI,
            true,
            observer
        )
        trySend(Unit) // Initial emission
        awaitClose {
            context.contentResolver.unregisterContentObserver(observer)
        }
    }

    fun isBluetoothAudioConnected(): Boolean {
        return try {
            val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
            val adapter = bluetoothManager?.adapter ?: return false
            val devices = audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
            devices.any {
                it.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP ||
                it.type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO
            }
        } catch (e: SecurityException) {
            false
        }
    }

    fun observeBluetoothConnection(): Flow<Boolean> = callbackFlow {
        val callback = object : AudioDeviceCallback() {
            override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>) {
                trySend(isBluetoothAudioConnected())
            }
            override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>) {
                trySend(isBluetoothAudioConnected())
            }
        }
        audioManager.registerAudioDeviceCallback(callback, Handler(Looper.getMainLooper()))
        trySend(isBluetoothAudioConnected())
        awaitClose {
            audioManager.unregisterAudioDeviceCallback(callback)
        }
    }.distinctUntilChanged()
}
