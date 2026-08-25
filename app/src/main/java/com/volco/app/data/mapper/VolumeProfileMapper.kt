package com.volco.app.data.mapper

import com.volco.app.core.constants.AudioStreamType
import com.volco.app.data.local.entity.VolumeProfileEntity
import com.volco.app.domain.model.VolumeProfile

fun VolumeProfileEntity.toDomain(): VolumeProfile = VolumeProfile(
    id = id,
    name = name,
    volumes = mapOf(
        AudioStreamType.MEDIA to mediaVolume,
        AudioStreamType.RING to ringVolume,
        AudioStreamType.NOTIFICATION to notificationVolume,
        AudioStreamType.ALARM to alarmVolume,
        AudioStreamType.VOICE_CALL to callVolume,
        AudioStreamType.SYSTEM to systemVolume
    ),
    isActive = isActive,
    createdAt = createdAt
)

fun VolumeProfile.toEntity(): VolumeProfileEntity = VolumeProfileEntity(
    id = id,
    name = name,
    mediaVolume = volumes[AudioStreamType.MEDIA] ?: 0,
    ringVolume = volumes[AudioStreamType.RING] ?: 0,
    notificationVolume = volumes[AudioStreamType.NOTIFICATION] ?: 0,
    alarmVolume = volumes[AudioStreamType.ALARM] ?: 0,
    callVolume = volumes[AudioStreamType.VOICE_CALL] ?: 0,
    systemVolume = volumes[AudioStreamType.SYSTEM] ?: 0,
    isActive = isActive,
    createdAt = createdAt
)
