import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:client_app/features/chat/presentation/screens/chat_screen.dart';

void main() {
  testWidgets('ChatScreen renders messages and input', (tester) async {
    await tester.pumpWidget(const MaterialApp(
      home: ChatScreen(chatId: 'test', otherPartyName: 'Armen K.', otherPartyPhone: '+37491234567'),
    ));
    expect(find.text('Armen K.'), findsOneWidget);
    expect(find.byIcon(Icons.send), findsOneWidget);
    // Sample messages should be visible
    expect(find.textContaining('Republic Square'), findsOneWidget);
  });
}
