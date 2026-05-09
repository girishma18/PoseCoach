package com.posecoach.data

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

/**
 * Background WorkManager worker that incrementally fetches 5 new Pexels poses
 * on each scheduled run (every 6 hours).
 *
 * Scheduled by [com.posecoach.PoseCoachApp] via WorkManager.
 * Uses Hilt for dependency injection via @HiltWorker.
 */
@HiltWorker
class PoseIngestWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val fetcher: PexelsPoseFetcher
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val count = inputData.getInt(KEY_COUNT, 5)
            fetcher.fetchIncremental(count)
            Result.success()
        } catch (e: Exception) {
            e.printStackTrace()
            // Retry up to 3 times before giving up
            if (runAttemptCount < 3) Result.retry() else Result.failure()
        }
    }

    companion object {
        const val WORK_NAME = "pose_incremental_ingest"
        const val KEY_COUNT = "count"
    }
}
