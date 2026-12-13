import 'dart:convert';

import 'package:http/http.dart' as http;

import '../../../core/design/avatar_tone.dart';
import '../../auth/domain/auth_session.dart';
import '../domain/conversation.dart';
import '../domain/inbox_repository.dart';

class RestInboxRepository implements InboxRepository {
  factory RestInboxRepository({
    required String baseUrl,
    required AuthSession? Function() sessionProvider,
    required Future<AuthSession?> Function() refreshSession,
    http.Client? client,
  }) {
    return RestInboxRepository._(
      baseUri: _parseBaseUri(baseUrl),
      _sessionProvider: sessionProvider,
      _refreshSession: refreshSession,
      client: client ?? http.Client(),
    );
  }

  RestInboxRepository._({
    required Uri baseUri,
    required this._sessionProvider,
    required this._refreshSession,
    required http.Client client,
  }) : _baseUri = baseUri,
       _client = client;

  final AuthSession? Function() _sessionProvider;
  final Future<AuthSession?> Function() _refreshSession;
  final http.Client _client;
  final Uri _baseUri;
  final Map<String, Map<String, String>> _participantNames = {};

  static Uri _parseBaseUri(String value) {
    final uri = Uri.tryParse(value.trim());
    if (uri == null ||
        !uri.hasAuthority ||
        uri.host.isEmpty ||
        uri.hasQuery ||
        uri.hasFragment ||
        (uri.scheme != 'http' && uri.scheme != 'https')) {
      throw ArgumentError.value(
        value,
        'baseUrl',
        'Phải là địa chỉ HTTP hoặc HTTPS tuyệt đối, không chứa query hoặc fragment',
      );
    }
    return uri;
  }

  Uri _endpoint(String path, [Map<String, String>? query]) =>
      _baseUri.replace(path: path, queryParameters: query);

  Future<http.Response> _send(
    String method,
    Uri uri,
    AuthSession session, {
    Object? body,
  }) {
    final headers = {
      'Accept': 'application/json',
      'Content-Type': 'application/json',
      'Authorization': 'Bearer ${session.accessToken}',
    };
    final encodedBody = body == null ? null : jsonEncode(body);

    return switch (method) {
      'GET' =>
        _client.get(uri, headers: headers).timeout(const Duration(seconds: 20)),
      'POST' =>
        _client
            .post(uri, headers: headers, body: encodedBody)
            .timeout(const Duration(seconds: 20)),
      _ => throw ArgumentError.value(
        method,
        'method',
        'HTTP method chưa hỗ trợ',
      ),
    };
  }

  Future<http.Response> _request(String method, Uri uri, {Object? body}) async {
    final session = _sessionProvider();
    if (session == null) {
      throw const InboxApiException(401, 'Phiên đăng nhập không còn hợp lệ');
    }

    var response = await _send(method, uri, session, body: body);
    if (response.statusCode == 401) {
      final refreshed = await _refreshSession();
      if (refreshed == null) {
        throw const InboxApiException(
          401,
          'Phiên đăng nhập đã hết hạn. Hãy đăng nhập lại.',
        );
      }
      response = await _send(method, uri, refreshed, body: body);
    }

    return response;
  }

  Future<Map<String, dynamic>> _requestObject(
    String method,
    Uri uri, {
    Object? body,
  }) async {
    final response = await _request(method, uri, body: body);
    final decoded = _decodeObject(response);

    if (response.statusCode < 200 || response.statusCode >= 300) {
      final message =
          decoded?['message'] as String? ??
          decoded?['detail'] as String? ??
          _fallbackMessage(response.statusCode);
      throw InboxApiException(response.statusCode, message);
    }

    if (decoded == null) {
      throw const InboxApiException(
        502,
        'Backend trả về dữ liệu hội thoại không hợp lệ',
      );
    }
    return decoded;
  }

  Map<String, dynamic>? _decodeObject(http.Response response) {
    if (response.bodyBytes.isEmpty) return null;
    try {
      final decoded = jsonDecode(utf8.decode(response.bodyBytes));
      return decoded is Map<String, dynamic> ? decoded : null;
    } on FormatException {
      return null;
    }
  }

  String _fallbackMessage(int statusCode) => switch (statusCode) {
    400 => 'Yêu cầu hội thoại chưa hợp lệ',
    401 => 'Phiên đăng nhập đã hết hạn',
    403 => 'Tài khoản không có quyền truy cập hội thoại này',
    404 => 'Không tìm thấy hội thoại hoặc tin nhắn',
    409 => 'Thao tác xung đột với trạng thái hội thoại hiện tại',
    _ => 'Không thể tải dữ liệu hội thoại (HTTP $statusCode)',
  };

  int _integer(Object? value, [int fallback = 0]) =>
      value is num ? value.toInt() : fallback;

  List<Map<String, dynamic>> _objectList(Object? value) {
    if (value is! List) return const [];
    return value
        .whereType<Map>()
        .map((item) => Map<String, dynamic>.from(item))
        .toList(growable: false);
  }

  @override
  Future<ConversationPageData> loadConversations({
    int page = 0,
    int size = 20,
  }) async {
    final response = await _requestObject(
      'GET',
      _endpoint('/api/v1/communication/conversations', {
        'page': page.toString(),
        'size': size.toString(),
      }),
    );
    final currentUserId = _sessionProvider()?.userAccountId;
    final items = _objectList(response['items'])
        .map((item) => _mapConversation(item, currentUserId))
        .toList(growable: false);

    return ConversationPageData(
      items: List.unmodifiable(items),
      page: _integer(response['page'], page),
      size: _integer(response['size'], size),
      totalElements: _integer(response['totalElements']),
    );
  }

  Conversation _mapConversation(
    Map<String, dynamic> json,
    String? currentUserId,
  ) {
    final id = json['id'] as String? ?? '';
    final type = json['type'] as String? ?? 'DIRECT';
    final participants = _objectList(json['participants']);
    final names = <String, String>{};
    Map<String, dynamic>? otherParticipant;

    for (final participant in participants) {
      final userId = participant['userId'] as String?;
      final displayName = participant['displayName'] as String?;
      if (userId != null && displayName != null && displayName.isNotEmpty) {
        names[userId] = displayName;
      }
      if (userId != null && userId != currentUserId) {
        otherParticipant ??= participant;
      }
    }
    _participantNames[id] = Map.unmodifiable(names);

    final group = type.toUpperCase() == 'GROUP';
    final name = group
        ? (json['name'] as String? ?? 'Nhóm hội thoại')
        : (otherParticipant?['displayName'] as String? ??
              json['name'] as String? ??
              'Hội thoại');
    final lastMessage = json['lastMessage'] is Map
        ? Map<String, dynamic>.from(json['lastMessage'] as Map)
        : null;
    final preview = _messagePreview(lastMessage, names);
    final updatedAt = _formatTimestamp(json['updatedAt'] as String?);
    final participantCount = _integer(
      json['participantCount'],
      participants.length,
    );
    final online = otherParticipant?['online'] == true;

    return Conversation(
      id: id,
      name: name,
      initials: _initials(name),
      preview: preview,
      updatedAt: updatedAt,
      subtitle: group
          ? '$participantCount thành viên'
          : online
          ? 'Đang hoạt động'
          : 'Hội thoại trực tiếp',
      avatarTone: _avatarTone(id),
      unreadCount: _integer(json['unreadCount']),
      isGroup: group,
      isOnline: online,
      participantNames: Map.unmodifiable(names),
    );
  }

  String _messagePreview(
    Map<String, dynamic>? message,
    Map<String, String> participantNames,
  ) {
    if (message == null) return 'Chưa có tin nhắn';
    final content = message['deletedAt'] != null
        ? 'Tin nhắn đã bị xóa'
        : (message['content'] as String? ?? '').trim();
    final text = content.isNotEmpty
        ? content
        : _objectList(message['attachments']).isNotEmpty
        ? 'Tệp đính kèm'
        : 'Chưa có tin nhắn';
    final senderId = message['senderId'] as String?;
    final sender = senderId == null ? null : participantNames[senderId];
    return sender == null ? text : '$sender: $text';
  }

  @override
  Future<MessagePage> loadMessages(
    String conversationId, {
    int page = 0,
    int size = 50,
  }) async {
    final encodedId = Uri.encodeComponent(conversationId);
    final response = await _requestObject(
      'GET',
      _endpoint('/api/v1/communication/conversations/$encodedId/messages', {
        'page': page.toString(),
        'size': size.toString(),
      }),
    );
    final currentUserId = _sessionProvider()?.userAccountId;
    final names = _participantNames[conversationId] ?? const <String, String>{};
    final newestFirst = _objectList(response['items']);
    final chronological = newestFirst.reversed
        .map((item) => _mapMessage(item, currentUserId, names))
        .toList(growable: false);

    return MessagePage(
      items: List.unmodifiable(chronological),
      page: _integer(response['page'], page),
      size: _integer(response['size'], size),
      totalElements: _integer(response['totalElements']),
    );
  }

  ChatMessage _mapMessage(
    Map<String, dynamic> json,
    String? currentUserId,
    Map<String, String> participantNames,
  ) {
    final senderId = json['senderId'] as String?;
    final isMine = senderId != null && senderId == currentUserId;
    final author = isMine
        ? 'Bạn'
        : senderId == null
        ? 'Thành viên'
        : participantNames[senderId] ?? 'Thành viên';
    final content = json['deletedAt'] != null
        ? 'Tin nhắn đã bị xóa'
        : (json['content'] as String? ?? '').trim();
    final hasAttachments = _objectList(json['attachments']).isNotEmpty;

    return ChatMessage(
      id: json['id'] as String? ?? '',
      author: author,
      initials: _initials(author),
      text: content.isNotEmpty
          ? content
          : hasAttachments
          ? 'Tệp đính kèm'
          : '',
      createdAt: _formatTimestamp(json['createdAt'] as String?),
      isMine: isMine,
      isPreview: false,
    );
  }

  @override
  Future<ChatMessage> sendMessage({
    required String conversationId,
    required String text,
    required String clientMessageId,
  }) async {
    if (clientMessageId.trim().isEmpty) {
      throw ArgumentError.value(
        clientMessageId,
        'clientMessageId',
        'Idempotency key không được để trống',
      );
    }

    final encodedId = Uri.encodeComponent(conversationId);
    final response = await _requestObject(
      'POST',
      _endpoint('/api/v1/communication/conversations/$encodedId/messages'),
      body: {'content': text, 'clientMessageId': clientMessageId},
    );
    final currentUserId = _sessionProvider()?.userAccountId;
    return _mapMessage(
      response,
      currentUserId,
      _participantNames[conversationId] ?? const <String, String>{},
    );
  }

  String _formatTimestamp(String? value) {
    final timestamp = value == null ? null : DateTime.tryParse(value);
    if (timestamp == null) return '';
    final local = timestamp.toLocal();
    final now = DateTime.now();
    final time =
        '${local.hour.toString().padLeft(2, '0')}:${local.minute.toString().padLeft(2, '0')}';
    if (local.year == now.year &&
        local.month == now.month &&
        local.day == now.day) {
      return time;
    }
    final yesterday = DateTime(
      now.year,
      now.month,
      now.day,
    ).subtract(const Duration(days: 1));
    if (local.year == yesterday.year &&
        local.month == yesterday.month &&
        local.day == yesterday.day) {
      return 'Hôm qua';
    }
    return '${local.day.toString().padLeft(2, '0')}/${local.month.toString().padLeft(2, '0')}';
  }

  String _initials(String value) {
    final words = value
        .trim()
        .split(RegExp(r'\s+'))
        .where((word) => word.isNotEmpty);
    if (words.isEmpty) return '?';
    final parts = words.toList(growable: false);
    final first = String.fromCharCode(parts.first.runes.first);
    if (parts.length == 1) return first.toUpperCase();
    final last = String.fromCharCode(parts.last.runes.first);
    return '$first$last'.toUpperCase();
  }

  AvatarTone _avatarTone(String id) {
    final index =
        id.codeUnits.fold<int>(0, (sum, value) => sum + value) %
        AvatarTone.values.length;
    return AvatarTone.values[index];
  }

  @override
  void dispose() => _client.close();
}
