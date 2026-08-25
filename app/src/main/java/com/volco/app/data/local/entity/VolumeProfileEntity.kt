package com.volco.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "volume_profiles")
data class VolumeProfileEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val mediaVolume: Int,
    val ringVolume: Int,
    val notificationVolume: Int,
    val alarmVolume: Int,
    val callVolume: Int,
    val systemVolume: Int,
    val isActive: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
