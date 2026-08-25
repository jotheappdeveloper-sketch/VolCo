package com.volco.app.domain.model

import java.time.DayOfWeek
import java.time.LocalTime

data class Schedule(
    val id: Long = 0,
    val profileId: Long,
    val profileName: String = "",
    val startTime: LocalTime,
    val endTime: LocalTime,
    val daysOfWeek: Set<DayOfWeek> = DayOfWeek.entries.toSet(),
    val isEnabled: Boolean = true,
    val restoreToProfileId: Long? = null
)
