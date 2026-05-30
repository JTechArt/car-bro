import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:client_app/features/assignment/presentation/screens/assignment_mode_screen.dart';

void main() {
  testWidgets('AssignmentModeScreen shows 3 mode options', (tester) async {
    await tester.pumpWidget(const MaterialApp(home: AssignmentModeScreen()));
    expect(find.text('Quick'), findsOneWidget);
    expect(find.text('Broadcast'), findsOneWidget);
    expect(find.text('Pick Yourself'), findsOneWidget);
  });
}
