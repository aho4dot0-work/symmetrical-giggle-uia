import 'package:flutter/foundation.dart';
import 'package:material_ui/material_ui.dart';

import 'app/app_section.dart';
import 'app/rango_app.dart';

void main() {
  final initialSection = kIsWeb
      ? AppSection.fromPreview(Uri.base.queryParameters['preview'])
      : AppSection.messages;

  runApp(RangoApp(initialSection: initialSection));
}
