import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import '../../data/availability_repository.dart';
import '../../../home/presentation/providers/home_provider.dart';
import '../../../../core/theme/app_theme.dart';

class AutoOfflinedScreen extends ConsumerStatefulWidget {
  const AutoOfflinedScreen({super.key});
  @override
  ConsumerState<AutoOfflinedScreen> createState() => _State();
}

class _State extends ConsumerState<AutoOfflinedScreen> {
  bool _loading = false;

  @override
  Widget build(BuildContext context) => Scaffold(
    body: SafeArea(
      child: Padding(
        padding: const EdgeInsets.all(32),
        child: Column(
          mainAxisAlignment: MainAxisAlignment.center,
          children: [
            Container(
              width: 80, height: 80,
              decoration: BoxDecoration(
                  color: AppTheme.warning.withOpacity(0.1), shape: BoxShape.circle),
              child: const Icon(Icons.wifi_off, color: AppTheme.warning, size: 40),
            ),
            const SizedBox(height: 24),
            const Text('You were marked offline',
                style: TextStyle(fontWeight: FontWeight.bold, fontSize: 22),
                textAlign: TextAlign.center),
            const SizedBox(height: 12),
            Text(
              'You missed 2 consecutive requests without responding. '
              "Tap below when you're ready to go back online.",
              textAlign: TextAlign.center,
              style: TextStyle(color: AppTheme.textSecondary, height: 1.5),
            ),
            const SizedBox(height: 48),
            ElevatedButton(
              onPressed: _loading ? null : _reactivate,
              child: _loading
                  ? const CircularProgressIndicator(color: Colors.white)
                  : const Text("I'm Back & Ready"),
            ),
          ],
        ),
      ),
    ),
  );

  Future<void> _reactivate() async {
    setState(() => _loading = true);
    try {
      await ref.read(availabilityRepositoryProvider).reactivate();
      ref.read(isOnlineProvider.notifier).state = true;
      if (mounted) context.go('/home');
    } catch (e) {
      if (mounted) ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text('$e')));
    } finally { if (mounted) setState(() => _loading = false); }
  }
}
