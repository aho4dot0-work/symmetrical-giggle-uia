import 'package:flutter/foundation.dart';

import '../domain/conversation.dart';
import '../domain/inbox_repository.dart';

enum InboxStatus {
  initial,
  loading,
  ready,
  failed,
}

class InboxController extends ChangeNotifier {
  InboxController({required InboxRepository repository})
      : _repository = repository;

  final InboxRepository _repository;

  List<Conversation> _conversations = const [];
  List<ChatMessage> _messages = const [];
  String? _selectedConversationId;
  InboxStatus _status = InboxStatus.initial;
  bool _isLoadingMessages = false;
  bool _isSending = false;
  String? _errorMessage;

  List<Conversation> get conversations => List.unmodifiable(_conversations);
  List<ChatMessage> get messages => List.unmodifiable(_messages);
  String? get selectedConversationId => _selectedConversationId;
  InboxStatus get status => _status;
  bool get isLoadingMessages => _isLoadingMessages;
  bool get isSending => _isSending;
  String? get errorMessage => _errorMessage;

  Conversation? get selectedConversation {
    for (final conversation in _conversations) {
      if (conversation.id == _selectedConversationId) {
        return conversation;
      }
    }
    return null;
  }

  Future<void> load() async {
    if (_status == InboxStatus.loading || _status == InboxStatus.ready) {
      return;
    }

    _status = InboxStatus.loading;
    _errorMessage = null;
    notifyListeners();

    try {
      _conversations = await _repository.loadConversations();
      if (_conversations.isNotEmpty) {
        _selectedConversationId ??= _conversations.first.id;
        await _loadSelectedMessages();
      }
      _status = InboxStatus.ready;
    } catch (_) {
      _status = InboxStatus.failed;
      _errorMessage = 'Không thể tải danh sách hội thoại';
    }

    notifyListeners();
  }

  Future<void> selectConversation(String conversationId) async {
    if (_selectedConversationId == conversationId) {
      return;
    }

    _selectedConversationId = conversationId;
    await _loadSelectedMessages();
    notifyListeners();
  }

  Future<void> _loadSelectedMessages() async {
    final conversationId = _selectedConversationId;
    if (conversationId == null) {
      _messages = const [];
      return;
    }

    _isLoadingMessages = true;
    _errorMessage = null;
    notifyListeners();

    try {
      _messages = await _repository.loadMessages(conversationId);
    } catch (_) {
      _messages = const [];
      _errorMessage = 'Không thể tải nội dung hội thoại';
    } finally {
      _isLoadingMessages = false;
    }
  }

  Future<void> sendMessage(String rawText) async {
    final text = rawText.trim();
    final conversationId = _selectedConversationId;
    if (text.isEmpty || conversationId == null || _isSending) {
      return;
    }

    _isSending = true;
    _errorMessage = null;
    notifyListeners();

    try {
      final message = await _repository.sendMessage(
        conversationId: conversationId,
        text: text,
      );
      _messages = [..._messages, message];
    } catch (_) {
      _errorMessage = 'Tin nhắn chưa được gửi';
    } finally {
      _isSending = false;
      notifyListeners();
    }
  }

  void clearError() {
    if (_errorMessage == null) {
      return;
    }
    _errorMessage = null;
    notifyListeners();
  }
}
