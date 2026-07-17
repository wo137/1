package com.silverguard.app.service

import android.app.usage.UsageStats
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.silverguard.app.SilverGuardApp
import com.silverguard.app.core.AddictionDetector
import com.silverguard.app.data.local.AppUsageEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * WorkManager Worker for periodic usage data collection.
 * Replaces the polling loop in MonitorService for better battery efficiency.
 * Scheduled every 15 minutes (WorkManager minimum interval).
 */
class MonitorWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    private val dateFormat = SimpleDateFormat("yyyyMMdd", Locale.getDefault())

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            collectUsageData()
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }

    private suspend fun collectUsageData() {
        val usageStatsManager = applicationContext.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
            ?: return

        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startTime = calendar.timeInMillis
        val endTime = System.currentTimeMillis()

        val usageStatsList = usageStatsManager.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY,
            startTime,
            endTime
        )

        if (usageStatsList.isNullOrEmpty()) return

        val today = dateFormat.format(Date())
        val pm = applicationContext.packageManager
        val app = applicationContext as SilverGuardApp
        val dao = app.database.appUsageDao()
        val summaryDao = app.database.dailyUsageSummaryDao()

        var totalScreenTime = 0L
        var appCount = 0

        val records = mutableListOf<AppUsageEntity>()

        for (usageStats in usageStatsList) {
            val foregroundTime = usageStats.totalTimeInForeground
            if (foregroundTime <= 0) continue

            val packageName = usageStats.packageName
            val launchCount = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                try {
                    val method = UsageStats::class.java.getMethod("getAppLaunchCount")
                    method.invoke(usageStats) as? Int ?: 0
                } catch (e: Exception) { 0 }
            } else { 0 }

            val appName = try {
                val appInfo = pm.getApplicationInfo(packageName, 0)
                pm.getApplicationLabel(appInfo).toString()
            } catch (e: PackageManager.NameNotFoundException) {
                packageName
            }

            val entity = AppUsageEntity(
                packageName = packageName,
                appName = appName,
                totalTimeInForeground = foregroundTime,
                launchCount = launchCount,
                date = today,
                lastUpdated = System.currentTimeMillis()
            )

            dao.insertOrUpdate(entity)
            records.add(entity)
            totalScreenTime += foregroundTime
            appCount++
        }

        // Save/update DailyUsageSummary
        if (appCount > 0) {
            val summary = com.silverguard.app.data.local.DailyUsageSummary(
                date = today,
                totalScreenTime = totalScreenTime,
                appCount = appCount,
                recordDate = System.currentTimeMillis()
            )
            summaryDao.insertOrUpdate(summary)
        }

        // Run addiction detection
        val dailyTotalMinutes = totalScreenTime / 60_000L
        app.interventionTrigger.evaluate(records, dailyTotalMinutes)

        // Clean old records (older than 30 days)
        val cleanCalendar = Calendar.getInstance()
        cleanCalendar.add(Calendar.DAY_OF_YEAR, -30)
        val beforeDate = dateFormat.format(cleanCalendar.time)
        dao.deleteOlderThan(beforeDate)
        summaryDao.deleteOlderThan(beforeDate)
    }

    companion object {
        const val WORK_NAME = "monitor_usage_collection"
    }
}
