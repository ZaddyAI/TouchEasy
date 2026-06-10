import 'package:flutter/material.dart';

class AppSettings {
  final int overlayOpacity;
  final int panelOpacity;
  final int overlaySizeDp;
  final int overlayX;
  final int overlayY;
  final String themeColor;
  final String textColor;
  final String panelTheme;
  final Set<String> enabledButtons;
  final String buttonOrder;
  final bool startOnBoot;

  const AppSettings({
    this.overlayOpacity = 55,
    this.panelOpacity = 90,
    this.overlaySizeDp = 56,
    this.overlayX = 0,
    this.overlayY = 0,
    this.themeColor = '#FFFFFF',
    this.textColor = '#3C3C46',
    this.panelTheme = 'auto',
    this.enabledButtons = defaultEnabledButtons,
    this.buttonOrder = defaultButtonOrder,
    this.startOnBoot = true,
  });

  static const defaultEnabledButtons = {
    'power',
    'volume_up',
    'volume_down',
    'screenshot',
    'brightness',
    'home',
    'back',
    'recents',
    'lock',
  };

  static const defaultButtonOrder =
      'power,volume_up,volume_down,screenshot,brightness,home,back,recents,lock';

  AppSettings copyWith({
    int? overlayOpacity,
    int? panelOpacity,
    int? overlaySizeDp,
    int? overlayX,
    int? overlayY,
    String? themeColor,
    String? textColor,
    String? panelTheme,
    Set<String>? enabledButtons,
    String? buttonOrder,
    bool? startOnBoot,
  }) {
    return AppSettings(
      overlayOpacity: overlayOpacity ?? this.overlayOpacity,
      panelOpacity: panelOpacity ?? this.panelOpacity,
      overlaySizeDp: overlaySizeDp ?? this.overlaySizeDp,
      overlayX: overlayX ?? this.overlayX,
      overlayY: overlayY ?? this.overlayY,
      themeColor: themeColor ?? this.themeColor,
      textColor: textColor ?? this.textColor,
      panelTheme: panelTheme ?? this.panelTheme,
      enabledButtons: enabledButtons ?? this.enabledButtons,
      buttonOrder: buttonOrder ?? this.buttonOrder,
      startOnBoot: startOnBoot ?? this.startOnBoot,
    );
  }

  Map<String, dynamic> toMap() => {
    'overlay_opacity': overlayOpacity,
    'panel_opacity': panelOpacity,
    'overlay_size_dp': overlaySizeDp,
    'overlay_x': overlayX,
    'overlay_y': overlayY,
    'theme_color': themeColor,
    'text_color': textColor,
    'panel_theme': panelTheme,
    'enabled_buttons': enabledButtons.toList(),
    'button_order': buttonOrder,
    'start_on_boot': startOnBoot,
  };
}

enum ActionButton {
  power('Power Menu', Icons.power_settings_new),
  volume_up('Volume Up', Icons.volume_up),
  volume_down('Volume Down', Icons.volume_down),
  screenshot('Screenshot', Icons.screenshot),
  brightness('Brightness', Icons.brightness_6),
  home('Home', Icons.home),
  back('Back', Icons.arrow_back),
  recents('Recents', Icons.swap_horiz),
  lock('Lock Screen', Icons.lock);

  final String label;
  final IconData icon;
  const ActionButton(this.label, this.icon);

  String get id => name;
}
