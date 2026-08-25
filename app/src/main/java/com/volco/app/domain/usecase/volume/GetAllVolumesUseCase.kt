package com.volco.app.domain.usecase.volume

import com.volco.app.domain.model.VolumeState
import com.volco.app.domain.repository.AudioRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetAllVolumesUseCase @Inject constructor(
    private val audioRepository: AudioRepository
) {
    operator fun invoke(): Flow<List<VolumeState>> =
        audioRepository.observeAllVolumes()

    fun getSnapshot(): List<VolumeState> =
        audioRepository.getAllVolumeStates()
}
