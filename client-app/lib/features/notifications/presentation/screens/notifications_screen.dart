import 'package:flutter/material.dart';
import '../../../../core/theme/app_theme.dart';

final _sampleNotifications = [
  {'title': 'Washer assigned', 'body': 'Armen K. is on his way to you', 'read': false},
  {'title': 'Order complete', 'body': 'Your car is clean! Tap to review', 'read': false},
  {'title': 'Dispute resolved', 'body': 'Your dispute has been resolved in your favor', 'read': true},
];

class NotificationsScreen extends StatelessWidget {
  const NotificationsScreen({super.key});

  @override
  Widget build(BuildContext context) => Scaffold(
    appBar: AppBar(title: const Text('Notifications'),
        actions: [TextButton(onPressed: () {}, child: const Text('Mark all read'))]),
    body: ListView.separated(
      itemCount: _sampleNotifications.length,
      separatorBuilder: (_, __) => const Divider(height: 1),
      itemBuilder: (_, i) {
        final n = _sampleNotifications[i];
        return ListTile(
          leading: CircleAvatar(
            backgroundColor: n['read'] as bool ? Colors.grey.shade200 : AppTheme.primary.withOpacity(0.15),
            child: Icon(Icons.notifications, color: n['read'] as bool ? Colors.grey : AppTheme.primary, size: 20),
          ),
          title: Text(n['title'] as String,
              style: TextStyle(fontWeight: n['read'] as bool ? FontWeight.normal : FontWeight.bold)),
          subtitle: Text(n['body'] as String),
          tileColor: n['read'] as bool ? null : AppTheme.primary.withOpacity(0.03),
        );
      },
    ),
  );
}
