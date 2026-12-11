import 'package:material_ui/material_ui.dart';

import '../../../core/theme/app_colors.dart';
import '../../../core/theme/app_spacing.dart';
import '../../../core/widgets/app_avatar.dart';
import '../../../core/widgets/preview_notice.dart';
import '../domain/person.dart';

class PersonProfilePanel extends StatefulWidget {
  const PersonProfilePanel({super.key, required this.person});

  final Person person;

  @override
  State<PersonProfilePanel> createState() => _PersonProfilePanelState();
}

class _PersonProfilePanelState extends State<PersonProfilePanel> {
  static const List<String> _muteDurations = [
    '1 giờ',
    '8 giờ',
    '24 giờ',
    '7 ngày',
    'Đến khi bỏ tắt tiếng',
  ];

  bool _isBlocked = false;
  String? _mutedFor;

  Future<void> _toggleBlock() async {
    final shouldBlock = !_isBlocked;
    final confirmed = await showDialog<bool>(
      context: context,
      builder: (dialogContext) => AlertDialog(
        title: Text(shouldBlock ? 'Chặn người này?' : 'Bỏ chặn người này?'),
        content: Text(
          shouldBlock
              ? 'Chặn \${widget.person.name}? Hai tài khoản sẽ không thể tạo hoặc chấp nhận lời mời kết bạn mới.'
              : 'Bỏ chặn \${widget.person.name}? Hai tài khoản có thể gửi hoặc chấp nhận lời mời kết bạn trở lại.',
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(dialogContext, false),
            child: const Text('Hủy'),
          ),
          FilledButton(
            onPressed: () => Navigator.pop(dialogContext, true),
            child: Text(shouldBlock ? 'Xác nhận chặn' : 'Xác nhận bỏ chặn'),
          ),
        ],
      ),
    );

    if (!mounted || confirmed != true) {
      return;
    }

    setState(() => _isBlocked = shouldBlock);
  }

  Future<void> _toggleMute() async {
    if (_mutedFor != null) {
      final confirmed = await showDialog<bool>(
        context: context,
        builder: (dialogContext) => AlertDialog(
          title: const Text('Bỏ tắt tiếng?'),
          content: Text('Bỏ tắt tiếng \${widget.person.name}?'),
          actions: [
            TextButton(
              onPressed: () => Navigator.pop(dialogContext, false),
              child: const Text('Hủy'),
            ),
            FilledButton(
              onPressed: () => Navigator.pop(dialogContext, true),
              child: const Text('Xác nhận bỏ tắt tiếng'),
            ),
          ],
        ),
      );

      if (!mounted || confirmed != true) {
        return;
      }

      setState(() => _mutedFor = null);
      return;
    }

    final duration = await showDialog<String>(
      context: context,
      builder: (dialogContext) => AlertDialog(
        title: const Text('Chọn thời hạn tắt tiếng'),
        content: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            for (final option in _muteDurations)
              ListTile(
                contentPadding: EdgeInsets.zero,
                title: Text(option),
                onTap: () => Navigator.pop(dialogContext, option),
              ),
          ],
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(dialogContext),
            child: const Text('Hủy'),
          ),
        ],
      ),
    );

    if (!mounted || duration == null) {
      return;
    }

    setState(() => _mutedFor = duration);
  }

  @override
  Widget build(BuildContext context) {
    final person = widget.person;
    final viewportHeight = MediaQuery.sizeOf(context).height;

    return ConstrainedBox(
      constraints: BoxConstraints(
        maxWidth: 480,
        maxHeight: viewportHeight * 0.88,
      ),
      child: SingleChildScrollView(
        padding: const EdgeInsets.all(AppSpacing.xl),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Row(
              crossAxisAlignment: CrossAxisAlignment.center,
              children: [
                AppAvatar(
                  initials: person.initials,
                  color: AppColors.avatar(person.avatarTone),
                  size: 64,
                ),
                const SizedBox(width: AppSpacing.md),
                Expanded(
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text(
                        person.name,
                        style: Theme.of(context).textTheme.titleLarge,
                      ),
                      const SizedBox(height: AppSpacing.xxs),
                      Text(
                        person.role,
                        style: Theme.of(context).textTheme.bodyMedium,
                      ),
                      if (person.mutualConnections > 0) ...[
                        const SizedBox(height: AppSpacing.xxs),
                        Text(
                          '\${person.mutualConnections} bạn chung',
                          style: Theme.of(context).textTheme.bodySmall,
                        ),
                      ],
                    ],
                  ),
                ),
              ],
            ),
            const SizedBox(height: AppSpacing.lg),
            const PreviewNotice(),
            const SizedBox(height: AppSpacing.sm),
            Container(
              width: double.infinity,
              padding: const EdgeInsets.all(AppSpacing.md),
              decoration: BoxDecoration(
                color: AppColors.surfaceRaised,
                borderRadius: BorderRadius.circular(10),
              ),
              child: const Text(
                'Các thao tác bên dưới chỉ thay đổi bản xem trước trong phiên này. '
                'Chưa có yêu cầu nào được gửi đến Backend.',
              ),
            ),
            const SizedBox(height: AppSpacing.lg),
            Text(
              'Quan hệ xã hội',
              style: Theme.of(context).textTheme.titleMedium,
            ),
            const SizedBox(height: AppSpacing.sm),
            Wrap(
              spacing: AppSpacing.sm,
              runSpacing: AppSpacing.sm,
              children: [
                OutlinedButton.icon(
                  onPressed: _toggleBlock,
                  icon: const Icon(Icons.block_outlined),
                  label: Text(_isBlocked ? 'Bỏ chặn' : 'Chặn'),
                ),
                OutlinedButton.icon(
                  onPressed: _toggleMute,
                  icon: const Icon(Icons.notifications_off_outlined),
                  label: Text(_mutedFor == null ? 'Tắt tiếng' : 'Bỏ tắt tiếng'),
                ),
              ],
            ),
            if (_isBlocked) ...[
              const SizedBox(height: AppSpacing.md),
              const Text(
                'Đã chặn (bản xem trước)',
                style: TextStyle(color: AppColors.negative),
              ),
            ],
            if (_mutedFor != null) ...[
              const SizedBox(height: AppSpacing.sm),
              Text(
                'Đã tắt tiếng: \$_mutedFor (bản xem trước)',
                style: const TextStyle(color: AppColors.secondaryText),
              ),
            ],
            const SizedBox(height: AppSpacing.md),
            Text(
              'Chặn ngăn tạo hoặc chấp nhận lời mời kết bạn mới; không xóa bạn bè hay hội thoại hiện có.',
              style: Theme.of(context).textTheme.bodySmall,
            ),
            const SizedBox(height: AppSpacing.sm),
            Text(
              'Tắt tiếng chỉ ngừng thông báo tin nhắn từ người này. Tin nhắn vẫn được lưu và hiển thị trong hội thoại.',
              style: Theme.of(context).textTheme.bodySmall,
            ),
            const SizedBox(height: AppSpacing.lg),
            Align(
              alignment: Alignment.centerRight,
              child: TextButton(
                onPressed: () => Navigator.pop(context),
                child: const Text('Đóng hồ sơ'),
              ),
            ),
          ],
        ),
      ),
    );
  }
}
