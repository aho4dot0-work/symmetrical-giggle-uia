import 'package:material_ui/material_ui.dart';

import '../core/theme/app_theme.dart';
import '../features/auth/presentation/auth_gate.dart';
import 'app_section.dart';
import 'app_shell.dart';

class RangoApp extends StatelessWidget {
  const RangoApp({
    super.key,
    this.initialSection = AppSection.messages,
    this.initialPersonId,
    this.apiBaseUrl = const String.fromEnvironment('CHATAPP_API_BASE_URL'),
  });

  final AppSection initialSection;
  final String? initialPersonId;
  final String apiBaseUrl;

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'rango-udi',
      debugShowCheckedModeBanner: false,
      theme: AppTheme.light,
      home: apiBaseUrl.trim().isEmpty
          ? AppShell(
              initialSection: initialSection,
              initialPersonId: initialPersonId,
            )
          : AuthGate(baseUrl: apiBaseUrl),
    );
  }
}
