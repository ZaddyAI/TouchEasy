package com.example.touchease

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.*
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager

class OverlayView(context: Context) : View(context) {

    private var initialX = 0
    private var initialY = 0
    private var initialTouchX = 0f
    private var initialTouchY = 0f
    private var isDragging = false

    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dpToPx(1.5f)
        color = Color.argb(100, 255, 255, 255)
    }
    private val iconPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dpToPx(2f)
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.argb(20, 0, 0, 0)
        setShadowLayer(dpToPx(10f), 0f, dpToPx(4f), Color.argb(40, 0, 0, 0))
    }

    init {
        setLayerType(LAYER_TYPE_SOFTWARE, null)
        updateAppearance()
    }

    fun updateAppearance() {
        val prefs = PreferencesManager.getInstance(context)
        val opacity = prefs.getInt("overlay_opacity", 55)
        val colorHex = prefs.getString("theme_color", "#FFFFFF")
        val color = parseColor(colorHex)
        val textHex = prefs.getString("text_color", "#3C3C46")
        val textColor = parseColor(textHex)

        bgPaint.color = Color.argb(
            (opacity * 2.55f).toInt().coerceIn(0, 255),
            Color.red(color), Color.green(color), Color.blue(color)
        )
        iconPaint.color = textColor
        invalidate()
    }
    override fun onSizeChanged(w: Int, h: Int, oldW: Int, oldH: Int) {
        super.onSizeChanged(w, h, oldW, oldH)
    }

    override fun onDraw(canvas: Canvas) {
        val cx = width / 2f
        val cy = height / 2f
        val radius = minOf(cx, cy) - dpToPx(6f) // leave room for shadow blur
        val r = radius * 0.45f

        // Draw shadow layer behind the actual background
        canvas.drawCircle(cx, cy, radius, shadowPaint)
        
        // Draw the background
        canvas.drawCircle(cx, cy, radius, bgPaint)
        
        // Draw the subtle border
        canvas.drawCircle(cx, cy, radius, borderPaint)

        // Draw the inner floating icon symbol
        iconPaint.style = Paint.Style.STROKE
        canvas.drawCircle(cx, cy, r, iconPaint)

        iconPaint.style = Paint.Style.FILL
        canvas.drawCircle(cx, cy, r * 0.25f, iconPaint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val params = layoutParams as WindowManager.LayoutParams
        val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val service = OverlayService.currentService

        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                initialX = params.x
                initialY = params.y
                initialTouchX = event.rawX
                initialTouchY = event.rawY
                isDragging = false
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                val dx = event.rawX - initialTouchX
                val dy = event.rawY - initialTouchY
                if (Math.abs(dx) > dpToPx(4f) || Math.abs(dy) > dpToPx(4f)) {
                    isDragging = true
                }
                params.x = (initialX + dx).toInt()
                params.y = (initialY + dy).toInt()
                wm.updateViewLayout(this, params)
                return true
            }
            MotionEvent.ACTION_UP -> {
                if (isDragging) {
                    snapToEdge(params, wm)
                    service?.onOverlayMoved(params.x, params.y)
                } else {
                    service?.showControlPanel()
                }
                return true
            }
            MotionEvent.ACTION_CANCEL -> {
                isDragging = false
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    private fun snapToEdge(params: WindowManager.LayoutParams, wm: WindowManager) {
        val displayMetrics = resources.displayMetrics
        val screenWidth = displayMetrics.widthPixels
        val targetX = if (params.x + width / 2 < screenWidth / 2) 0 else screenWidth - width
        if (Math.abs(params.x - targetX) > dpToPx(10f)) {
            ValueAnimator.ofInt(params.x, targetX).apply {
                duration = 200
                addUpdateListener { anim ->
                    params.x = anim.animatedValue as Int
                    wm.updateViewLayout(this@OverlayView, params)
                }
                start()
            }
        }
    }

    private fun dpToPx(dp: Float): Float = dp * resources.displayMetrics.density

    private fun parseColor(hex: String): Int {
        val c = hex.replace("#", "")
        return Color.parseColor("#FF$c")
    }
}
