package com.example.touchease

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Settings

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val prefs = PreferencesManager.getInstance(context)
            if (prefs.getBoolean("start_on_boot", true) &&
                Settings.canDrawOverlays(context)
            ) {
                OverlayService.start(context)
            }
        }
    }
}
