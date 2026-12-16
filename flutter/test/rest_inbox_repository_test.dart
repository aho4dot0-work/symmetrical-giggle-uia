import 'dart:convert';

import 'package:flutter_test/flutter_test.dart';
import 'package:http/http.dart' as http;
import 'package:http/testing.dart';
import 'package:symmetrical_giggle/features/auth/domain/auth_session.dart';
import 'package:symmetrical_giggle/features/inbox/data/rest_inbox_repository.dart';
import 'package:symmetrical_giggle/features/inbox/domain/inbox_repository.dart';

void main() {
  test('maps conversation metadata from the authenticated REST page', () async {
    final repository = RestInboxRepository(
      baseUrl: 'http://127.0.0.1:8081',
      sessionProvider: () => _session('access-1'),
      refreshSession: () async => _session('access-2'),
      client: MockClient((request) async {
        expect(request.method, 'GET');
        expect(request.url.path, '/api/v1/communication/conversations');
        expect(request.url.queryParameters, {'page': '0', 'size': '20'});
        expect(request.headers['Authorization'], 'Bearer access-1');
        return http.Response.bytes(
          utf8.encode(jsonEncode(_conversationPage())),
          200,
          headers: {'content-type': 'application/json; charset=utf-8'},
        );
      }),
    );

    final page = await repository.loadConversations();

    expect(page.totalElements, 1);
    expect(page.hasMore, isFalse);
    expect(page.items.single.name, 'Mai Anh');
    expect(page.items.single.preview, 'Mai Anh: Xin chào');
    expect(page.items.single.participantNames['user-2'], 'Mai Anh');
    expect(page.items.single.isOnline, isFalse);
    repository.dispose();
  });

  test(
    'reverses newest-first messages and derives pagination from totals',
    () async {
      var requestCount = 0;
      final repository = RestInboxRepository(
        baseUrl: 'http://127.0.0.1:8081',
        sessionProvider: () => _session('access-1'),
        refreshSession: () async => _session('access-2'),
        client: MockClient((request) async {
          requestCount++;
          if (request.url.path.endsWith('/messages')) {
            expect(request.url.queryParameters, {'page': '0', 'size': '2'});
            return http.Response.bytes(
              utf8.encode(
                jsonEncode({
                  'items': [
                    _message('message-2', 'user-2', 'Mới hơn'),
                    _message('message-1', 'user-1', 'Cũ hơn'),
                  ],
                  'page': 0,
                  'size': 2,
                  'totalElements': 4,
                  'hasMore': false,
                }),
              ),
              200,
              headers: {'content-type': 'application/json; charset=utf-8'},
            );
          }
          return http.Response.bytes(
            utf8.encode(jsonEncode(_conversationPage())),
            200,
            headers: {'content-type': 'application/json; charset=utf-8'},
          );
        }),
      );

      await repository.loadConversations();
      final page = await repository.loadMessages('conversation-1', size: 2);

      expect(requestCount, 2);
      expect(page.items.map((item) => item.id), ['message-1', 'message-2']);
      expect(page.items.first.author, 'Bạn');
      expect(page.items.last.author, 'Mai Anh');
      expect(page.items.every((item) => !item.isPreview), isTrue);
      expect(page.hasMore, isTrue);
      repository.dispose();
    },
  );

  test(
    'refreshes once after 401 and retries with the rotated access token',
    () async {
      var requestCount = 0;
      var refreshCount = 0;
      final authorizationHeaders = <String?>[];
      final repository = RestInboxRepository(
        baseUrl: 'http://127.0.0.1:8081',
        sessionProvider: () => _session('access-old'),
        refreshSession: () async {
          refreshCount++;
          return _session('access-rotated');
        },
        client: MockClient((request) async {
          requestCount++;
          authorizationHeaders.add(request.headers['Authorization']);
          if (requestCount == 1) return http.Response('{}', 401);
          return http.Response.bytes(
            utf8.encode(jsonEncode(_conversationPage())),
            200,
            headers: {'content-type': 'application/json; charset=utf-8'},
          );
        }),
      );

      final page = await repository.loadConversations();

      expect(page.items, hasLength(1));
      expect(requestCount, 2);
      expect(refreshCount, 1);
      expect(authorizationHeaders, [
        'Bearer access-old',
        'Bearer access-rotated',
      ]);
      repository.dispose();
    },
  );

  test(
    'sends the caller-provided idempotency key without changing it',
    () async {
      final repository = RestInboxRepository(
        baseUrl: 'http://127.0.0.1:8081',
        sessionProvider: () => _session('access-1'),
        refreshSession: () async => _session('access-2'),
        client: MockClient((request) async {
          expect(request.method, 'POST');
          expect(jsonDecode(request.body), {
            'content': 'Nội dung gửi',
            'clientMessageId': 'flutter-stable-key',
          });
          return http.Response.bytes(
            utf8.encode(
              jsonEncode(_message('message-3', 'user-1', 'Nội dung gửi')),
            ),
            200,
            headers: {'content-type': 'application/json; charset=utf-8'},
          );
        }),
      );

      final message = await repository.sendMessage(
        conversationId: 'conversation-1',
        text: 'Nội dung gửi',
        clientMessageId: 'flutter-stable-key',
      );

      expect(message.id, 'message-3');
      expect(message.isMine, isTrue);
      expect(message.isPreview, isFalse);
      repository.dispose();
    },
  );

  test('does not issue requests without an authenticated session', () async {
    var requestCount = 0;
    final repository = RestInboxRepository(
      baseUrl: 'http://127.0.0.1:8081',
      sessionProvider: () => null,
      refreshSession: () async => null,
      client: MockClient((_) async {
        requestCount++;
        return http.Response('{}', 200);
      }),
    );

    await expectLater(
      repository.loadConversations(),
      throwsA(
        isA<InboxApiException>().having(
          (error) => error.statusCode,
          'statusCode',
          401,
        ),
      ),
    );

    expect(requestCount, 0);
    repository.dispose();
  });

  test(
    'retries a send once after refresh with the same idempotency key',
    () async {
      var requestCount = 0;
      var refreshCount = 0;
      final requestBodies = <String>[];
      final authorizationHeaders = <String?>[];
      final repository = RestInboxRepository(
        baseUrl: 'http://127.0.0.1:8081',
        sessionProvider: () => _session('access-old'),
        refreshSession: () async {
          refreshCount++;
          return _session('access-rotated');
        },
        client: MockClient((request) async {
          requestCount++;
          requestBodies.add(request.body);
          authorizationHeaders.add(request.headers['Authorization']);
          if (requestCount == 1) return http.Response('{}', 401);
          return http.Response.bytes(
            utf8.encode(
              jsonEncode(_message('message-retried', 'user-1', 'Gửi lại')),
            ),
            200,
            headers: {'content-type': 'application/json; charset=utf-8'},
          );
        }),
      );

      final message = await repository.sendMessage(
        conversationId: 'conversation-1',
        text: 'Gửi lại',
        clientMessageId: 'stable-retry-key',
      );

      expect(message.id, 'message-retried');
      expect(requestCount, 2);
      expect(refreshCount, 1);
      expect(requestBodies, hasLength(2));
      expect(requestBodies[0], requestBodies[1]);
      final retriedBody = jsonDecode(requestBodies[1]) as Map<String, dynamic>;
      expect(retriedBody['clientMessageId'], 'stable-retry-key');
      expect(authorizationHeaders, [
        'Bearer access-old',
        'Bearer access-rotated',
      ]);
      repository.dispose();
    },
  );
  test('does not refresh repeatedly when the retried request is still unauthorized', () async {
    var requestCount = 0;
    var refreshCount = 0;
    final repository = RestInboxRepository(
      baseUrl: 'http://127.0.0.1:8081',
      sessionProvider: () => _session('access-old'),
      refreshSession: () async {
        refreshCount++;
        return _session('access-rotated');
      },
      client: MockClient((_) async {
        requestCount++;
        return http.Response('{}', 401);
      }),
    );

    await expectLater(
      repository.loadConversations(),
      throwsA(
        isA<InboxApiException>().having(
          (error) => error.statusCode,
          'statusCode',
          401,
        ),
      ),
    );

    expect(requestCount, 2);
    expect(refreshCount, 1);
    repository.dispose();
  });
}

Map<String, Object?> _conversationPage() => {
  'items': [
    {
      'id': 'conversation-1',
      'type': 'DIRECT',
      'name': null,
      'updatedAt': '2026-12-13T02:00:00Z',
      'participantCount': 2,
      'unreadCount': 3,
      'lastMessage': {
        'id': 'message-1',
        'senderId': 'user-2',
        'content': 'Xin chào',
        'createdAt': '2026-12-13T02:00:00Z',
        'attachments': [],
      },
      'participants': [
        {
          'userId': 'user-1',
          'displayName': 'Tài khoản hiện tại',
          'online': false,
        },
        {'userId': 'user-2', 'displayName': 'Mai Anh', 'online': false},
      ],
    },
  ],
  'page': 0,
  'size': 20,
  'totalElements': 1,
};

Map<String, Object?> _message(String id, String senderId, String content) => {
  'id': id,
  'conversationId': 'conversation-1',
  'senderId': senderId,
  'content': content,
  'clientMessageId': 'client-$id',
  'status': 'SENT',
  'createdAt': '2026-12-13T02:00:00Z',
  'attachments': [],
  'reactions': [],
};

AuthSession _session(String accessToken) => AuthSession(
  userAccountId: 'user-1',
  primaryEmail: 'member@example.com',
  displayName: 'Member',
  sessionId: 'session-1',
  accessToken: accessToken,
  refreshToken: 'refresh-$accessToken',
  expiresAt: DateTime.utc(2026, 12, 13, 3),
);
