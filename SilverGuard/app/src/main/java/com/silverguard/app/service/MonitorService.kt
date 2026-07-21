package com.silverguard.app.service

import android.content.Intent
import android.content.pm.PackageManager
import android.os.PowerManager
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.lifecycleScope
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.silverguard.app.R
import com.silverguard.app.SilverGuardApp
import com.silverguard.app.core.NotificationHelper
import com.silverguard.app.core.InterventionEvent
import com.silverguard.app.core.InterventionBus
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

/**
 * MonitorService now delegates periodic data collection to WorkManager (MonitorWorker).
 * This foreground service is kept only for:
 * 1. Observing intervention events and showing notifications
 * 2. Holding a foreground notification for ongoing monitoring status
 *
 * The heavy data collection loop has been moved to MonitorWorker for battery efficiency.
 */
class MonitorService : LifecycleService() {

    private var isPaused = false
    private var wakeLock: PowerManager.WakeLock? = null

    override fun onCreate() {
        super.onCreate()
        startForeground()
        schedulePeriodicWork()
        observeInterventions()
    }

    private fun startForeground() {
        val notification = NotificationHelper.buildMonitorNotification(this)
        startForeground(NotificationHelper.NOTIFICATION_ID_MONITOR, notification)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)

        when (intent?.action) {
            NotificationHelper.ACTION_PAUSE_MONITOR -> {
                pauseMonitoring()
            }
            ACTION_OPEN_CHAT -> {
                // handled elsewhere
            }
        }

        return START_STICKY
    }

    private fun pauseMonitoring() {
        isPaused = true
        cancelPeriodicWork()
        releaseWakeLock()
        stopSelf()
    }

    /**
     * Schedule MonitorWorker to run every 15 minutes (WorkManager minimum interval).
     * Uses ExistingPeriodicWorkPolicy.KEEP to avoid rescheduling if already running.
     */
    private fun schedulePeriodicWork() {
        val workRequest = PeriodicWorkRequestBuilder<MonitorWorker>(
            15, TimeUnit.MINUTES
        )
            .setInitialDelay(1, TimeUnit.MINUTES)
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            MonitorWorker.WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )
    }

    private fun cancelPeriodicWork() {
        WorkManager.getInstance(this).cancelUniqueWork(MonitorWorker.WORK_NAME)
    }

    /**
     * Acquire a partial WakeLock for short operations that must complete even if
     * the CPU sleeps. Must be released immediately after the operation.
     */
    fun acquireWakeLock() {
        if (wakeLock?.isHeld == true) return
        val powerManager = getSystemService(POWER_SERVICE) as PowerManager
        wakeLock = powerManager.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "SilverGuard::MonitorWakeLock"
        ).apply {
            acquire(30_000L) // Max 30 seconds to prevent battery drain
        }
    }

    fun releaseWakeLock() {
        wakeLock?.let {
            if (it.isHeld) it.release()
        }
        wakeLock = null
    }

    private fun observeInterventions() {
        lifecycleScope.launch {
            InterventionBus.events.collect { event ->
                when (event) {
                    is InterventionEvent.MildReminder -> {
                        val appName = getAppName(event.packageName)
                        NotificationHelper.showInterventionNotification(
                            this@MonitorService, appName, event.minutes
                        )
                    }
                    is InterventionEvent.ModerateIntervention -> {
                        val appName = getAppName(event.packageName)
                        NotificationHelper.showInterventionNotification(
                            this@MonitorService, appName, event.minutes
                        )
                    }
                    is InterventionEvent.SevereIntervention -> {
                        NotificationHelper.showInterventionNotification(
                            this@MonitorService,
                            getString(R.string.app_name),
                            event.totalMinutes
                        )
                    }
                }
            }
        }
    }

    private fun getAppName(packageName: String): String {
        return try {
            val appInfo = packageManager.getApplicationInfo(packageName, 0)
            packageManager.getApplicationLabel(appInfo).toString()
        } catch (e: PackageManager.NameNotFoundException) {
            packageName
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        releaseWakeLock()
    }

    companion object {
        private const val ACTION_OPEN_CHAT = "com.silverguard.app.ACTION_OPEN_CHAT"
    }
}
