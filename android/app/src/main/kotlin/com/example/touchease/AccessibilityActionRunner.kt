package com.example.touchease

import android.accessibilityservice.AccessibilityService
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.os.Build
import android.os.PowerManager
import android.provider.Settings

object AccessibilityActionRunner {

    fun runPowerDialog() {
        TouchEaseAccessibilityService.instance?.performGlobalAction(
            AccessibilityService.GLOBAL_ACTION_POWER_DIALOG
        )
    }

    fun runVolumeUp(context: Context) {
        val audio = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        audio.adjustVolume(AudioManager.ADJUST_RAISE, AudioManager.FLAG_SHOW_UI)
    }

    fun runVolumeDown(context: Context) {
        val audio = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        audio.adjustVolume(AudioManager.ADJUST_LOWER, AudioManager.FLAG_SHOW_UI)
    }

    fun runScreenshot() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            TouchEaseAccessibilityService.instance?.performGlobalAction(
                AccessibilityService.GLOBAL_ACTION_TAKE_SCREENSHOT
            )
        }
    }

    fun runBrightness(context: Context) {
        val wm = context.getSystemService(Context.WINDOW_SERVICE) as android.view.WindowManager
        val lp = wm.defaultDisplay?.let {
            val brightness = Settings.System.getInt(
                context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, 128
            )
            val newBrightness = if (brightness < 200) brightness + 25 else 25
            Settings.System.putInt(
                context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, newBrightness
            )
        }
    }

    fun runHome(context: Context) {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(intent)
    }

    fun runBack() {
        TouchEaseAccessibilityService.instance?.performGlobalAction(
            AccessibilityService.GLOBAL_ACTION_BACK
        )
    }

    fun runRecents() {
        TouchEaseAccessibilityService.instance?.performGlobalAction(
            AccessibilityService.GLOBAL_ACTION_RECENTS
        )
    }

    fun runLock() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            TouchEaseAccessibilityService.instance?.performGlobalAction(
                AccessibilityService.GLOBAL_ACTION_LOCK_SCREEN
            )
        }
    }
}
