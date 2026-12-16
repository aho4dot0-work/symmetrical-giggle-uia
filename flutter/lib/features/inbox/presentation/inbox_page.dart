import 'dart:async';

import 'package:material_ui/material_ui.dart';

import '../../../core/theme/app_breakpoints.dart';
import '../../../core/theme/app_colors.dart';
import '../../../core/widgets/adaptive_page_route.dart';
import '../../../core/widgets/app_avatar.dart';
import '../../../core/widgets/preview_notice.dart';
import '../application/inbox_controller.dart';
import 'conversation_list.dart';
import 'conversation_view.dart';

class InboxPage extends StatelessWidget {
  const InboxPage({
    super.key,
    required this.controller,
    this.showPreviewNotice = true,
  });

  final InboxController controller;
  final bool showPreviewNotice;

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
        adaptivePageRoute<void>(
          context,
          (context) => ConversationPage(
            controller: controller,
            showPreviewNotice: showPreviewNotice,
          ),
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
                  if (showPreviewNotice)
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
                      onOpenConversation: (id) =>
                          _openConversation(context, id, isCompact: isCompact),
                    ),
                  ),
                ],
              ),
            ),
            if (!isCompact) ...[
              const VerticalDivider(width: 1, color: AppColors.line),
              Expanded(child: ConversationView(controller: controller)),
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
    this.showPreviewNotice = true,
  });

  final InboxController controller;
  final bool showPreviewNotice;

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: AppColors.canvas,
      body: SafeArea(
        child: ConversationView(
          controller: controller,
          showBackButton: true,
          showPreviewNotice: showPreviewNotice,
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
              const Padding(
                padding: EdgeInsets.all(16),
                child: Text('Thông tin bổ sung chưa được kết nối Backend'),
              ),
            ],
          ),
        );
      },
    );
  }
}
