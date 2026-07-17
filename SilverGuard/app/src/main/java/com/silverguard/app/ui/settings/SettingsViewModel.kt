package com.silverguard.app.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.silverguard.app.data.repository.UserConfigRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SettingsViewModel(private val repository: UserConfigRepository) : ViewModel() {

    private val _dailyLimitMinutes = MutableStateFlow(120)
    val dailyLimitMinutes: StateFlow<Int> = _dailyLimitMinutes.asStateFlow()

    private val _reminderIntervalMinutes = MutableStateFlow(30)
    val reminderIntervalMinutes: StateFlow<Int> = _reminderIntervalMinutes.asStateFlow()

    private val _voiceAssist = MutableStateFlow(false)
    val voiceAssist: StateFlow<Boolean> = _voiceAssist.asStateFlow()

    private val _floatingBall = MutableStateFlow(false)
    val floatingBall: StateFlow<Boolean> = _floatingBall.asStateFlow()

    private val _notification = MutableStateFlow(true)
    val notification: StateFlow<Boolean> = _notification.asStateFlow()

    init {
        viewModelScope.launch {
            _dailyLimitMinutes.value = repository.getInt(UserConfigRepository.KEY_DAILY_LIMIT, 120)
            _reminderIntervalMinutes.value = repository.getInt(UserConfigRepository.KEY_REMINDER_INTERVAL, 30)
            _voiceAssist.value = repository.getBoolean(UserConfigRepository.KEY_VOICE_ASSIST, false)
            _floatingBall.value = repository.getBoolean(UserConfigRepository.KEY_FLOATING_BALL, false)
            _notification.value = repository.getBoolean(UserConfigRepository.KEY_NOTIFICATION, true)
        }
    }

    fun setDailyLimit(minutes: Int) {
        _dailyLimitMinutes.value = minutes
        viewModelScope.launch {
            repository.setInt(UserConfigRepository.KEY_DAILY_LIMIT, minutes)
        }
    }

    fun setReminderInterval(minutes: Int) {
        _reminderIntervalMinutes.value = minutes
        viewModelScope.launch {
            repository.setInt(UserConfigRepository.KEY_REMINDER_INTERVAL, minutes)
        }
    }

    fun setVoiceAssist(enabled: Boolean) {
        _voiceAssist.value = enabled
        viewModelScope.launch {
            repository.setBoolean(UserConfigRepository.KEY_VOICE_ASSIST, enabled)
        }
    }

    fun setFloatingBall(enabled: Boolean) {
        _floatingBall.value = enabled
        viewModelScope.launch {
            repository.setBoolean(UserConfigRepository.KEY_FLOATING_BALL, enabled)
        }
    }

    fun setNotification(enabled: Boolean) {
        _notification.value = enabled
        viewModelScope.launch {
            repository.setBoolean(UserConfigRepository.KEY_NOTIFICATION, enabled)
        }
    }
}
