package com.volco.app.domain.usecase.volume

import com.volco.app.core.constants.AudioStreamType
import com.volco.app.domain.repository.AudioRepository
import com.volco.app.domain.repository.VolumeProfileRepository
import javax.inject.Inject

class RestoreVolumesUseCase @Inject constructor(
    private val audioRepository: AudioRepository,
    private val volumeProfileRepository: VolumeProfileRepository
) {
    suspend operator fun invoke(profileId: Long? = null) {
        if (profileId != null) {
            val profile = volumeProfileRepository.getProfileById(profileId)
            profile?.volumes?.forEach { (streamType, level) ->
                audioRepository.setVolume(streamType, level)
            }
        } else {
            // Restore to max volume for all streams
            AudioStreamType.standardStreams.forEach { streamType ->
                val maxVolume = audioRepository.getMaxVolume(streamType)
                audioRepository.setVolume(streamType, maxVolume)
            }
        }
    }
}
