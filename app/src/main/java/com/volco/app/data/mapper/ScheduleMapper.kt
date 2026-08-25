package com.volco.app.data.mapper

import com.volco.app.data.local.entity.ScheduleEntity
import com.volco.app.domain.model.Schedule
import java.time.DayOfWeek
import java.time.LocalTime

fun ScheduleEntity.toDomain(): Schedule = Schedule(
    id = id,
    profileId = profileId,
    startTime = LocalTime.of(startTimeMinutes / 60, startTimeMinutes % 60),
    endTime = LocalTime.of(endTimeMinutes / 60, endTimeMinutes % 60),
    daysOfWeek = bitmaskToDays(daysOfWeekBitmask),
    isEnabled = isEnabled,
    restoreToProfileId = restoreProfileId
)

fun Schedule.toEntity(): ScheduleEntity = ScheduleEntity(
    id = id,
    profileId = profileId,
    startTimeMinutes = startTime.hour * 60 + startTime.minute,
    endTimeMinutes = endTime.hour * 60 + endTime.minute,
    daysOfWeekBitmask = daysToBitmask(daysOfWeek),
    isEnabled = isEnabled,
    restoreProfileId = restoreToProfileId
)

private fun daysToBitmask(days: Set<DayOfWeek>): Int {
    var bitmask = 0
    days.forEach { day ->
        bitmask = bitmask or (1 shl (day.value - 1))
    }
    return bitmask
}

private fun bitmaskToDays(bitmask: Int): Set<DayOfWeek> {
    return DayOfWeek.entries.filter { day ->
        (bitmask and (1 shl (day.value - 1))) != 0
    }.toSet()
}
