package com.silverguard.app

import android.app.Application
import com.silverguard.app.core.BatteryOptimizationHelper
import com.silverguard.app.core.InterventionTrigger
import com.silverguard.app.core.NotificationHelper
import com.silverguard.app.core.VoiceSpeaker
import com.silverguard.app.data.local.AppDatabase
import com.silverguard.app.data.repository.ThresholdRepository
import com.silverguard.app.ui.intervention.InterventionMediator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class SilverGuardApp : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        instance = this
        voiceSpeaker = VoiceSpeaker(this)
        createNotificationChannels()
        startInterventionMediator()
        checkBatteryOptimization()
    }

    override fun onTerminate() {
        interventionMediator?.stop()
        interventionMediator = null
        voiceSpeaker?.shutdown()
        voiceSpeaker = null
        super.onTerminate()
    }

    private fun createNotificationChannels() {
        NotificationHelper.createChannels(this)
    }

    val database: AppDatabase by lazy {
        AppDatabase.getInstance(this)
    }

    val thresholdRepository: ThresholdRepository by lazy {
        ThresholdRepository(this)
    }

    val interventionTrigger: InterventionTrigger by lazy {
        InterventionTrigger(thresholdRepository, appScope)
    }

    private var interventionMediator: InterventionMediator? = null

    private fun startInterventionMediator() {
        interventionMediator = InterventionMediator(this, appScope)
        interventionMediator?.start()
    }

    /**
     * On first run, prompt user to add app to battery optimization whitelist.
     * This ensures background monitoring is not killed by the system.
     */
    private fun checkBatteryOptimization() {
        if (BatteryOptimizationHelper.shouldShowPrompt(this)) {
            BatteryOptimizationHelper.requestIgnoreBatteryOptimizations(this)
            BatteryOptimizationHelper.markPromptShown(this)
        }
    }

    companion object {
        const val CHANNEL_MONITOR_SERVICE = NotificationHelper.CHANNEL_MONITOR

        @Volatile
        private var instance: SilverGuardApp? = null

        @Volatile
        private var voiceSpeaker: VoiceSpeaker? = null

        fun getInstance(): SilverGuardApp {
            return instance ?: throw IllegalStateException("Application not initialized")
        }

        fun getVoiceSpeaker(): VoiceSpeaker? {
            return voiceSpeaker
        }
    }
}
