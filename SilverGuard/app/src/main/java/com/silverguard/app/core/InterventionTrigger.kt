package com.silverguard.app.core

import com.silverguard.app.data.local.AppUsageEntity
import com.silverguard.app.data.repository.ThresholdRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

class InterventionTrigger(
    private val thresholdRepository: ThresholdRepository,
    private val scope: CoroutineScope
) {

    private val dateFormat = SimpleDateFormat("yyyyMMdd", Locale.getDefault())

    // Cooldown tracking: packageName+level -> last trigger timestamp
    private val lastTriggerTime = ConcurrentHashMap<String, Long>()

    // Delay counter: packageName -> delay count for today
    private val delayCount = ConcurrentHashMap<String, Int>()
    private var delayCountDate: String = ""

    companion object {
        const val COOLDOWN_MILLIS = 30 * 60 * 1000L // 30 minutes
        const val MAX_DELAYS_PER_DAY = 3
        const val DELAY_GRACE_MILLIS = 15 * 60 * 1000L // 15 minutes grace after delay
    }

    private val _lastAlerts = MutableStateFlow<List<AddictionAlert>>(emptyList())
    val lastAlerts: StateFlow<List<AddictionAlert>> = _lastAlerts.asStateFlow()

    fun evaluate(records: List<AppUsageEntity>, dailyTotalMinutes: Long) {
        val config = thresholdRepository.getCachedConfig()
        val alerts = AddictionDetector.detectFromUsageRecords(records, dailyTotalMinutes, config)
        _lastAlerts.value = alerts

        for (alert in alerts) {
            val event = mapAlertToEvent(alert) ?: continue
            if (isOnCooldown(alert)) continue
            scope.launch {
                InterventionBus.emit(event)
            }
            recordTrigger(alert)
        }
    }

    private fun mapAlertToEvent(alert: AddictionAlert): InterventionEvent? {
        return when (alert.level) {
            AddictionLevel.NONE -> null
            AddictionLevel.MILD -> InterventionEvent.MildReminder(
                packageName = alert.packageName,
                minutes = alert.currentMinutes
            )
            AddictionLevel.MODERATE -> InterventionEvent.ModerateIntervention(
                packageName = alert.packageName,
                minutes = alert.currentMinutes
            )
            AddictionLevel.SEVERE -> InterventionEvent.SevereIntervention(
                totalMinutes = alert.currentMinutes
            )
        }
    }

    private fun isOnCooldown(alert: AddictionAlert): Boolean {
        val key = "${alert.packageName}_${alert.level}"
        val lastTime = lastTriggerTime[key] ?: return false
        return System.currentTimeMillis() - lastTime < COOLDOWN_MILLIS
    }

    private fun recordTrigger(alert: AddictionAlert) {
        val key = "${alert.packageName}_${alert.level}"
        lastTriggerTime[key] = System.currentTimeMillis()
    }

    fun canDelay(packageName: String): Boolean {
        resetDelayCountIfNeeded()
        return delayCount.getOrDefault(packageName, 0) < MAX_DELAYS_PER_DAY
    }

    fun getRemainingDelays(packageName: String): Int {
        resetDelayCountIfNeeded()
        return MAX_DELAYS_PER_DAY - delayCount.getOrDefault(packageName, 0)
    }

    fun getDelayCount(packageName: String): Int {
        resetDelayCountIfNeeded()
        return delayCount.getOrDefault(packageName, 0)
    }

    /**
     * When a delay is recorded, set a grace period cooldown for the given package.
     * This prevents re-triggering for [DELAY_GRACE_MILLIS] (15 minutes).
     */
    fun recordDelay(packageName: String) {
        resetDelayCountIfNeeded()
        val current = delayCount.getOrDefault(packageName, 0)
        if (current < MAX_DELAYS_PER_DAY) {
            delayCount[packageName] = current + 1
            // Set a grace period cooldown for this package's mild level
            val key = "${packageName}_MILD"
            lastTriggerTime[key] = System.currentTimeMillis() - COOLDOWN_MILLIS + DELAY_GRACE_MILLIS
        }
    }

    private fun resetDelayCountIfNeeded() {
        val today = dateFormat.format(Date())
        if (today != delayCountDate) {
            delayCountDate = today
            delayCount.clear()
        }
    }
}
