package com.silverguard.app.ui.widget

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.view.Gravity
import android.view.WindowManager
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.lifecycleScope
import com.silverguard.app.core.InterventionBus
import com.silverguard.app.core.InterventionEvent
import com.silverguard.app.ui.MainActivity
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class FloatingBallService : LifecycleService() {

    private var windowManager: WindowManager? = null
    private var floatingBallView: FloatingBallView? = null
    private var layoutParams: WindowManager.LayoutParams? = null
    private var interventionJob: Job? = null

    companion object {
        const val ACTION_OPEN_CHAT = "com.silverguard.app.ACTION_OPEN_CHAT"
        const val ACTION_STOP = "com.silverguard.app.ACTION_STOP_FLOATING_BALL"
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        showFloatingBall()
        observeInterventions()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)

        when (intent?.action) {
            ACTION_STOP -> {
                removeFloatingBall()
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_OPEN_CHAT -> {
                openChat()
            }
        }

        return START_STICKY
    }

    private fun showFloatingBall() {
        if (floatingBallView != null) return

        floatingBallView = FloatingBallView(this).apply {
            onTap = { openChat() }
            onDrag = { dx, dy -> updatePosition(dx, dy) }
            onDragEnd = { snapToEdge() }
        }

        val ballSize = floatingBallView!!.ballSizePx

        layoutParams = WindowManager.LayoutParams(
            ballSize,
            ballSize,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else
                @Suppress("DEPRECATION")
                WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 0
            y = 200
        }

        try {
            windowManager?.addView(floatingBallView, layoutParams)
        } catch (e: Exception) {
            // Permission may not be granted
            floatingBallView = null
            layoutParams = null
        }
    }

    private fun updatePosition(dx: Int, dy: Int) {
        val params = layoutParams ?: return
        params.x += dx
        params.y += dy
        try {
            windowManager?.updateViewLayout(floatingBallView, params)
        } catch (_: Exception) {}
    }

    private fun snapToEdge() {
        val params = layoutParams ?: return
        val wm = windowManager ?: return

        val displayMetrics = resources.displayMetrics
        val screenWidth = displayMetrics.widthPixels

        // Snap to nearest edge
        val centerX = params.x + (floatingBallView?.ballSizePx ?: 0) / 2
        val targetX = if (centerX < screenWidth / 2) 0 else screenWidth - (floatingBallView?.ballSizePx ?: 0)

        // Animate snap
        val startX = params.x
        val animator = android.animation.ValueAnimator.ofInt(startX, targetX).apply {
            duration = 200L
            addUpdateListener {
                params.x = it.animatedValue as Int
                try {
                    wm.updateViewLayout(floatingBallView, params)
                } catch (_: Exception) {}
            }
            start()
        }
    }

    private fun openChat() {
        val intent = Intent(this, MainActivity::class.java).apply {
            action = ACTION_OPEN_CHAT
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        startActivity(intent)
    }

    private fun observeInterventions() {
        interventionJob = lifecycleScope.launch {
            InterventionBus.events.collect { event ->
                when (event) {
                    is InterventionEvent.MildReminder,
                    is InterventionEvent.ModerateIntervention,
                    is InterventionEvent.SevereIntervention -> {
                        floatingBallView?.startPulseAnimation()
                        // Stop pulse after 10 seconds
                        lifecycleScope.launch {
                            kotlinx.coroutines.delay(10_000L)
                            floatingBallView?.stopPulseAnimation()
                        }
                    }
                }
            }
        }
    }

    private fun removeFloatingBall() {
        floatingBallView?.let {
            try {
                windowManager?.removeView(it)
            } catch (_: Exception) {}
        }
        floatingBallView = null
        layoutParams = null
    }

    override fun onDestroy() {
        super.onDestroy()
        interventionJob?.cancel()
        removeFloatingBall()
    }
}
