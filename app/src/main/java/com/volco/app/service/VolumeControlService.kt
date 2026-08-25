package com.volco.app.service

import android.app.Service
import android.content.Context
import android.content.Intent
import android.database.ContentObserver
import android.media.AudioManager
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.provider.Settings
import androidx.core.app.ServiceCompat
import android.content.pm.ServiceInfo
import com.volco.app.core.constants.AudioStreamType
import com.volco.app.core.util.NotificationHelper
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
class VolumeControlService : Service() {

    @Inject lateinit var audioManager: AudioManager
    @Inject lateinit var notificationHelper: NotificationHelper
    @Inject lateinit var settingsDataStore: SettingsDataStore

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var volumeReceiver: android.content.BroadcastReceiver? = null

    override fun onCreate() {
        super.onCreate()
        notificationHelper.createNotificationChannels()
        startForegroundService()
        startVolumeMonitoring()
    }

    private fun startForegroundService() {
        val notification = notificationHelper.buildVolumeLockNotification()
        ServiceCompat.startForeground(
            this,
            NotificationHelper.NOTIFICATION_ID_VOLUME_LOCK,
            notification,
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
        )
    }

    private fun startVolumeMonitoring() {
        volumeReceiver = object : android.content.BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                if (intent?.action == "android.media.VOLUME_CHANGED_ACTION") {
                    serviceScope.launch {
                        enforceLockedVolumes()
                    }
                }
            }
        }
        val filter = android.content.IntentFilter("android.media.VOLUME_CHANGED_ACTION")
        registerReceiver(volumeReceiver, filter)
    }

    private suspend fun enforceLockedVolumes() {
        val lockedVolumes = settingsDataStore.getLockedVolumes().first()
        lockedVolumes.forEach { (streamName, level) ->
            val streamType = try {
                AudioStreamType.valueOf(streamName)
            } catch (e: IllegalArgumentException) {
                return@forEach
            }
            val currentVolume = audioManager.getStreamVolume(streamType.streamInt)
            if (currentVolume != level) {
                audioManager.setStreamVolume(streamType.streamInt, level, 0)
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        volumeReceiver?.let { unregisterReceiver(it) }
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        fun start(context: Context) {
            val intent = Intent(context, VolumeControlService::class.java)
            context.startForegroundService(intent)
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, VolumeControlService::class.java))
        }
    }
}
