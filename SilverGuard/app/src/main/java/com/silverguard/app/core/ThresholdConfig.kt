package com.silverguard.app.core

data class ThresholdConfig(
    val singleSessionMinutes: Int = DEFAULT_SINGLE_SESSION,
    val dailyAppMinutes: Int = DEFAULT_DAILY_APP,
    val dailyTotalMinutes: Int = DEFAULT_DAILY_TOTAL
) {
    companion object {
        const val DEFAULT_SINGLE_SESSION = 45
        const val DEFAULT_DAILY_APP = 120
        const val DEFAULT_DAILY_TOTAL = 240
    }
}
