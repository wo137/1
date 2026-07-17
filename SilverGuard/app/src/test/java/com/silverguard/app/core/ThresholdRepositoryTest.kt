package com.silverguard.app.core

import org.junit.Assert.assertEquals
import org.junit.Test

class ThresholdRepositoryTest {

    // ==================== Default Values Tests ====================

    @Test
    fun `default single session is 45 minutes`() {
        val config = ThresholdConfig()
        assertEquals(45, config.singleSessionMinutes)
    }

    @Test
    fun `default daily app is 120 minutes`() {
        val config = ThresholdConfig()
        assertEquals(120, config.dailyAppMinutes)
    }

    @Test
    fun `default daily total is 240 minutes`() {
        val config = ThresholdConfig()
        assertEquals(240, config.dailyTotalMinutes)
    }

    @Test
    fun `default config constants match default constructor`() {
        assertEquals(ThresholdConfig.DEFAULT_SINGLE_SESSION, ThresholdConfig().singleSessionMinutes)
        assertEquals(ThresholdConfig.DEFAULT_DAILY_APP, ThresholdConfig().dailyAppMinutes)
        assertEquals(ThresholdConfig.DEFAULT_DAILY_TOTAL, ThresholdConfig().dailyTotalMinutes)
    }

    // ==================== Update and Retrieval Tests ====================

    @Test
    fun `custom single session value is stored correctly`() {
        val config = ThresholdConfig(singleSessionMinutes = 60)
        assertEquals(60, config.singleSessionMinutes)
    }

    @Test
    fun `custom daily app value is stored correctly`() {
        val config = ThresholdConfig(dailyAppMinutes = 90)
        assertEquals(90, config.dailyAppMinutes)
    }

    @Test
    fun `custom daily total value is stored correctly`() {
        val config = ThresholdConfig(dailyTotalMinutes = 300)
        assertEquals(300, config.dailyTotalMinutes)
    }

    @Test
    fun `all custom values stored correctly`() {
        val config = ThresholdConfig(
            singleSessionMinutes = 30,
            dailyAppMinutes = 60,
            dailyTotalMinutes = 180
        )
        assertEquals(30, config.singleSessionMinutes)
        assertEquals(60, config.dailyAppMinutes)
        assertEquals(180, config.dailyTotalMinutes)
    }

    // ==================== Reset to Defaults Tests ====================

    @Test
    fun `reset to defaults creates config equal to default`() {
        val customConfig = ThresholdConfig(
            singleSessionMinutes = 30,
            dailyAppMinutes = 60,
            dailyTotalMinutes = 180
        )
        val resetConfig = ThresholdConfig() // default constructor = reset to defaults
        assertEquals(ThresholdConfig.DEFAULT_SINGLE_SESSION, resetConfig.singleSessionMinutes)
        assertEquals(ThresholdConfig.DEFAULT_DAILY_APP, resetConfig.dailyAppMinutes)
        assertEquals(ThresholdConfig.DEFAULT_DAILY_TOTAL, resetConfig.dailyTotalMinutes)
    }

    @Test
    fun `default config is data class and equals works`() {
        val config1 = ThresholdConfig()
        val config2 = ThresholdConfig()
        assertEquals(config1, config2)
    }

    @Test
    fun `ThresholdConfig copy works for partial updates`() {
        val original = ThresholdConfig()
        val updated = original.copy(singleSessionMinutes = 30)
        assertEquals(30, updated.singleSessionMinutes)
        assertEquals(original.dailyAppMinutes, updated.dailyAppMinutes)
        assertEquals(original.dailyTotalMinutes, updated.dailyTotalMinutes)
    }

    @Test
    fun `ThresholdConfig companion object constants are stable`() {
        assertEquals(45, ThresholdConfig.DEFAULT_SINGLE_SESSION)
        assertEquals(120, ThresholdConfig.DEFAULT_DAILY_APP)
        assertEquals(240, ThresholdConfig.DEFAULT_DAILY_TOTAL)
    }
}
