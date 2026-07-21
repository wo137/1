package com.silverguard.app.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.silverguard.app.core.ThresholdConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.thresholdDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "threshold_config"
)

open class ThresholdRepository(context: Context) {

    private val dataStore = context.thresholdDataStore

    private val keySingleSession = intPreferencesKey("single_session_minutes")
    private val keyDailyApp = intPreferencesKey("daily_app_minutes")
    private val keyDailyTotal = intPreferencesKey("daily_total_minutes")

    private var cachedConfig: ThresholdConfig? = null

    val thresholds: Flow<ThresholdConfig> = dataStore.data
        .catch { emit(androidx.datastore.preferences.core.emptyPreferences()) }
        .map { prefs ->
            val config = ThresholdConfig(
                singleSessionMinutes = prefs[keySingleSession] ?: ThresholdConfig.DEFAULT_SINGLE_SESSION,
                dailyAppMinutes = prefs[keyDailyApp] ?: ThresholdConfig.DEFAULT_DAILY_APP,
                dailyTotalMinutes = prefs[keyDailyTotal] ?: ThresholdConfig.DEFAULT_DAILY_TOTAL
            )
            cachedConfig = config
            config
        }

    open fun getCachedConfig(): ThresholdConfig {
        return cachedConfig ?: ThresholdConfig()
    }

    suspend fun updateSingleSession(minutes: Int) {
        dataStore.edit { prefs ->
            prefs[keySingleSession] = minutes.coerceAtLeast(1)
        }
    }

    suspend fun updateDailyApp(minutes: Int) {
        dataStore.edit { prefs ->
            prefs[keyDailyApp] = minutes.coerceAtLeast(1)
        }
    }

    suspend fun updateDailyTotal(minutes: Int) {
        dataStore.edit { prefs ->
            prefs[keyDailyTotal] = minutes.coerceAtLeast(1)
        }
    }

    suspend fun resetToDefaults() {
        dataStore.edit { prefs ->
            prefs.remove(keySingleSession)
            prefs.remove(keyDailyApp)
            prefs.remove(keyDailyTotal)
        }
    }
}
