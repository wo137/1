package com.silverguard.app.ui.monitor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.silverguard.app.data.local.AppUsageEntity
import com.silverguard.app.data.repository.AppUsageRepository
import com.silverguard.app.data.repository.UserConfigRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MonitorViewModel(
    private val usageRepository: AppUsageRepository,
    private val configRepository: UserConfigRepository
) : ViewModel() {

    val todayUsageList: StateFlow<List<AppUsageEntity>> = usageRepository.getTodayUsage()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todayTotalMs: StateFlow<Long?> = usageRepository.getTodayTotalUsage()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _dailyLimitMinutes = MutableStateFlow(120)
    val dailyLimitMinutes: StateFlow<Int> = _dailyLimitMinutes.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    init {
        viewModelScope.launch {
            _dailyLimitMinutes.value = configRepository.getInt(
                UserConfigRepository.KEY_DAILY_LIMIT, 120
            )
        }
    }

    suspend fun refreshData() {
        _isRefreshing.value = true
        try {
            usageRepository.cleanOldRecords()
        } finally {
            _isRefreshing.value = false
        }
    }
}
