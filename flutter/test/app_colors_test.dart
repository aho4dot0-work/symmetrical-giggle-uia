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

  test('action, navigation and avatar colors meet contrast thresholds', () {
    const textPairs = [
      (Colors.white, AppColors.accent),
      (Colors.white, AppColors.negative),
      (AppColors.accent, AppColors.accentSoft),
      (AppColors.text, AppColors.avatarRose),
      (AppColors.text, AppColors.avatarSage),
      (AppColors.text, AppColors.avatarBlue),
      (AppColors.text, AppColors.avatarSand),
      (AppColors.text, AppColors.avatarLilac),
      (AppColors.text, Color(0xFFD9D0C2)),
    ];
    const iconPairs = [
      (Colors.white, AppColors.railSelected),
      (Color(0xFFB9BAB1), AppColors.rail),
      (AppColors.accent, AppColors.surfaceRaised),
      (AppColors.positive, AppColors.surface),
    ];

    for (final (foreground, background) in textPairs) {
      expect(contrastRatio(foreground, background), greaterThanOrEqualTo(4.5));
    }
    for (final (foreground, background) in iconPairs) {
      expect(contrastRatio(foreground, background), greaterThanOrEqualTo(3));
    }
  });
}
