package com.volco.app.domain.usecase.schedule

import android.content.Context
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.volco.app.core.constants.AudioStreamType
import com.volco.app.worker.VolumeScheduleWorker
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Duration
import java.time.LocalTime
import java.util.concurrent.TimeUnit
import javax.inject.Inject

class ScheduleStreamLockUseCase @Inject constructor(
    @ApplicationContext private val context: Context
) {
    operator fun invoke(
        streamType: AudioStreamType,
        startTime: LocalTime,
        endTime: LocalTime,
        lockVolume: Int,
        endVolume: Int
    ) {
        val workManager = WorkManager.getInstance(context)
        
        val now = LocalTime.now()
        
        val startDelayMinutes = calculateDelayMinutes(now, startTime)
        val endDelayMinutes = calculateDelayMinutes(now, endTime)
        
        val startData = Data.Builder()
            .putString(VolumeScheduleWorker.KEY_STREAM_TYPE, streamType.name)
            .putString(VolumeScheduleWorker.KEY_ACTION_TYPE, VolumeScheduleWorker.ACTION_LOCK)
            .putInt(VolumeScheduleWorker.KEY_TARGET_VOLUME, lockVolume)
            .build()
            
        val endData = Data.Builder()
            .putString(VolumeScheduleWorker.KEY_STREAM_TYPE, streamType.name)
            .putString(VolumeScheduleWorker.KEY_ACTION_TYPE, VolumeScheduleWorker.ACTION_UNLOCK_AND_SET)
            .putInt(VolumeScheduleWorker.KEY_TARGET_VOLUME, endVolume)
            .build()
            
        val startRequest = OneTimeWorkRequestBuilder<VolumeScheduleWorker>()
            .setInitialDelay(startDelayMinutes, TimeUnit.MINUTES)
            .setInputData(startData)
            .build()
            
        val endRequest = OneTimeWorkRequestBuilder<VolumeScheduleWorker>()
            .setInitialDelay(endDelayMinutes, TimeUnit.MINUTES)
            .setInputData(endData)
            .build()
            
        // Use unique work names to replace existing schedules for the same stream
        workManager.enqueueUniqueWork(
            "lock_${streamType.name}",
            ExistingWorkPolicy.REPLACE,
            startRequest
        )
        
        workManager.enqueueUniqueWork(
            "unlock_${streamType.name}",
            ExistingWorkPolicy.REPLACE,
            endRequest
        )
    }
    
    private fun calculateDelayMinutes(now: LocalTime, target: LocalTime): Long {
        var delay = Duration.between(now, target).toMinutes()
        if (delay < 0) {
            delay += 24 * 60 // Next day
        }
        return delay
    }
}
