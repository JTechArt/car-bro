import 'package:flutter/material.dart';
import 'package:intl/intl.dart';
import '../../../../core/theme/app_theme.dart';

final _sampleJobs = [
  {'date': '28 May', 'client': 'Ani P.', 'service': 'Standard + Interior', 'total': 7000.0, 'payout': 5600.0},
  {'date': '28 May', 'client': 'Karen G.', 'service': 'Quick Wash', 'total': 3500.0, 'payout': 2800.0},
  {'date': '27 May', 'client': 'Aram S.', 'service': 'Quick Wash', 'total': 3500.0, 'payout': 2800.0},
];

class EarningsScreen extends StatefulWidget {
  const EarningsScreen({super.key});
  @override
  State<EarningsScreen> createState() => _EarningsScreenState();
}

class _EarningsScreenState extends State<EarningsScreen> {
  int _periodIndex = 0;
  final _periods = ['Today', 'This Week', 'This Month'];

  @override
  Widget build(BuildContext context) {
    final fmt = NumberFormat('#,##0', 'en_US');
    final total = _sampleJobs.fold<double>(0, (s, j) => s + (j['payout'] as double));

    return Scaffold(
      appBar: AppBar(title: const Text('Earnings')),
      body: Column(
        children: [
          Padding(
            padding: const EdgeInsets.all(16),
            child: Row(
              children: _periods.asMap().entries.map((e) => Expanded(
                child: GestureDetector(
                  onTap: () => setState(() => _periodIndex = e.key),
                  child: Container(
                    padding: const EdgeInsets.symmetric(vertical: 10),
                    margin: const EdgeInsets.symmetric(horizontal: 4),
                    decoration: BoxDecoration(
                      color: _periodIndex == e.key ? AppTheme.primary : Colors.grey.shade100,
                      borderRadius: BorderRadius.circular(8),
                    ),
                    child: Text(e.value,
                        textAlign: TextAlign.center,
                        style: TextStyle(
                          fontWeight: FontWeight.w600,
                          color: _periodIndex == e.key ? Colors.white : AppTheme.textSecondary,
                          fontSize: 13,
                        )),
                  ),
                ),
              )).toList(),
            ),
          ),
          Padding(
            padding: const EdgeInsets.symmetric(horizontal: 16),
            child: Container(
              padding: const EdgeInsets.all(20),
              decoration: BoxDecoration(
                gradient: const LinearGradient(
                  colors: [AppTheme.primary, AppTheme.accent],
                  begin: Alignment.topLeft, end: Alignment.bottomRight,
                ),
                borderRadius: BorderRadius.circular(16),
              ),
              child: Row(
                children: [
                  Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text('${fmt.format(total)} AMD',
                          style: const TextStyle(color: Colors.white, fontWeight: FontWeight.bold, fontSize: 24)),
                      const Text('Total Payout', style: TextStyle(color: Colors.white70)),
                    ],
                  ),
                  const Spacer(),
                  Column(
                    crossAxisAlignment: CrossAxisAlignment.end,
                    children: [
                      Text('${_sampleJobs.length} jobs',
                          style: const TextStyle(color: Colors.white, fontWeight: FontWeight.bold, fontSize: 18)),
                      Container(
                        padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 4),
                        decoration: BoxDecoration(color: Colors.white.withOpacity(0.2), borderRadius: BorderRadius.circular(8)),
                        child: const Text('PENDING', style: TextStyle(color: Colors.white, fontSize: 11)),
                      ),
                    ],
                  ),
                ],
              ),
            ),
          ),
          const SizedBox(height: 16),
          const Padding(
            padding: EdgeInsets.symmetric(horizontal: 16),
            child: Align(
              alignment: Alignment.centerLeft,
              child: Text('Per Job Breakdown', style: TextStyle(fontWeight: FontWeight.bold, fontSize: 15)),
            ),
          ),
          Expanded(
            child: ListView.separated(
              padding: const EdgeInsets.all(16),
              itemCount: _sampleJobs.length,
              separatorBuilder: (_, __) => const Divider(height: 1),
              itemBuilder: (_, i) {
                final j = _sampleJobs[i];
                return ListTile(
                  title: Text(j['service'] as String, style: const TextStyle(fontWeight: FontWeight.w600)),
                  subtitle: Text('${j['client']} • ${j['date']}'),
                  trailing: Column(
                    mainAxisAlignment: MainAxisAlignment.center,
                    crossAxisAlignment: CrossAxisAlignment.end,
                    children: [
                      Text('${fmt.format(j['payout'])} AMD',
                          style: const TextStyle(fontWeight: FontWeight.bold, color: AppTheme.success)),
                      Text('of ${fmt.format(j['total'])} AMD',
                          style: const TextStyle(color: Colors.grey, fontSize: 11)),
                    ],
                  ),
                );
              },
            ),
          ),
        ],
      ),
    );
  }
}
