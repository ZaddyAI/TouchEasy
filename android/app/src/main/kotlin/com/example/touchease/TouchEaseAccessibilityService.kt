package com.example.touchease

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

class TouchEaseAccessibilityService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}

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
