// lib/features/chat/presentation/screens/support_chat_screen.dart
import 'package:flutter/material.dart';
import 'chat_screen.dart';

class SupportChatScreen extends StatelessWidget {
  const SupportChatScreen({super.key});

  @override
  Widget build(BuildContext context) => const ChatScreen(
    chatId: 'support',
    otherPartyName: 'Car-bro Support',
  );
}
