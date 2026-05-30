import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:worker_app/app.dart';

void main() {
  testWidgets('App bootstrap smoke test', (WidgetTester tester) async {
    await tester.pumpWidget(
      const ProviderScope(child: CarBroWorkerApp()),
    );
    await tester.pump(); // allow router to settle
    expect(find.text('Car-bro Washer'), findsOneWidget);
  });
}
