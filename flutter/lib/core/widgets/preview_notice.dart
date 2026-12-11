import 'package:flutter/material.dart';

import '../theme/app_colors.dart';

class PreviewNotice extends StatelessWidget {
  const PreviewNotice({super.key});

  @override
  Widget build(BuildContext context) {
    return const Row(
      mainAxisSize: MainAxisSize.min,
      children: [
        Icon(Icons.visibility_outlined, size: 14, color: AppColors.mutedText),
        SizedBox(width: 6),
        Text(
          'Dữ liệu xem trước',
          style: TextStyle(
            color: AppColors.mutedText,
            fontSize: 11,
          ),
        ),
      ],
    );
  }
}
