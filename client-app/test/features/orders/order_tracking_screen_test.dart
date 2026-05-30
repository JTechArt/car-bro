import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:client_app/features/orders/presentation/screens/order_tracking_screen.dart';

void main() {
  testWidgets('OrderTrackingScreen shows tracking UI', (tester) async {
    await tester.pumpWidget(const MaterialApp(home: OrderTrackingScreen(orderId: 'test-order')));
    expect(find.text('Order Tracking'), findsOneWidget);
    expect(find.text('Armen K.'), findsOneWidget);
    expect(find.byIcon(Icons.chat_bubble_outline), findsOneWidget);
  });
}
