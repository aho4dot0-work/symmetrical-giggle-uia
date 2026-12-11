import 'package:material_ui/material_ui.dart';

import '../core/theme/app_theme.dart';
import 'app_shell.dart';

class RangoApp extends StatelessWidget {
  const RangoApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'rango-udi',
      debugShowCheckedModeBanner: false,
      theme: AppTheme.light,
      home: const AppShell(),
    );
  }
}
