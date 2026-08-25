package com.volco.app.domain.repository

import com.volco.app.domain.model.Schedule
import kotlinx.coroutines.flow.Flow

interface ScheduleRepository {
    fun observeAllSchedules(): Flow<List<Schedule>>
    suspend fun getScheduleById(id: Long): Schedule?
    suspend fun insertSchedule(schedule: Schedule): Long
    suspend fun updateSchedule(schedule: Schedule)
    suspend fun deleteSchedule(id: Long)
    suspend fun getEnabledSchedules(): List<Schedule>
}
