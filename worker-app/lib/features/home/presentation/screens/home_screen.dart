import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:intl/intl.dart';
import '../providers/home_provider.dart';
import '../../../availability/data/availability_repository.dart';
import '../../../../core/theme/app_theme.dart';

class HomeScreen extends ConsumerWidget {
  const HomeScreen({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final isOnline = ref.watch(isOnlineProvider);
    final stats = ref.watch(dailyStatsProvider);
    final fmt = NumberFormat('#,##0', 'en_US');

    return Scaffold(
      appBar: AppBar(title: const Text('Car-bro')),
      body: Padding(
        padding: const EdgeInsets.all(24),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Card(
              shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(16)),
              elevation: 2,
              child: Padding(
                padding: const EdgeInsets.all(20),
                child: Row(
                  children: [
                    Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Text(isOnline ? 'You are Online' : 'You are Offline',
                            style: TextStyle(
                              fontWeight: FontWeight.bold, fontSize: 18,
                              color: isOnline ? AppTheme.success : AppTheme.textSecondary,
                            )),
                        Text(isOnline ? 'Accepting requests' : 'Not visible to clients',
                            style: const TextStyle(color: AppTheme.textSecondary)),
                      ],
                    ),
                    const Spacer(),
                    Transform.scale(
                      scale: 1.3,
                      child: Switch(
                        value: isOnline,
                        onChanged: (val) => _toggleOnline(ref, context, val),
                      ),
                    ),
                  ],
                ),
              ),
            ),
            const SizedBox(height: 24),
            const Text("Today's Performance",
                style: TextStyle(fontWeight: FontWeight.bold, fontSize: 16)),
            const SizedBox(height: 12),
            Row(
              children: [
                Expanded(child: _StatCard(
                  icon: Icons.check_circle_outline,
                  label: 'Jobs Done',
                  value: '${stats.jobsCompleted}',
                  color: AppTheme.success,
                )),
                const SizedBox(width: 12),
                Expanded(child: _StatCard(
                  icon: Icons.account_balance_wallet_outlined,
                  label: 'Earned',
                  value: '${fmt.format(stats.earnings)} AMD',
                  color: AppTheme.accent,
                )),
              ],
            ),
          ],
        ),
      ),
    );
  }

  Future<void> _toggleOnline(WidgetRef ref, BuildContext context, bool val) async {
    if (val) {
      final confirmed = await showDialog<bool>(
        context: context,
        builder: (_) => AlertDialog(
          title: const Text('Go Online?'),
          content: const Text('You will start receiving wash requests.'),
          actions: [
            TextButton(onPressed: () => Navigator.pop(context, false), child: const Text('Cancel')),
            ElevatedButton(onPressed: () => Navigator.pop(context, true), child: const Text('Go Online')),
          ],
        ),
      );
      if (confirmed != true) return;
    }
    try {
      await ref.read(availabilityRepositoryProvider).setOnline(val);
      ref.read(isOnlineProvider.notifier).state = val;
    } catch (e) {
      if (context.mounted) ScaffoldMessenger.of(context)
          .showSnackBar(SnackBar(content: Text('$e')));
    }
  }
}

class _StatCard extends StatelessWidget {
  final IconData icon;
  final String label;
  final String value;
  final Color color;
  const _StatCard({required this.icon, required this.label, required this.value, required this.color});

  @override
  Widget build(BuildContext context) => Container(
    padding: const EdgeInsets.all(16),
    decoration: BoxDecoration(
      color: color.withOpacity(0.1),
      borderRadius: BorderRadius.circular(12),
    ),
    child: Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Icon(icon, color: color),
        const SizedBox(height: 8),
        Text(value, style: TextStyle(fontWeight: FontWeight.bold, fontSize: 16, color: color)),
        Text(label, style: TextStyle(color: color.withOpacity(0.8), fontSize: 12)),
      ],
    ),
  );
}
