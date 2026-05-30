import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';
import 'package:intl/intl.dart';
import '../../../../core/theme/app_theme.dart';

class OrderCompleteScreen extends StatelessWidget {
  final String orderId;
  const OrderCompleteScreen({super.key, required this.orderId});

  @override
  Widget build(BuildContext context) {
    final fmt = NumberFormat('#,##0', 'en_US');
    return Scaffold(
      body: SafeArea(
        child: Padding(
          padding: const EdgeInsets.all(24),
          child: Column(
            mainAxisAlignment: MainAxisAlignment.center,
            children: [
              Container(
                width: 80, height: 80,
                decoration: const BoxDecoration(color: AppTheme.success, shape: BoxShape.circle),
                child: const Icon(Icons.check, color: Colors.white, size: 48),
              ),
              const SizedBox(height: 24),
              const Text('Your car is clean!',
                  style: TextStyle(fontWeight: FontWeight.bold, fontSize: 24)),
              const SizedBox(height: 8),
              Text('${fmt.format(5500)} AMD charged',
                  style: const TextStyle(color: AppTheme.textSecondary, fontSize: 16)),
              const SizedBox(height: 48),
              ElevatedButton(
                onPressed: () => context.push('/review/$orderId', extra: 'Armen K.'),
                child: const Text('Rate Your Washer'),
              ),
              const SizedBox(height: 12),
              TextButton(onPressed: () => context.go('/home'), child: const Text('Back to Home')),
            ],
          ),
        ),
      ),
    );
  }
}
