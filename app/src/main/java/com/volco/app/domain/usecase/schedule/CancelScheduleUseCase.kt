package com.volco.app.domain.usecase.schedule

import com.volco.app.domain.repository.ScheduleRepository
import javax.inject.Inject

class CancelScheduleUseCase @Inject constructor(
    private val scheduleRepository: ScheduleRepository
) {
    suspend operator fun invoke(scheduleId: Long) {
        scheduleRepository.deleteSchedule(scheduleId)
    }
}
