import 'package:flutter/material.dart';
import '../models/settings.dart';

class ButtonReorderList extends StatefulWidget {
  final Set<String> enabledIds;
  final List<String> order;
  final void Function(Set<String> enabled, List<String> order) onChanged;

  const ButtonReorderList({
    super.key,
    required this.enabledIds,
    required this.order,
    required this.onChanged,
  });

  @override
  State<ButtonReorderList> createState() => _ButtonReorderListState();
}

class _ButtonReorderListState extends State<ButtonReorderList> {
  late List<String> _order;
  late Set<String> _enabled;

  @override
  void initState() {
    super.initState();
    _order = List.from(widget.order);
    _enabled = Set.from(widget.enabledIds);
  }

  void _emit() => widget.onChanged(Set.from(_enabled), List.from(_order));

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);

    return Container(
      decoration: BoxDecoration(
        color: theme.cardTheme.color,
        borderRadius: BorderRadius.circular(20),
        border: Border.all(
          color: theme.colorScheme.outline.withValues(alpha: 0.1),
        ),
        boxShadow: [
          BoxShadow(
            color: theme.shadowColor.withValues(alpha: 0.05),
            blurRadius: 10,
            offset: const Offset(0, 4),
          ),
        ],
      ),
      clipBehavior: Clip.antiAlias,
      child: ReorderableListView.builder(
        shrinkWrap: true,
        physics: const NeverScrollableScrollPhysics(),
        itemCount: _order.length,
        proxyDecorator: (child, index, animation) => Material(
          elevation: 8,
          color: Colors.transparent,
          shadowColor: theme.shadowColor.withValues(alpha: 0.2),
          child: child,
        ),
        onReorder: (oldIndex, newIndex) {
          setState(() {
            if (newIndex > oldIndex) newIndex--;
            final item = _order.removeAt(oldIndex);
            _order.insert(newIndex, item);
          });
          _emit();
        },
        itemBuilder: (context, index) {
          final id = _order[index];
          final button = ActionButton.values.firstWhere(
            (b) => b.id == id,
            orElse: () => ActionButton.power,
          );
          final enabled = _enabled.contains(id);

          return Container(
            key: ValueKey(id),
            decoration: BoxDecoration(
              color: theme.cardTheme.color,
              border: Border(
                bottom: index < _order.length - 1
                    ? BorderSide(
                        color: theme.colorScheme.outline.withValues(alpha: 0.1),
                      )
                    : BorderSide.none,
              ),
            ),
            child: ListTile(
              contentPadding: const EdgeInsets.symmetric(
                horizontal: 16,
                vertical: 4,
              ),
              leading: Container(
                padding: const EdgeInsets.all(8),
                decoration: BoxDecoration(
                  color: enabled
                      ? theme.colorScheme.primary.withValues(alpha: 0.1)
                      : theme.colorScheme.onSurface.withValues(alpha: 0.05),
                  shape: BoxShape.circle,
                ),
                child: Icon(
                  button.icon,
                  color: enabled
                      ? theme.colorScheme.primary
                      : theme.colorScheme.onSurfaceVariant,
                ),
              ),
              title: Text(
                button.label,
                style: TextStyle(
                  fontWeight: enabled ? FontWeight.w600 : FontWeight.normal,
                  color: enabled
                      ? theme.colorScheme.onSurface
                      : theme.colorScheme.onSurfaceVariant,
                ),
              ),
              trailing: Row(
                mainAxisSize: MainAxisSize.min,
                children: [
                  Switch(
                    value: enabled,
                    activeTrackColor: theme.colorScheme.primary,
                    onChanged: (v) {
                      setState(() {
                        if (v) {
                          _enabled.add(id);
                        } else {
                          _enabled.remove(id);
                        }
                      });
                      _emit();
                    },
                  ),
                  const SizedBox(width: 8),
                  Icon(
                    Icons.drag_indicator_rounded,
                    color: theme.colorScheme.onSurfaceVariant.withValues(
                      alpha: 0.5,
                    ),
                  ),
                ],
              ),
            ),
          );
        },
      ),
    );
  }
}
