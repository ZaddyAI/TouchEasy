package com.example.touchease

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.content.Context
import android.graphics.*
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager

class ControlPanelView(context: Context) : View(context) {

    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.argb(40, 0, 0, 0)
        setShadowLayer(dpToPx(15f), 0f, dpToPx(8f), Color.argb(50, 0, 0, 0))
    }
    private val btnBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.argb(180, 255, 255, 255)
    }
    private val btnBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dpToPx(1f)
        color = Color.argb(30, 255, 255, 255)
    }
    private val iconPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dpToPx(2.5f)
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        color = Color.argb(200, 60, 60, 70)
    }
    private val iconFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.argb(200, 60, 60, 70)
    }
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        color = Color.argb(180, 0, 0, 0)
    }

    private val bgRect = RectF()
    private val shadowRect = RectF()
    private val iconRect = RectF()
    private val cornerRadius = dpToPx(28f)
    private val btnRadius = dpToPx(20f)

    private var isShowing = false

    data class ActionConfig(val id: String, val label: String, val draw: (Canvas, RectF) -> Unit, val action: () -> Unit)

    private val allActions = listOf(
        ActionConfig("power", "Power", { c, r -> drawPowerIcon(c, r) }, { AccessibilityActionRunner.runPowerDialog() }),
        ActionConfig("volume_up", "Vol +", { c, r -> drawVolumeUpIcon(c, r) }, { AccessibilityActionRunner.runVolumeUp(context) }),
        ActionConfig("volume_down", "Vol \u2212", { c, r -> drawVolumeDownIcon(c, r) }, { AccessibilityActionRunner.runVolumeDown(context) }),
        ActionConfig("screenshot", "Shot", { c, r -> drawScreenshotIcon(c, r) }, { AccessibilityActionRunner.runScreenshot() }),
        ActionConfig("brightness", "Bright", { c, r -> drawBrightnessIcon(c, r) }, { AccessibilityActionRunner.runBrightness(context) }),
        ActionConfig("home", "Home", { c, r -> drawHomeIcon(c, r) }, { AccessibilityActionRunner.runHome(context) }),
        ActionConfig("back", "Back", { c, r -> drawBackIcon(c, r) }, { AccessibilityActionRunner.runBack() }),
        ActionConfig("recents", "Recent", { c, r -> drawRecentsIcon(c, r) }, { AccessibilityActionRunner.runRecents() }),
        ActionConfig("lock", "Lock", { c, r -> drawLockIcon(c, r) }, { AccessibilityActionRunner.runLock() }),
    )
    private val actions = mutableListOf<ActionConfig>()
    private val buttonRects = mutableListOf<RectF>()
    private val columns = 3

    init {
        setLayerType(LAYER_TYPE_SOFTWARE, null) // Required for robust shadows
    }

    fun show(windowManager: WindowManager, anchor: View) {
        if (isShowing) return
        isShowing = true
        loadAppearance()

        val padding = dpToPx(20f)
        val btnSize = dpToPx(64f)
        val spacing = dpToPx(16f)
        val rows = (actions.size + columns - 1) / columns
        
        val panelW = columns * btnSize + (columns - 1) * spacing + padding * 2
        val panelH = rows * (btnSize + dpToPx(28f)) + (rows - 1) * spacing + padding * 2
        val shadowPadding = dpToPx(20f)

        val dm = resources.displayMetrics
        val px = (dm.widthPixels - (panelW + shadowPadding * 2).toInt()) / 2
        val py = (dm.heightPixels - (panelH + shadowPadding * 2).toInt()) / 2

        val params = WindowManager.LayoutParams(
            (panelW + shadowPadding * 2).toInt(), (panelH + shadowPadding * 2).toInt(),
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = px
            y = py
        }

        windowManager.addView(this, params)

        scaleX = 0.8f
        scaleY = 0.8f
        alpha = 0f
        AnimatorSet().apply {
            playTogether(
                ObjectAnimator.ofFloat(this@ControlPanelView, "scaleX", 0.8f, 1f),
                ObjectAnimator.ofFloat(this@ControlPanelView, "scaleY", 0.8f, 1f),
                ObjectAnimator.ofFloat(this@ControlPanelView, "alpha", 0f, 1f),
            )
            duration = 200
            start()
        }
    }

    fun dismiss(windowManager: WindowManager) {
        if (!isShowing) return
        isShowing = false
        try {
            if (isAttachedToWindow) windowManager.removeView(this)
        } catch (_: Exception) {}
    }

    override fun onDraw(canvas: Canvas) {
        val sp = dpToPx(20f) // shadow padding
        bgRect.set(sp, sp, width.toFloat() - sp, height.toFloat() - sp)
        
        // Draw shadow
        canvas.drawRoundRect(bgRect, cornerRadius, cornerRadius, shadowPaint)
        
        // Draw background
        canvas.drawRoundRect(bgRect, cornerRadius, cornerRadius, bgPaint)

        val padding = dpToPx(20f)
        val btnSize = dpToPx(64f)
        val spacing = dpToPx(16f)
        val labelOffset = dpToPx(28f)
        val labelSize = dpToPx(12f)
        val startY = sp + padding
        val startX = sp + padding
        
        buttonRects.clear()

        actions.forEachIndexed { i, config ->
            val row = i / columns
            val col = i % columns
            val cx = startX + col * (btnSize + spacing) + btnSize / 2
            val cy = startY + row * (btnSize + spacing + labelOffset) + btnSize / 2
            val l = cx - btnSize / 2
            val t = cy - btnSize / 2

            val rect = RectF(l, t, l + btnSize, t + btnSize)
            buttonRects.add(rect)

            canvas.drawRoundRect(rect, btnRadius, btnRadius, btnBgPaint)
            canvas.drawRoundRect(rect, btnRadius, btnRadius, btnBorderPaint)

            val iconPad = dpToPx(16f)
            iconRect.set(l + iconPad, t + iconPad, l + btnSize - iconPad, t + btnSize - iconPad)
            config.draw(canvas, iconRect)

            labelPaint.textSize = labelSize
            canvas.drawText(config.label, cx, t + btnSize + labelOffset - dpToPx(4f), labelPaint)
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN) {
            for (i in buttonRects.indices) {
                if (buttonRects[i].contains(event.x, event.y)) {
                    actions[i].action()
                    OverlayService.currentService?.dismissControlPanel()
                    return true
                }
            }
            OverlayService.currentService?.dismissControlPanel()
            return true
        }
        return super.onTouchEvent(event)
    }

    private fun dpToPx(dp: Float): Float = dp * resources.displayMetrics.density

    fun updateAppearance() {
        loadAppearance()
        invalidate()
    }

    private fun loadAppearance() {
        val prefs = PreferencesManager.getInstance(context)
        val enabled = prefs.getStringSet("enabled_buttons", setOf(
            "power", "volume_up", "volume_down", "screenshot", "brightness",
            "home", "back", "recents", "lock"
        ))
        actions.clear()
        for (a in allActions) {
            if (a.id in enabled) {
                actions.add(a)
            }
        }
        val colorHex = prefs.getString("theme_color", "#FFFFFF")
        val color = parseColor(colorHex)
        val panelOpacity = prefs.getInt("panel_opacity", 90).coerceIn(0, 100)
        bgPaint.color = Color.argb(
            (panelOpacity * 2.55f).toInt().coerceIn(0, 255),
            Color.red(color), Color.green(color), Color.blue(color)
        )

        val textHex = prefs.getString("text_color", "#3C3C46")
        val textColor = parseColor(textHex)
        val luminance = 0.299f * Color.red(color) + 0.587f * Color.green(color) + 0.114f * Color.blue(color)
        val isDark = luminance < 128f

        iconPaint.color = textColor
        iconFillPaint.color = textColor
        labelPaint.color = Color.argb(220, Color.red(textColor), Color.green(textColor), Color.blue(textColor))
        
        val btnBg = if (isDark) Color.argb(40, 255, 255, 255) else Color.argb(140, 255, 255, 255)
        val btnBorder = if (isDark) Color.argb(60, 255, 255, 255) else Color.argb(100, 255, 255, 255)

        btnBgPaint.color = btnBg
        btnBorderPaint.color = btnBorder
    }

    private fun parseColor(hex: String): Int {
        val c = hex.replace("#", "")
        return Color.parseColor("#FF$c")
    }

    // Modernized Icons
    private fun drawPowerIcon(c: Canvas, r: RectF) {
        val cx = r.centerX()
        val cy = r.centerY()
        val rad = minOf(r.width(), r.height()) * 0.45f
        val path = Path().apply {
            addArc(RectF(cx - rad, cy - rad, cx + rad, cy + rad), -60f, 300f)
        }
        c.drawPath(path, iconPaint)
        c.drawLine(cx, cy - rad * 0.9f, cx, cy + rad * 0.1f, iconPaint)
    }

    private fun drawSpeaker(c: Canvas, r: RectF, isPlus: Boolean) {
        val cx = r.centerX()
        val cy = r.centerY()
        val s = minOf(r.width(), r.height())
        val h = s * 0.35f
        val w = s * 0.25f
        
        // Smoother speaker body
        val path = Path().apply {
            moveTo(cx + w * 0.2f, cy - h)
            lineTo(cx - w * 0.3f, cy - h * 0.4f)
            lineTo(cx - w * 0.8f, cy - h * 0.4f)
            lineTo(cx - w * 0.8f, cy + h * 0.4f)
            lineTo(cx - w * 0.3f, cy + h * 0.4f)
            lineTo(cx + w * 0.2f, cy + h)
            close()
        }
        c.drawPath(path, iconFillPaint)

        // Sound waves
        iconPaint.style = Paint.Style.STROKE
        val arcRect1 = RectF(cx + w * 0.3f, cy - h * 0.4f, cx + w * 0.8f, cy + h * 0.4f)
        c.drawArc(arcRect1, -45f, 90f, false, iconPaint)
        val arcRect2 = RectF(cx + w * 0.1f, cy - h * 0.7f, cx + w * 1.3f, cy + h * 0.7f)
        c.drawArc(arcRect2, -45f, 90f, false, iconPaint)

        // +/- signs
        val plusSize = s * 0.1f
        val px = cx + w * 1.8f
        val py = cy
        iconPaint.strokeWidth = dpToPx(2f)
        if (isPlus) {
            c.drawLine(px - plusSize, py, px + plusSize, py, iconPaint)
            c.drawLine(px, py - plusSize, px, py + plusSize, iconPaint)
        } else {
            c.drawLine(px - plusSize, py, px + plusSize, py, iconPaint)
        }
        iconPaint.strokeWidth = dpToPx(2.5f)
    }

    private fun drawVolumeUpIcon(c: Canvas, r: RectF) = drawSpeaker(c, r, true)
    private fun drawVolumeDownIcon(c: Canvas, r: RectF) = drawSpeaker(c, r, false)

    private fun drawScreenshotIcon(c: Canvas, r: RectF) {
        val pad = dpToPx(2f)
        val rr = RectF(r.left + pad, r.top + pad * 2, r.right - pad, r.bottom - pad)
        iconPaint.style = Paint.Style.STROKE
        c.drawRoundRect(rr, dpToPx(6f), dpToPx(6f), iconPaint)

        val lensR = minOf(rr.width(), rr.height()) * 0.25f
        c.drawCircle(rr.centerX(), rr.centerY(), lensR, iconPaint)
        
        iconFillPaint.style = Paint.Style.FILL
        c.drawCircle(rr.right - dpToPx(6f), rr.top + dpToPx(6f), dpToPx(1.5f), iconFillPaint)
    }

    private fun drawBrightnessIcon(c: Canvas, r: RectF) {
        val cx = r.centerX()
        val cy = r.centerY()
        val rad = minOf(r.width(), r.height()) * 0.22f
        c.drawCircle(cx, cy, rad, iconPaint)

        val rayLen = minOf(r.width(), r.height()) * 0.12f
        val innerR = rad * 1.5f
        for (i in 0..7) {
            val angle = Math.toRadians((i * 45).toDouble())
            val sx = (cx + innerR * Math.cos(angle)).toFloat()
            val sy = (cy + innerR * Math.sin(angle)).toFloat()
            val ex = (cx + (innerR + rayLen) * Math.cos(angle)).toFloat()
            val ey = (cy + (innerR + rayLen) * Math.sin(angle)).toFloat()
            c.drawLine(sx, sy, ex, ey, iconPaint)
        }
    }

    private fun drawHomeIcon(c: Canvas, r: RectF) {
        val cx = r.centerX()
        val cy = r.centerY()
        val s = minOf(r.width(), r.height())
        val roofH = s * 0.28f
        val bodyH = s * 0.35f
        val bodyW = s * 0.4f

        val path = Path().apply {
            moveTo(cx, cy - roofH)
            lineTo(cx - bodyW, cy + roofH * 0.2f)
            moveTo(cx, cy - roofH)
            lineTo(cx + bodyW, cy + roofH * 0.2f)
        }
        c.drawPath(path, iconPaint)

        val bodyR = RectF(cx - bodyW * 0.7f, cy - roofH * 0.2f, cx + bodyW * 0.7f, cy + bodyH)
        val bodyPath = Path().apply {
            moveTo(bodyR.left, bodyR.top)
            lineTo(bodyR.left, bodyR.bottom - dpToPx(4f))
            quadTo(bodyR.left, bodyR.bottom, bodyR.left + dpToPx(4f), bodyR.bottom)
            lineTo(bodyR.right - dpToPx(4f), bodyR.bottom)
            quadTo(bodyR.right, bodyR.bottom, bodyR.right, bodyR.bottom - dpToPx(4f))
            lineTo(bodyR.right, bodyR.top)
        }
        c.drawPath(bodyPath, iconPaint)
    }

    private fun drawBackIcon(c: Canvas, r: RectF) {
        val cx = r.centerX()
        val cy = r.centerY()
        val s = minOf(r.width(), r.height())
        val arrowS = s * 0.35f
        
        val path = Path().apply {
            moveTo(cx + arrowS * 0.5f, cy - arrowS)
            lineTo(cx - arrowS * 0.5f, cy)
            lineTo(cx + arrowS * 0.5f, cy + arrowS)
        }
        c.drawPath(path, iconPaint)
        c.drawLine(cx - arrowS * 0.5f, cy, cx + arrowS * 0.8f, cy, iconPaint)
    }

    private fun drawRecentsIcon(c: Canvas, r: RectF) {
        val cx = r.centerX()
        val cy = r.centerY()
        val s = minOf(r.width(), r.height())
        val bw = s * 0.35f
        val bh = s * 0.45f
        val offset = s * 0.12f

        c.drawRoundRect(RectF(cx - bw + offset, cy - bh + offset, cx + offset, cy + offset), dpToPx(4f), dpToPx(4f), iconPaint)
        c.drawRoundRect(RectF(cx - offset, cy - offset, cx + bw - offset, cy + bh - offset), dpToPx(4f), dpToPx(4f), iconPaint)
    }

    private fun drawLockIcon(c: Canvas, r: RectF) {
        val cx = r.centerX()
        val cy = r.centerY()
        val s = minOf(r.width(), r.height())
        val bodyW = s * 0.4f
        val bodyH = s * 0.3f
        val shackleR = s * 0.18f

        val bodyR = RectF(cx - bodyW / 2, cy - bodyH * 0.1f, cx + bodyW / 2, cy + bodyH)
        c.drawRoundRect(bodyR, dpToPx(6f), dpToPx(6f), iconPaint)

        val shacklePath = Path().apply {
            moveTo(cx - shackleR, cy - bodyH * 0.1f)
            lineTo(cx - shackleR, cy - shackleR * 1.5f)
            arcTo(RectF(cx - shackleR, cy - shackleR * 2.5f, cx + shackleR, cy - shackleR * 0.5f), 180f, 180f, false)
            lineTo(cx + shackleR, cy - bodyH * 0.1f)
        }
        c.drawPath(shacklePath, iconPaint)
        
        c.drawCircle(cx, cy + bodyH * 0.45f, dpToPx(2f), iconFillPaint)
    }
}
