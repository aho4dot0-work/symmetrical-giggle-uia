import 'package:material_ui/material_ui.dart';

import '../design/avatar_tone.dart';

abstract final class AppColors {
  static const Color canvas = Color(0xFFF5F4F0);
  static const Color surface = Color(0xFFFFFEFC);
  static const Color surfaceRaised = Color(0xFFF0EFEA);
  static const Color surfaceSelected = Color(0xFFECE9E2);
  static const Color rail = Color(0xFF282925);
  static const Color railSelected = Color(0xFF3A3B35);

  static const Color text = Color(0xFF272824);
  static const Color secondaryText = Color(0xFF66675F);
  static const Color mutedText = Color(0xFF85867D);
  static const Color line = Color(0xFFE3E1DA);

  static const Color accent = Color(0xFF9F4335);
  static const Color accentSoft = Color(0xFFF3E7E3);
  static const Color positive = Color(0xFF36795A);
  static const Color warning = Color(0xFF95652F);
  static const Color negative = Color(0xFFB54743);

  static const Color avatarRose = Color(0xFFE6C9B9);
  static const Color avatarSage = Color(0xFFC8D4C7);
  static const Color avatarBlue = Color(0xFFC9D0E1);
  static const Color avatarSand = Color(0xFFD5D0C1);
  static const Color avatarLilac = Color(0xFFE7DDE3);

  static Color avatar(AvatarTone tone) {
    return switch (tone) {
      AvatarTone.rose => avatarRose,
      AvatarTone.sage => avatarSage,
      AvatarTone.blue => avatarBlue,
      AvatarTone.sand => avatarSand,
      AvatarTone.lilac => avatarLilac,
    };
  }
}
