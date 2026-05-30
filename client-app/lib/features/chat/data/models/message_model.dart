// lib/features/chat/data/models/message_model.dart
class MessageModel {
  final String id;
  final String chatId;
  final String senderId;
  final String senderDisplayName;
  final String senderRole;
  final String body;
  final DateTime sentAt;

  const MessageModel({
    required this.id, required this.chatId, required this.senderId,
    required this.senderDisplayName, required this.senderRole,
    required this.body, required this.sentAt,
  });

  factory MessageModel.fromJson(Map<String, dynamic> json) => MessageModel(
    id: json['id'] as String,
    chatId: json['chatId'] as String,
    senderId: json['senderId'] as String,
    senderDisplayName: json['senderDisplayName'] as String,
    senderRole: json['senderRole'] as String,
    body: json['body'] as String,
    sentAt: DateTime.parse(json['sentAt'] as String),
  );
}
