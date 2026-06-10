import 'package:flutter/foundation.dart';
import 'package:shared_preferences/shared_preferences.dart';
import '../models/settings.dart';

class SettingsProvider extends ChangeNotifier {
  AppSettings _settings = const AppSettings();
  AppSettings get settings => _settings;

  Future<void> load() async {
    final prefs = await SharedPreferences.getInstance();
    _settings = AppSettings(
      overlayOpacity: prefs.getInt('overlay_opacity') ?? 55,
      panelOpacity: prefs.getInt('panel_opacity') ?? 90,
      overlaySizeDp: prefs.getInt('overlay_size_dp') ?? 56,
      overlayX: prefs.getInt('overlay_x') ?? 0,
      overlayY: prefs.getInt('overlay_y') ?? 0,
      themeColor: prefs.getString('theme_color') ?? '#FFFFFF',
      textColor: prefs.getString('text_color') ?? '#3C3C46',
      panelTheme: prefs.getString('panel_theme') ?? 'auto',
      enabledButtons: prefs.getStringList('enabled_buttons')?.toSet() ??
          AppSettings.defaultEnabledButtons,
      buttonOrder: prefs.getString('button_order') ??
          AppSettings.defaultButtonOrder,
      startOnBoot: prefs.getBool('start_on_boot') ?? true,
    );
    notifyListeners();
  }

  Future<void> save() async {
    final prefs = await SharedPreferences.getInstance();
    await prefs.setInt('overlay_opacity', _settings.overlayOpacity);
    await prefs.setInt('overlay_size_dp', _settings.overlaySizeDp);
    await prefs.setInt('overlay_x', _settings.overlayX);
    await prefs.setInt('overlay_y', _settings.overlayY);
    await prefs.setString('theme_color', _settings.themeColor);
    await prefs.setString('panel_theme', _settings.panelTheme);
    await prefs.setStringList(
        'enabled_buttons', _settings.enabledButtons.toList());
    await prefs.setString('button_order', _settings.buttonOrder);
    await prefs.setBool('start_on_boot', _settings.startOnBoot);
    notifyListeners();
  }

  Future<void> update(AppSettings Function(AppSettings) updater) async {
    _settings = updater(_settings);
    await save();
  }
}
