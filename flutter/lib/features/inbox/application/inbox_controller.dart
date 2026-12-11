import 'package:flutter/foundation.dart';

import '../domain/conversation.dart';
import '../domain/inbox_repository.dart';

enum InboxStatus { initial, loading, ready, failed }

class InboxController extends ChangeNotifier {
  InboxController({required this._repository});

  final InboxRepository _repository;

  List<Conversation> _conversations = const [];
  List<ChatMessage> _messages = const [];
  String? _selectedConversationId;
  InboxStatus _status = InboxStatus.initial;
  bool _isLoadingMessages = false;
  final Set<String> _sendingConversationIds = {};
  String? _errorMessage;
  final Map<String, String> _drafts = {};
  int _requestGeneration = 0;
  bool _disposed = false;

  String draftFor(String conversationId) => _drafts[conversationId] ?? '';

  void updateDraft(String conversationId, String text) {
    if (_disposed) return;
    if (text.isEmpty) {
      _drafts.remove(conversationId);
    } else {
      _drafts[conversationId] = text;
    }
  }

  bool _isCurrent(int generation) =>
      !_disposed && generation == _requestGeneration;

  List<Conversation> get conversations => List.unmodifiable(_conversations);
  List<ChatMessage> get messages => List.unmodifiable(_messages);
  String? get selectedConversationId => _selectedConversationId;
  InboxStatus get status => _status;
  bool get isLoadingMessages => _isLoadingMessages;
  bool get isSending =>
      _selectedConversationId != null &&
      _sendingConversationIds.contains(_selectedConversationId);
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
    if (_disposed ||
        _status == InboxStatus.loading ||
        _status == InboxStatus.ready) {
      return;
    }

    _status = InboxStatus.loading;
    _errorMessage = null;
    notifyListeners();

    try {
      final conversations = await _repository.loadConversations();
      if (_disposed) return;
      _conversations = conversations;
      if (_conversations.isNotEmpty) {
        _selectedConversationId ??= _conversations.first.id;
        await _loadSelectedMessages();
      }
      if (_disposed) return;
      _status = InboxStatus.ready;
    } catch (_) {
      if (_disposed) return;
      _status = InboxStatus.failed;
      _errorMessage = 'Không thể tải danh sách hội thoại';
    }

    notifyListeners();
  }

  Future<void> selectConversation(String conversationId) async {
    if (_disposed ||
        _selectedConversationId == conversationId ||
        !_conversations.any((item) => item.id == conversationId)) {
      return;
    }

    _selectedConversationId = conversationId;
    await _loadSelectedMessages();
  }

  Future<void> _loadSelectedMessages() async {
    final conversationId = _selectedConversationId;
    if (conversationId == null) {
      _messages = const [];
      return;
    }

    final generation = ++_requestGeneration;
    _messages = const [];
    _isLoadingMessages = true;
    _errorMessage = null;
    notifyListeners();

    try {
      final messages = await _repository.loadMessages(conversationId);
      if (_isCurrent(generation)) _messages = messages;
    } catch (_) {
      if (_isCurrent(generation)) {
        _messages = const [];
        _errorMessage = 'Không thể tải nội dung hội thoại';
      }
    } finally {
      if (_isCurrent(generation)) {
        _isLoadingMessages = false;
        notifyListeners();
      }
    }
  }

  Future<bool> sendMessage(String rawText) async {
    final text = rawText.trim();
    final conversationId = _selectedConversationId;
    if (_disposed ||
        text.isEmpty ||
        conversationId == null ||
        _sendingConversationIds.contains(conversationId) ||
        _isLoadingMessages) {
      return false;
    }

    final generation = _requestGeneration;
    final submittedDraft = draftFor(conversationId);
    _sendingConversationIds.add(conversationId);
    _errorMessage = null;
    notifyListeners();

    try {
      final message = await _repository.sendMessage(
        conversationId: conversationId,
        text: text,
      );
      if (_disposed) return false;
      if (submittedDraft.trim() == text &&
          draftFor(conversationId) == submittedDraft) {
        _drafts.remove(conversationId);
      }
      if (_isCurrent(generation)) {
        _messages = [..._messages, message];
      } else if (_selectedConversationId == conversationId) {
        await _loadSelectedMessages();
      }
      return true;
    } catch (_) {
      if (_isCurrent(generation)) {
        _errorMessage = 'Tin nhắn chưa được gửi';
      }
      return false;
    } finally {
      _sendingConversationIds.remove(conversationId);
      if (!_disposed) notifyListeners();
    }
  }

  void clearError() {
    if (_disposed || _errorMessage == null) {
      return;
    }
    _errorMessage = null;
    notifyListeners();
  }

  @override
  void dispose() {
    _disposed = true;
    super.dispose();
  }
}
