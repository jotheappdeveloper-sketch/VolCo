package com.volco.app.domain.usecase.schedule

import com.volco.app.domain.model.Schedule
import com.volco.app.domain.repository.ScheduleRepository
import javax.inject.Inject

class CreateScheduleUseCase @Inject constructor(
    private val scheduleRepository: ScheduleRepository
) {
    suspend operator fun invoke(schedule: Schedule): Long =
        scheduleRepository.insertSchedule(schedule)
}
