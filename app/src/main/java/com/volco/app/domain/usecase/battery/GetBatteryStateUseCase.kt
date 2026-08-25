package com.volco.app.domain.usecase.battery

import com.volco.app.domain.model.BatteryState
import com.volco.app.domain.repository.BatteryRepository
import javax.inject.Inject

class GetBatteryStateUseCase @Inject constructor(
    private val batteryRepository: BatteryRepository
) {
    operator fun invoke(): BatteryState =
        batteryRepository.getCurrentBatteryState()
}
