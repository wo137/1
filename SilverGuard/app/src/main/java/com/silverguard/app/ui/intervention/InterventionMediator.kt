package com.silverguard.app.ui.intervention

import android.content.Context
import android.content.Intent
import com.silverguard.app.SilverGuardApp
import com.silverguard.app.core.InterventionBus
import com.silverguard.app.core.InterventionEvent
import com.silverguard.app.ui.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Observes InterventionBus events and launches the appropriate intervention UI.
 * Started from SilverGuardApp and runs for the lifetime of the application.
 */
class InterventionMediator(
    private val context: Context,
    private val scope: CoroutineScope
) {

    private var collectionJob: Job? = null

    fun start() {
        collectionJob?.cancel()
        collectionJob = scope.launch(Dispatchers.Main.immediate) {
            InterventionBus.events.collect { event ->
                handleEvent(event)
            }
        }
    }

    fun stop() {
        collectionJob?.cancel()
        collectionJob = null
    }

    private fun handleEvent(event: InterventionEvent) {
        val app = context.applicationContext as SilverGuardApp
        val trigger = app.interventionTrigger

        when (event) {
            is InterventionEvent.MildReminder -> {
                launchMildReminder(event, trigger)
            }
            is InterventionEvent.ModerateIntervention -> {
                launchModerateIntervention(event)
            }
            is InterventionEvent.SevereIntervention -> {
                launchSevereIntervention(event)
            }
        }
    }

    private fun launchMildReminder(
        event: InterventionEvent.MildReminder,
        trigger: com.silverguard.app.core.InterventionTrigger
    ) {
        val delayCount = trigger.getDelayCount(event.packageName)
        val canDelay = trigger.canDelay(event.packageName)

        val intent = Intent(context, MildReminderActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(MildReminderActivity.EXTRA_PACKAGE_NAME, event.packageName)
            putExtra(MildReminderActivity.EXTRA_APP_NAME, resolveAppName(event.packageName))
            putExtra(MildReminderActivity.EXTRA_MINUTES, event.minutes)
            putExtra(MildReminderActivity.EXTRA_DELAY_COUNT, delayCount)
        }
        context.startActivity(intent)
    }

    private fun launchModerateIntervention(event: InterventionEvent.ModerateIntervention) {
        // Navigate to ChatFragment with intervention context
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(MainActivity.EXTRA_OPEN_CHAT, true)
            putExtra(MainActivity.EXTRA_INTERVENTION_APP_NAME, resolveAppName(event.packageName))
            putExtra(MainActivity.EXTRA_INTERVENTION_MINUTES, event.minutes.toInt())
        }
        context.startActivity(intent)
    }

    private fun launchSevereIntervention(event: InterventionEvent.SevereIntervention) {
        val intent = Intent(context, SevereInterventionActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(SevereInterventionActivity.EXTRA_TOTAL_MINUTES, event.totalMinutes)
        }
        context.startActivity(intent)
    }

    private fun resolveAppName(packageName: String): String {
        return try {
            val pm = context.packageManager
            val appInfo = pm.getApplicationInfo(packageName, 0)
            pm.getApplicationLabel(appInfo).toString()
        } catch (e: Exception) {
            packageName
        }
    }
}
