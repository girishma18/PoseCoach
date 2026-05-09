package com.posecoach

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.posecoach.data.PoseIngestWorker
import dagger.hilt.android.HiltAndroidApp
import java.util.concurrent.TimeUnit
import javax.inject.Inject

/**
 * Hilt entry point for the application.
 *
 * Also implements [Configuration.Provider] so WorkManager uses [HiltWorkerFactory]
 * for dependency injection in workers (required for @HiltWorker).
 */
@HiltAndroidApp
class PoseCoachApp : Application(), Configuration.Provider {

    @Inject lateinit var workerFactory: HiltWorkerFactory

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        scheduleIncrementalIngest()
    }

    /** Schedules a periodic worker to fetch 5 new poses every 6 hours. */
    private fun scheduleIncrementalIngest() {
        val request = PeriodicWorkRequestBuilder<PoseIngestWorker>(6, TimeUnit.HOURS)
            .build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            PoseIngestWorker.WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }
}

