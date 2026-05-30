import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:worker_app/features/requests/presentation/widgets/countdown_timer.dart';

void main() {
  testWidgets('CountdownTimer shows initial seconds', (tester) async {
    await tester.pumpWidget(MaterialApp(
      home: CountdownTimer(seconds: 60, onExpired: () {}),
    ));
    expect(find.textContaining('60'), findsOneWidget);
  });

  testWidgets('CountdownTimer counts down after 1 second', (tester) async {
    await tester.pumpWidget(MaterialApp(
      home: CountdownTimer(seconds: 60, onExpired: () {}),
    ));
    await tester.pump(const Duration(seconds: 1));
    expect(find.textContaining('59'), findsOneWidget);
  });

  testWidgets('CountdownTimer calls onExpired when reaches zero', (tester) async {
    bool expired = false;
    await tester.pumpWidget(MaterialApp(
      home: CountdownTimer(seconds: 2, onExpired: () => expired = true),
    ));
    await tester.pump(const Duration(seconds: 3));
    expect(expired, isTrue);
  });
}
