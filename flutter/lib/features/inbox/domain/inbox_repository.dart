import 'conversation.dart';

abstract interface class InboxRepository {
  Future<ConversationPage> loadConversations({
    int page = 0,
    int size = 20,
  });

  Future<MessagePage> loadMessages(
    String conversationId, {
    int page = 0,
    int size = 50,
  });

  Future<ChatMessage> sendMessage({
    required String conversationId,
    required String text,
    required String clientMessageId,
  });

  void dispose();
}

class InboxApiException implements Exception {
  const InboxApiException(this.statusCode, this.message);

  final int statusCode;
  final String message;

  @override
  String toString() => message;
}
