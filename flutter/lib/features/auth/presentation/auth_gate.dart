import 'dart:async';

import 'package:material_ui/material_ui.dart';

import '../../../app/app_shell.dart';
import '../../inbox/data/rest_inbox_repository.dart';
import '../application/auth_controller.dart';
import '../data/rest_auth_repository.dart';
import '../domain/auth_repository.dart';
import 'sign_in_page.dart';

class AuthGate extends StatefulWidget {
  const AuthGate({super.key, required this.baseUrl});

  final String baseUrl;

  @override
  State<AuthGate> createState() => _AuthGateState();
}

class _AuthGateState extends State<AuthGate> {
  late final AuthRepository _repository;
  late final AuthController _controller;
  late final RestInboxRepository _inboxRepository;

  @override
  void initState() {
    super.initState();
    _repository = RestAuthRepository(baseUrl: widget.baseUrl);
    _controller = AuthController(repository: _repository);
    _inboxRepository = RestInboxRepository(
      baseUrl: widget.baseUrl,
      sessionProvider: () => _controller.session,
      refreshSession: _controller.refreshSession,
    );
    unawaited(_controller.restoreSession());
  }

  @override
  void dispose() {
    _controller.dispose();
    _inboxRepository.dispose();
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
            inboxRepository: _inboxRepository,
            showPreviewNotice: false,
            onSignOut: () => unawaited(_controller.signOut()),
          ),
          AuthStatus.signedOut ||
          AuthStatus.submitting => SignInPage(controller: _controller),
        };
      },
    );
  }
}
