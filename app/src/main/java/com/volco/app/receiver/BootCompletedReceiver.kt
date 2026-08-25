package com.volco.app.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.volco.app.data.local.datastore.SettingsDataStore
import com.volco.app.service.BatteryMonitorService
import com.volco.app.service.VolumeControlService
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class BootCompletedReceiver : BroadcastReceiver() {

    @Inject
    lateinit var settingsDataStore: SettingsDataStore

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val isVolumeLockEnabled = settingsDataStore.volumeLockEnabled.first()
                    if (isVolumeLockEnabled) {
                        VolumeControlService.start(context)
                    }

                    val isBatteryMonitorEnabled = settingsDataStore.batteryMonitorEnabled.first()
                    if (isBatteryMonitorEnabled) {
                        BatteryMonitorService.start(context)
                    }
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
