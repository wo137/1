package com.silverguard.app.ui.settings

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.SeekBar
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.silverguard.app.BuildConfig
import com.silverguard.app.R
import com.silverguard.app.SilverGuardApp
import com.silverguard.app.data.local.AppDatabase
import com.silverguard.app.data.repository.ThresholdRepository
import com.silverguard.app.data.repository.UserConfigRepository
import com.silverguard.app.databinding.FragmentSettingsBinding
import kotlinx.coroutines.launch

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    private lateinit var thresholdRepository: ThresholdRepository
    private lateinit var userConfigRepository: UserConfigRepository
    private lateinit var database: AppDatabase

    // SeekBar range constants
    companion object {
        const val SINGLE_SESSION_MIN = 15
        const val SINGLE_SESSION_MAX = 120
        const val DAILY_APP_MIN = 30
        const val DAILY_APP_MAX = 360
        const val DAILY_TOTAL_MIN = 60
        const val DAILY_TOTAL_MAX = 720
        const val SPEECH_RATE_MIN = 0.6f
        const val SPEECH_RATE_MAX = 1.0f
        const val SPEECH_RATE_STEPS = 20 // SeekBar 0..20
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val app = requireActivity().application as SilverGuardApp
        thresholdRepository = app.thresholdRepository
        database = app.database
        userConfigRepository = UserConfigRepository(database.userConfigDao())

        setupUsageRulesSection()
        setupReminderSection()
        setupAiPrefSection()
        setupDataPrivacySection()
        setupAboutSection()
        observeThresholds()
        observePrefs()
    }

    // ==================== Section 1: 使用规则 ====================

    private fun setupUsageRulesSection() {
        // Single session: 15-120, default 45
        binding.seekbarSingleSession.max = SINGLE_SESSION_MAX - SINGLE_SESSION_MIN
        binding.seekbarSingleSession.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                val value = progress + SINGLE_SESSION_MIN
                binding.tvSingleSessionValue.text = formatMinutes(value)
            }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {
                val value = (sb?.progress ?: 0) + SINGLE_SESSION_MIN
                lifecycleScope.launch { thresholdRepository.updateSingleSession(value) }
            }
        })

        // Daily app: 30-360, default 120
        binding.seekbarDailyApp.max = DAILY_APP_MAX - DAILY_APP_MIN
        binding.seekbarDailyApp.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                val value = progress + DAILY_APP_MIN
                binding.tvDailyAppValue.text = formatMinutes(value)
            }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {
                val value = (sb?.progress ?: 0) + DAILY_APP_MIN
                lifecycleScope.launch { thresholdRepository.updateDailyApp(value) }
            }
        })

        // Daily total: 60-720, default 240
        binding.seekbarDailyTotal.max = DAILY_TOTAL_MAX - DAILY_TOTAL_MIN
        binding.seekbarDailyTotal.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                val value = progress + DAILY_TOTAL_MIN
                binding.tvDailyTotalValue.text = formatMinutes(value)
            }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {
                val value = (sb?.progress ?: 0) + DAILY_TOTAL_MIN
                lifecycleScope.launch { thresholdRepository.updateDailyTotal(value) }
            }
        })

        // Reset defaults
        binding.btnResetDefaults.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle(R.string.settings_reset_defaults)
                .setMessage(R.string.settings_reset_defaults_confirm)
                .setPositiveButton(R.string.confirm) { _, _ ->
                    lifecycleScope.launch { thresholdRepository.resetToDefaults() }
                }
                .setNegativeButton(R.string.cancel, null)
                .show()
        }
    }

    // ==================== Section 2: 提醒策略 ====================

    private fun setupReminderSection() {
        binding.switchVoiceReminder.setOnCheckedChangeListener { _, isChecked ->
            lifecycleScope.launch {
                userConfigRepository.setBoolean("voice_reminder", isChecked)
            }
        }

        binding.switchAiIntervention.setOnCheckedChangeListener { _, isChecked ->
            lifecycleScope.launch {
                userConfigRepository.setBoolean("ai_intervention", isChecked)
            }
        }

        // Reminder tone spinner
        val tones = listOf(
            getString(R.string.settings_tone_soft),
            getString(R.string.settings_tone_standard),
            getString(R.string.settings_tone_urgent)
        )
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, tones)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerReminderTone.adapter = adapter
    }

    // ==================== Section 3: AI偏好 ====================

    private fun setupAiPrefSection() {
        // Auto voice playback
        binding.switchAutoVoicePlayback.setOnCheckedChangeListener { _, isChecked ->
            val prefs = requireActivity().getSharedPreferences("voice_prefs", 0)
            prefs.edit().putBoolean("auto_speak_enabled", isChecked).apply()
        }

        // Speech rate: 0.6-1.0 mapped to SeekBar 0..20
        binding.seekbarSpeechRate.max = SPEECH_RATE_STEPS
        binding.seekbarSpeechRate.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                val rate = SPEECH_RATE_MIN + (SPEECH_RATE_MAX - SPEECH_RATE_MIN) * progress / SPEECH_RATE_STEPS
                binding.tvSpeechRateValue.text = String.format("%.1f", rate)
            }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {
                val progress = sb?.progress ?: 0
                val rate = SPEECH_RATE_MIN + (SPEECH_RATE_MAX - SPEECH_RATE_MIN) * progress / SPEECH_RATE_STEPS
                val prefs = requireActivity().getSharedPreferences("voice_prefs", 0)
                prefs.edit().putFloat("speech_rate", rate).apply()
            }
        })
    }

    // ==================== Section 4: 数据与隐私 ====================

    private fun setupDataPrivacySection() {
        binding.btnViewUsageReport.setOnClickListener {
            findNavController().navigate(R.id.action_settings_to_usage_report)
        }

        binding.btnClearLocalData.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle(R.string.settings_clear_local_data)
                .setMessage(R.string.settings_clear_data_confirm)
                .setPositiveButton(R.string.confirm) { _, _ ->
                    lifecycleScope.launch {
                        database.appUsageDao().deleteOlderThan("99991231")
                        database.dailyUsageSummaryDao().deleteOlderThan("99991231")
                    }
                }
                .setNegativeButton(R.string.cancel, null)
                .show()
        }

        binding.btnGoPairing.setOnClickListener {
            findNavController().navigate(R.id.action_settings_to_pairing)
        }
    }

    private fun setupAboutSection() {
        binding.tvVersion.text = "银龄守护 v${BuildConfig.VERSION_NAME}"
    }

    // ==================== Observers ====================

    private fun observeThresholds() {
        viewLifecycleOwner.lifecycleScope.launch {
            thresholdRepository.thresholds.collect { config ->
                binding.seekbarSingleSession.progress = config.singleSessionMinutes - SINGLE_SESSION_MIN
                binding.tvSingleSessionValue.text = formatMinutes(config.singleSessionMinutes)

                binding.seekbarDailyApp.progress = config.dailyAppMinutes - DAILY_APP_MIN
                binding.tvDailyAppValue.text = formatMinutes(config.dailyAppMinutes)

                binding.seekbarDailyTotal.progress = config.dailyTotalMinutes - DAILY_TOTAL_MIN
                binding.tvDailyTotalValue.text = formatMinutes(config.dailyTotalMinutes)
            }
        }
    }

    private fun observePrefs() {
        viewLifecycleOwner.lifecycleScope.launch {
            val voiceReminder = userConfigRepository.getBoolean("voice_reminder", true)
            binding.switchVoiceReminder.isChecked = voiceReminder
        }

        viewLifecycleOwner.lifecycleScope.launch {
            val aiIntervention = userConfigRepository.getBoolean("ai_intervention", true)
            binding.switchAiIntervention.isChecked = aiIntervention
        }

        // Auto voice playback from SharedPreferences
        val voicePrefs = requireActivity().getSharedPreferences("voice_prefs", 0)
        binding.switchAutoVoicePlayback.isChecked = voicePrefs.getBoolean("auto_speak_enabled", true)

        // Speech rate from SharedPreferences
        val savedRate = voicePrefs.getFloat("speech_rate", 0.8f)
        val speechProgress = ((savedRate - SPEECH_RATE_MIN) / (SPEECH_RATE_MAX - SPEECH_RATE_MIN) * SPEECH_RATE_STEPS).toInt()
            .coerceIn(0, SPEECH_RATE_STEPS)
        binding.seekbarSpeechRate.progress = speechProgress
        binding.tvSpeechRateValue.text = String.format("%.1f", savedRate)

        // Reminder tone
        val savedTone = voicePrefs.getString("reminder_tone", getString(R.string.settings_tone_standard)) ?: getString(R.string.settings_tone_standard)
        val tones = listOf(
            getString(R.string.settings_tone_soft),
            getString(R.string.settings_tone_standard),
            getString(R.string.settings_tone_urgent)
        )
        val toneIndex = tones.indexOf(savedTone).coerceAtLeast(0)
        binding.spinnerReminderTone.setSelection(toneIndex)
    }

    private fun formatMinutes(minutes: Int): String {
        val hours = minutes / 60
        val mins = minutes % 60
        return if (hours > 0) {
            if (mins > 0) "$hours 小时 $mins 分钟" else "$hours 小时"
        } else {
            "$mins 分钟"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
