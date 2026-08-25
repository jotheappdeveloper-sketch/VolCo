package com.volco.app.domain.usecase.profile

import com.volco.app.domain.model.VolumeProfile
import com.volco.app.domain.repository.VolumeProfileRepository
import javax.inject.Inject

class SaveProfileUseCase @Inject constructor(
    private val volumeProfileRepository: VolumeProfileRepository
) {
    suspend operator fun invoke(profile: VolumeProfile): Long =
        volumeProfileRepository.insertProfile(profile)
}
