import 'package:flutter/material.dart';
import 'package:flutter_colorpicker/flutter_colorpicker.dart';

class ColorPicker extends StatelessWidget {
  final String selectedColor;
  final ValueChanged<String> onChanged;

  const ColorPicker({
    super.key,
    required this.selectedColor,
    required this.onChanged,
  });

  Color _parse(String hex) {
    hex = hex.replaceFirst('#', '');
    return Color(int.parse('FF$hex', radix: 16));
  }

  String _format(Color c) {
    final r = (c.r * 255).round();
    final g = (c.g * 255).round();
    final b = (c.b * 255).round();
    return '#${r.toRadixString(16).padLeft(2, '0').toUpperCase()}'
        '${g.toRadixString(16).padLeft(2, '0').toUpperCase()}'
        '${b.toRadixString(16).padLeft(2, '0').toUpperCase()}';
  }

  @override
  Widget build(BuildContext context) {
    final color = _parse(selectedColor);
    final isLight = color.computeLuminance() > 0.5;
    final theme = Theme.of(context);

    return InkWell(
      onTap: () => _openPicker(context),
      borderRadius: BorderRadius.circular(24),
      child: Container(
        width: 48,
        height: 48,
        decoration: BoxDecoration(
          color: color,
          shape: BoxShape.circle,
          border: Border.all(
            color: theme.colorScheme.outline.withValues(alpha: 0.2), 
            width: 3,
          ),
          boxShadow: [
            BoxShadow(
              color: color.withValues(alpha: 0.4), 
              blurRadius: 8, 
              offset: const Offset(0, 3),
            ),
          ],
        ),
        child: Icon(
          Icons.colorize_rounded, 
          color: isLight ? Colors.black87 : Colors.white, 
          size: 20,
        ),
      ),
    );
  }

  void _openPicker(BuildContext context) {
    Color picked = _parse(selectedColor);
    final theme = Theme.of(context);

    showDialog(
      context: context,
      builder: (ctx) {
        return AlertDialog(
          title: Text(
            'Select Color',
            style: theme.textTheme.titleLarge?.copyWith(fontWeight: FontWeight.bold),
          ),
          shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(24)),
          contentPadding: const EdgeInsets.fromLTRB(24, 20, 24, 24),
          content: SingleChildScrollView(
            child: BlockPicker(
              pickerColor: picked,
              onColorChanged: (c) {
                picked = c;
                onChanged(_format(c));
                Navigator.pop(ctx);
              },
              availableColors: [
                Colors.white,
                Colors.grey.shade200,
                Colors.grey.shade400,
                Colors.grey.shade600,
                Colors.grey.shade800,
                Colors.black,
                const Color(0xFF1a1a2e),
                const Color(0xFF263238),
                Colors.red,
                Colors.red.shade700,
                Colors.pink,
                Colors.pink.shade700,
                Colors.purple,
                Colors.purple.shade700,
                Colors.deepPurple,
                Colors.deepPurple.shade700,
                Colors.indigo,
                Colors.indigo.shade700,
                Colors.blue,
                Colors.blue.shade700,
                Colors.lightBlue,
                Colors.lightBlue.shade700,
                Colors.cyan,
                Colors.cyan.shade700,
                Colors.teal,
                Colors.teal.shade700,
                Colors.green,
                Colors.green.shade700,
                Colors.lightGreen,
                Colors.lightGreen.shade700,
                Colors.lime,
                Colors.lime.shade700,
                Colors.yellow,
                Colors.yellow.shade700,
                Colors.amber,
                Colors.amber.shade700,
                Colors.orange,
                Colors.deepOrange,
                Colors.deepOrange.shade700,
                Colors.brown,
                Colors.brown.shade700,
                Colors.blueGrey,
                Colors.blueGrey.shade700,
              ],
            ),
          ),
        );
      },
    );
  }
}
