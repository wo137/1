package com.silverguard.app.core

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.silverguard.app.R
import com.silverguard.app.service.MonitorService
import com.silverguard.app.ui.MainActivity

object NotificationHelper {

    // Channel IDs
    const val CHANNEL_MONITOR = "monitor_service"
    const val CHANNEL_INTERVENTION = "intervention"
    const val CHANNEL_CHAT = "chat"

    // Notification IDs
    const val NOTIFICATION_ID_MONITOR = 1001
    const val NOTIFICATION_ID_INTERVENTION = 1002
    const val NOTIFICATION_ID_CHAT = 1003

    // Action constants
    const val ACTION_OPEN_CHAT = "com.silverguard.app.ACTION_OPEN_CHAT"
    const val ACTION_PAUSE_MONITOR = "com.silverguard.app.ACTION_PAUSE_MONITOR"

    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Monitor channel - low importance, no sound
        val monitorChannel = NotificationChannel(
            CHANNEL_MONITOR,
            context.getString(R.string.notification_channel_monitor),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = context.getString(R.string.notification_channel_monitor_desc)
            setShowBadge(false)
        }

        // Intervention channel - high importance, with sound
        val interventionChannel = NotificationChannel(
            CHANNEL_INTERVENTION,
            context.getString(R.string.notification_channel_intervention),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.notification_channel_intervention_desc)
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 300, 200, 300)
        }

        // Chat channel - default importance
        val chatChannel = NotificationChannel(
            CHANNEL_CHAT,
            context.getString(R.string.notification_channel_chat),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = context.getString(R.string.notification_channel_chat_desc)
        }

        manager.createNotificationChannels(listOf(monitorChannel, interventionChannel, chatChannel))
    }

    fun buildMonitorNotification(context: Context): Notification {
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPending = PendingIntent.getActivity(
            context, 0, openIntent, PendingIntent.FLAG_IMMUTABLE
        )

        // Open chat action
        val chatIntent = Intent(context, MainActivity::class.java).apply {
            action = ACTION_OPEN_CHAT
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val chatPending = PendingIntent.getActivity(
            context, 1, chatIntent, PendingIntent.FLAG_IMMUTABLE
        )

        // Pause monitor action
        val pauseIntent = Intent(context, MonitorService::class.java).apply {
            action = ACTION_PAUSE_MONITOR
        }
        val pausePending = PendingIntent.getService(
            context, 2, pauseIntent, PendingIntent.FLAG_IMMUTABLE
        )

        return Notification.Builder(context, CHANNEL_MONITOR)
            .setContentTitle(context.getString(R.string.notification_monitor_title))
            .setContentText(context.getString(R.string.notification_monitor_text))
            .setSmallIcon(android.R.drawable.ic_menu_view)
            .setContentIntent(openPending)
            .addAction(
                android.R.drawable.ic_menu_send,
                context.getString(R.string.notification_action_open_chat),
                chatPending
            )
            .addAction(
                android.R.drawable.ic_menu_close_clear_cancel,
                context.getString(R.string.notification_action_pause),
                pausePending
            )
            .setOngoing(true)
            .build()
    }

    fun showInterventionNotification(
        context: Context,
        appName: String,
        minutes: Long
    ) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val openIntent = Intent(context, MainActivity::class.java).apply {
            action = ACTION_OPEN_CHAT
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, openIntent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = Notification.Builder(context, CHANNEL_INTERVENTION)
            .setContentTitle(context.getString(R.string.notification_intervention_title))
            .setContentText(
                context.getString(R.string.notification_intervention_text, appName, minutes)
            )
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        manager.notify(NOTIFICATION_ID_INTERVENTION, notification)
    }

    fun cancelInterventionNotification(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.cancel(NOTIFICATION_ID_INTERVENTION)
    }
}
