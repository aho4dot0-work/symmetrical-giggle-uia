import 'package:flutter/foundation.dart';

import '../domain/auth_repository.dart';
import '../domain/auth_session.dart';

enum AuthStatus { checking, signedOut, submitting, signedIn }

class AuthController extends ChangeNotifier {
  AuthController({required AuthRepository repository}) : this._(repository);

  AuthController._(this._repository);

  final AuthRepository _repository;

  AuthStatus _status = AuthStatus.checking;
  AuthSession? _session;
  String? _errorMessage;
  Future<AuthSession?>? _refreshOperation;
  Future<bool>? _signInOperation;
  Future<void>? _signOutOperation;
  int _operationGeneration = 0;
  bool _disposed = false;

  AuthStatus get status => _status;
  AuthSession? get session => _session;
  String? get errorMessage => _errorMessage;

  Future<void> restoreSession() async {
    if (_disposed || _status != AuthStatus.checking) return;
    try {
      _session = await _repository.restoreSession();
      _status = _session == null ? AuthStatus.signedOut : AuthStatus.signedIn;
      _errorMessage = null;
    } on Object {
      _session = null;
      _status = AuthStatus.signedOut;
      _errorMessage = 'Không thể kiểm tra phiên đăng nhập. Hãy kiểm tra kết nối Backend rồi thử lại.';
    }
    _notifyIfActive();
  }

  Future<AuthSession?> refreshSession() {
    if (_disposed || _session == null || _signOutOperation != null) {
      return Future<AuthSession?>.value();
    }
    final pending = _refreshOperation;
    if (pending != null) return pending;

    final generation = _operationGeneration;
    final operation = _performRefresh(generation);
    _refreshOperation = operation;
    return operation.whenComplete(() {
      if (identical(_refreshOperation, operation)) {
        _refreshOperation = null;
      }
    });
  }

  Future<AuthSession?> _performRefresh(int generation) async {
    try {
      final refreshed = await _repository.restoreSession();
      if (_disposed || generation != _operationGeneration) return null;

      _session = refreshed;
      _status = refreshed == null ? AuthStatus.signedOut : AuthStatus.signedIn;
      _errorMessage = refreshed == null
          ? 'Phiên đăng nhập đã hết hạn. Hãy đăng nhập lại.'
          : null;
      _notifyIfActive();
      return refreshed;
    } on Object {
      if (!_disposed && generation == _operationGeneration) {
        _errorMessage =
            'Không thể làm mới phiên đăng nhập do lỗi kết nối. Hãy thử lại.';
        _notifyIfActive();
      }
      rethrow;
    }
  }

  Future<bool> signIn({
    required String identifier,
    required String password,
  }) {
    if (_disposed ||
        _status == AuthStatus.submitting ||
        _signOutOperation != null) {
      return Future<bool>.value(false);
    }

    final operation = _performSignIn(
      identifier: identifier,
      password: password,
    );
    late final Future<bool> trackedOperation;
    trackedOperation = operation.whenComplete(() {
      if (identical(_signInOperation, trackedOperation)) {
        _signInOperation = null;
      }
    });
    _signInOperation = trackedOperation;
    return trackedOperation;
  }

  Future<bool> _performSignIn({
    required String identifier,
    required String password,
  }) async {
    final generation = ++_operationGeneration;
    _status = AuthStatus.submitting;
    _errorMessage = null;
    _notifyIfActive();

    try {
      final session = await _repository.signIn(
        identifier: identifier,
        password: password,
      );
      if (_disposed || generation != _operationGeneration) return false;

      _session = session;
      _status = AuthStatus.signedIn;
      _notifyIfActive();
      return true;
    } on AuthApiException catch (error) {
      if (_disposed || generation != _operationGeneration) return false;
      _session = null;
      _errorMessage = error.message;
    } on Object {
      if (_disposed || generation != _operationGeneration) return false;
      _session = null;
      _errorMessage =
          'Không thể kết nối Backend. Kiểm tra API URL và trạng thái máy chủ.';
    }

    _status = AuthStatus.signedOut;
    _notifyIfActive();
    return false;
  }

  Future<void> signOut() {
    if (_disposed) return Future<void>.value();
    final pending = _signOutOperation;
    if (pending != null) return pending;

    final operation = _performSignOut();
    late final Future<void> trackedOperation;
    trackedOperation = operation.whenComplete(() {
      if (identical(_signOutOperation, trackedOperation)) {
        _signOutOperation = null;
      }
    });
    _signOutOperation = trackedOperation;
    return trackedOperation;
  }

  Future<void> _performSignOut() async {
    _operationGeneration++;
    final pendingSignIn = _signInOperation;
    if (pendingSignIn != null) {
      try {
        await pendingSignIn;
      } on Object {
        // Credential clearing remains mandatory if sign-in fails.
      }
    }

    final pendingRefresh = _refreshOperation;
    if (pendingRefresh != null) {
      try {
        await pendingRefresh;
      } on Object {
        // Local credential clearing remains mandatory when refresh fails.
      }
    }
    try {
      await _repository.signOut();
    } on Object {
      // The repository clears local credentials even when revocation is offline.
    }
    _session = null;
    _errorMessage = null;
    _status = AuthStatus.signedOut;
    _notifyIfActive();
  }

  void _notifyIfActive() {
    if (!_disposed) notifyListeners();
  }

  @override
  void dispose() {
    _disposed = true;
    super.dispose();
  }
}
