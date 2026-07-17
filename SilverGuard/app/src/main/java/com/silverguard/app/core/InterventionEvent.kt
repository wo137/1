package com.silverguard.app.core

sealed class InterventionEvent {
    data class MildReminder(
        val packageName: String,
        val minutes: Long
    ) : InterventionEvent()

    data class ModerateIntervention(
        val packageName: String,
        val minutes: Long
    ) : InterventionEvent()

    data class SevereIntervention(
        val totalMinutes: Long
    ) : InterventionEvent()
}
