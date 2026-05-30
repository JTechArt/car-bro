import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';
import 'package:intl/intl.dart';
import '../../../../core/theme/app_theme.dart';

final _sampleOrders = [
  {'id': 'o1', 'date': '28 May 2026', 'service': 'Standard Wash', 'washer': 'Armen K.', 'amount': 5500.0, 'status': 'COMPLETED'},
  {'id': 'o2', 'date': '22 May 2026', 'service': 'Quick Wash', 'washer': 'Davit S.', 'amount': 3500.0, 'status': 'COMPLETED'},
  {'id': 'o3', 'date': '15 May 2026', 'service': 'Premium', 'washer': 'Gor M.', 'amount': 8000.0, 'status': 'DISPUTED'},
];

class OrderHistoryScreen extends StatelessWidget {
  const OrderHistoryScreen({super.key});

  @override
  Widget build(BuildContext context) {
    final fmt = NumberFormat('#,##0', 'en_US');
    return Scaffold(
      appBar: AppBar(title: const Text('My Orders')),
      body: ListView.separated(
        itemCount: _sampleOrders.length,
        separatorBuilder: (_, __) => const Divider(height: 1),
        itemBuilder: (_, i) {
          final o = _sampleOrders[i];
          final isDisputed = o['status'] == 'DISPUTED';
          return ListTile(
            title: Text(o['service'] as String, style: const TextStyle(fontWeight: FontWeight.bold)),
            subtitle: Text('${o['washer']} • ${o['date']}'),
            trailing: Column(
              mainAxisAlignment: MainAxisAlignment.center,
              crossAxisAlignment: CrossAxisAlignment.end,
              children: [
                Text('${fmt.format(o['amount'])} AMD', style: const TextStyle(fontWeight: FontWeight.w600)),
                Container(
                  padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 2),
                  decoration: BoxDecoration(
                    color: isDisputed ? Colors.orange.shade100 : Colors.green.shade100,
                    borderRadius: BorderRadius.circular(8),
                  ),
                  child: Text(o['status'] as String,
                      style: TextStyle(fontSize: 11, fontWeight: FontWeight.w600,
                          color: isDisputed ? Colors.orange.shade800 : Colors.green.shade800)),
                ),
              ],
            ),
            onTap: () {},
          );
        },
      ),
    );
  }
}
