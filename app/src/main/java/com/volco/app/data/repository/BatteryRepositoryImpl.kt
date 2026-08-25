package com.volco.app.data.repository

import com.volco.app.data.source.BatteryDataSource
import com.volco.app.domain.model.BatteryState
import com.volco.app.domain.repository.BatteryRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BatteryRepositoryImpl @Inject constructor(
    private val batteryDataSource: BatteryDataSource
) : BatteryRepository {

    override fun observeBatteryState(): Flow<BatteryState> =
        batteryDataSource.observeBatteryState()

    override fun getCurrentBatteryState(): BatteryState =
        batteryDataSource.getCurrentBatteryState()
}
