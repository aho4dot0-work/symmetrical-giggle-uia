import 'dart:async';

import 'package:material_ui/material_ui.dart';

import '../../../app/app_shell.dart';
import '../application/auth_controller.dart';
import '../data/rest_auth_repository.dart';
import '../domain/auth_repository.dart';
import 'sign_in_page.dart';

class AuthGate extends StatefulWidget {
  const AuthGate({
    super.key,
    required this.baseUrl,
  });

  final String baseUrl;

  @override
  State<AuthGate> createState() => _AuthGateState();
}

class _AuthGateState extends State<AuthGate> {
  late final AuthRepository _repository;
  late final AuthController _controller;

  @override
  void initState() {
    super.initState();
    _repository = RestAuthRepository(baseUrl: widget.baseUrl);
    _controller = AuthController(repository: _repository);
    unawaited(_controller.restoreSession());
  }

  @override
  void dispose() {
    _controller.dispose();
    _repository.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return ListenableBuilder(
      listenable: _controller,
      builder: (context, child) {
        return switch (_controller.status) {
          AuthStatus.checking => const Scaffold(
            body: Center(child: CircularProgressIndicator()),
          ),
          AuthStatus.signedIn => AppShell(
            onSignOut: () => unawaited(_controller.signOut()),
          ),
          AuthStatus.signedOut || AuthStatus.submitting => SignInPage(
            controller: _controller,
          ),
        };
      },
    );
  }
}
