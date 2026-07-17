package com.silverguard.app.core

import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.os.Process
import android.provider.Settings
import java.util.Locale

fun Long.formatDuration(): String {
    val hours = this / 3600
    val minutes = (this % 3600) / 60
    return when {
        hours > 0 -> String.format(Locale.getDefault(), "%d 小时 %d 分钟", hours, minutes)
        minutes > 0 -> String.format(Locale.getDefault(), "%d 分钟", minutes)
        else -> "不足 1 分钟"
    }
}

fun Long.formatDurationMs(): String {
    val totalSeconds = this / 1000
    return totalSeconds.formatDuration()
}

@Suppress("DEPRECATION")
fun Context.hasUsageStatsPermission(): Boolean {
    val appOpsManager = getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager
        ?: return false
    val mode = appOpsManager.checkOpNoThrow(
        AppOpsManager.OPSTR_GET_USAGE_STATS,
        Process.myUid(),
        packageName
    )
    return mode == AppOpsManager.MODE_ALLOWED
}

fun Context.openUsageStatsSettings() {
    val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    startActivity(intent)
}
