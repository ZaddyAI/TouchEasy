package com.example.touchease

import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.common.MethodChannel

class MainActivity : FlutterActivity() {
    private val CHANNEL = "com.example.touchease/overlay"

    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)

        MethodChannel(flutterEngine.dartExecutor.binaryMessenger, CHANNEL).setMethodCallHandler { call, result ->
            when (call.method) {
                "hasOverlayPermission" -> {
                    result.success(OverlayPermissionHelper.hasOverlayPermission(this))
                }
                "hasWriteSettingsPermission" -> {
                    result.success(OverlayPermissionHelper.hasWriteSettingsPermission(this))
                }
                "hasAccessibilityPermission" -> {
                    result.success(OverlayPermissionHelper.hasAccessibilityServiceEnabled(this))
                }
                "requestOverlayPermission" -> {
                    OverlayPermissionHelper.requestOverlayPermission(this)
                    result.success(null)
                }
                "requestWriteSettingsPermission" -> {
                    OverlayPermissionHelper.requestWriteSettingsPermission(this)
                    result.success(null)
                }
                "openAccessibilitySettings" -> {
                    OverlayPermissionHelper.openAccessibilitySettings(this)
                    result.success(null)
                }
                "hasBatteryOptimizationPermission" -> {
                    result.success(OverlayPermissionHelper.hasBatteryOptimizationPermission(this))
                }
                "requestBatteryOptimizationPermission" -> {
                    OverlayPermissionHelper.requestBatteryOptimizationPermission(this)
                    result.success(null)
                }
                "startOverlayService" -> {
                    OverlayService.start(this)
                    result.success(null)
                }
                "stopOverlayService" -> {
                    OverlayService.stop(this)
                    result.success(null)
                }
                "isOverlayRunning" -> {
                    result.success(OverlayService.isRunning)
                }
                "hideOverlay" -> {
                    OverlayService.currentService?.temporarilyHideOverlay()
                    result.success(null)
                }
                "showOverlay" -> {
                    OverlayService.currentService?.restoreOverlayIfHidden()
                    result.success(null)
                }
                "isOverlayHidden" -> {
                    result.success(OverlayService.wasAutoHidden)
                }
                "updateOverlaySettings" -> {
                    val args = call.arguments as? Map<String, Any>
                    if (args != null) {
                        PreferencesManager.getInstance(this).apply {
                            args["overlayOpacity"]?.let { saveInt("overlay_opacity", it as Int) }
                            args["panelOpacity"]?.let { saveInt("panel_opacity", it as Int) }
                            args["overlaySizeDp"]?.let { saveInt("overlay_size_dp", it as Int) }
                            args["themeColor"]?.let { saveString("theme_color", it as String) }
                            args["textColor"]?.let { saveString("text_color", it as String) }
                            @Suppress("UNCHECKED_CAST")
                            (args["enabled_buttons"] as? List<String>)?.let { list ->
                                saveStringSet("enabled_buttons", list.toSet())
                            }
                            args["button_order"]?.let { saveString("button_order", it as String) }
                        }
                    }
                    OverlayService.updateOverlay()
                    result.success(null)
                }
                else -> result.notImplemented()
            }
        }
    }
}
