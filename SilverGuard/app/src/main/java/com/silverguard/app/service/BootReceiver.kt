package com.silverguard.app.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.silverguard.app.core.hasUsageStatsPermission
import java.util.concurrent.TimeUnit

/**
 * Receiver that restarts monitoring after device boot.
 * Uses WorkManager to schedule periodic data collection instead of
 * directly starting the foreground service, for better battery efficiency.
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            if (context.hasUsageStatsPermission()) {
                // Schedule periodic work via WorkManager instead of starting foreground service
                val workRequest = PeriodicWorkRequestBuilder<MonitorWorker>(
                    15, TimeUnit.MINUTES
                )
                    .setInitialDelay(2, TimeUnit.MINUTES)
                    .build()

                WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                    MonitorWorker.WORK_NAME,
                    ExistingPeriodicWorkPolicy.KEEP,
                    workRequest
                )
            }
        }
    }
}
