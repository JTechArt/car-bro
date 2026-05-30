// lib/features/chat/presentation/screens/chat_screen.dart
import 'package:flutter/material.dart';
import '../../../../core/theme/app_theme.dart';

class ChatScreen extends StatefulWidget {
  final String chatId;
  final String otherPartyName;
  final String? otherPartyPhone;
  const ChatScreen({super.key, required this.chatId, required this.otherPartyName, this.otherPartyPhone});

  @override
  State<ChatScreen> createState() => _ChatScreenState();
}

class _ChatScreenState extends State<ChatScreen> {
  final _controller = TextEditingController();
  final List<Map<String, dynamic>> _messages = [
    {'text': "I'm on my way, near Republic Square", 'isMe': false, 'time': '10:05'},
    {'text': 'Ok, I\'m waiting next to the blue Nissan', 'isMe': true, 'time': '10:06'},
  ];

  @override
  void dispose() { _controller.dispose(); super.dispose(); }

  @override
  Widget build(BuildContext context) => Scaffold(
    appBar: AppBar(
      title: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text(widget.otherPartyName, style: const TextStyle(fontWeight: FontWeight.bold)),
          if (widget.otherPartyPhone != null)
            Text(widget.otherPartyPhone!, style: const TextStyle(fontSize: 12, color: AppTheme.textSecondary)),
        ],
      ),
    ),
    body: Column(
      children: [
        Expanded(
          child: ListView.builder(
            padding: const EdgeInsets.all(16),
            itemCount: _messages.length,
            itemBuilder: (_, i) {
              final msg = _messages[i];
              final isMe = msg['isMe'] as bool;
              return Align(
                alignment: isMe ? Alignment.centerRight : Alignment.centerLeft,
                child: Container(
                  margin: const EdgeInsets.only(bottom: 8),
                  padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 10),
                  constraints: BoxConstraints(maxWidth: MediaQuery.of(context).size.width * 0.75),
                  decoration: BoxDecoration(
                    color: isMe ? AppTheme.primary : Colors.grey.shade200,
                    borderRadius: BorderRadius.only(
                      topLeft: const Radius.circular(16),
                      topRight: const Radius.circular(16),
                      bottomLeft: Radius.circular(isMe ? 16 : 4),
                      bottomRight: Radius.circular(isMe ? 4 : 16),
                    ),
                  ),
                  child: Text(msg['text'] as String,
                      style: TextStyle(color: isMe ? Colors.white : AppTheme.textPrimary)),
                ),
              );
            },
          ),
        ),
        Container(
          padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 8),
          decoration: BoxDecoration(color: Colors.white,
              boxShadow: [BoxShadow(color: Colors.black.withOpacity(0.05), blurRadius: 4)]),
          child: Row(
            children: [
              Expanded(
                child: TextField(
                  controller: _controller,
                  decoration: const InputDecoration(hintText: 'Type a message...'),
                  maxLines: null,
                ),
              ),
              const SizedBox(width: 8),
              IconButton(
                icon: const Icon(Icons.send, color: AppTheme.primary),
                onPressed: () {
                  final text = _controller.text.trim();
                  if (text.isEmpty) return;
                  setState(() {
                    _messages.add({'text': text, 'isMe': true, 'time': 'Now'});
                    _controller.clear();
                  });
                },
              ),
            ],
          ),
        ),
      ],
    ),
  );
}
