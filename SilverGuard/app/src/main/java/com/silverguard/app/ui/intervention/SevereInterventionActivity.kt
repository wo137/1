package com.silverguard.app.ui.intervention

import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import com.silverguard.app.R
import com.silverguard.app.SilverGuardApp
import com.silverguard.app.databinding.ActivitySevereInterventionBinding
import com.silverguard.app.ui.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SevereInterventionActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySevereInterventionBinding
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    companion object {
        const val EXTRA_TOTAL_MINUTES = "extra_total_minutes"
        private const val COUNTDOWN_SECONDS = 30
    }

    private var countdownJob: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Full screen, on top of everything, keep screen on
        window.addFlags(
            WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
        )
        window.setDimAmount(1.0f)

        binding = ActivitySevereInterventionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val totalMinutes = intent.getLongExtra(EXTRA_TOTAL_MINUTES, 0L)
        val totalHours = totalMinutes / 60

        // Set warning message
        binding.tvSevereMessage.text = getString(R.string.intervention_severe_message_hours, totalHours)

        // "和AI聊聊" button - opens chat with AI
        binding.btnChatAi.setOnClickListener {
            val speaker = SilverGuardApp.getVoiceSpeaker()
            speaker?.stop()
            navigateToChat(totalMinutes)
            finish()
        }

        // "我知道了" button - start disabled with countdown
        startCountdown()

        // Speak the warning aloud
        scope.launch {
            delay(500)
            val speaker = SilverGuardApp.getVoiceSpeaker()
            if (speaker?.isReady == true) {
                speaker.speak(
                    getString(R.string.intervention_severe_message_hours, totalHours) + "。" +
                            getString(R.string.intervention_severe_tips_header)
                )
            }
        }
    }

    private fun startCountdown() {
        binding.btnUnderstand.text = getString(R.string.intervention_severe_understand_countdown, COUNTDOWN_SECONDS)
        binding.btnUnderstand.isEnabled = false
        binding.btnUnderstand.alpha = 0.5f

        countdownJob = scope.launch {
            for (i in COUNTDOWN_SECONDS downTo 1) {
                binding.btnUnderstand.text = getString(R.string.intervention_severe_understand_countdown, i)
                delay(1000)
            }
            binding.btnUnderstand.text = getString(R.string.intervention_severe_understand)
            binding.btnUnderstand.isEnabled = true
            binding.btnUnderstand.alpha = 1.0f

            binding.btnUnderstand.setOnClickListener {
                val speaker = SilverGuardApp.getVoiceSpeaker()
                speaker?.stop()
                finish()
            }
        }
    }

    private fun navigateToChat(totalMinutes: Long) {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(MainActivity.EXTRA_OPEN_CHAT, true)
            putExtra(MainActivity.EXTRA_INTERVENTION_APP_NAME, "全部应用")
            putExtra(MainActivity.EXTRA_INTERVENTION_MINUTES, totalMinutes.toInt())
        }
        startActivity(intent)
    }

    override fun onDestroy() {
        super.onDestroy()
        countdownJob?.cancel()
        scope.cancel()
    }

    @Suppress("DEPRECATION")
    override fun onBackPressed() {
        // Don't allow back press to dismiss during countdown
    }
}
