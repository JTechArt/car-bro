import 'package:flutter/material.dart';
import 'package:intl/intl.dart';
import '../../../../core/theme/app_theme.dart';

final _sampleHistory = [
  {'date': '28 May 2026', 'client': 'Ani P.', 'service': 'Standard Wash', 'payout': 4400.0, 'status': 'COMPLETED'},
  {'date': '27 May 2026', 'client': 'Karen G.', 'service': 'Quick Wash', 'payout': 2800.0, 'status': 'COMPLETED'},
];

class OrderHistoryScreen extends StatelessWidget {
  const OrderHistoryScreen({super.key});

  @override
  Widget build(BuildContext context) {
    final fmt = NumberFormat('#,##0', 'en_US');
    return Scaffold(
      appBar: AppBar(title: const Text('Order History')),
      body: _sampleHistory.isEmpty
          ? const Center(child: Text('No completed orders yet'))
          : ListView.separated(
              itemCount: _sampleHistory.length,
              separatorBuilder: (_, __) => const Divider(height: 1),
              itemBuilder: (_, i) {
                final o = _sampleHistory[i];
                return ListTile(
                  title: Text(o['service'] as String,
                      style: const TextStyle(fontWeight: FontWeight.bold)),
                  subtitle: Text('${o['client']} • ${o['date']}'),
                  trailing: Column(
                    mainAxisAlignment: MainAxisAlignment.center,
                    crossAxisAlignment: CrossAxisAlignment.end,
                    children: [
                      Text('${fmt.format(o['payout'])} AMD',
                          style: const TextStyle(fontWeight: FontWeight.bold, color: AppTheme.success)),
                      Container(
                        padding: const EdgeInsets.symmetric(horizontal: 6, vertical: 2),
                        decoration: BoxDecoration(
                          color: Colors.green.shade100, borderRadius: BorderRadius.circular(6)),
                        child: Text('COMPLETED',
                            style: TextStyle(color: Colors.green.shade800,
                                fontSize: 10, fontWeight: FontWeight.bold)),
                      ),
                    ],
                  ),
                );
              },
            ),
    );
  }
}
