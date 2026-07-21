package com.silverguard.app.core

import com.silverguard.app.data.local.AppUsageEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AddictionDetectorTest {

    // ==================== Single Session Threshold Tests ====================

    @Test
    fun `single session below threshold returns NONE`() {
        val result = AddictionDetector.detect(
            packageName = "com.app.test",
            singleSessionMinutes = 30,
            dailyAppMinutes = 0,
            dailyTotalMinutes = 0
        )
        assertEquals(AddictionLevel.NONE, result)
    }

    @Test
    fun `single session at threshold returns MILD`() {
        val result = AddictionDetector.detect(
            packageName = "com.app.test",
            singleSessionMinutes = ThresholdConfig.DEFAULT_SINGLE_SESSION.toLong(),
            dailyAppMinutes = 0,
            dailyTotalMinutes = 0
        )
        assertEquals(AddictionLevel.MILD, result)
    }

    @Test
    fun `single session above threshold returns MILD`() {
        val result = AddictionDetector.detect(
            packageName = "com.app.test",
            singleSessionMinutes = ThresholdConfig.DEFAULT_SINGLE_SESSION.toLong() + 10,
            dailyAppMinutes = 0,
            dailyTotalMinutes = 0
        )
        assertEquals(AddictionLevel.MILD, result)
    }

    @Test
    fun `default single session threshold is 45 minutes`() {
        assertEquals(45, ThresholdConfig.DEFAULT_SINGLE_SESSION)
    }

    // ==================== Daily App Threshold Tests ====================

    @Test
    fun `daily app below threshold returns NONE`() {
        val result = AddictionDetector.detect(
            packageName = "com.app.test",
            singleSessionMinutes = 0,
            dailyAppMinutes = 60,
            dailyTotalMinutes = 0
        )
        assertEquals(AddictionLevel.NONE, result)
    }

    @Test
    fun `daily app at threshold returns MODERATE`() {
        val result = AddictionDetector.detect(
            packageName = "com.app.test",
            singleSessionMinutes = 0,
            dailyAppMinutes = ThresholdConfig.DEFAULT_DAILY_APP.toLong(),
            dailyTotalMinutes = 0
        )
        assertEquals(AddictionLevel.MODERATE, result)
    }

    @Test
    fun `daily app above threshold returns MODERATE`() {
        val result = AddictionDetector.detect(
            packageName = "com.app.test",
            singleSessionMinutes = 0,
            dailyAppMinutes = ThresholdConfig.DEFAULT_DAILY_APP.toLong() + 30,
            dailyTotalMinutes = 0
        )
        assertEquals(AddictionLevel.MODERATE, result)
    }

    @Test
    fun `default daily app threshold is 120 minutes`() {
        assertEquals(120, ThresholdConfig.DEFAULT_DAILY_APP)
    }

    // ==================== Daily Total Threshold Tests ====================

    @Test
    fun `daily total below threshold returns NONE`() {
        val result = AddictionDetector.detect(
            packageName = "com.app.test",
            singleSessionMinutes = 0,
            dailyAppMinutes = 0,
            dailyTotalMinutes = 180
        )
        assertEquals(AddictionLevel.NONE, result)
    }

    @Test
    fun `daily total at threshold returns SEVERE`() {
        val result = AddictionDetector.detect(
            packageName = "com.app.test",
            singleSessionMinutes = 0,
            dailyAppMinutes = 0,
            dailyTotalMinutes = ThresholdConfig.DEFAULT_DAILY_TOTAL.toLong()
        )
        assertEquals(AddictionLevel.SEVERE, result)
    }

    @Test
    fun `daily total above threshold returns SEVERE`() {
        val result = AddictionDetector.detect(
            packageName = "com.app.test",
            singleSessionMinutes = 0,
            dailyAppMinutes = 0,
            dailyTotalMinutes = ThresholdConfig.DEFAULT_DAILY_TOTAL.toLong() + 60
        )
        assertEquals(AddictionLevel.SEVERE, result)
    }

    @Test
    fun `default daily total threshold is 240 minutes`() {
        assertEquals(240, ThresholdConfig.DEFAULT_DAILY_TOTAL)
    }

    // ==================== Priority Order Tests ====================

    @Test
    fun `SEVERE is more severe than MODERATE`() {
        assertTrue(AddictionLevel.SEVERE.isMoreSevereThan(AddictionLevel.MODERATE))
    }

    @Test
    fun `MODERATE is more severe than MILD`() {
        assertTrue(AddictionLevel.MODERATE.isMoreSevereThan(AddictionLevel.MILD))
    }

    @Test
    fun `MILD is more severe than NONE`() {
        assertTrue(AddictionLevel.MILD.isMoreSevereThan(AddictionLevel.NONE))
    }

    @Test
    fun `SEVERE is more severe than MILD`() {
        assertTrue(AddictionLevel.SEVERE.isMoreSevereThan(AddictionLevel.MILD))
    }

    @Test
    fun `SEVERE is more severe than NONE`() {
        assertTrue(AddictionLevel.SEVERE.isMoreSevereThan(AddictionLevel.NONE))
    }

    @Test
    fun `NONE is not more severe than MILD`() {
        assertEquals(false, AddictionLevel.NONE.isMoreSevereThan(AddictionLevel.MILD))
    }

    @Test
    fun `ordinal order SEVERE greater than MODERATE greater than MILD greater than NONE`() {
        assertTrue(AddictionLevel.SEVERE.ordinal > AddictionLevel.MODERATE.ordinal)
        assertTrue(AddictionLevel.MODERATE.ordinal > AddictionLevel.MILD.ordinal)
        assertTrue(AddictionLevel.MILD.ordinal > AddictionLevel.NONE.ordinal)
    }

    // ==================== Combined Threshold Tests ====================

    @Test
    fun `daily total overrides other levels to SEVERE`() {
        val result = AddictionDetector.detect(
            packageName = "com.app.test",
            singleSessionMinutes = ThresholdConfig.DEFAULT_SINGLE_SESSION.toLong(),
            dailyAppMinutes = ThresholdConfig.DEFAULT_DAILY_APP.toLong(),
            dailyTotalMinutes = ThresholdConfig.DEFAULT_DAILY_TOTAL.toLong()
        )
        assertEquals(AddictionLevel.SEVERE, result)
    }

    @Test
    fun `daily app overrides single session to MODERATE`() {
        val result = AddictionDetector.detect(
            packageName = "com.app.test",
            singleSessionMinutes = ThresholdConfig.DEFAULT_SINGLE_SESSION.toLong(),
            dailyAppMinutes = ThresholdConfig.DEFAULT_DAILY_APP.toLong(),
            dailyTotalMinutes = 0
        )
        assertEquals(AddictionLevel.MODERATE, result)
    }

    @Test
    fun `all zeros returns NONE`() {
        val result = AddictionDetector.detect(
            packageName = "com.app.test",
            singleSessionMinutes = 0,
            dailyAppMinutes = 0,
            dailyTotalMinutes = 0
        )
        assertEquals(AddictionLevel.NONE, result)
    }

    // ==================== Custom Threshold Tests ====================

    @Test
    fun `custom single session threshold works`() {
        val customConfig = ThresholdConfig(singleSessionMinutes = 10)
        val result = AddictionDetector.detect(
            packageName = "com.app.test",
            singleSessionMinutes = 15,
            dailyAppMinutes = 0,
            dailyTotalMinutes = 0,
            config = customConfig
        )
        assertEquals(AddictionLevel.MILD, result)
    }

    @Test
    fun `custom daily app threshold works`() {
        val customConfig = ThresholdConfig(dailyAppMinutes = 60)
        val result = AddictionDetector.detect(
            packageName = "com.app.test",
            singleSessionMinutes = 0,
            dailyAppMinutes = 90,
            dailyTotalMinutes = 0,
            config = customConfig
        )
        assertEquals(AddictionLevel.MODERATE, result)
    }

    @Test
    fun `custom daily total threshold works`() {
        val customConfig = ThresholdConfig(dailyTotalMinutes = 180)
        val result = AddictionDetector.detect(
            packageName = "com.app.test",
            singleSessionMinutes = 0,
            dailyAppMinutes = 0,
            dailyTotalMinutes = 200,
            config = customConfig
        )
        assertEquals(AddictionLevel.SEVERE, result)
    }

    // ==================== detectFromUsageRecords Tests ====================

    @Test
    fun `detectFromUsageRecords returns empty list when no addiction`() {
        val records = listOf(
            AppUsageEntity(
                packageName = "com.app.test",
                appName = "TestApp",
                totalTimeInForeground = 10 * 60_000L, // 10 min
                launchCount = 1,
                date = "20250101",
                lastUpdated = System.currentTimeMillis()
            )
        )
        val alerts = AddictionDetector.detectFromUsageRecords(records, dailyTotalMinutes = 30)
        assertEquals(0, alerts.size)
    }

    @Test
    fun `detectFromUsageRecords detects single session threshold`() {
        val records = listOf(
            AppUsageEntity(
                packageName = "com.app.test",
                appName = "TestApp",
                totalTimeInForeground = 50 * 60_000L, // 50 min
                launchCount = 1,
                date = "20250101",
                lastUpdated = System.currentTimeMillis()
            )
        )
        val alerts = AddictionDetector.detectFromUsageRecords(records, dailyTotalMinutes = 50)
        val singleSessionAlert = alerts.find { it.dimension == AlertDimension.SINGLE_SESSION }
        assertEquals(AddictionLevel.MILD, singleSessionAlert?.level)
        assertEquals("com.app.test", singleSessionAlert?.packageName)
    }

    @Test
    fun `detectFromUsageRecords detects daily app threshold`() {
        val records = listOf(
            AppUsageEntity(
                packageName = "com.app.test",
                appName = "TestApp",
                totalTimeInForeground = 130 * 60_000L, // 130 min
                launchCount = 3,
                date = "20250101",
                lastUpdated = System.currentTimeMillis()
            )
        )
        val alerts = AddictionDetector.detectFromUsageRecords(records, dailyTotalMinutes = 130)
        val dailyAppAlert = alerts.find { it.dimension == AlertDimension.DAILY_APP }
        assertEquals(AddictionLevel.MODERATE, dailyAppAlert?.level)
        assertEquals("com.app.test", dailyAppAlert?.packageName)
    }

    @Test
    fun `detectFromUsageRecords detects daily total threshold`() {
        val records = listOf(
            AppUsageEntity(
                packageName = "com.app.test",
                appName = "TestApp",
                totalTimeInForeground = 100 * 60_000L,
                launchCount = 2,
                date = "20250101",
                lastUpdated = System.currentTimeMillis()
            )
        )
        val alerts = AddictionDetector.detectFromUsageRecords(records, dailyTotalMinutes = 250)
        val dailyTotalAlert = alerts.find { it.dimension == AlertDimension.DAILY_TOTAL }
        assertEquals(AddictionLevel.SEVERE, dailyTotalAlert?.level)
    }

    @Test
    fun `detectFromUsageRecords returns sorted by severity descending`() {
        val records = listOf(
            AppUsageEntity(
                packageName = "com.app.short",
                appName = "ShortApp",
                totalTimeInForeground = 50 * 60_000L, // triggers MILD
                launchCount = 1,
                date = "20250101",
                lastUpdated = System.currentTimeMillis()
            ),
            AppUsageEntity(
                packageName = "com.app.long",
                appName = "LongApp",
                totalTimeInForeground = 130 * 60_000L, // triggers both MILD and MODERATE
                launchCount = 3,
                date = "20250101",
                lastUpdated = System.currentTimeMillis()
            )
        )
        val alerts = AddictionDetector.detectFromUsageRecords(records, dailyTotalMinutes = 250)

        // Should include: SEVERE daily total, MODERATE for long app, MILD for long app, MILD for short app
        assertTrue(alerts.size >= 2)

        // Verify sorted: first alert should be at least as severe as later ones
        for (i in 0 until alerts.size - 1) {
            assertTrue(
                "Alert at index $i should be >= alert at index ${i + 1} by severity",
                alerts[i].level.ordinal >= alerts[i + 1].level.ordinal
            )
        }
    }

    @Test
    fun `detectFromUsageRecords with empty records and high total returns SEVERE`() {
        val alerts = AddictionDetector.detectFromUsageRecords(
            emptyList(),
            dailyTotalMinutes = 300
        )
        assertEquals(1, alerts.size)
        assertEquals(AddictionLevel.SEVERE, alerts[0].level)
        assertEquals(AlertDimension.DAILY_TOTAL, alerts[0].dimension)
    }

    @Test
    fun `detectFromUsageRecords with custom config`() {
        val customConfig = ThresholdConfig(singleSessionMinutes = 10, dailyAppMinutes = 30, dailyTotalMinutes = 60)
        val records = listOf(
            AppUsageEntity(
                packageName = "com.app.test",
                appName = "TestApp",
                totalTimeInForeground = 15 * 60_000L, // 15 min, above custom single session
                launchCount = 1,
                date = "20250101",
                lastUpdated = System.currentTimeMillis()
            )
        )
        val alerts = AddictionDetector.detectFromUsageRecords(records, dailyTotalMinutes = 15, config = customConfig)
        val singleSessionAlert = alerts.find { it.dimension == AlertDimension.SINGLE_SESSION }
        assertEquals(AddictionLevel.MILD, singleSessionAlert?.level)
    }
}
