package com.volco.app.domain.usecase.schedule

import com.volco.app.domain.model.Schedule
import com.volco.app.domain.repository.ScheduleRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetSchedulesUseCase @Inject constructor(
    private val scheduleRepository: ScheduleRepository
) {
    operator fun invoke(): Flow<List<Schedule>> =
        scheduleRepository.observeAllSchedules()

    suspend fun getEnabled(): List<Schedule> =
        scheduleRepository.getEnabledSchedules()
}
