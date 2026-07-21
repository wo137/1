package com.silverguard.app.data.repository

import com.silverguard.app.data.local.UserConfigDao
import com.silverguard.app.data.local.UserConfigEntity

class UserConfigRepository(private val dao: UserConfigDao) {

    suspend fun getString(key: String, default: String = ""): String {
        return dao.getConfig(key) ?: default
    }

    suspend fun getInt(key: String, default: Int = 0): Int {
        return dao.getConfig(key)?.toIntOrNull() ?: default
    }

    suspend fun getBoolean(key: String, default: Boolean = false): Boolean {
        return dao.getConfig(key)?.toBooleanStrictOrNull() ?: default
    }

    suspend fun setString(key: String, value: String) {
        dao.setConfig(UserConfigEntity(key = key, value = value))
    }

    suspend fun setInt(key: String, value: Int) {
        dao.setConfig(UserConfigEntity(key = key, value = value.toString()))
    }

    suspend fun setBoolean(key: String, value: Boolean) {
        dao.setConfig(UserConfigEntity(key = key, value = value.toString()))
    }

    companion object {
        const val KEY_DAILY_LIMIT = "daily_limit_minutes"
        const val KEY_REMINDER_INTERVAL = "reminder_interval_minutes"
        const val KEY_VOICE_ASSIST = "voice_assist"
        const val KEY_FLOATING_BALL = "floating_ball"
        const val KEY_NOTIFICATION = "notification"
    }
}
