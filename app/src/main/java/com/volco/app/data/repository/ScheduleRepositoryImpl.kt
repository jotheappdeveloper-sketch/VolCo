package com.volco.app.data.repository

import com.volco.app.data.local.dao.ScheduleDao
import com.volco.app.data.mapper.toDomain
import com.volco.app.data.mapper.toEntity
import com.volco.app.domain.model.Schedule
import com.volco.app.domain.repository.ScheduleRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ScheduleRepositoryImpl @Inject constructor(
    private val scheduleDao: ScheduleDao
) : ScheduleRepository {

    override fun observeAllSchedules(): Flow<List<Schedule>> =
        scheduleDao.observeAll().map { entities ->
            entities.map { it.toDomain() }
        }

    override suspend fun getScheduleById(id: Long): Schedule? =
        scheduleDao.getById(id)?.toDomain()

    override suspend fun insertSchedule(schedule: Schedule): Long =
        scheduleDao.insert(schedule.toEntity())

    override suspend fun updateSchedule(schedule: Schedule) =
        scheduleDao.update(schedule.toEntity())

    override suspend fun deleteSchedule(id: Long) =
        scheduleDao.deleteById(id)

    override suspend fun getEnabledSchedules(): List<Schedule> =
        scheduleDao.getEnabled().map { it.toDomain() }
}
