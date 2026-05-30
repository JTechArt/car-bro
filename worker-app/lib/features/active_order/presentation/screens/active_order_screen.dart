import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';
import 'package:url_launcher/url_launcher.dart';
import '../../../../core/theme/app_theme.dart';

class ActiveOrderScreen extends StatelessWidget {
  final String orderId;
  const ActiveOrderScreen({super.key, required this.orderId});

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('Active Order'),
        actions: [
          IconButton(
            icon: const Icon(Icons.chat_bubble_outline),
            onPressed: () => context.push('/chat/order/$orderId'),
          ),
        ],
      ),
      body: Column(
        children: [
          Container(
            height: 200,
            color: Colors.grey.shade200,
            child: Center(
              child: Column(
                mainAxisAlignment: MainAxisAlignment.center,
                children: [
                  const Icon(Icons.map, size: 48, color: Colors.grey),
                  const Text('Navigation Map', style: TextStyle(color: Colors.grey)),
                  TextButton.icon(
                    icon: const Icon(Icons.directions),
                    label: const Text('Open in Maps'),
                    onPressed: () => launchUrl(
                      Uri.parse('https://maps.google.com/?q=40.1872,44.5152'),
                    ),
                  ),
                ],
              ),
            ),
          ),
          Expanded(
            child: Padding(
              padding: const EdgeInsets.all(16),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Card(
                    shape: RoundedRectangleBorder(
                      borderRadius: BorderRadius.circular(12),
                    ),
                    child: ListTile(
                      leading: const CircleAvatar(
                        backgroundColor: AppTheme.primary,
                        child: Text('A', style: TextStyle(color: Colors.white)),
                      ),
                      title: const Text(
                        'Client',
                        style: TextStyle(fontWeight: FontWeight.bold),
                      ),
                      subtitle: const Text('Client location'),
                      trailing: IconButton(
                        icon: const Icon(Icons.phone, color: AppTheme.primary),
                        onPressed: () =>
                            launchUrl(Uri.parse('tel:+37477123456')),
                      ),
                    ),
                  ),
                  const SizedBox(height: 16),
                  _OrderStatusBar(currentStatus: 'EN_ROUTE'),
                  const Spacer(),
                  ElevatedButton(
                    onPressed: () => context.push('/evidence-upload/$orderId'),
                    child: const Text('Start Wash → Upload Evidence'),
                  ),
                ],
              ),
            ),
          ),
        ],
      ),
    );
  }
}

class _OrderStatusBar extends StatelessWidget {
  final String currentStatus;
  const _OrderStatusBar({required this.currentStatus});

  @override
  Widget build(BuildContext context) {
    final steps = ['ASSIGNED', 'EN_ROUTE', 'IN_PROGRESS', 'COMPLETED'];
    final idx = steps.indexOf(currentStatus);
    return Row(
      children: steps.asMap().entries.map((e) {
        final done = e.key <= idx;
        return Expanded(
          child: Column(
            children: [
              Container(
                width: 28,
                height: 28,
                decoration: BoxDecoration(
                  color: done ? AppTheme.success : Colors.grey.shade200,
                  shape: BoxShape.circle,
                ),
                child: done
                    ? const Icon(Icons.check, color: Colors.white, size: 16)
                    : null,
              ),
              const SizedBox(height: 4),
              Text(
                e.value.replaceAll('_', ' '),
                style: TextStyle(
                  fontSize: 9,
                  color: done ? AppTheme.success : Colors.grey,
                  fontWeight: done ? FontWeight.bold : FontWeight.normal,
                ),
                textAlign: TextAlign.center,
              ),
            ],
          ),
        );
      }).toList(),
    );
  }
}
