import 'conversation.dart';

abstract interface class InboxRepository {
  Future<List<Conversation>> loadConversations();

  Future<List<ChatMessage>> loadMessages(String conversationId);

  Future<ChatMessage> sendMessage({
    required String conversationId,
    required String text,
  });
}
