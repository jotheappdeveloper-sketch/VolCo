package com.volco.app.domain.usecase.profile

import com.volco.app.domain.repository.VolumeProfileRepository
import javax.inject.Inject

class DeleteProfileUseCase @Inject constructor(
    private val volumeProfileRepository: VolumeProfileRepository
) {
    suspend operator fun invoke(profileId: Long) {
        volumeProfileRepository.deleteProfile(profileId)
    }
}
