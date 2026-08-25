package com.volco.app.data.repository

import com.volco.app.core.constants.AudioStreamType
import com.volco.app.data.source.AudioDataSource
import com.volco.app.data.local.datastore.SettingsDataStore
import com.volco.app.domain.model.VolumeState
import com.volco.app.domain.repository.AudioRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AudioRepositoryImpl @Inject constructor(
    private val audioDataSource: AudioDataSource,
    private val settingsDataStore: SettingsDataStore
) : AudioRepository {

    override fun observeAllVolumes(): Flow<List<VolumeState>> =
        combine(
            audioDataSource.observeVolumeChanges(),
            settingsDataStore.getLockedVolumes()
        ) { _, lockedVolumes ->
            buildVolumeStates(lockedVolumes)
        }

    override fun getVolumeState(streamType: AudioStreamType): VolumeState {
        return VolumeState(
            streamType = streamType,
            currentVolume = audioDataSource.getStreamVolume(streamType),
            maxVolume = audioDataSource.getStreamMaxVolume(streamType),
            minVolume = audioDataSource.getStreamMinVolume(streamType)
        )
    }

    override fun getAllVolumeStates(): List<VolumeState> {
        return AudioStreamType.standardStreams.map { getVolumeState(it) }
    }

    override fun setVolume(streamType: AudioStreamType, volume: Int) {
        audioDataSource.setStreamVolume(streamType, volume)
    }

    override fun getMaxVolume(streamType: AudioStreamType): Int =
        audioDataSource.getStreamMaxVolume(streamType)

    override fun isBluetoothConnected(): Boolean =
        audioDataSource.isBluetoothAudioConnected()

    override fun observeBluetoothConnection(): Flow<Boolean> =
        audioDataSource.observeBluetoothConnection()

    private fun buildVolumeStates(lockedVolumes: Map<String, Int>): List<VolumeState> {
        return AudioStreamType.standardStreams.map { streamType ->
            val lockedLevel = lockedVolumes[streamType.name]
            VolumeState(
                streamType = streamType,
                currentVolume = audioDataSource.getStreamVolume(streamType),
                maxVolume = audioDataSource.getStreamMaxVolume(streamType),
                minVolume = audioDataSource.getStreamMinVolume(streamType),
                isLocked = lockedLevel != null,
                lockedAtLevel = lockedLevel
            )
        }
    }
}
