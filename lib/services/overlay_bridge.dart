import 'package:flutter/services.dart';

class OverlayBridge {
  static const _channel = MethodChannel('com.example.touchease/overlay');

  static Future<bool> hasOverlayPermission() async {
    final result = await _channel.invokeMethod<bool>('hasOverlayPermission');
    return result ?? false;
  }

  static Future<bool> hasWriteSettingsPermission() async {
    final result = await _channel.invokeMethod<bool>(
      'hasWriteSettingsPermission',
    );
    return result ?? false;
  }

  static Future<bool> hasAccessibilityPermission() async {
    final result = await _channel.invokeMethod<bool>(
      'hasAccessibilityPermission',
    );
    return result ?? false;
  }

  static Future<void> requestOverlayPermission() async {
    await _channel.invokeMethod('requestOverlayPermission');
  }

  static Future<void> requestWriteSettingsPermission() async {
    await _channel.invokeMethod('requestWriteSettingsPermission');
  }

  static Future<void> openAccessibilitySettings() async {
    await _channel.invokeMethod('openAccessibilitySettings');
  }

  static Future<bool> hasBatteryOptimizationPermission() async {
    final result = await _channel.invokeMethod<bool>(
      'hasBatteryOptimizationPermission',
    );
    return result ?? false;
  }

  static Future<void> requestBatteryOptimizationPermission() async {
    await _channel.invokeMethod('requestBatteryOptimizationPermission');
  }

  static Future<void> startOverlayService() async {
    await _channel.invokeMethod('startOverlayService');
  }

  static Future<void> stopOverlayService() async {
    await _channel.invokeMethod('stopOverlayService');
  }

  static Future<bool> isOverlayRunning() async {
    final result = await _channel.invokeMethod<bool>('isOverlayRunning');
    return result ?? false;
  }

  static Future<void> hideOverlay() async {
    await _channel.invokeMethod('hideOverlay');
  }

  static Future<void> showOverlay() async {
    await _channel.invokeMethod('showOverlay');
  }

  static Future<bool> isOverlayHidden() async {
    final result = await _channel.invokeMethod<bool>('isOverlayHidden');
    return result ?? false;
  }

  static Future<void> updateOverlaySettings(
    Map<String, dynamic> settings,
  ) async {
    await _channel.invokeMethod('updateOverlaySettings', settings);
  }
}
