package com.volco.app.core.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import com.volco.app.MainActivity
import com.volco.app.R
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationHelper @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        const val CHANNEL_VOLUME_LOCK = "volco_volume_lock"
        const val CHANNEL_BATTERY_MONITOR = "volco_battery_monitor"
        const val CHANNEL_BATTERY_ALERT = "volco_battery_alert"
        const val CHANNEL_BATTERY_LOW = "volco_battery_low"
        const val CHANNEL_SCHEDULE = "volco_schedule"

        const val NOTIFICATION_ID_VOLUME_LOCK = 1001
        const val NOTIFICATION_ID_BATTERY_MONITOR = 1002
        const val NOTIFICATION_ID_BATTERY_FULL = 1003
        const val NOTIFICATION_ID_BATTERY_LOW = 1004
        const val NOTIFICATION_ID_SCHEDULE = 1005
    }

    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    fun createNotificationChannels() {
        val channels = listOf(
            NotificationChannel(
                CHANNEL_VOLUME_LOCK,
                "Volume Lock Service",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Ongoing notification when volume lock is active"
                setShowBadge(false)
            },
            NotificationChannel(
                CHANNEL_BATTERY_MONITOR,
                "Battery Monitor Service",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Ongoing notification when battery monitoring is active"
                setShowBadge(false)
            },
            NotificationChannel(
                CHANNEL_BATTERY_ALERT,
                "Battery Full Alert",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alert when battery reaches 100%"
                enableVibration(true)
                val alarmSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                setSound(
                    alarmSound,
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
            },
            NotificationChannel(
                CHANNEL_BATTERY_LOW,
                "Low Battery Warning",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "TTS warning when battery is low"
                enableVibration(true)
            },
            NotificationChannel(
                CHANNEL_SCHEDULE,
                "Schedule Notifications",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notifications for volume schedule changes"
            }
        )
        channels.forEach { notificationManager.createNotificationChannel(it) }
    }

    private fun getMainActivityPendingIntent(): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun buildVolumeLockNotification(): android.app.Notification {
        return NotificationCompat.Builder(context, CHANNEL_VOLUME_LOCK)
            .setSmallIcon(R.drawable.ic_volume_lock)
            .setContentTitle("VolCo Volume Lock")
            .setContentText("Volume levels are locked")
            .setOngoing(true)
            .setContentIntent(getMainActivityPendingIntent())
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .build()
    }

    fun buildBatteryMonitorNotification(): android.app.Notification {
        return NotificationCompat.Builder(context, CHANNEL_BATTERY_MONITOR)
            .setSmallIcon(R.drawable.ic_battery_monitor)
            .setContentTitle("VolCo Battery Monitor")
            .setContentText("Monitoring battery charge level")
            .setOngoing(true)
            .setContentIntent(getMainActivityPendingIntent())
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .build()
    }

    fun showBatteryFullNotification() {
        val fullScreenIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val fullScreenPendingIntent = PendingIntent.getActivity(
            context, 0, fullScreenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_BATTERY_ALERT)
            .setSmallIcon(R.drawable.ic_battery_full)
            .setContentTitle("Battery Fully Charged!")
            .setContentText("Your battery is at 100%. Unplug your charger to preserve battery health.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setContentIntent(getMainActivityPendingIntent())
            .setFullScreenIntent(fullScreenPendingIntent, true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .build()
        notificationManager.notify(NOTIFICATION_ID_BATTERY_FULL, notification)
    }

    fun showBatteryLowNotification(level: Int) {
        val notification = NotificationCompat.Builder(context, CHANNEL_BATTERY_LOW)
            .setSmallIcon(R.drawable.ic_battery_low)
            .setContentTitle("Low Battery Warning")
            .setContentText("Battery is at $level%. Please charge your phone.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_RECOMMENDATION)
            .setAutoCancel(true)
            .setContentIntent(getMainActivityPendingIntent())
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .build()
        notificationManager.notify(NOTIFICATION_ID_BATTERY_LOW, notification)
    }

    fun showScheduleNotification(title: String, message: String) {
        val notification = NotificationCompat.Builder(context, CHANNEL_SCHEDULE)
            .setSmallIcon(R.drawable.ic_schedule)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(getMainActivityPendingIntent())
            .build()
        notificationManager.notify(NOTIFICATION_ID_SCHEDULE, notification)
    }
}
