package com.silverguard.app.core

import com.silverguard.app.data.local.AppUsageEntity

object AddictionDetector {

    fun detect(
        packageName: String,
        singleSessionMinutes: Long,
        dailyAppMinutes: Long,
        dailyTotalMinutes: Long,
        config: ThresholdConfig = ThresholdConfig()
    ): AddictionLevel {
        var result = AddictionLevel.NONE

        if (singleSessionMinutes >= config.singleSessionMinutes) {
            result = AddictionLevel.MILD
        }
        if (dailyAppMinutes >= config.dailyAppMinutes) {
            result = if (AddictionLevel.MODERATE.isMoreSevereThan(result)) {
                AddictionLevel.MODERATE
            } else {
                result
            }
        }
        if (dailyTotalMinutes >= config.dailyTotalMinutes) {
            result = AddictionLevel.SEVERE
        }

        return result
    }

    fun detectFromUsageRecords(
        records: List<AppUsageEntity>,
        dailyTotalMinutes: Long,
        config: ThresholdConfig = ThresholdConfig()
    ): List<AddictionAlert> {
        val alerts = mutableListOf<AddictionAlert>()

        for (record in records) {
            val appMinutes = record.totalTimeInForeground / 60_000L

            // Check daily cumulative for this app
            if (appMinutes >= config.dailyAppMinutes) {
                alerts.add(
                    AddictionAlert(
                        packageName = record.packageName,
                        appName = record.appName,
                        level = AddictionLevel.MODERATE,
                        currentMinutes = appMinutes,
                        thresholdMinutes = config.dailyAppMinutes,
                        dimension = AlertDimension.DAILY_APP
                    )
                )
            }

            // Check single session (use appMinutes as proxy since we track total foreground time)
            if (appMinutes >= config.singleSessionMinutes) {
                alerts.add(
                    AddictionAlert(
                        packageName = record.packageName,
                        appName = record.appName,
                        level = AddictionLevel.MILD,
                        currentMinutes = appMinutes,
                        thresholdMinutes = config.singleSessionMinutes,
                        dimension = AlertDimension.SINGLE_SESSION
                    )
                )
            }
        }

        // Check daily total
        if (dailyTotalMinutes >= config.dailyTotalMinutes) {
            alerts.add(
                AddictionAlert(
                    packageName = "",
                    appName = "全部应用",
                    level = AddictionLevel.SEVERE,
                    currentMinutes = dailyTotalMinutes,
                    thresholdMinutes = config.dailyTotalMinutes,
                    dimension = AlertDimension.DAILY_TOTAL
                )
            )
        }

        // Sort by severity (SEVERE first)
        return alerts.sortedByDescending { it.level.ordinal }
    }
}
