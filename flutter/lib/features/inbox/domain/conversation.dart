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
    this.participantNames = const {},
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
  final Map<String, String> participantNames;

  Conversation copyWith({
    String? preview,
    String? updatedAt,
    int? unreadCount,
  }) {
    return Conversation(
      id: id,
      name: name,
      initials: initials,
      preview: preview ?? this.preview,
      updatedAt: updatedAt ?? this.updatedAt,
      subtitle: subtitle,
      avatarTone: avatarTone,
      unreadCount: unreadCount ?? this.unreadCount,
      isGroup: isGroup,
      isOnline: isOnline,
      participantNames: participantNames,
    );
  }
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
    this.isPreview = true,
  });

  final String id;
  final String author;
  final String initials;
  final String text;
  final String createdAt;
  final bool isMine;
  final bool isRead;
  final bool isPreview;
}

class ConversationPage {
  const ConversationPage({
    required this.items,
    required this.page,
    required this.size,
    required this.totalElements,
  });

  final List<Conversation> items;
  final int page;
  final int size;
  final int totalElements;

  bool get hasMore => (page + 1) * size < totalElements;
}

class MessagePage {
  const MessagePage({
    required this.items,
    required this.page,
    required this.size,
    required this.totalElements,
  });

  final List<ChatMessage> items;
  final int page;
  final int size;
  final int totalElements;

  // Derive this from totalElements because the current Backend hasMore
  // calculation is incorrect when totalElements is an exact page multiple.
  bool get hasMore => (page + 1) * size < totalElements;
}
