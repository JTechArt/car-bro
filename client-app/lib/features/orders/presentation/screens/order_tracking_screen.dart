// lib/features/orders/presentation/screens/order_tracking_screen.dart
import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';
import 'package:url_launcher/url_launcher.dart';
import '../../../../core/theme/app_theme.dart';

class OrderTrackingScreen extends StatelessWidget {
  final String orderId;
  const OrderTrackingScreen({super.key, required this.orderId});

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('Order Tracking'),
        actions: [
          IconButton(
            icon: const Icon(Icons.chat_bubble_outline),
            onPressed: () => context.push('/chat/$orderId'),
          ),
        ],
      ),
      body: Column(
        children: [
          Expanded(
            child: Container(
              color: Colors.grey.shade200,
              child: const Center(
                child: Column(
                  mainAxisAlignment: MainAxisAlignment.center,
                  children: [
                    Icon(Icons.map, size: 64, color: Colors.grey),
                    SizedBox(height: 8),
                    Text('Live tracking map', style: TextStyle(color: Colors.grey)),
                    SizedBox(height: 4),
                    Text('Washer is on the way', style: TextStyle(color: AppTheme.primary, fontWeight: FontWeight.w600)),
                  ],
                ),
              ),
            ),
          ),
          Container(
            padding: const EdgeInsets.all(16),
            color: Colors.white,
            child: Column(
              children: [
                Row(
                  children: [
                    const CircleAvatar(backgroundColor: AppTheme.primary, child: Text('AK', style: TextStyle(color: Colors.white))),
                    const SizedBox(width: 12),
                    const Expanded(
                      child: Column(crossAxisAlignment: CrossAxisAlignment.start, children: [
                        Text('Armen K.', style: TextStyle(fontWeight: FontWeight.bold)),
                        Text('ETA: ~6 min', style: TextStyle(color: AppTheme.textSecondary)),
                      ]),
                    ),
                    IconButton(
                      icon: const Icon(Icons.phone, color: AppTheme.primary),
                      onPressed: () => launchUrl(Uri.parse('tel:+37491234567')),
                    ),
                  ],
                ),
                const SizedBox(height: 16),
                const _StatusTimeline(currentStatus: 'EN_ROUTE'),
              ],
            ),
          ),
        ],
      ),
    );
  }
}

class _StatusTimeline extends StatelessWidget {
  final String currentStatus;
  const _StatusTimeline({required this.currentStatus});

  @override
  Widget build(BuildContext context) {
    final steps = ['ASSIGNED', 'EN_ROUTE', 'IN_PROGRESS', 'COMPLETED'];
    final currentIdx = steps.indexOf(currentStatus);
    return Row(
      children: steps.asMap().entries.map((e) {
        final isDone = e.key <= currentIdx;
        return Expanded(
          child: Column(
            children: [
              Container(
                width: 24, height: 24,
                decoration: BoxDecoration(color: isDone ? AppTheme.success : Colors.grey.shade300, shape: BoxShape.circle),
                child: isDone ? const Icon(Icons.check, color: Colors.white, size: 14) : null,
              ),
              const SizedBox(height: 4),
              Text(e.value.replaceAll('_', ' '),
                  style: TextStyle(fontSize: 9, color: isDone ? AppTheme.success : Colors.grey,
                      fontWeight: isDone ? FontWeight.bold : FontWeight.normal),
                  textAlign: TextAlign.center),
            ],
          ),
        );
      }).toList(),
    );
  }
}
