import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:client_app/features/orders/presentation/screens/order_history_screen.dart';

void main() {
  testWidgets('OrderHistoryScreen shows order list', (tester) async {
    await tester.pumpWidget(const MaterialApp(home: OrderHistoryScreen()));
    expect(find.text('My Orders'), findsOneWidget);
    expect(find.text('Standard Wash'), findsOneWidget);
    expect(find.text('Quick Wash'), findsOneWidget);
  });
}
