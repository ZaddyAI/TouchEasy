import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import 'package:google_fonts/google_fonts.dart';
import 'screens/home_screen.dart';
import 'services/permission_handler.dart';
import 'services/settings_provider.dart';

void main() {
  runApp(
    MultiProvider(
      providers: [
        ChangeNotifierProvider(create: (_) => PermissionHandler()),
        ChangeNotifierProvider(create: (_) => SettingsProvider()..load()),
      ],
      child: const TouchEaseApp(),
    ),
  );
}

class _TextStyles {
  static final ibmPlexSans = GoogleFonts.ibmPlexSans();
  static final inter = GoogleFonts.inter();
  static final jetBrainsMono = GoogleFonts.jetBrainsMono();

  static TextTheme get textTheme => TextTheme(
    displayLarge: ibmPlexSans.copyWith(
      fontSize: 64,
      fontWeight: FontWeight.w700,
      height: 72 / 64,
      letterSpacing: -0.02 * 64,
    ),
    headlineLarge: ibmPlexSans.copyWith(
      fontSize: 48,
      fontWeight: FontWeight.w600,
      height: 56 / 48,
      letterSpacing: -0.01 * 48,
    ),
    headlineMedium: ibmPlexSans.copyWith(
      fontSize: 32,
      fontWeight: FontWeight.w600,
      height: 40 / 32,
    ),
    headlineSmall: ibmPlexSans.copyWith(
      fontSize: 24,
      fontWeight: FontWeight.w500,
      height: 32 / 24,
    ),
    bodyLarge: inter.copyWith(
      fontSize: 18,
      fontWeight: FontWeight.w400,
      height: 28 / 18,
    ),
    bodyMedium: inter.copyWith(
      fontSize: 16,
      fontWeight: FontWeight.w400,
      height: 24 / 16,
    ),
    bodySmall: inter.copyWith(
      fontSize: 14,
      fontWeight: FontWeight.w400,
      height: 20 / 14,
    ),
    labelLarge: jetBrainsMono.copyWith(
      fontSize: 12,
      fontWeight: FontWeight.w500,
      height: 16 / 12,
      letterSpacing: 0.1 * 12,
    ),
  );
}

const _cardShape = RoundedRectangleBorder(borderRadius: BorderRadius.zero);

const _buttonShape = RoundedRectangleBorder(borderRadius: BorderRadius.zero);

const _surfaceDark = Color(0xFF131313);
const _surfaceDimDark = Color(0xFF131313);
const _surfaceBrightDark = Color(0xFF393939);
const _surfaceContainerLowestDark = Color(0xFF0e0e0e);
const _surfaceContainerLowDark = Color(0xFF1c1b1b);
const _surfaceContainerDark = Color(0xFF201f1f);
const _surfaceContainerHighDark = Color(0xFF2a2a2a);
const _surfaceContainerHighestDark = Color(0xFF353534);
const _onSurfaceDark = Color(0xFFe5e2e1);
const _onSurfaceVariantDark = Color(0xFFe6bcbd);
const _inverseSurfaceDark = Color(0xFFe5e2e1);
const _outlineDark = Color(0xFFad8888);
const _outlineVariantDark = Color(0xFF5d3f40);
const _primaryDark = Color(0xFFffb3b5);
const _onPrimaryDark = Color(0xFF680019);
const _primaryContainerDark = Color(0xFFff5167);
const _onPrimaryContainerDark = Color(0xFF5b0015);
const _inversePrimaryDark = Color(0xFFbe0036);
const _secondaryDark = Color(0xFFb9c7e4);
const _onSecondaryDark = Color(0xFF233148);
const _secondaryContainerDark = Color(0xFF3c4962);
const _onSecondaryContainerDark = Color(0xFFabb9d6);
const _tertiaryDark = Color(0xFF38debb);
const _onTertiaryDark = Color(0xFF00382d);
const _tertiaryContainerDark = Color(0xFF00a387);
const _onTertiaryContainerDark = Color(0xFF003026);
const _errorDark = Color(0xFFffb4ab);
const _onErrorDark = Color(0xFF690005);
const _errorContainerDark = Color(0xFF93000a);
const _onErrorContainerDark = Color(0xFFffdad6);

const _darkColorScheme = ColorScheme(
  brightness: Brightness.dark,
  surface: _surfaceDark,
  surfaceDim: _surfaceDimDark,
  surfaceBright: _surfaceBrightDark,
  surfaceContainerLowest: _surfaceContainerLowestDark,
  surfaceContainerLow: _surfaceContainerLowDark,
  surfaceContainer: _surfaceContainerDark,
  surfaceContainerHigh: _surfaceContainerHighDark,
  surfaceContainerHighest: _surfaceContainerHighestDark,
  onSurface: _onSurfaceDark,
  onSurfaceVariant: _onSurfaceVariantDark,
  inverseSurface: _inverseSurfaceDark,
  outline: _outlineDark,
  outlineVariant: _outlineVariantDark,
  primary: _primaryDark,
  onPrimary: _onPrimaryDark,
  primaryContainer: _primaryContainerDark,
  onPrimaryContainer: _onPrimaryContainerDark,
  inversePrimary: _inversePrimaryDark,
  secondary: _secondaryDark,
  onSecondary: _onSecondaryDark,
  secondaryContainer: _secondaryContainerDark,
  onSecondaryContainer: _onSecondaryContainerDark,
  tertiary: _tertiaryDark,
  onTertiary: _onTertiaryDark,
  tertiaryContainer: _tertiaryContainerDark,
  onTertiaryContainer: _onTertiaryContainerDark,
  error: _errorDark,
  onError: _onErrorDark,
  errorContainer: _errorContainerDark,
  onErrorContainer: _onErrorContainerDark,
);

class TouchEaseApp extends StatelessWidget {
  const TouchEaseApp({super.key});

  @override
  Widget build(BuildContext context) {
    final typography = _TextStyles.textTheme;

    return MaterialApp(
      title: 'TouchEase',
      debugShowCheckedModeBanner: false,
      theme: ThemeData(
        useMaterial3: true,
        brightness: Brightness.light,
        colorSchemeSeed: const Color(0xFFbe0036),
        textTheme: typography,
        scaffoldBackgroundColor: const Color(0xFFF8F9FA),
        cardTheme: CardThemeData(
          elevation: 0,
          shape: _cardShape,
          color: Colors.white,
        ),
      ),
      darkTheme: ThemeData(
        useMaterial3: true,
        brightness: Brightness.dark,
        colorScheme: _darkColorScheme,
        textTheme: typography,
        scaffoldBackgroundColor: _surfaceDark,
        cardTheme: CardThemeData(
          elevation: 0,
          shape: _cardShape,
          color: _surfaceContainerLowDark,
        ),
        filledButtonTheme: FilledButtonThemeData(
          style: FilledButton.styleFrom(
            shape: _buttonShape,
            padding: const EdgeInsets.symmetric(vertical: 20),
            textStyle: typography.labelLarge,
          ),
        ),
        outlinedButtonTheme: OutlinedButtonThemeData(
          style: OutlinedButton.styleFrom(
            shape: _buttonShape,
            side: BorderSide(color: _outlineDark.withValues(alpha: 0.5)),
            padding: const EdgeInsets.symmetric(vertical: 20),
            textStyle: typography.labelLarge,
          ),
        ),
        inputDecorationTheme: InputDecorationTheme(
          border: OutlineInputBorder(
            borderRadius: BorderRadius.zero,
            borderSide: BorderSide(color: _outlineDark.withValues(alpha: 0.3)),
          ),
          enabledBorder: OutlineInputBorder(
            borderRadius: BorderRadius.zero,
            borderSide: BorderSide(color: _outlineDark.withValues(alpha: 0.3)),
          ),
          focusedBorder: OutlineInputBorder(
            borderRadius: BorderRadius.zero,
            borderSide: const BorderSide(color: _primaryDark, width: 1.5),
          ),
        ),
        chipTheme: ChipThemeData(shape: _cardShape),
      ),
      themeMode: ThemeMode.system,
      home: const HomeScreen(),
    );
  }
}
