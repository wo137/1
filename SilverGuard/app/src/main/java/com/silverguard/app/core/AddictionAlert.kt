package com.silverguard.app.core

data class AddictionAlert(
    val packageName: String,
    val appName: String,
    val level: AddictionLevel,
    val currentMinutes: Long,
    val thresholdMinutes: Int,
    val dimension: AlertDimension
)

enum class AlertDimension {
    SINGLE_SESSION,
    DAILY_APP,
    DAILY_TOTAL
}
