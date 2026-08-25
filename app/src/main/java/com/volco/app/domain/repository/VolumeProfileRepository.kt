package com.volco.app.domain.repository

import com.volco.app.domain.model.VolumeProfile
import kotlinx.coroutines.flow.Flow

interface VolumeProfileRepository {
    fun observeAllProfiles(): Flow<List<VolumeProfile>>
    suspend fun getProfileById(id: Long): VolumeProfile?
    suspend fun insertProfile(profile: VolumeProfile): Long
    suspend fun updateProfile(profile: VolumeProfile)
    suspend fun deleteProfile(id: Long)
    suspend fun setActiveProfile(id: Long)
    suspend fun clearActiveProfile()
}
