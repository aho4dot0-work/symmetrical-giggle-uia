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

  Future<bool> signIn({
    required String identifier,
    required String password,
  }) async {
    if (_disposed || _status == AuthStatus.submitting) return false;

    _status = AuthStatus.submitting;
    _errorMessage = null;
    _notifyIfActive();

    try {
      _session = await _repository.signIn(
        identifier: identifier,
        password: password,
      );
      _status = AuthStatus.signedIn;
      _notifyIfActive();
      return true;
    } on AuthApiException catch (error) {
      _session = null;
      _errorMessage = error.message;
    } on Object {
      _session = null;
      _errorMessage =
          'Không thể kết nối Backend. Kiểm tra API URL và trạng thái máy chủ.';
    }

    _status = AuthStatus.signedOut;
    _notifyIfActive();
    return false;
  }

  Future<void> signOut() async {
    if (_disposed) return;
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
