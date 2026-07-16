import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import '../services/overlay_bridge.dart';
import '../services/settings_provider.dart';
import '../widgets/color_picker.dart';
import '../widgets/button_reorder_list.dart';
import '../widgets/floating_preview.dart';

class SettingsScreen extends StatelessWidget {
  const SettingsScreen({super.key});

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    return Scaffold(
      appBar: AppBar(
        title: const Text('Settings'),
        centerTitle: true,
        elevation: 0,
        backgroundColor: Colors.transparent,
      ),
      body: Consumer<SettingsProvider>(
        builder: (context, provider, _) {
          final s = provider.settings;
          return ListView(
            padding: const EdgeInsets.symmetric(horizontal: 24, vertical: 16),
            children: [
              const FloatingPreview(),
              const SizedBox(height: 32),

              _SectionHeader(title: 'Appearance', icon: Icons.palette_outlined),
              const SizedBox(height: 8),
              _SettingsCard(
                child: Column(
                  children: [
                    _SliderTile(
                      title: 'Overlay Opacity',
                      value: s.overlayOpacity.toDouble(),
                      min: 20,
                      max: 100,
                      label: '${s.overlayOpacity}%',
                      onChanged: (v) => provider.update(
                        (s) => s.copyWith(overlayOpacity: v.round()),
                      ),
                    ),
                    const Divider(height: 1, indent: 0),
                    _SliderTile(
                      title: 'Panel Opacity',
                      value: s.panelOpacity.toDouble(),
                      min: 20,
                      max: 100,
                      label: '${s.panelOpacity}%',
                      onChanged: (v) => provider.update(
                        (s) => s.copyWith(panelOpacity: v.round()),
                      ),
                    ),
                    const Divider(height: 1, indent: 0),
                    _SliderTile(
                      title: 'Button Size',
                      value: s.overlaySizeDp.toDouble(),
                      min: 40,
                      max: 80,
                      label: '${s.overlaySizeDp}dp',
                      onChanged: (v) => provider.update(
                        (s) => s.copyWith(overlaySizeDp: v.round()),
                      ),
                    ),
                  ],
                ),
              ),
              const SizedBox(height: 16),
              _SettingsCard(
                child: Padding(
                  padding: const EdgeInsets.all(16),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text(
                        'Background Color',
                        style: theme.textTheme.bodyLarge?.copyWith(
                          fontWeight: FontWeight.w600,
                        ),
                      ),
                      const SizedBox(height: 8),
                      ColorPicker(
                        selectedColor: s.themeColor,
                        onChanged: (c) => provider.update(
                          (s) => s.copyWith(themeColor: c),
                        ),
                      ),
                      const SizedBox(height: 24),
                      Text(
                        'Text & Icon Color',
                        style: theme.textTheme.bodyLarge?.copyWith(
                          fontWeight: FontWeight.w600,
                        ),
                      ),
                      const SizedBox(height: 8),
                      ColorPicker(
                        selectedColor: s.textColor,
                        onChanged: (c) => provider.update(
                          (s) => s.copyWith(textColor: c),
                        ),
                      ),
                      const SizedBox(height: 24),
                      Text(
                        'Panel Theme',
                        style: theme.textTheme.bodyLarge?.copyWith(
                          fontWeight: FontWeight.w600,
                        ),
                      ),
                      const SizedBox(height: 8),
                      SegmentedButton<String>(
                        segments: const [
                          ButtonSegment(
                            value: 'light',
                            label: Text('Light'),
                          ),
                          ButtonSegment(value: 'dark', label: Text('Dark')),
                          ButtonSegment(value: 'auto', label: Text('Auto')),
                        ],
                        selected: {s.panelTheme},
                        onSelectionChanged: (v) => provider.update(
                          (s) => s.copyWith(panelTheme: v.first),
                        ),
                        style: SegmentedButton.styleFrom(
                          shape: const RoundedRectangleBorder(
                            borderRadius: BorderRadius.zero,
                          ),
                        ),
                      ),
                    ],
                  ),
                ),
              ),
              const SizedBox(height: 32),

              _SectionHeader(title: 'Actions', icon: Icons.touch_app_outlined),
              const SizedBox(height: 8),
              ButtonReorderList(
                enabledIds: s.enabledButtons,
                order: s.buttonOrder.split(','),
                onChanged: (enabled, order) => provider.update(
                  (s) => s.copyWith(
                    enabledButtons: enabled,
                    buttonOrder: order.join(','),
                  ),
                ),
              ),
              const SizedBox(height: 32),

              _SectionHeader(
                title: 'Behavior',
                icon: Icons.settings_suggest_outlined,
              ),
              const SizedBox(height: 8),
              _SettingsCard(
                child: SwitchListTile(
                  contentPadding: const EdgeInsets.symmetric(
                    horizontal: 16,
                    vertical: 8,
                  ),
                  title: const Text(
                    'Start on Boot',
                    style: TextStyle(fontWeight: FontWeight.w600),
                  ),
                  subtitle: const Text(
                    'Automatically start overlay after device restart',
                  ),
                  value: s.startOnBoot,
                  activeTrackColor: theme.colorScheme.primary,
                  onChanged: (v) =>
                      provider.update((s) => s.copyWith(startOnBoot: v)),
                ),
              ),
              const SizedBox(height: 32),

              FilledButton.icon(
                onPressed: () => _applyAndClose(context),
                icon: const Icon(Icons.check_rounded),
                label: const Text('Apply Settings'),
                style: FilledButton.styleFrom(
                  padding: const EdgeInsets.symmetric(vertical: 20),
                  textStyle: const TextStyle(
                    fontSize: 12,
                    fontWeight: FontWeight.w500,
                    letterSpacing: 0.1 * 12,
                  ),
                  shape: const RoundedRectangleBorder(
                    borderRadius: BorderRadius.zero,
                  ),
                ),
              ),
              const SizedBox(height: 40),
            ],
          );
        },
      ),
    );
  }

  void _applyAndClose(BuildContext context) {
    final s = Provider.of<SettingsProvider>(context, listen: false).settings;
    OverlayBridge.updateOverlaySettings({
      'overlayOpacity': s.overlayOpacity,
      'panelOpacity': s.panelOpacity,
      'overlaySizeDp': s.overlaySizeDp,
      'themeColor': s.themeColor,
      'textColor': s.textColor,
      'enabled_buttons': s.enabledButtons.toList(),
      'button_order': s.buttonOrder,
    });
    Navigator.pop(context);
  }
}

class _SectionHeader extends StatelessWidget {
  final String title;
  final IconData icon;

  const _SectionHeader({required this.title, required this.icon});

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    return Padding(
      padding: const EdgeInsets.only(left: 8),
      child: Row(
        children: [
          Icon(icon, color: theme.colorScheme.primary, size: 20),
          const SizedBox(width: 8),
          Text(
            title,
            style: theme.textTheme.labelLarge?.copyWith(
              color: theme.colorScheme.primary,
            ),
          ),
        ],
      ),
    );
  }
}

class _SettingsCard extends StatelessWidget {
  final Widget child;
  const _SettingsCard({required this.child});

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    return Container(
      decoration: BoxDecoration(
        color: theme.cardTheme.color,
        borderRadius: BorderRadius.zero,
        border: Border.all(
          color: theme.colorScheme.outline.withValues(alpha: 0.15),
          width: 1,
        ),
      ),
      child: child,
    );
  }
}

class _SliderTile extends StatelessWidget {
  final String title;
  final double value;
  final double min;
  final double max;
  final String label;
  final ValueChanged<double> onChanged;

  const _SliderTile({
    required this.title,
    required this.value,
    required this.min,
    required this.max,
    required this.label,
    required this.onChanged,
  });

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    return Padding(
      padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 12),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Row(
            mainAxisAlignment: MainAxisAlignment.spaceBetween,
            children: [
              Text(title, style: theme.textTheme.bodyLarge?.copyWith(fontWeight: FontWeight.w600)),
              Text(
                label,
                style: theme.textTheme.bodyLarge?.copyWith(
                  color: theme.colorScheme.primary,
                  fontWeight: FontWeight.w600,
                ),
              ),
            ],
          ),
          const SizedBox(height: 8),
          SliderTheme(
            data: SliderThemeData(
              trackHeight: 6,
              activeTrackColor: theme.colorScheme.primary,
              inactiveTrackColor: theme.colorScheme.primaryContainer,
              thumbColor: theme.colorScheme.primary,
              overlayColor: theme.colorScheme.primary.withValues(alpha: 0.2),
              thumbShape: const RoundSliderThumbShape(enabledThumbRadius: 10),
            ),
            child: Slider(
              value: value,
              min: min,
              max: max,
              onChanged: onChanged,
            ),
          ),
        ],
      ),
    );
  }
}
