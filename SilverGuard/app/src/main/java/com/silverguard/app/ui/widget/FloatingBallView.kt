package com.silverguard.app.ui.widget

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.ViewConfiguration
import android.view.View
import android.view.animation.OvershootInterpolator
import kotlin.math.min
import kotlin.math.sqrt

class FloatingBallView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    val ballSizePx = (56 * context.resources.displayMetrics.density).toInt()

    // Gradient colors matching app theme (warm orange)
    private val colorStart = Color.parseColor("#FF6D00")
    private val colorEnd = Color.parseColor("#E65100")

    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val highlightPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    // Pulse animation
    private var pulseScale = 1f
    private var isPulsing = false
    private var pulseAnimator: ValueAnimator? = null

    // Semi-transparent when idle
    private var idleAlpha = 0.7f
    private var currentAlpha = idleAlpha

    // Touch handling
    private var touchStartX = 0f
    private var touchStartY = 0f
    private var isDragging = false

    private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop

    // Callbacks
    var onTap: (() -> Unit)? = null
    var onDrag: ((dx: Int, dy: Int) -> Unit)? = null
    var onDragEnd: (() -> Unit)? = null

    init {
        textPaint.color = Color.WHITE
        textPaint.textSize = 28f * context.resources.displayMetrics.density / 2
        textPaint.textAlign = Paint.Align.CENTER
        textPaint.isFakeBoldText = true

        shadowPaint.color = Color.parseColor("#33000000")
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        setMeasuredDimension(ballSizePx, ballSizePx)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val cx = width / 2f
        val cy = height / 2f
        val radius = (min(width, height) / 2f - 2f) * pulseScale

        // Shadow
        shadowPaint.shader = RadialGradient(
            cx, cy + 4f, radius,
            Color.parseColor("#40000000"), Color.TRANSPARENT, Shader.TileMode.CLAMP
        )
        canvas.drawCircle(cx, cy + 4f, radius, shadowPaint)

        // Background gradient
        bgPaint.shader = LinearGradient(
            0f, 0f, width.toFloat(), height.toFloat(),
            colorStart, colorEnd, Shader.TileMode.CLAMP
        )
        bgPaint.alpha = (currentAlpha * 255).toInt()
        canvas.drawCircle(cx, cy, radius, bgPaint)

        // Center highlight
        highlightPaint.shader = RadialGradient(
            cx - radius * 0.3f, cy - radius * 0.3f, radius * 0.6f,
            Color.parseColor("#40FFFFFF"), Color.TRANSPARENT, Shader.TileMode.CLAMP
        )
        highlightPaint.alpha = (currentAlpha * 255).toInt()
        canvas.drawCircle(cx, cy, radius, highlightPaint)

        // Text "聊"
        textPaint.alpha = (currentAlpha * 255).toInt()
        val textY = cy - (textPaint.descent() + textPaint.ascent()) / 2f
        canvas.drawText("聊", cx, textY, textPaint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                touchStartX = event.rawX
                touchStartY = event.rawY
                isDragging = false
                currentAlpha = 1f
                invalidate()
                return true
            }

            MotionEvent.ACTION_MOVE -> {
                val dx = event.rawX - touchStartX
                val dy = event.rawY - touchStartY
                val dist = sqrt(dx * dx + dy * dy)

                if (dist > touchSlop) {
                    isDragging = true
                    onDrag?.invoke(dx.toInt(), dy.toInt())
                    touchStartX = event.rawX
                    touchStartY = event.rawY
                }
                return true
            }

            MotionEvent.ACTION_UP -> {
                currentAlpha = idleAlpha
                invalidate()

                if (!isDragging) {
                    onTap?.invoke()
                } else {
                    onDragEnd?.invoke()
                }
                isDragging = false
                return true
            }

            MotionEvent.ACTION_CANCEL -> {
                currentAlpha = idleAlpha
                isDragging = false
                invalidate()
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    fun startPulseAnimation() {
        if (isPulsing) return
        isPulsing = true
        pulseAnimator?.cancel()
        pulseAnimator = ValueAnimator.ofFloat(1f, 1.15f, 1f).apply {
            duration = 800L
            repeatMode = ValueAnimator.REVERSE
            repeatCount = ValueAnimator.INFINITE
            interpolator = OvershootInterpolator()
            addUpdateListener {
                pulseScale = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    fun stopPulseAnimation() {
        isPulsing = false
        pulseAnimator?.cancel()
        pulseAnimator = null
        pulseScale = 1f
        invalidate()
    }

    fun setIdleAlpha(alpha: Float) {
        idleAlpha = alpha
        currentAlpha = alpha
        invalidate()
    }
}
