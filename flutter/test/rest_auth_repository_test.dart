import 'dart:convert';

import 'package:flutter_test/flutter_test.dart';
import 'package:http/http.dart' as http;
import 'package:http/testing.dart';
import 'package:symmetrical_giggle/features/auth/data/rest_auth_repository.dart';
import 'package:symmetrical_giggle/features/auth/domain/auth_repository.dart';
import 'package:symmetrical_giggle/features/auth/domain/auth_session.dart';

void main() {
  late FakeSessionStore store;

  setUp(() {
    store = FakeSessionStore();
  });

  test('rejects API base URLs containing query or fragment', () {
    final queryClient = MockClient((_) async => http.Response('', 500));
    expect(
      () => RestAuthRepository(
        baseUrl: 'https://api.example.test?tenant=demo',
        sessionStore: store,
        client: queryClient,
      ),
      throwsArgumentError,
    );
    queryClient.close();

    final fragmentClient = MockClient((_) async => http.Response('', 500));
    expect(
      () => RestAuthRepository(
        baseUrl: 'https://api.example.test#auth',
        sessionStore: store,
        client: fragmentClient,
      ),
      throwsArgumentError,
    );
    fragmentClient.close();
  });

  test('sends local credentials and stores the issued session', () async {
    final client = MockClient((request) async {
      expect(request.method, 'POST');
      expect(request.url.path, '/api/v1/auth/login');
      final body = jsonDecode(request.body) as Map<String, dynamic>;
      expect(body['email'], 'member@example.com');
      expect(body['password'], 'correct-password');
      expect(body['deviceInfo'], isNotEmpty);
      return http.Response(
        jsonEncode(_authResponse('access-1', 'refresh-1')),
        200,
      );
    });
    final repository = RestAuthRepository(
      baseUrl: 'https://api.example.test',
      sessionStore: store,
      client: client,
    );

    final session = await repository.signIn(
      identifier: 'member@example.com',
      password: 'correct-password',
    );

    expect(session.accessToken, 'access-1');
    expect(store.value?.refreshToken, 'refresh-1');
    repository.dispose();
  });

  test('rotates the stored refresh token when restoring a session', () async {
    store.value = _session('old-access', 'old-refresh');
    final client = MockClient((request) async {
      expect(request.url.path, '/api/v1/auth/refresh');
      final body = jsonDecode(request.body) as Map<String, dynamic>;
      expect(body['refreshToken'], 'old-refresh');
      return http.Response(
        jsonEncode(_authResponse('new-access', 'new-refresh')),
        200,
      );
    });
    final repository = RestAuthRepository(
      baseUrl: 'http://127.0.0.1:8081',
      sessionStore: store,
      client: client,
    );

    final restored = await repository.restoreSession();

    expect(restored?.accessToken, 'new-access');
    expect(store.value?.refreshToken, 'new-refresh');
    repository.dispose();
  });

  test('clears an expired or revoked refresh token', () async {
    store.value = _session('old-access', 'old-refresh');
    final repository = RestAuthRepository(
      baseUrl: 'http://127.0.0.1:8081',
      sessionStore: store,
      client: MockClient((_) async => http.Response('{}', 401)),
    );

    expect(await repository.restoreSession(), isNull);
    expect(store.value, isNull);
    repository.dispose();
  });

  test(
    'maps rejected credentials without exposing response payloads',
    () async {
      final repository = RestAuthRepository(
        baseUrl: 'http://127.0.0.1:8081',
        sessionStore: store,
        client: MockClient(
          (_) async => http.Response.bytes(
            utf8.encode(
              jsonEncode({'message': 'Email hoặc mật khẩu chưa chính xác'}),
            ),
            401,
            headers: {'content-type': 'application/json; charset=utf-8'},
          ),
        ),
      );

      await expectLater(
        repository.signIn(
          identifier: 'member@example.com',
          password: 'wrong-password',
        ),
        throwsA(
          isA<AuthApiException>().having(
            (error) => error.statusCode,
            'statusCode',
            401,
          ),
        ),
      );
      repository.dispose();
    },
  );
}

Map<String, Object?> _authResponse(String accessToken, String refreshToken) => {
  'userAccountId': 'user-1',
  'primaryEmail': 'member@example.com',
  'displayName': 'Member',
  'sessionId': 'session-1',
  'accessToken': accessToken,
  'refreshToken': refreshToken,
  'expiresIn': 900,
  'expiresAt': '2026-12-12T16:00:00Z',
};

AuthSession _session(String accessToken, String refreshToken) => AuthSession(
  userAccountId: 'user-1',
  primaryEmail: 'member@example.com',
  displayName: 'Member',
  sessionId: 'session-1',
  accessToken: accessToken,
  refreshToken: refreshToken,
  expiresAt: DateTime.utc(2026, 12, 12, 16),
);

class FakeSessionStore implements AuthSessionStore {
  AuthSession? value;

  @override
  Future<AuthSession?> read() async => value;

  @override
  Future<void> write(AuthSession session) async {
    value = session;
  }

  @override
  Future<void> clear() async {
    value = null;
  }
}
