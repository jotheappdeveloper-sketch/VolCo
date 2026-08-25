package com.volco.app.worker

import android.content.Context
import android.media.AudioManager
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.volco.app.core.constants.AudioStreamType
import com.volco.app.core.util.NotificationHelper
import com.volco.app.data.local.dao.VolumeProfileDao
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class VolumeApplyWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val audioManager: AudioManager,
    private val volumeProfileDao: VolumeProfileDao,
    private val notificationHelper: NotificationHelper
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val profileId = inputData.getLong(KEY_PROFILE_ID, -1L)
        if (profileId == -1L) return Result.failure()

        val profile = volumeProfileDao.getById(profileId) ?: return Result.failure()

        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, profile.mediaVolume, 0)
        audioManager.setStreamVolume(AudioManager.STREAM_RING, profile.ringVolume, 0)
        audioManager.setStreamVolume(AudioManager.STREAM_NOTIFICATION, profile.notificationVolume, 0)
        audioManager.setStreamVolume(AudioManager.STREAM_ALARM, profile.alarmVolume, 0)
        audioManager.setStreamVolume(AudioManager.STREAM_VOICE_CALL, profile.callVolume, 0)
        audioManager.setStreamVolume(AudioManager.STREAM_SYSTEM, profile.systemVolume, 0)

        notificationHelper.showScheduleNotification(
            "Volume Profile Applied",
            "\"${profile.name}\" is now active"
        )

        return Result.success()
    }

    companion object {
        const val KEY_PROFILE_ID = "profile_id"
    }
}
