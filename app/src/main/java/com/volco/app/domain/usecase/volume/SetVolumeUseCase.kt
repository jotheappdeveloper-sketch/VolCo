package com.volco.app.domain.usecase.volume

import com.volco.app.core.constants.AudioStreamType
import com.volco.app.domain.repository.AudioRepository
import javax.inject.Inject

class SetVolumeUseCase @Inject constructor(
    private val audioRepository: AudioRepository
) {
    operator fun invoke(streamType: AudioStreamType, volume: Int) {
        val maxVolume = audioRepository.getMaxVolume(streamType)
        val clampedVolume = volume.coerceIn(0, maxVolume)
        audioRepository.setVolume(streamType, clampedVolume)
    }
}
