package com.volco.app.data.repository

import com.volco.app.data.local.dao.VolumeProfileDao
import com.volco.app.data.mapper.toDomain
import com.volco.app.data.mapper.toEntity
import com.volco.app.domain.model.VolumeProfile
import com.volco.app.domain.repository.VolumeProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VolumeProfileRepositoryImpl @Inject constructor(
    private val volumeProfileDao: VolumeProfileDao
) : VolumeProfileRepository {

    override fun observeAllProfiles(): Flow<List<VolumeProfile>> =
        volumeProfileDao.observeAll().map { entities ->
            entities.map { it.toDomain() }
        }

    override suspend fun getProfileById(id: Long): VolumeProfile? =
        volumeProfileDao.getById(id)?.toDomain()

    override suspend fun insertProfile(profile: VolumeProfile): Long =
        volumeProfileDao.insert(profile.toEntity())

    override suspend fun updateProfile(profile: VolumeProfile) =
        volumeProfileDao.update(profile.toEntity())

    override suspend fun deleteProfile(id: Long) =
        volumeProfileDao.deleteById(id)

    override suspend fun setActiveProfile(id: Long) {
        volumeProfileDao.clearAllActive()
        volumeProfileDao.setActive(id)
    }

    override suspend fun clearActiveProfile() =
        volumeProfileDao.clearAllActive()
}
