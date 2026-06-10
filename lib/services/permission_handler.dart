import 'package:flutter/material.dart';
import 'overlay_bridge.dart';

enum PermissionState { unknown, granted, denied }

class PermissionStatus {
  final PermissionState overlay;
  final PermissionState writeSettings;
  final PermissionState accessibility;
  final PermissionState batteryOptimization;

  const PermissionStatus({
    this.overlay = PermissionState.unknown,
    this.writeSettings = PermissionState.unknown,
    this.accessibility = PermissionState.unknown,
    this.batteryOptimization = PermissionState.unknown,
  });

  bool get allGranted =>
      overlay == PermissionState.granted &&
      writeSettings == PermissionState.granted &&
      accessibility == PermissionState.granted;

  bool get allForBackground =>
      overlay == PermissionState.granted &&
      batteryOptimization == PermissionState.granted;

  int get grantedCount => [
    overlay,
    writeSettings,
    accessibility,
  ].where((s) => s == PermissionState.granted).length;

  int get totalCount => 3;
}

class PermissionHandler extends ChangeNotifier {
  PermissionStatus _status = const PermissionStatus();
  PermissionStatus get status => _status;

  Future<void> checkPermissions() async {
    final overlay = await OverlayBridge.hasOverlayPermission();
    final writeSettings = await OverlayBridge.hasWriteSettingsPermission();
    final accessibility = await OverlayBridge.hasAccessibilityPermission();
    final batteryOpt = await OverlayBridge.hasBatteryOptimizationPermission();

    _status = PermissionStatus(
      overlay: overlay ? PermissionState.granted : PermissionState.denied,
      writeSettings: writeSettings ? PermissionState.granted : PermissionState.denied,
      accessibility: accessibility ? PermissionState.granted : PermissionState.denied,
      batteryOptimization: batteryOpt ? PermissionState.granted : PermissionState.denied,
    );
    notifyListeners();
  }

  Future<void> requestOverlayPermission() async {
    final had = _status.overlay == PermissionState.granted;
    await OverlayBridge.requestOverlayPermission();
    await Future.delayed(const Duration(milliseconds: 500));
    await checkPermissions();
    if (!had && _status.overlay == PermissionState.granted) {
      notifyListeners();
    }
  }

  Future<void> requestWriteSettingsPermission() async {
    await OverlayBridge.requestWriteSettingsPermission();
    await Future.delayed(const Duration(milliseconds: 500));
    await checkPermissions();
  }

  Future<void> requestAccessibilityPermission() async {
    await OverlayBridge.openAccessibilitySettings();
  }

  Future<void> requestBatteryOptimizationPermission() async {
    await OverlayBridge.requestBatteryOptimizationPermission();
    await Future.delayed(const Duration(milliseconds: 500));
    await checkPermissions();
  }
}
