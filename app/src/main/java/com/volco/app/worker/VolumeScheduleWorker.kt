package com.volco.app.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.volco.app.core.constants.AudioStreamType
import com.volco.app.domain.usecase.volume.LockVolumeUseCase
import com.volco.app.domain.usecase.volume.SetVolumeUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class VolumeScheduleWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val lockVolumeUseCase: LockVolumeUseCase,
    private val setVolumeUseCase: SetVolumeUseCase
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val streamTypeName = inputData.getString(KEY_STREAM_TYPE) ?: return Result.failure()
        val actionType = inputData.getString(KEY_ACTION_TYPE) ?: return Result.failure()
        val targetVolume = inputData.getInt(KEY_TARGET_VOLUME, -1)

        val streamType = try {
            AudioStreamType.valueOf(streamTypeName)
        } catch (e: IllegalArgumentException) {
            return Result.failure()
        }

        when (actionType) {
            ACTION_LOCK -> {
                if (targetVolume != -1) {
                    lockVolumeUseCase(streamType, targetVolume)
                }
            }
            ACTION_UNLOCK_AND_SET -> {
                lockVolumeUseCase.unlock(streamType)
                if (targetVolume != -1) {
                    setVolumeUseCase(streamType, targetVolume)
                }
            }
            else -> return Result.failure()
        }

        return Result.success()
    }

    companion object {
        const val KEY_STREAM_TYPE = "stream_type"
        const val KEY_ACTION_TYPE = "action_type"
        const val KEY_TARGET_VOLUME = "target_volume"

        const val ACTION_LOCK = "action_lock"
        const val ACTION_UNLOCK_AND_SET = "action_unlock_and_set"
    }
}
