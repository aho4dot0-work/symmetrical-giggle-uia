import '../../../core/design/avatar_tone.dart';

class Conversation {
  const Conversation({
    required this.id,
    required this.name,
    required this.initials,
    required this.preview,
    required this.updatedAt,
    required this.subtitle,
    required this.avatarTone,
    this.unreadCount = 0,
    this.isGroup = false,
    this.isOnline = false,
  });

  final String id;
  final String name;
  final String initials;
  final String preview;
  final String updatedAt;
  final String subtitle;
  final AvatarTone avatarTone;
  final int unreadCount;
  final bool isGroup;
  final bool isOnline;
}

class ChatMessage {
  const ChatMessage({
    required this.id,
    required this.author,
    required this.initials,
    required this.text,
    required this.createdAt,
    required this.isMine,
    this.isRead = false,
  });

  final String id;
  final String author;
  final String initials;
  final String text;
  final String createdAt;
  final bool isMine;
  final bool isRead;
}
