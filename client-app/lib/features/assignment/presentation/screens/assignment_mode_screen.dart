import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';
import '../../../../core/theme/app_theme.dart';

class AssignmentModeScreen extends StatelessWidget {
  const AssignmentModeScreen({super.key});

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('How to assign your washer?')),
      body: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          children: [
            _ModeCard(emoji: '⚡', title: 'Quick', subtitle: 'System picks the nearest available washer automatically', onTap: () => context.push('/auto-assign')),
            const SizedBox(height: 12),
            _ModeCard(emoji: '📡', title: 'Broadcast', subtitle: 'All nearby washers see your request — first to accept wins', onTap: () => context.push('/broadcast')),
            const SizedBox(height: 12),
            _ModeCard(emoji: '👤', title: 'Pick Yourself', subtitle: 'Browse nearby washers by rating and ETA, choose your favourite', onTap: () => context.push('/client-pick')),
          ],
        ),
      ),
    );
  }
}

class _ModeCard extends StatelessWidget {
  final String emoji, title, subtitle;
  final VoidCallback onTap;
  const _ModeCard({required this.emoji, required this.title, required this.subtitle, required this.onTap});

  @override
  Widget build(BuildContext context) => Card(
    shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(16)),
    child: InkWell(
      onTap: onTap,
      borderRadius: BorderRadius.circular(16),
      child: Padding(
        padding: const EdgeInsets.all(20),
        child: Row(
          children: [
            Text(emoji, style: const TextStyle(fontSize: 36)),
            const SizedBox(width: 16),
            Expanded(child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(title, style: const TextStyle(fontWeight: FontWeight.bold, fontSize: 16)),
                const SizedBox(height: 4),
                Text(subtitle, style: TextStyle(color: AppTheme.textSecondary)),
              ],
            )),
            const Icon(Icons.chevron_right),
          ],
        ),
      ),
    ),
  );
}
