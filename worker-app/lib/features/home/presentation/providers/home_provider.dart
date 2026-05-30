import 'package:flutter_riverpod/flutter_riverpod.dart';

class DailyStats {
  final int jobsCompleted;
  final double earnings;
  const DailyStats({required this.jobsCompleted, required this.earnings});
}

final dailyStatsProvider = StateProvider<DailyStats>((ref) =>
    const DailyStats(jobsCompleted: 0, earnings: 0.0));

final isOnlineProvider = StateProvider<bool>((ref) => false);
