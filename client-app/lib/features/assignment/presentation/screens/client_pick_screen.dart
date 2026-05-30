import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';
import '../../../../core/theme/app_theme.dart';

const _sampleWashers = [
  {'name': 'Armen K.', 'rating': 4.8, 'jobs': 127, 'distanceKm': 1.2, 'etaMin': 5},
  {'name': 'Davit S.', 'rating': 4.6, 'jobs': 89, 'distanceKm': 1.8, 'etaMin': 7},
  {'name': 'Gor M.', 'rating': 4.3, 'jobs': 45, 'distanceKm': 2.4, 'etaMin': 10},
];

class ClientPickScreen extends StatelessWidget {
  const ClientPickScreen({super.key});

  @override
  Widget build(BuildContext context) => Scaffold(
    appBar: AppBar(title: const Text('Choose a Washer')),
    body: ListView.builder(
      padding: const EdgeInsets.all(16),
      itemCount: _sampleWashers.length,
      itemBuilder: (_, i) {
        final w = _sampleWashers[i];
        return Card(
          margin: const EdgeInsets.only(bottom: 12),
          shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(12)),
          child: ListTile(
            contentPadding: const EdgeInsets.all(16),
            leading: CircleAvatar(
              backgroundColor: AppTheme.primary,
              child: Text(w['name'].toString().substring(0, 1),
                  style: const TextStyle(color: Colors.white, fontWeight: FontWeight.bold)),
            ),
            title: Text(w['name'].toString(), style: const TextStyle(fontWeight: FontWeight.bold)),
            subtitle: Row(children: [
              const Icon(Icons.star, color: Colors.amber, size: 14),
              Text(' ${w['rating']}  •  ${w['jobs']} jobs  •  ${w['distanceKm']} km'),
            ]),
            trailing: Column(
              mainAxisAlignment: MainAxisAlignment.center,
              children: [
                Text('~${w['etaMin']} min',
                    style: const TextStyle(fontWeight: FontWeight.bold, color: AppTheme.primary)),
                const Text('ETA', style: TextStyle(fontSize: 11, color: Colors.grey)),
              ],
            ),
            onTap: () => context.go('/order-tracking/demo-order-id'),
          ),
        );
      },
    ),
  );
}
