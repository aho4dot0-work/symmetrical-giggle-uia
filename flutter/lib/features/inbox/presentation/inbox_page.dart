import 'dart:async';

import 'package:flutter/material.dart';

import '../../../core/theme/app_breakpoints.dart';
import '../../../core/theme/app_colors.dart';
import '../../../core/theme/app_spacing.dart';
import '../../../core/widgets/app_avatar.dart';
import '../../../core/widgets/preview_notice.dart';
import '../application/inbox_controller.dart';
import 'conversation_list.dart';
import 'conversation_view.dart';

class InboxPage extends StatelessWidget {
  const InboxPage({
    super.key,
    required this.controller,
  });

  final InboxController controller;

  void _openConversation(
    BuildContext context,
    String conversationId, {
    required bool isCompact,
  }) {
    unawaited(controller.selectConversation(conversationId));
    if (!isCompact) {
      return;
    }

    unawaited(
      Navigator.of(context).push(
        MaterialPageRoute<void>(
          builder: (context) => ConversationPage(controller: controller),
        ),
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    return LayoutBuilder(
      builder: (context, constraints) {
        final width = constraints.maxWidth;
        final isCompact = width < AppBreakpoints.inboxSplit;
        final showDetails = width >= AppBreakpoints.wide;

        return Row(
          children: [
            SizedBox(
              width: isCompact ? width : 320,
              child: Column(
                children: [
                  const Padding(
                    padding: EdgeInsets.fromLTRB(20, 14, 20, 0),
                    child: Align(
                      alignment: Alignment.centerLeft,
                      child: PreviewNotice(),
                    ),
                  ),
                  Expanded(
                    child: ConversationList(
                      controller: controller,
                      showPageTitle: true,
                      onOpenConversation: (id) => _openConversation(
                        context,
                        id,
                        isCompact: isCompact,
                      ),
                    ),
                  ),
                ],
              ),
            ),
            if (!isCompact) ...[
              const VerticalDivider(width: 1, color: AppColors.line),
              Expanded(
                child: ConversationView(controller: controller),
              ),
              if (showDetails) _ConversationDetails(controller: controller),
            ],
          ],
        );
      },
    );
  }
}

class ConversationPage extends StatelessWidget {
  const ConversationPage({
    super.key,
    required this.controller,
  });

  final InboxController controller;

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: AppColors.canvas,
      body: SafeArea(
        child: ConversationView(
          controller: controller,
          showBackButton: true,
          onBack: () => Navigator.of(context).pop(),
        ),
      ),
    );
  }
}

class _ConversationDetails extends StatelessWidget {
  const _ConversationDetails({required this.controller});

  final InboxController controller;

  @override
  Widget build(BuildContext context) {
    return ListenableBuilder(
      listenable: controller,
      builder: (context, child) {
        final conversation = controller.selectedConversation;
        if (conversation == null) {
          return const SizedBox(width: 260);
        }

        return Container(
          width: 260,
          decoration: const BoxDecoration(
            color: AppColors.surface,
            border: Border(left: BorderSide(color: AppColors.line)),
          ),
          child: Column(
            children: [
              const SizedBox(height: 30),
              AppAvatar(
                initials: conversation.initials,
                color: AppColors.avatar(conversation.avatarTone),
                isOnline: conversation.isOnline,
                size: 70,
              ),
              const SizedBox(height: 12),
              Text(
                conversation.name,
                style: Theme.of(context).textTheme.titleMedium,
              ),
              const SizedBox(height: 4),
              Text(
                conversation.subtitle,
                style: Theme.of(context).textTheme.bodySmall,
              ),
              const SizedBox(height: 22),
              const Divider(color: AppColors.line),
              const _DetailRow(
                icon: Icons.notifications_none,
                label: 'Thông báo',
                value: 'Bật',
              ),
              const _DetailRow(
                icon: Icons.search,
                label: 'Tìm trong hội thoại',
              ),
              const _DetailRow(
                icon: Icons.photo_library_outlined,
                label: 'Tệp và hình ảnh',
                value: '12',
              ),
              const _DetailRow(
                icon: Icons.push_pin_outlined,
                label: 'Tin đã ghim',
                value: '2',
              ),
            ],
          ),
        );
      },
    );
  }
}

class _DetailRow extends StatelessWidget {
  const _DetailRow({
    required this.icon,
    required this.label,
    this.value = '',
  });

  final IconData icon;
  final String label;
  final String value;

  @override
  Widget build(BuildContext context) {
    return ListTile(
      dense: true,
      leading: Icon(icon, size: 18),
      title: Text(label, style: Theme.of(context).textTheme.bodyMedium),
      trailing: value.isEmpty
          ? null
          : Text(value, style: Theme.of(context).textTheme.bodySmall),
    );
  }
}
