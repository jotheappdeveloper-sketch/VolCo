package com.volco.app.domain.usecase.volume

import android.content.Context
import com.volco.app.core.constants.AudioStreamType
import com.volco.app.data.local.datastore.SettingsDataStore
import com.volco.app.service.VolumeControlService
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class LockVolumeUseCase @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settingsDataStore: SettingsDataStore
) {
    suspend operator fun invoke(streamType: AudioStreamType, level: Int) {
        settingsDataStore.lockVolume(streamType, level)
        settingsDataStore.setVolumeLockEnabled(true)
        VolumeControlService.start(context)
    }

    suspend fun unlock(streamType: AudioStreamType) {
        settingsDataStore.unlockVolume(streamType)
        val lockedVolumes = settingsDataStore.getLockedVolumes().first()
        if (lockedVolumes.isEmpty()) {
            settingsDataStore.setVolumeLockEnabled(false)
            VolumeControlService.stop(context)
        }
    }
}
