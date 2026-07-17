package com.silverguard.app.ui.chat

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.silverguard.app.SilverGuardApp
import com.silverguard.app.core.VoiceSpeaker
import com.silverguard.app.data.local.ChatMessageEntity
import com.silverguard.app.data.repository.ChatRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ChatViewModel(application: Application, private val repository: ChatRepository) :
    AndroidViewModel(application) {

    val messages: StateFlow<List<ChatMessageEntity>> = repository.getMessagesForSession(
        repository.getCurrentSessionId()
    ).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _isIntervention = MutableStateFlow(false)
    val isIntervention: StateFlow<Boolean> = _isIntervention.asStateFlow()

    val autoSpeakEnabled = MutableLiveData<Boolean>().apply {
        val prefs = application.getSharedPreferences("voice_prefs", 0)
        value = prefs.getBoolean("auto_speak_enabled", true)
    }

    private val voiceSpeaker: VoiceSpeaker?
        get() = SilverGuardApp.getVoiceSpeaker()

    private var lastSpokenMessageId: Long = -1

    fun sendMessage(text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            val result = repository.sendMessage(text.trim())
            _isLoading.value = false
            if (result.isFailure) {
                _error.value = result.exceptionOrNull()?.message ?: "发送失败"
            } else {
                // Auto-speak the AI response if enabled
                if (autoSpeakEnabled.value == true) {
                    speakLatestAiMessage()
                }
            }
        }
    }

    fun initiateIntervention(appName: String, usageMinutes: Int) {
        viewModelScope.launch {
            _isIntervention.value = true
            repository.initiateInterventionChat(appName, usageMinutes)
            // Auto-speak intervention message
            if (autoSpeakEnabled.value == true) {
                speakLatestAiMessage()
            }
        }
    }

    fun clearChat() {
        viewModelScope.launch {
            repository.clearChat()
            _isIntervention.value = false
        }
    }

    fun loadChatHistory() {
        // Messages are automatically observed via Flow
    }

    fun setAutoSpeakEnabled(enabled: Boolean) {
        autoSpeakEnabled.value = enabled
        val prefs = getApplication<Application>().getSharedPreferences("voice_prefs", 0)
        prefs.edit().putBoolean("auto_speak_enabled", enabled).apply()
        if (!enabled) {
            voiceSpeaker?.stop()
        }
    }

    private fun speakLatestAiMessage() {
        val currentMessages = messages.value
        val lastAiMessage = currentMessages.lastOrNull { it.role == "assistant" }
        if (lastAiMessage != null && lastAiMessage.id != lastSpokenMessageId) {
            lastSpokenMessageId = lastAiMessage.id
            voiceSpeaker?.speak(lastAiMessage.content, "auto_speak_${lastAiMessage.id}")
        }
    }

    /**
     * Speak a specific AI message via TTS.
     */
    fun speakMessage(message: ChatMessageEntity) {
        voiceSpeaker?.stop()
        voiceSpeaker?.speak(message.content, "manual_speak_${message.id}")
    }

    /**
     * Stop current TTS playback.
     */
    fun stopSpeaking() {
        voiceSpeaker?.stop()
    }
}
