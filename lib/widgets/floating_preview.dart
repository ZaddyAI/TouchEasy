import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import '../services/settings_provider.dart';

class FloatingPreview extends StatelessWidget {
  const FloatingPreview({super.key});

  Color _parseColor(String hex) {
    hex = hex.replaceFirst('#', '');
    return Color(int.parse('FF$hex', radix: 16));
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final isDark = theme.brightness == Brightness.dark;

    return Consumer<SettingsProvider>(
      builder: (context, provider, _) {
        final s = provider.settings;
        final size = s.overlaySizeDp.toDouble();
        final opacity = s.overlayOpacity / 100.0;
        final bgColor = _parseColor(s.themeColor).withValues(alpha: opacity);
        final textColorColor = _parseColor(s.textColor);

        return Column(
          children: [
            Text(
              'Preview',
              style: theme.textTheme.labelLarge?.copyWith(
                color: theme.colorScheme.primary,
              ),
            ),
            const SizedBox(height: 16),
            Container(
              width: 200,
              height: 140,
              decoration: BoxDecoration(
                gradient: LinearGradient(
                  colors: isDark
                      ? [const Color(0xFF2C2C3E), const Color(0xFF1E1E2A)]
                      : [const Color(0xFFE2E8F0), const Color(0xFFCBD5E1)],
                  begin: Alignment.topLeft,
                  end: Alignment.bottomRight,
                ),
                borderRadius: BorderRadius.zero,
                border: Border.all(
                  color: isDark ? Colors.white12 : Colors.white60,
                  width: 1,
                ),
              ),
              child: Stack(
                alignment: Alignment.center,
                children: [
                  // Fake background elements to simulate a screen
                  Positioned(
                    top: 20,
                    left: 20,
                    child: Container(
                      width: 80,
                      height: 12,
                      decoration: BoxDecoration(
                        color: isDark ? Colors.white24 : Colors.black12,
                      ),
                    ),
                  ),
                  Positioned(
                    top: 40,
                    left: 20,
                    child: Container(
                      width: 120,
                      height: 12,
                      decoration: BoxDecoration(
                        color: isDark ? Colors.white12 : Colors.black12,
                      ),
                    ),
                  ),

                  // The actual floating button preview
                  AnimatedContainer(
                    duration: const Duration(milliseconds: 300),
                    width: size,
                    height: size,
                    decoration: BoxDecoration(
                      color: bgColor,
                      shape: BoxShape.circle,
                      border: Border.all(
                        color: Colors.white.withValues(alpha: 0.3),
                        width: 1,
                      ),
                    ),
                    child: Icon(
                      Icons.circle,
                      color: textColorColor,
                      size: size * 0.45,
                    ),
                  ),
                ],
              ),
            ),
          ],
        );
      },
    );
  }
}
