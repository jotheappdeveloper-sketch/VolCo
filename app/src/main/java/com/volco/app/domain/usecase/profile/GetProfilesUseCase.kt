package com.volco.app.domain.usecase.profile

import com.volco.app.domain.model.VolumeProfile
import com.volco.app.domain.repository.VolumeProfileRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetProfilesUseCase @Inject constructor(
    private val volumeProfileRepository: VolumeProfileRepository
) {
    operator fun invoke(): Flow<List<VolumeProfile>> =
        volumeProfileRepository.observeAllProfiles()

    suspend fun getById(id: Long): VolumeProfile? =
        volumeProfileRepository.getProfileById(id)
}
