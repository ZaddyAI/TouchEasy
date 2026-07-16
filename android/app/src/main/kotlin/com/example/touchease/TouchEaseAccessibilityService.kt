package com.example.touchease

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

class TouchEaseAccessibilityService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            val pkg = event.packageName?.toString() ?: return

            val isSystemDialog = pkg == "com.android.permissioncontroller" ||
                    pkg == "com.google.android.permissioncontroller" ||
                    pkg == "com.android.systemui" ||
                    pkg == "com.android.packageinstaller"

            if (isSystemDialog) {
                OverlayService.currentService?.temporarilyHideOverlay()
            } else {
                OverlayService.currentService?.restoreOverlayIfHidden()
            }
        }
    }

    override fun onInterrupt() {}

    override fun onDestroy() {
        super.onDestroy()
        instance = null
    }

    companion object {
        @Volatile
        var instance: TouchEaseAccessibilityService? = null
    }
}
