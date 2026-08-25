package com.volco.app.domain.usecase.profile

import com.volco.app.domain.repository.AudioRepository
import com.volco.app.domain.repository.VolumeProfileRepository
import javax.inject.Inject

class ApplyProfileUseCase @Inject constructor(
    private val audioRepository: AudioRepository,
    private val volumeProfileRepository: VolumeProfileRepository
) {
    suspend operator fun invoke(profileId: Long) {
        val profile = volumeProfileRepository.getProfileById(profileId) ?: return
        profile.volumes.forEach { (streamType, level) ->
            audioRepository.setVolume(streamType, level)
        }
        volumeProfileRepository.setActiveProfile(profileId)
    }
}
