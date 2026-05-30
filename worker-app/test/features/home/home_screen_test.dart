import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:worker_app/features/home/presentation/screens/home_screen.dart';

void main() {
  testWidgets('HomeScreen shows online toggle and stats', (tester) async {
    await tester.pumpWidget(
      const ProviderScope(
        child: MaterialApp(home: HomeScreen()),
      ),
    );
    expect(find.byType(Switch), findsOneWidget);
    expect(find.text("Today's Performance"), findsOneWidget);
    expect(find.text('You are Offline'), findsOneWidget);
  });
}
