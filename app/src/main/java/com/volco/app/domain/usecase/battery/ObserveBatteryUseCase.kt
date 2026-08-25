package com.volco.app.domain.usecase.battery

import com.volco.app.domain.model.BatteryState
import com.volco.app.domain.repository.BatteryRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveBatteryUseCase @Inject constructor(
    private val batteryRepository: BatteryRepository
) {
    operator fun invoke(): Flow<BatteryState> =
        batteryRepository.observeBatteryState()
}
