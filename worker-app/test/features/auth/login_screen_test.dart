import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:worker_app/features/auth/presentation/screens/login_screen.dart';

void main() {
  testWidgets('LoginScreen renders phone input and send button', (tester) async {
    await tester.pumpWidget(
      ProviderScope(
        child: MaterialApp(
          home: const LoginScreen(),
        ),
      ),
    );
    expect(find.byType(TextField), findsOneWidget);
    expect(find.text('Send OTP'), findsOneWidget);
    expect(find.text('New washer? Apply here'), findsOneWidget);
  });
}
