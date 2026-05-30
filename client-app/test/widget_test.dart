import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:client_app/app.dart';

void main() {
  testWidgets('App bootstrap smoke test', (WidgetTester tester) async {
    await tester.pumpWidget(const ProviderScope(child: CarBroApp()));
    expect(find.text('Car-bro'), findsOneWidget);
    expect(find.byIcon(Icons.local_car_wash), findsOneWidget);
  });
}
