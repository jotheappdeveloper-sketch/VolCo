package com.volco.app.domain.model

import com.volco.app.core.constants.AudioStreamType

data class VolumeState(
    val streamType: AudioStreamType,
    val currentVolume: Int,
    val maxVolume: Int,
    val minVolume: Int = 0,
    val isLocked: Boolean = false,
    val lockedAtLevel: Int? = null
)
