package com.silverguard.app.ui.chat

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.silverguard.app.R
import com.silverguard.app.SilverGuardApp
import com.silverguard.app.core.VoiceRecognizer
import com.silverguard.app.core.VoiceSpeaker
import com.silverguard.app.data.repository.ChatRepository
import com.silverguard.app.databinding.FragmentChatBinding
import kotlinx.coroutines.launch

class ChatFragment : Fragment() {

    private var _binding: FragmentChatBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ChatViewModel by lazy {
        val app = requireActivity().application as SilverGuardApp
        ChatViewModel(app, ChatRepository(app.database.chatMessageDao()))
    }

    private val chatAdapter = ChatAdapter()
    private var voiceRecognizer: VoiceRecognizer? = null
    private var isListening = false

    private val recordAudioPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            startVoiceRecognition()
        } else {
            Toast.makeText(
                requireContext(),
                getString(R.string.chat_record_audio_permission),
                Toast.LENGTH_LONG
            ).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentChatBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initVoiceRecognizer()
        initRecyclerView()
        initClickListeners()
        initAutoSpeakToggle()
        observeData()

        // Check for intervention arguments
        arguments?.let { args ->
            val appName = args.getString("appName")
            val usageMinutes = args.getInt("usageMinutes", 0)
            if (!appName.isNullOrBlank() && usageMinutes > 0) {
                viewModel.initiateIntervention(appName, usageMinutes)
            }
        }
    }

    private fun initVoiceRecognizer() {
        voiceRecognizer = VoiceRecognizer(requireContext())
    }

    private fun initRecyclerView() {
        binding.rvChatMessages.apply {
            layoutManager = LinearLayoutManager(requireContext()).apply {
                stackFromEnd = true
            }
            adapter = chatAdapter
        }
    }

    private fun initClickListeners() {
        binding.btnSend.setOnClickListener {
            val text = binding.etChatInput.text.toString()
            if (text.isNotBlank()) {
                viewModel.sendMessage(text)
                binding.etChatInput.text?.clear()
            } else {
                Toast.makeText(requireContext(), getString(R.string.chat_empty_message), Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnVoice.setOnClickListener {
            if (isListening) {
                stopVoiceRecognition()
            } else {
                checkAndRequestRecordAudioPermission()
            }
        }

        binding.btnNewChat.setOnClickListener {
            viewModel.clearChat()
        }

        // TTS button on AI message bubbles
        chatAdapter.onTtsClickListener = { message ->
            val speaker = SilverGuardApp.getVoiceSpeaker()
            if (speaker?.isSpeaking() == true) {
                viewModel.stopSpeaking()
                chatAdapter.setPlayingMessageId(-1)
            } else {
                viewModel.speakMessage(message)
                chatAdapter.setPlayingMessageId(message.id)
            }
        }
    }

    private fun initAutoSpeakToggle() {
        val autoSpeak = viewModel.autoSpeakEnabled.value ?: true
        binding.switchAutoSpeak.isChecked = autoSpeak

        binding.switchAutoSpeak.setOnCheckedChangeListener { _, isChecked ->
            viewModel.setAutoSpeakEnabled(isChecked)
        }

        viewModel.autoSpeakEnabled.observe(viewLifecycleOwner) { enabled ->
            if (binding.switchAutoSpeak.isChecked != enabled) {
                binding.switchAutoSpeak.isChecked = enabled
            }
        }

        // Set up TTS speak listeners for playing state feedback
        val speaker = SilverGuardApp.getVoiceSpeaker()
        speaker?.setOnSpeakListeners(
            onStart = { utteranceId ->
                // Extract message ID from utterance ID if possible
                val msgId = extractMessageIdFromUtteranceId(utteranceId)
                if (msgId >= 0) {
                    activity?.runOnUiThread {
                        chatAdapter.setPlayingMessageId(msgId)
                    }
                }
            },
            onDone = { utteranceId ->
                val msgId = extractMessageIdFromUtteranceId(utteranceId)
                if (msgId >= 0) {
                    activity?.runOnUiThread {
                        chatAdapter.setPlayingMessageId(-1)
                    }
                }
            }
        )
    }

    private fun extractMessageIdFromUtteranceId(utteranceId: String?): Long {
        if (utteranceId == null) return -1
        return try {
            // utteranceId format: "auto_speak_123" or "manual_speak_123"
            val parts = utteranceId.split("_")
            parts.last().toLong()
        } catch (e: Exception) {
            -1
        }
    }

    private fun checkAndRequestRecordAudioPermission() {
        if (ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            startVoiceRecognition()
        } else {
            recordAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    private fun startVoiceRecognition() {
        if (voiceRecognizer == null) {
            voiceRecognizer = VoiceRecognizer(requireContext())
        }

        if (voiceRecognizer?.isAvailable() != true) {
            Toast.makeText(
                requireContext(),
                getString(R.string.chat_voice_not_available),
                Toast.LENGTH_LONG
            ).show()
            return
        }

        // Stop any current TTS before listening
        viewModel.stopSpeaking()
        chatAdapter.setPlayingMessageId(-1)

        voiceRecognizer?.startListening(
            onResult = { text ->
                activity?.runOnUiThread {
                    binding.etChatInput.setText(text)
                    viewModel.sendMessage(text)
                    binding.etChatInput.text?.clear()
                }
            },
            onError = { errorMessage ->
                activity?.runOnUiThread {
                    Toast.makeText(requireContext(), errorMessage, Toast.LENGTH_SHORT).show()
                }
            },
            onStateChanged = { state ->
                activity?.runOnUiThread {
                    updateVoiceStateUI(state)
                }
            }
        )

        isListening = true
        updateMicButtonState()
    }

    private fun stopVoiceRecognition() {
        voiceRecognizer?.stopListening()
        isListening = false
        updateVoiceStateUI(VoiceRecognizer.State.IDLE)
        updateMicButtonState()
    }

    private fun updateVoiceStateUI(state: VoiceRecognizer.State) {
        when (state) {
            VoiceRecognizer.State.LISTENING -> {
                binding.layoutVoiceIndicator.visibility = View.VISIBLE
                binding.tvVoiceState.text = getString(R.string.chat_voice_listening)
                isListening = true
            }
            VoiceRecognizer.State.PROCESSING -> {
                binding.layoutVoiceIndicator.visibility = View.VISIBLE
                binding.tvVoiceState.text = getString(R.string.chat_voice_processing)
            }
            VoiceRecognizer.State.ERROR -> {
                binding.layoutVoiceIndicator.visibility = View.GONE
                isListening = false
                updateMicButtonState()
            }
            VoiceRecognizer.State.IDLE -> {
                binding.layoutVoiceIndicator.visibility = View.GONE
                isListening = false
                updateMicButtonState()
            }
        }
    }

    private fun updateMicButtonState() {
        val color = if (isListening) {
            ContextCompat.getColor(requireContext(), R.color.status_danger)
        } else {
            ContextCompat.getColor(requireContext(), R.color.primary)
        }
        binding.btnVoice.setIconTintResource(if (isListening) R.color.status_danger else R.color.primary)
    }

    private fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.messages.collect { messages ->
                chatAdapter.submitList(messages)
                if (messages.isNotEmpty()) {
                    binding.rvChatMessages.post {
                        binding.rvChatMessages.smoothScrollToPosition(messages.size - 1)
                    }
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.isLoading.collect { loading ->
                binding.layoutLoading.visibility = if (loading) View.VISIBLE else View.GONE
                binding.btnSend.isEnabled = !loading
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.error.collect { error ->
                error?.let {
                    Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.isIntervention.collect { isIntervention ->
                binding.cardInterventionBanner.visibility = if (isIntervention) View.VISIBLE else View.GONE
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        voiceRecognizer?.destroy()
        voiceRecognizer = null
        // Clear TTS speak listeners when fragment is destroyed
        SilverGuardApp.getVoiceSpeaker()?.setOnSpeakListeners(null, null)
        chatAdapter.setPlayingMessageId(-1)
        _binding = null
    }
}
