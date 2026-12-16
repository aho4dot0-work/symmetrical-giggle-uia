import 'dart:math';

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
  bool _isLoadingMoreConversations = false;
  bool _isLoadingOlderMessages = false;
  bool _hasMoreConversations = false;
  bool _hasMoreMessages = false;
  int _conversationPage = 0;
  int _messagePage = 0;
  final Set<String> _sendingConversationIds = {};
  final Map<String, String> _pendingClientMessageIds = {};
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
  bool get isLoadingMoreConversations => _isLoadingMoreConversations;
  bool get isLoadingOlderMessages => _isLoadingOlderMessages;
  bool get hasMoreConversations => _hasMoreConversations;
  bool get hasMoreMessages => _hasMoreMessages;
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
      final page = await _repository.loadConversations();
      if (_disposed) return;
      _conversations = page.items;
      _conversationPage = page.page;
      _hasMoreConversations = page.hasMore;
      if (_conversations.isNotEmpty) {
        _selectedConversationId ??= _conversations.first.id;
        await _loadSelectedMessages();
      }
      if (_disposed) return;
      _status = InboxStatus.ready;
    } on Object {
      if (_disposed) return;
      _status = InboxStatus.failed;
      _errorMessage = 'Không thể tải danh sách hội thoại';
    }

    if (!_disposed) notifyListeners();
  }

  Future<void> loadMoreConversations() async {
    if (_disposed ||
        _status != InboxStatus.ready ||
        !_hasMoreConversations ||
        _isLoadingMoreConversations) {
      return;
    }

    _isLoadingMoreConversations = true;
    _errorMessage = null;
    notifyListeners();
    try {
      final page = await _repository.loadConversations(
        page: _conversationPage + 1,
      );
      if (_disposed) return;
      final knownIds = _conversations.map((item) => item.id).toSet();
      final additions = page.items
          .where((item) => knownIds.add(item.id))
          .toList(growable: false);
      _conversations = [..._conversations, ...additions];
      _conversationPage = page.page;
      _hasMoreConversations = page.hasMore && additions.isNotEmpty;
    } on Object {
      if (!_disposed) {
        _errorMessage = 'Không thể tải thêm hội thoại';
      }
    } finally {
      if (!_disposed) {
        _isLoadingMoreConversations = false;
        notifyListeners();
      }
    }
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
      _hasMoreMessages = false;
      return;
    }

    final generation = ++_requestGeneration;
    _messages = const [];
    _messagePage = 0;
    _hasMoreMessages = false;
    _isLoadingMessages = true;
    _isLoadingOlderMessages = false;
    _errorMessage = null;
    notifyListeners();

    try {
      final page = await _repository.loadMessages(conversationId);
      if (_isCurrent(generation)) {
        _messages = page.items;
        _messagePage = page.page;
        _hasMoreMessages = page.hasMore;
      }
    } on Object {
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

  Future<void> loadOlderMessages() async {
    final conversationId = _selectedConversationId;
    if (_disposed ||
        conversationId == null ||
        !_hasMoreMessages ||
        _isLoadingMessages ||
        _isLoadingOlderMessages) {
      return;
    }

    final generation = _requestGeneration;
    _isLoadingOlderMessages = true;
    _errorMessage = null;
    notifyListeners();

    try {
      final page = await _repository.loadMessages(
        conversationId,
        page: _messagePage + 1,
      );
      if (_isCurrent(generation)) {
        final knownIds = _messages.map((message) => message.id).toSet();
        final older = page.items
            .where((message) => knownIds.add(message.id))
            .toList(growable: false);
        _messages = [...older, ..._messages];
        _messagePage = page.page;
        _hasMoreMessages = page.hasMore && older.isNotEmpty;
      }
    } on Object {
      if (_isCurrent(generation)) {
        _errorMessage = 'Không thể tải thêm tin nhắn cũ';
      }
    } finally {
      if (_isCurrent(generation)) {
        _isLoadingOlderMessages = false;
        notifyListeners();
      }
    }
  }

  String _clientMessageIdFor(String conversationId, String text) {
    final key = '$conversationId\u0000$text';
    return _pendingClientMessageIds.putIfAbsent(key, () {
      final random = Random.secure();
      final nonce = List.generate(
        4,
        (_) => random.nextInt(1 << 32).toRadixString(16).padLeft(8, '0'),
      ).join();
      return 'flutter-${DateTime.now().microsecondsSinceEpoch}-$nonce';
    });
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
    final clientMessageId = _clientMessageIdFor(conversationId, text);
    _sendingConversationIds.add(conversationId);
    _errorMessage = null;
    notifyListeners();

    try {
      final message = await _repository.sendMessage(
        conversationId: conversationId,
        text: text,
        clientMessageId: clientMessageId,
      );
      if (_disposed) return false;
      _pendingClientMessageIds.remove('$conversationId\u0000$text');
      _updateConversationAfterSend(conversationId, message);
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
    } on Object {
      if (_isCurrent(generation)) {
        _errorMessage =
            'Tin nhắn chưa được xác nhận. Gửi lại sẽ dùng cùng mã chống trùng.';
      }
      return false;
    } finally {
      _sendingConversationIds.remove(conversationId);
      if (!_disposed) notifyListeners();
    }
  }

  void _updateConversationAfterSend(
    String conversationId,
    ChatMessage message,
  ) {
    final index = _conversations.indexWhere(
      (conversation) => conversation.id == conversationId,
    );
    if (index < 0) return;

    final conversation = _conversations[index];
    final preview = conversation.isGroup
        ? '${message.author}: ${message.text}'
        : message.text;
    final updated = conversation.copyWith(
      preview: preview,
      updatedAt: message.createdAt,
    );
    _conversations = [
      updated,
      ..._conversations.take(index),
      ..._conversations.skip(index + 1),
    ];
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
