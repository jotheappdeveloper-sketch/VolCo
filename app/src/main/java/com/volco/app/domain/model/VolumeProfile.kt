package com.volco.app.domain.model

import com.volco.app.core.constants.AudioStreamType

data class VolumeProfile(
    val id: Long = 0,
    val name: String,
    val volumes: Map<AudioStreamType, Int>,
    val isActive: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
