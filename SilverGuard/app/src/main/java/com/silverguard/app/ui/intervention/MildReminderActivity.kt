package com.silverguard.app.ui.intervention

import android.os.Bundle
import android.view.View
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import com.silverguard.app.R
import com.silverguard.app.SilverGuardApp
import com.silverguard.app.core.InterventionTrigger
import com.silverguard.app.databinding.ActivityMildReminderBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MildReminderActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMildReminderBinding
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    companion object {
        const val EXTRA_PACKAGE_NAME = "extra_package_name"
        const val EXTRA_APP_NAME = "extra_app_name"
        const val EXTRA_MINUTES = "extra_minutes"
        const val EXTRA_DELAY_COUNT = "extra_delay_count"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Show on top of other apps, dim behind
        window.addFlags(
            WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
        )
        window.setDimAmount(0.7f)

        binding = ActivityMildReminderBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val packageName = intent.getStringExtra(EXTRA_PACKAGE_NAME) ?: ""
        val appName = intent.getStringExtra(EXTRA_APP_NAME) ?: packageName
        val minutes = intent.getLongExtra(EXTRA_MINUTES, 0L)
        val delayCount = intent.getIntExtra(EXTRA_DELAY_COUNT, 0)

        // Set message
        binding.tvReminderMessage.text = getString(R.string.intervention_mild_message, appName, minutes)

        // Show delay hint if delays are exhausted
        if (delayCount >= InterventionTrigger.MAX_DELAYS_PER_DAY) {
            binding.tvDelayHint.text = getString(R.string.intervention_delay_exhausted_strong)
            binding.tvDelayHint.visibility = View.VISIBLE
            binding.btnDelay.isEnabled = false
            binding.btnDelay.alpha = 0.5f
        } else if (delayCount > 0) {
            binding.tvRemainingDelays.text = getString(
                R.string.intervention_delay_remaining,
                InterventionTrigger.MAX_DELAYS_PER_DAY - delayCount
            )
            binding.tvRemainingDelays.visibility = View.VISIBLE
        }

        // "好的，休息一下" button
        binding.btnOkRest.setOnClickListener {
            val speaker = SilverGuardApp.getVoiceSpeaker()
            speaker?.stop()
            setResult(RESULT_OK)
            finish()
        }

        // "再玩一会儿" delay button
        binding.btnDelay.setOnClickListener {
            val speaker = SilverGuardApp.getVoiceSpeaker()
            speaker?.stop()
            // Record delay in trigger
            val app = application as SilverGuardApp
            app.interventionTrigger.recordDelay(packageName)
            setResult(RESULT_FIRST_USER)
            finish()
        }

        // Speak the reminder aloud
        scope.launch {
            delay(500) // Small delay to let TTS initialize
            val speaker = SilverGuardApp.getVoiceSpeaker()
            if (speaker?.isReady == true) {
                speaker.speak(getString(R.string.intervention_mild_message, appName, minutes))
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        scope.cancel()
    }

    @Suppress("DEPRECATION")
    override fun onBackPressed() {
        // Don't allow back press to dismiss - must use buttons
    }
}
