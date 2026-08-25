package com.volco.app.domain.repository

import com.volco.app.core.constants.AudioStreamType
import com.volco.app.domain.model.VolumeState
import kotlinx.coroutines.flow.Flow

interface AudioRepository {
    fun observeAllVolumes(): Flow<List<VolumeState>>
    fun getVolumeState(streamType: AudioStreamType): VolumeState
    fun getAllVolumeStates(): List<VolumeState>
    fun setVolume(streamType: AudioStreamType, volume: Int)
    fun getMaxVolume(streamType: AudioStreamType): Int
    fun isBluetoothConnected(): Boolean
    fun observeBluetoothConnection(): Flow<Boolean>
}
