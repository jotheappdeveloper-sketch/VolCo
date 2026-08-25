package com.volco.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.volco.app.data.local.entity.VolumeProfileEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface VolumeProfileDao {

    @Query("SELECT * FROM volume_profiles ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<VolumeProfileEntity>>

    @Query("SELECT * FROM volume_profiles WHERE id = :id")
    suspend fun getById(id: Long): VolumeProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(profile: VolumeProfileEntity): Long

    @Update
    suspend fun update(profile: VolumeProfileEntity)

    @Query("DELETE FROM volume_profiles WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("UPDATE volume_profiles SET isActive = 0")
    suspend fun clearAllActive()

    @Query("UPDATE volume_profiles SET isActive = 1 WHERE id = :id")
    suspend fun setActive(id: Long)
}
