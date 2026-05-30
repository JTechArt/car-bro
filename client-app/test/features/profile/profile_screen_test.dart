import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:client_app/features/profile/presentation/screens/profile_screen.dart';

void main() {
  testWidgets('ProfileScreen shows user info and options', (tester) async {
    await tester.pumpWidget(const ProviderScope(child: MaterialApp(home: ProfileScreen())));
    expect(find.text('Ani Petrosyan'), findsOneWidget);
    expect(find.text('Contact Support'), findsOneWidget);
    expect(find.text('Sign Out'), findsOneWidget);
  });
}
