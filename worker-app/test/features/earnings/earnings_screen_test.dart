import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:worker_app/features/earnings/presentation/screens/earnings_screen.dart';

void main() {
  testWidgets('EarningsScreen shows period toggle and job list', (tester) async {
    await tester.pumpWidget(const MaterialApp(home: EarningsScreen()));
    expect(find.text('Today'), findsOneWidget);
    expect(find.text('This Week'), findsOneWidget);
    expect(find.text('Per Job Breakdown'), findsOneWidget);
  });
}
