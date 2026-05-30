import 'package:flutter_test/flutter_test.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:client_app/app.dart';
import 'package:flutter/material.dart';

void main() {
  testWidgets('App bootstrap smoke test', (tester) async {
    await tester.pumpWidget(const ProviderScope(child: CarBroApp()));
    await tester.pump(); // let GoRouter redirect
    // App renders without crashing — MaterialApp.router still produces a MaterialApp widget
    expect(find.byType(MaterialApp), findsOneWidget);
  });
}
