import 'dart:async';

import 'package:material_ui/material_ui.dart';

import '../../../core/theme/app_colors.dart';
import '../../../core/theme/app_spacing.dart';
import '../../../core/widgets/app_avatar.dart';
import '../../../core/widgets/preview_notice.dart';
import '../application/inbox_controller.dart';
import '../domain/conversation.dart';

class ConversationView extends StatefulWidget {
  const ConversationView({
    super.key,
    required this.controller,
    this.showBackButton = false,
    this.onBack,
  });

  final InboxController controller;
  final bool showBackButton;
  final VoidCallback? onBack;

  @override
  State<ConversationView> createState() => _ConversationViewState();
}

class _ConversationViewState extends State<ConversationView> {
  final TextEditingController _composerController = TextEditingController();
  final ScrollController _messageScrollController = ScrollController();
  String? _lastConversationId;
  int _lastMessageCount = -1;
  String? _draftConversationId;

  @override
  void initState() {
    super.initState();
    _draftConversationId = widget.controller.selectedConversationId;
    final id = _draftConversationId;
    if (id != null) {
      _composerController.text = widget.controller.draftFor(id);
    }
    _composerController.addListener(_storeDraft);
    widget.controller.addListener(_onInboxChanged);
    _onInboxChanged();
  }

  @override
  void didUpdateWidget(covariant ConversationView oldWidget) {
    super.didUpdateWidget(oldWidget);
    if (oldWidget.controller != widget.controller) {
      oldWidget.controller.removeListener(_onInboxChanged);
      _draftConversationId = null;
      _lastConversationId = null;
      _lastMessageCount = -1;
      widget.controller.addListener(_onInboxChanged);
      _onInboxChanged();
    }
  }

  void _storeDraft() {
    final id = _draftConversationId;
    if (id != null) {
      widget.controller.updateDraft(id, _composerController.text);
    }
  }

  void _onInboxChanged() {
    final id = widget.controller.selectedConversationId;
    final draft = id == null ? '' : widget.controller.draftFor(id);
    if (id != _draftConversationId || _composerController.text != draft) {
      _draftConversationId = id;
      _composerController.value = TextEditingValue(
        text: draft,
        selection: TextSelection.collapsed(offset: draft.length),
      );
    }
    _scrollToLatestMessage(id, widget.controller.messages.length);
  }

  @override
  void dispose() {
    widget.controller.removeListener(_onInboxChanged);
    _composerController.removeListener(_storeDraft);
    _composerController.dispose();
    _messageScrollController.dispose();
    super.dispose();
  }

  Future<void> _sendMessage() async {
    final text = _composerController.text.trim();
    if (text.isEmpty ||
        widget.controller.isSending ||
        widget.controller.isLoadingMessages) {
      return;
    }

    await widget.controller.sendMessage(text);
  }

  void _scrollToLatestMessage(String? conversationId, int messageCount) {
    if (_lastConversationId == conversationId &&
        _lastMessageCount == messageCount) {
      return;
    }

    _lastConversationId = conversationId;
    _lastMessageCount = messageCount;

    WidgetsBinding.instance.addPostFrameCallback((_) {
      if (!mounted || !_messageScrollController.hasClients) {
        return;
      }
      _messageScrollController.jumpTo(
        _messageScrollController.position.maxScrollExtent,
      );
    });
  }

  @override
  Widget build(BuildContext context) {
    return ListenableBuilder(
      listenable: widget.controller,
      builder: (context, child) {
        final conversation = widget.controller.selectedConversation;

        if (conversation == null) {
          return const Center(child: Text('Chọn một hội thoại để bắt đầu'));
        }

        return Column(
          children: [
            if (widget.showBackButton)
              const Padding(
                padding: EdgeInsets.fromLTRB(20, 8, 20, 0),
                child: Align(
                  alignment: Alignment.centerLeft,
                  child: PreviewNotice(),
                ),
              ),
            _ConversationHeader(
              conversation: conversation,
              showBackButton: widget.showBackButton,
              onBack: widget.onBack,
            ),
            Expanded(
              child: widget.controller.isLoadingMessages
                  ? const Center(
                      child: CircularProgressIndicator(
                        color: AppColors.accent,
                        strokeWidth: 2,
                      ),
                    )
                  : _MessageHistory(
                      messages: widget.controller.messages,
                      controller: _messageScrollController,
                    ),
            ),
            if (widget.controller.errorMessage != null)
              _InlineError(
                message: widget.controller.errorMessage!,
                onDismiss: widget.controller.clearError,
              ),
            _MessageComposer(
              controller: _composerController,
              isSending: widget.controller.isSending,
              isLoading: widget.controller.isLoadingMessages,
              onSend: () => unawaited(_sendMessage()),
            ),
          ],
        );
      },
    );
  }
}

class _ConversationHeader extends StatelessWidget {
  const _ConversationHeader({
    required this.conversation,
    required this.showBackButton,
    this.onBack,
  });

  final Conversation conversation;
  final bool showBackButton;
  final VoidCallback? onBack;

  @override
  Widget build(BuildContext context) {
    return Container(
      constraints: const BoxConstraints(minHeight: 72),
      padding: const EdgeInsets.symmetric(
        horizontal: AppSpacing.xl,
        vertical: AppSpacing.xxs,
      ),
      decoration: const BoxDecoration(
        color: AppColors.surface,
        border: Border(bottom: BorderSide(color: AppColors.line)),
      ),
      child: Row(
        children: [
          if (showBackButton) ...[
            IconButton(
              onPressed: onBack,
              icon: const Icon(Icons.arrow_back),
              tooltip: 'Quay lại danh sách',
            ),
            const SizedBox(width: AppSpacing.xs),
          ],
          AppAvatar(
            initials: conversation.initials,
            color: AppColors.avatar(conversation.avatarTone),
            isOnline: conversation.isOnline,
            size: 39,
          ),
          const SizedBox(width: AppSpacing.sm),
          Expanded(
            child: Column(
              mainAxisAlignment: MainAxisAlignment.center,
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  conversation.name,
                  style: Theme.of(context).textTheme.titleMedium,
                ),
                const SizedBox(height: 3),
                Text(
                  conversation.subtitle,
                  style: Theme.of(context).textTheme.bodySmall,
                ),
              ],
            ),
          ),
          if (conversation.isGroup)
            Text('Nhóm', style: Theme.of(context).textTheme.bodySmall)
          else if (conversation.isOnline)
            const Icon(Icons.circle, size: 7, color: AppColors.positive),
        ],
      ),
    );
  }
}

class _MessageHistory extends StatelessWidget {
  const _MessageHistory({required this.messages, required this.controller});

  final List<ChatMessage> messages;
  final ScrollController controller;

  @override
  Widget build(BuildContext context) {
    if (messages.isEmpty) {
      return Center(
        child: Text(
          'Chưa có tin nhắn trong hội thoại này',
          style: Theme.of(context).textTheme.bodyMedium,
        ),
      );
    }

    return ListView.builder(
      controller: controller,
      padding: const EdgeInsets.fromLTRB(28, 22, 28, 28),
      itemCount: messages.length + 1,
      itemBuilder: (context, index) {
        if (index == 0) {
          return const _DateSeparator(label: 'Hôm nay');
        }
        return _MessageBubble(message: messages[index - 1]);
      },
    );
  }
}

class _DateSeparator extends StatelessWidget {
  const _DateSeparator({required this.label});

  final String label;

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.only(bottom: AppSpacing.xl),
      child: Row(
        children: [
          const Expanded(child: Divider(color: AppColors.line)),
          Padding(
            padding: const EdgeInsets.symmetric(horizontal: AppSpacing.md),
            child: Text(label, style: Theme.of(context).textTheme.bodySmall),
          ),
          const Expanded(child: Divider(color: AppColors.line)),
        ],
      ),
    );
  }
}

class _MessageBubble extends StatelessWidget {
  const _MessageBubble({required this.message});

  final ChatMessage message;

  @override
  Widget build(BuildContext context) {
    final isMine = message.isMine;
    return Padding(
      padding: const EdgeInsets.only(bottom: AppSpacing.lg),
      child: Row(
        mainAxisAlignment: isMine
            ? MainAxisAlignment.end
            : MainAxisAlignment.start,
        crossAxisAlignment: CrossAxisAlignment.end,
        children: [
          if (!isMine) ...[
            AppAvatar(
              initials: message.initials,
              color: AppColors.avatarRose,
              size: 30,
            ),
            const SizedBox(width: AppSpacing.xs),
          ],
          Flexible(
            child: Column(
              crossAxisAlignment: isMine
                  ? CrossAxisAlignment.end
                  : CrossAxisAlignment.start,
              children: [
                if (!isMine)
                  Padding(
                    padding: const EdgeInsets.only(
                      left: 3,
                      bottom: AppSpacing.xs,
                    ),
                    child: Text(
                      '${message.author} · ${message.createdAt}',
                      style: Theme.of(context).textTheme.bodySmall,
                    ),
                  ),
                Container(
                  constraints: const BoxConstraints(maxWidth: 520),
                  padding: const EdgeInsets.symmetric(
                    horizontal: AppSpacing.md,
                    vertical: AppSpacing.sm,
                  ),
                  decoration: BoxDecoration(
                    color: isMine
                        ? AppColors.surfaceSelected
                        : AppColors.surface,
                    border: Border.all(color: AppColors.line),
                    borderRadius: BorderRadius.only(
                      topLeft: const Radius.circular(13),
                      topRight: const Radius.circular(13),
                      bottomLeft: Radius.circular(isMine ? 13 : 4),
                      bottomRight: Radius.circular(isMine ? 4 : 13),
                    ),
                  ),
                  child: Text(
                    message.text,
                    style: const TextStyle(
                      color: AppColors.text,
                      fontSize: 13,
                      height: 1.5,
                    ),
                  ),
                ),
                if (isMine)
                  Padding(
                    padding: const EdgeInsets.only(top: 4, right: 3),
                    child: Text(
                      message.createdAt +
                          (message.isRead ? ' · Đã đọc (mẫu)' : ' · Xem trước'),
                      style: Theme.of(context).textTheme.bodySmall,
                    ),
                  ),
              ],
            ),
          ),
        ],
      ),
    );
  }
}

class _MessageComposer extends StatelessWidget {
  const _MessageComposer({
    required this.controller,
    required this.isSending,
    required this.isLoading,
    required this.onSend,
  });

  final TextEditingController controller;
  final bool isSending;
  final bool isLoading;
  final VoidCallback onSend;

  @override
  Widget build(BuildContext context) {
    return Container(
      padding: const EdgeInsets.fromLTRB(20, 12, 20, 16),
      decoration: const BoxDecoration(
        color: AppColors.surface,
        border: Border(top: BorderSide(color: AppColors.line)),
      ),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.end,
        children: [
          Expanded(
            child: MergeSemantics(
              child: Semantics(
                label: 'Viết tin nhắn',
                textField: true,
                child: TextField(
                  controller: controller,
                  minLines: 1,
                  maxLines: 4,
                  textCapitalization: TextCapitalization.sentences,
                  textInputAction: TextInputAction.send,
                  onSubmitted: (_) => onSend(),
                  decoration: const InputDecoration(
                    hintText: 'Nhập nội dung tin nhắn',
                    fillColor: AppColors.canvas,
                  ),
                ),
              ),
            ),
          ),
          const SizedBox(width: AppSpacing.sm),
          Semantics(
            container: true,
            label: 'Gửi tin nhắn',
            button: true,
            enabled: !isSending && !isLoading,
            onTap: isSending || isLoading ? null : onSend,
            child: ExcludeSemantics(
              child: Tooltip(
                message: 'Gửi tin nhắn',
                child: SizedBox(
                  height: 48,
                  child: FilledButton(
                    onPressed: isSending || isLoading ? null : onSend,
                    style: FilledButton.styleFrom(
                      backgroundColor: AppColors.accent,
                      foregroundColor: Colors.white,
                      disabledBackgroundColor: AppColors.surfaceSelected,
                      disabledForegroundColor: AppColors.mutedText,
                      padding: const EdgeInsets.symmetric(horizontal: 17),
                      shape: RoundedRectangleBorder(
                        borderRadius: BorderRadius.circular(10),
                      ),
                    ),
                    child: isSending
                        ? const SizedBox(
                            width: 17,
                            height: 17,
                            child: CircularProgressIndicator(
                              strokeWidth: 2,
                              color: Colors.white,
                            ),
                          )
                        : const Icon(Icons.arrow_upward, size: 18),
                  ),
                ),
              ),
            ),
          ),
        ],
      ),
    );
  }
}

class _InlineError extends StatelessWidget {
  const _InlineError({required this.message, required this.onDismiss});

  final String message;
  final VoidCallback onDismiss;

  @override
  Widget build(BuildContext context) {
    return Semantics(
      liveRegion: true,
      child: Container(
        width: double.infinity,
        padding: const EdgeInsets.symmetric(
          horizontal: AppSpacing.md,
          vertical: AppSpacing.xs,
        ),
        color: AppColors.accentSoft,
        child: Row(
          children: [
            Expanded(
              child: Text(
                message,
                style: const TextStyle(color: AppColors.accent, fontSize: 12),
              ),
            ),
            IconButton(
              onPressed: onDismiss,
              icon: const Icon(Icons.close, size: 17),
              tooltip: 'Đóng thông báo',
            ),
          ],
        ),
      ),
    );
  }
}
