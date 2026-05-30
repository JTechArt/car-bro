import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:client_app/features/reviews/presentation/screens/review_screen.dart';

void main() {
  testWidgets('ReviewScreen shows star rating and submit button', (tester) async {
    await tester.pumpWidget(ProviderScope(
      child: MaterialApp(home: ReviewScreen(orderId: 'o1', washerName: 'Armen K.')),
    ));
    expect(find.text('Armen K.'), findsOneWidget);
    expect(find.byIcon(Icons.star_border), findsWidgets);
    expect(find.text('Submit Review'), findsOneWidget);
  });
}
