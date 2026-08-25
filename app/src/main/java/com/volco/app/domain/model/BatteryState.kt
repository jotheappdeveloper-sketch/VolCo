package com.volco.app.domain.model

enum class ChargePlug {
    USB, AC, WIRELESS, NONE
}

enum class BatteryStatus {
    CHARGING, FULL, DISCHARGING, NOT_CHARGING, UNKNOWN
}

data class BatteryState(
    val level: Int = 0,
    val isCharging: Boolean = false,
    val chargePlug: ChargePlug = ChargePlug.NONE,
    val status: BatteryStatus = BatteryStatus.UNKNOWN
)
