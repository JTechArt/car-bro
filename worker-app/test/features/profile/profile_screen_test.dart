import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:go_router/go_router.dart';
import 'package:worker_app/features/profile/presentation/screens/profile_screen.dart';

void main() {
  testWidgets('ProfileScreen shows name and stats', (tester) async {
    await tester.pumpWidget(
      ProviderScope(
        child: MaterialApp(home: const ProfileScreen()),
      ),
    );
    expect(find.text('Armen Khachatryan'), findsOneWidget);
    expect(find.text('127'), findsOneWidget); // jobs stat
    expect(find.text('Contact Admin'), findsOneWidget);
    expect(find.text('Sign Out'), findsOneWidget);
  });
}
