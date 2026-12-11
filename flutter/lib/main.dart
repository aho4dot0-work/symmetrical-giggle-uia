import 'package:flutter/foundation.dart';
import 'package:material_ui/material_ui.dart';

import 'app/app_section.dart';
import 'app/rango_app.dart';

void main() {
  final queryParameters = kIsWeb ? Uri.base.queryParameters : const <String, String>{};
  final initialSection = AppSection.fromPreview(queryParameters['preview']);
  final initialPersonId = queryParameters['profile'] == 'mai' ? 'mai' : null;

  runApp(
    RangoApp(
      initialSection: initialSection,
      initialPersonId: initialPersonId,
    ),
  );
}
