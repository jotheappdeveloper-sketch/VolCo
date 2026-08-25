package com.volco.app.service

import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.os.BatteryManager
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.ServiceCompat
import com.volco.app.core.util.NotificationHelper
import com.volco.app.core.util.TtsManager
import com.volco.app.data.local.datastore.SettingsDataStore
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class BatteryMonitorService : Service() {

    @Inject lateinit var notificationHelper: NotificationHelper
    @Inject lateinit var ttsManager: TtsManager
    @Inject lateinit var settingsDataStore: SettingsDataStore

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var batteryReceiver: BroadcastReceiver? = null
    private var hasAlertedFullCharge = false
    private var hasAlertedLowBattery = false
    private var lastChargingState: Boolean? = null

    override fun onCreate() {
        super.onCreate()
        notificationHelper.createNotificationChannels()
        startForegroundService()
        startBatteryMonitoring()
    }

    private fun startForegroundService() {
        val notification = notificationHelper.buildBatteryMonitorNotification()
        ServiceCompat.startForeground(
            this,
            NotificationHelper.NOTIFICATION_ID_BATTERY_MONITOR,
            notification,
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
        )
    }

    private fun startBatteryMonitoring() {
        batteryReceiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context, intent: Intent) {
                val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
                val percentage = if (level >= 0 && scale > 0) (level * 100) / scale else 0

                val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
                val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                        status == BatteryManager.BATTERY_STATUS_FULL
                val isFull = status == BatteryManager.BATTERY_STATUS_FULL

                // Reset alert flags when charging state changes
                val previous = lastChargingState
                if (previous != isCharging) {
                    lastChargingState = isCharging
                    if (isCharging) {
                        hasAlertedLowBattery = false
                    } else {
                        hasAlertedFullCharge = false
                    }
                }

                serviceScope.launch {
                    handleBatteryUpdate(percentage, isCharging, isFull)
                }
            }
        }
        registerReceiver(batteryReceiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    }

    private fun acquireWakeLock() {
        try {
            val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
            val wakeLock = powerManager.newWakeLock(
                PowerManager.PARTIAL_WAKE_LOCK,
                "VolCo:BatteryAlert"
            )
            wakeLock.setReferenceCounted(false)
            wakeLock.acquire(20 * 1000L) // Keep CPU awake for 20 seconds
        } catch (e: Exception) {
            // Ignore wake lock errors
        }
    }

    private suspend fun handleBatteryUpdate(percentage: Int, isCharging: Boolean, isFull: Boolean) {
        // Full charge alert - trigger when battery full AND still charging
        val fullAlarmEnabled = settingsDataStore.batteryFullAlarmEnabled.first()
        if (fullAlarmEnabled && (isFull || (isCharging && percentage >= 100)) && !hasAlertedFullCharge) {
            hasAlertedFullCharge = true
            acquireWakeLock()
            ttsManager.speak("Battery is fully charged. Please unplug your charger.")
            notificationHelper.showBatteryFullNotification()
        }

        // Low battery TTS alert - trigger when not charging AND below threshold
        val lowTtsEnabled = settingsDataStore.batteryLowTtsEnabled.first()
        val threshold = settingsDataStore.batteryLowThreshold.first()
        if (lowTtsEnabled && !isCharging && percentage <= threshold && !hasAlertedLowBattery) {
            hasAlertedLowBattery = true
            acquireWakeLock()
            ttsManager.speak("Please charge your phone. Battery is at $percentage percent.")
            notificationHelper.showBatteryLowNotification(percentage)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        batteryReceiver?.let { unregisterReceiver(it) }
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        fun start(context: Context) {
            context.startForegroundService(Intent(context, BatteryMonitorService::class.java))
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, BatteryMonitorService::class.java))
        }
    }
}
