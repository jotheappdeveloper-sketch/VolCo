package com.volco.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "schedules")
data class ScheduleEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val profileId: Long,
    val startTimeMinutes: Int,
    val endTimeMinutes: Int,
    val daysOfWeekBitmask: Int,
    val isEnabled: Boolean = true,
    val restoreProfileId: Long? = null
)
