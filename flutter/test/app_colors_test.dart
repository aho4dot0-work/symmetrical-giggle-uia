import 'package:flutter_test/flutter_test.dart';
import 'package:material_ui/material_ui.dart';
import 'package:symmetrical_giggle/core/theme/app_colors.dart';

double contrastRatio(Color foreground, Color background) {
  final first = foreground.computeLuminance();
  final second = background.computeLuminance();
  return first > second
      ? (first + 0.05) / (second + 0.05)
      : (second + 0.05) / (first + 0.05);
}

void main() {
  test('text and semantic colors meet AA on light surfaces', () {
    const foregrounds = {
      'primary': AppColors.text,
      'secondary': AppColors.secondaryText,
      'muted': AppColors.mutedText,
      'accent': AppColors.accent,
      'positive': AppColors.positive,
      'warning': AppColors.warning,
      'negative': AppColors.negative,
    };
    const backgrounds = {
      'canvas': AppColors.canvas,
      'surface': AppColors.surface,
      'raised': AppColors.surfaceRaised,
      'selected': AppColors.surfaceSelected,
    };

    for (final foreground in foregrounds.entries) {
      for (final background in backgrounds.entries) {
        expect(
          contrastRatio(foreground.value, background.value),
          greaterThanOrEqualTo(4.5),
          reason: '${foreground.key} on ${background.key}',
        );
      }
    }
  });
}
