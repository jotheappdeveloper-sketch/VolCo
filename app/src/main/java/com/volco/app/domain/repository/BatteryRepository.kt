package com.volco.app.domain.repository

import com.volco.app.domain.model.BatteryState
import kotlinx.coroutines.flow.Flow

interface BatteryRepository {
    fun observeBatteryState(): Flow<BatteryState>
    fun getCurrentBatteryState(): BatteryState
}
