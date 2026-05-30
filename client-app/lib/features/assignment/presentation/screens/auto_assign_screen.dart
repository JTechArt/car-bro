import 'dart:async';
import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';
import '../../../../core/theme/app_theme.dart';

class AutoAssignScreen extends StatefulWidget {
  const AutoAssignScreen({super.key});
  @override
  State<AutoAssignScreen> createState() => _AutoAssignScreenState();
}

class _AutoAssignScreenState extends State<AutoAssignScreen> {
  Timer? _timer;

  @override
  void initState() {
    super.initState();
    _timer = Timer(const Duration(seconds: 3), () {
      if (mounted) context.go('/order-tracking/demo-order-id');
    });
  }

  @override
  void dispose() { _timer?.cancel(); super.dispose(); }

  @override
  Widget build(BuildContext context) => Scaffold(
    appBar: AppBar(title: const Text('Finding your washer...')),
    body: Center(
      child: Column(
        mainAxisAlignment: MainAxisAlignment.center,
        children: [
          const SizedBox(width: 80, height: 80, child: CircularProgressIndicator(strokeWidth: 6)),
          const SizedBox(height: 32),
          const Text('Finding your washer', style: TextStyle(fontSize: 20, fontWeight: FontWeight.bold)),
          const SizedBox(height: 8),
          Text('Estimated wait: ~2 min', style: TextStyle(color: AppTheme.textSecondary)),
          const SizedBox(height: 48),
          TextButton(onPressed: () => context.pop(), child: const Text('Cancel')),
        ],
      ),
    ),
  );
}
