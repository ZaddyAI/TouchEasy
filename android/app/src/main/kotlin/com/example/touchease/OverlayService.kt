package com.example.touchease

import android.app.*
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager
import androidx.core.app.NotificationCompat

class OverlayService : Service() {

    private lateinit var windowManager: WindowManager
    private lateinit var overlayView: OverlayView
    private var controlPanel: ControlPanelView? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        createNotificationChannel()
        currentService = this
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }

        val notification = buildNotification()
        startForeground(NOTIFICATION_ID, notification)

        if (!::overlayView.isInitialized) {
            overlayView = OverlayView(this)
            addFloatingButton()
        }

        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        removeFloatingButton()
        dismissControlPanel()
        currentService = null
        super.onDestroy()
        isRunning = false
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "TouchEase Overlay",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "TouchEase is active. Tap the floating button."
                setSound(null, null)
            }
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val stopIntent = Intent(this, OverlayService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPendingIntent = PendingIntent.getService(
            this, 0, stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("TouchEase")
            .setContentText("TouchEase is active. Tap the floating button.")
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setSilent(true)
            .setOngoing(true)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Stop", stopPendingIntent)
            .build()
    }

    private fun addFloatingButton() {
        val prefs = PreferencesManager.getInstance(this)
        val sizeDp = prefs.getInt("overlay_size_dp", 56)
        val sizePx = dpToPx(sizeDp)
        val savedX = prefs.getInt("overlay_x", 0)
        val savedY = prefs.getInt("overlay_y", 0)

        val params = WindowManager.LayoutParams(
            sizePx, sizePx,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = savedX
            y = savedY
        }

        overlayView.layoutParams = params
        windowManager.addView(overlayView, params)
    }

    private fun removeFloatingButton() {
        if (::overlayView.isInitialized && overlayView.isAttachedToWindow) {
            try {
                windowManager.removeView(overlayView)
            } catch (_: Exception) {}
        }
    }

    fun showControlPanel() {
        if (controlPanel != null && controlPanel?.isAttachedToWindow == true) {
            dismissControlPanel()
            return
        }
        controlPanel = null
        controlPanel = ControlPanelView(this).apply {
            show(windowManager, overlayView)
        }
    }

    fun dismissControlPanel() {
        controlPanel?.dismiss(windowManager)
        controlPanel = null
    }

    fun onOverlayMoved(x: Int, y: Int) {
        val prefs = PreferencesManager.getInstance(this)
        prefs.saveInt("overlay_x", x)
        prefs.saveInt("overlay_y", y)
    }

    private fun dpToPx(dp: Int): Int {
        val density = resources.displayMetrics.density
        return (dp * density).toInt()
    }

    companion object {
        private const val CHANNEL_ID = "touchease_overlay_channel"
        private const val NOTIFICATION_ID = 1001
        private const val ACTION_STOP = "com.example.touchease.STOP_OVERLAY"

        @Volatile
        var isRunning = false
            private set

        fun start(context: Context) {
            val intent = Intent(context, OverlayService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
            isRunning = true
        }

        fun stop(context: Context) {
            val intent = Intent(context, OverlayService::class.java)
            context.stopService(intent)
            isRunning = false
        }

        @Volatile
        var currentService: OverlayService? = null
            private set

        fun updateOverlay() {
            val svc = currentService ?: return
            if (!svc::overlayView.isInitialized) return
            val prefs = PreferencesManager.getInstance(svc)
            val newSizeDp = prefs.getInt("overlay_size_dp", 56)
            val density = svc.resources.displayMetrics.density
            val newSizePx = (newSizeDp * density).toInt()
            val params = svc.overlayView.layoutParams as WindowManager.LayoutParams
            params.width = newSizePx
            params.height = newSizePx
            svc.windowManager.updateViewLayout(svc.overlayView, params)
            svc.overlayView.updateAppearance()
            svc.controlPanel?.updateAppearance()
        }
    }
}
