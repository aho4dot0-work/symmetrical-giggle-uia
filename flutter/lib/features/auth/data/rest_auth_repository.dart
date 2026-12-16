import 'dart:convert';

import 'package:flutter/foundation.dart';
import 'package:http/http.dart' as http;

import '../domain/auth_repository.dart';
import '../domain/auth_session.dart';
import 'secure_auth_session_store.dart';

class RestAuthRepository implements AuthRepository {
  RestAuthRepository({
    required String baseUrl,
    AuthSessionStore? sessionStore,
    http.Client? client,
  }) : _sessionStore = sessionStore ?? SecureAuthSessionStore(),
       _client = client ?? http.Client(),
       _baseUri = _parseBaseUri(baseUrl);

  final AuthSessionStore _sessionStore;
  final http.Client _client;
  final Uri _baseUri;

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

  Uri _endpoint(String path) => _baseUri.replace(path: path);

  Map<String, String> get _jsonHeaders => const {
    'Accept': 'application/json',
    'Content-Type': 'application/json',
  };

  @override
  Future<AuthSession> signIn({
    required String identifier,
    required String password,
  }) async {
    final response = await _client
        .post(
          _endpoint('/api/v1/auth/login'),
          headers: _jsonHeaders,
          body: jsonEncode({
            'email': identifier.trim(),
            'password': password,
            'deviceInfo': kIsWeb
                ? 'Flutter Web'
                : 'Flutter ${defaultTargetPlatform.name}',
          }),
        )
        .timeout(const Duration(seconds: 20));

    final session = _readSession(response);
    await _sessionStore.write(session);
    return session;
  }

  @override
  Future<AuthSession?> restoreSession() async {
    final stored = await _sessionStore.read();
    if (stored == null) return null;

    final response = await _client
        .post(
          _endpoint('/api/v1/auth/refresh'),
          headers: _jsonHeaders,
          body: jsonEncode({'refreshToken': stored.refreshToken}),
        )
        .timeout(const Duration(seconds: 20));

    if (response.statusCode == 400 || response.statusCode == 401) {
      await _sessionStore.clear();
      return null;
    }

    final refreshed = _readSession(response);
    await _sessionStore.write(refreshed);
    return refreshed;
  }

  AuthSession _readSession(http.Response response) {
    final decoded = _decodeBody(response);
    if (response.statusCode < 200 || response.statusCode >= 300) {
      final message =
          decoded?['message'] as String? ??
          decoded?['detail'] as String? ??
          _fallbackMessage(response.statusCode);
      throw AuthApiException(response.statusCode, message);
    }

    if (decoded == null) {
      throw const AuthApiException(
        502,
        'Backend trả về dữ liệu xác thực không hợp lệ',
      );
    }

    try {
      return AuthSession.fromJson(decoded);
    } on Object {
      throw const AuthApiException(
        502,
        'Backend thiếu thông tin cần thiết để tạo phiên đăng nhập',
      );
    }
  }

  Map<String, dynamic>? _decodeBody(http.Response response) {
    if (response.bodyBytes.isEmpty) return null;
    try {
      final decoded = jsonDecode(utf8.decode(response.bodyBytes));
      return decoded is Map<String, dynamic> ? decoded : null;
    } on FormatException {
      return null;
    }
  }

  String _fallbackMessage(int statusCode) => switch (statusCode) {
    400 => 'Thông tin đăng nhập chưa hợp lệ hoặc tài khoản chưa đủ điều kiện',
    401 => 'Email hoặc mật khẩu chưa chính xác',
    403 => 'Tài khoản chưa được phép đăng nhập',
    404 => 'Không tìm thấy tài nguyên xác thực',
    409 => 'Yêu cầu đăng nhập xung đột với trạng thái tài khoản',
    _ => 'Không thể kết nối dịch vụ xác thực (HTTP $statusCode)',
  };

  @override
  Future<void> signOut() async {
    final stored = await _sessionStore.read();
    try {
      if (stored != null) {
        await _client
            .delete(
              _endpoint(
                '/api/v1/auth/sessions/${Uri.encodeComponent(stored.sessionId)}',
              ),
              headers: {
                ..._jsonHeaders,
                'Authorization': 'Bearer ${stored.accessToken}',
              },
            )
            .timeout(const Duration(seconds: 10));
      }
    } finally {
      await _sessionStore.clear();
    }
  }

  @override
  void dispose() => _client.close();
}
