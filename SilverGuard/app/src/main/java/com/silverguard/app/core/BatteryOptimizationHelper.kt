package com.silverguard.app.core

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.os.PowerManager

/**
 * Helper for battery optimization whitelist management.
 * Prompts the user on first run to add the app to the battery optimization whitelist.
 */
object BatteryOptimizationHelper {

    private const val PREFS_NAME = "battery_optimization_prefs"
    private const val KEY_PROMPT_SHOWN = "prompt_shown"

    // PowerManager.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS constant
    private const val ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS =
        "android.settings.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS"

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    /**
     * Check if the app is already on the battery optimization whitelist.
     */
    @SuppressLint("NewApi")
    fun isIgnoringBatteryOptimizations(context: Context): Boolean {
        val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        return powerManager.isIgnoringBatteryOptimizations(context.packageName)
    }

    /**
     * Prompt the user to add the app to the battery optimization whitelist.
     * Uses ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS which shows a system dialog.
     */
    fun requestIgnoreBatteryOptimizations(context: Context) {
        val intent = Intent(ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
            data = Uri.parse("package:${context.packageName}")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    /**
     * Check whether the battery optimization prompt has been shown before.
     */
    fun wasPromptShown(context: Context): Boolean {
        return getPrefs(context).getBoolean(KEY_PROMPT_SHOWN, false)
    }

    /**
     * Mark the battery optimization prompt as shown.
     */
    fun markPromptShown(context: Context) {
        getPrefs(context).edit().putBoolean(KEY_PROMPT_SHOWN, true).apply()
    }

    /**
     * Should we show the battery optimization prompt?
     * Returns true if not on whitelist and prompt hasn't been shown before.
     */
    fun shouldShowPrompt(context: Context): Boolean {
        return !isIgnoringBatteryOptimizations(context) && !wasPromptShown(context)
    }
}
