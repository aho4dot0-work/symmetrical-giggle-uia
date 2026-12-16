import 'package:material_ui/material_ui.dart';

import '../theme/app_colors.dart';

class AppAvatar extends StatelessWidget {
  const AppAvatar({
    super.key,
    required this.initials,
    required this.color,
    this.size = 42,
    this.isOnline = false,
    this.semanticStatusLabel,
  });

  final String initials;
  final Color color;
  final double size;
  final bool isOnline;
  final String? semanticStatusLabel;

  @override
  Widget build(BuildContext context) {
    final onlineIndicator = Container(
      width: 11,
      height: 11,
      decoration: BoxDecoration(
        color: AppColors.positive,
        shape: BoxShape.circle,
        border: Border.all(color: AppColors.surface, width: 2),
      ),
    );

    return SizedBox(
      width: size,
      height: size,
      child: Stack(
        clipBehavior: Clip.none,
        children: [
          ExcludeSemantics(
            child: CircleAvatar(
              radius: size / 2,
              backgroundColor: color,
              child: Text(
                initials,
                style: TextStyle(
                  color: AppColors.text,
                  fontSize: size * 0.29,
                  fontWeight: FontWeight.w500,
                ),
              ),
            ),
          ),
          if (isOnline)
            Positioned(
              right: 0,
              bottom: 0,
              child: semanticStatusLabel == null
                  ? onlineIndicator
                  : Semantics(
                      label: semanticStatusLabel,
                      child: onlineIndicator,
                    ),
            ),
        ],
      ),
    );
  }
}
