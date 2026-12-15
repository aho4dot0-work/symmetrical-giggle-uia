import 'dart:async';

import 'package:flutter_test/flutter_test.dart';
import 'package:symmetrical_giggle/features/auth/application/auth_controller.dart';
import 'package:symmetrical_giggle/features/auth/domain/auth_repository.dart';
import 'package:symmetrical_giggle/features/auth/domain/auth_session.dart';

void main() {
  late FakeAuthRepository repository;
  late AuthController controller;

  setUp(() {
    repository = FakeAuthRepository();
    controller = AuthController(repository: repository);
  });

  tearDown(() {
    controller.dispose();
  });

  test('restores a rotated session', () async {
    await controller.restoreSession();

    expect(controller.status, AuthStatus.signedIn);
    expect(controller.session?.accessToken, 'rotated-access');
    expect(repository.restoreCalls, 1);
  });

  test('coalesces concurrent access-token refresh requests', () async {
    await controller.restoreSession();

    final refreshed = await Future.wait([
      controller.refreshSession(),
      controller.refreshSession(),
    ]);

    expect(repository.restoreCalls, 2);
    expect(refreshed, everyElement(isNotNull));
    expect(controller.status, AuthStatus.signedIn);
  });

  test('signs in and exposes the authenticated account', () async {
    await controller.restoreSession();
    final succeeded = await controller.signIn(
      identifier: 'member@example.com',
      password: 'correct-password',
    );

    expect(succeeded, isTrue);
    expect(controller.status, AuthStatus.signedIn);
    expect(controller.session?.primaryEmail, 'member@example.com');
    expect(repository.lastIdentifier, 'member@example.com');
  });

  test('keeps the user signed out after rejected credentials', () async {
    await controller.restoreSession();
    repository.loginFailure = const AuthApiException(
      401,
      'Email hoặc mật khẩu chưa chính xác',
    );

    final succeeded = await controller.signIn(
      identifier: 'member@example.com',
      password: 'wrong-password',
    );

    expect(succeeded, isFalse);
    expect(controller.status, AuthStatus.signedOut);
    expect(controller.errorMessage, contains('mật khẩu'));
  });

  test('waits for an in-flight sign-in before clearing its session', () async {
    await controller.restoreSession();
    final pendingSignIn = Completer<AuthSession>();
    repository.pendingSignIn = pendingSignIn;

    final signIn = controller.signIn(
      identifier: 'member@example.com',
      password: 'correct-password',
    );
    final signOut = controller.signOut();

    expect(repository.signOutCalls, 0);
    expect(
      await controller.signIn(
        identifier: 'member@example.com',
        password: 'another-password',
      ),
      isFalse,
    );

    pendingSignIn.complete(
      AuthSession(
        userAccountId: 'user-1',
        primaryEmail: 'member@example.com',
        displayName: 'Member',
        sessionId: 'session-1',
        accessToken: 'late-login-access',
        refreshToken: 'late-login-refresh',
        expiresAt: DateTime.utc(2026, 12, 12, 23),
      ),
    );

    expect(await signIn, isFalse);
    await signOut;

    expect(repository.signOutCalls, 1);
    expect(controller.status, AuthStatus.signedOut);
    expect(controller.session, isNull);
  });

  test('signs out after requesting session revocation', () async {
    await controller.restoreSession();
    await controller.signOut();

    expect(controller.status, AuthStatus.signedOut);
    expect(controller.session, isNull);
    expect(repository.signOutCalls, 1);
  });
}

class FakeAuthRepository implements AuthRepository {
  int restoreCalls = 0;
  int signOutCalls = 0;
  String? lastIdentifier;
  AuthApiException? loginFailure;
  Completer<AuthSession>? pendingSignIn;

  AuthSession _session(String token) => AuthSession(
    userAccountId: 'user-1',
    primaryEmail: 'member@example.com',
    displayName: 'Member',
    sessionId: 'session-1',
    accessToken: token,
    refreshToken: 'refresh-$token',
    expiresAt: DateTime.utc(2026, 12, 12, 23),
  );

  @override
  Future<AuthSession?> restoreSession() async {
    restoreCalls++;
    return _session('rotated-access');
  }

  @override
  Future<AuthSession> signIn({
    required String identifier,
    required String password,
  }) async {
    lastIdentifier = identifier;
    if (loginFailure != null) throw loginFailure!;
    final pending = pendingSignIn;
    if (pending != null) return pending.future;
    return _session('login-access');
  }

  @override
  Future<void> signOut() async {
    signOutCalls++;
  }

  @override
  void dispose() {}
}
