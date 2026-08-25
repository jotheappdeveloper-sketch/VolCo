package com.volco.app.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.volco.app.domain.usecase.volume.RestoreVolumesUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class VolumeRestoreWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val restoreVolumesUseCase: RestoreVolumesUseCase
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            restoreVolumesUseCase()
            Result.success()
        } catch (e: Exception) {
            Result.failure()
        }
    }
}
