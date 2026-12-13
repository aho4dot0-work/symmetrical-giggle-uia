import 'dart:async';

import 'package:material_ui/material_ui.dart';

import '../../../core/theme/app_colors.dart';
import '../../../core/theme/app_spacing.dart';
import '../../../core/widgets/app_avatar.dart';
import '../application/inbox_controller.dart';
import '../domain/conversation.dart';

class ConversationList extends StatefulWidget {
  const ConversationList({
    super.key,
    required this.controller,
    required this.onOpenConversation,
    this.showPageTitle = true,
  });

  final InboxController controller;
  final ValueChanged<String> onOpenConversation;
  final bool showPageTitle;

  @override
  State<ConversationList> createState() => _ConversationListState();
}

class _ConversationListState extends State<ConversationList> {
  final TextEditingController _searchController = TextEditingController();
  final ScrollController _scrollController = ScrollController();
  String _query = '';

  @override
  void initState() {
    super.initState();
    _scrollController.addListener(_loadMoreWhenNearEnd);
  }

  void _loadMoreWhenNearEnd() {
    if (!_scrollController.hasClients ||
        widget.controller.errorMessage != null ||
        widget.controller.isLoadingMoreConversations ||
        !widget.controller.hasMoreConversations) {
      return;
    }
    if (_scrollController.position.extentAfter < 240) {
      unawaited(widget.controller.loadMoreConversations());
    }
  }

  void _retryLoadMore() {
    widget.controller.clearError();
    unawaited(widget.controller.loadMoreConversations());
  }

  @override
  void dispose() {
    _scrollController.removeListener(_loadMoreWhenNearEnd);
    _scrollController.dispose();
    _searchController.dispose();
    super.dispose();
  }

  List<Conversation> _filterConversations(List<Conversation> conversations) {
    final query = _query.trim().toLowerCase();
    if (query.isEmpty) {
      return conversations;
    }

    return conversations.where((conversation) {
      final searchableText = ('${conversation.name} ${conversation.preview}')
          .toLowerCase();
      return searchableText.contains(query);
    }).toList();
  }

  @override
  Widget build(BuildContext context) {
    return ListenableBuilder(
      listenable: widget.controller,
      builder: (context, child) {
        final conversations = _filterConversations(
          widget.controller.conversations,
        );
        final selectedId = widget.controller.selectedConversationId;

        return DecoratedBox(
          decoration: const BoxDecoration(
            color: AppColors.surface,
            border: Border(right: BorderSide(color: AppColors.line)),
          ),
          child: FocusTraversalGroup(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                if (widget.showPageTitle)
                  Padding(
                    padding: const EdgeInsets.fromLTRB(24, 25, 18, 18),
                    child: Row(
                      children: [
                        Expanded(
                          child: Text(
                            'Tin nhắn',
                            style: Theme.of(context).textTheme.headlineSmall,
                          ),
                        ),
                        Text(
                          conversations.length.toString(),
                          style: Theme.of(context).textTheme.bodySmall,
                        ),
                      ],
                    ),
                  )
                else
                  const SizedBox(height: AppSpacing.md),
                Padding(
                  padding: const EdgeInsets.fromLTRB(16, 0, 16, 16),
                  child: MergeSemantics(
                    child: Semantics(
                      label: 'Tìm hội thoại',
                      textField: true,
                      child: FocusTraversalOrder(
                        order: const NumericFocusOrder(0),
                        child: TextField(
                          controller: _searchController,
                          onChanged: (value) => setState(() => _query = value),
                          decoration: const InputDecoration(
                            hintText: 'Nhập tên hoặc nội dung',
                            prefixIcon: Icon(Icons.search, size: 19),
                            isDense: true,
                          ),
                        ),
                      ),
                    ),
                  ),
                ),
                Padding(
                  padding: const EdgeInsets.fromLTRB(20, 0, 20, 10),
                  child: Text(
                    'Gần đây',
                    style: Theme.of(context).textTheme.labelLarge,
                  ),
                ),
                Expanded(
                  child: widget.controller.status == InboxStatus.loading
                      ? const Center(
                          child: CircularProgressIndicator(
                            color: AppColors.accent,
                            strokeWidth: 2,
                          ),
                        )
                      : widget.controller.status == InboxStatus.failed
                      ? _ListMessage(
                          message:
                              widget.controller.errorMessage ??
                              'Không thể tải hội thoại',
                          actionLabel: 'Thử lại',
                          onAction: widget.controller.load,
                        )
                      : conversations.isEmpty
                      ? const _ListMessage(
                          message: 'Không tìm thấy hội thoại phù hợp',
                        )
                      : ListView.builder(
                          controller: _scrollController,
                          padding: const EdgeInsets.fromLTRB(8, 0, 8, 16),
                          itemCount:
                              conversations.length +
                              (widget.controller.isLoadingMoreConversations ||
                                      widget.controller.errorMessage != null
                                  ? 1
                                  : 0),
                          itemBuilder: (context, index) {
                            if (index >= conversations.length) {
                              if (widget
                                  .controller
                                  .isLoadingMoreConversations) {
                                return const Padding(
                                  padding: EdgeInsets.all(AppSpacing.md),
                                  child: Center(
                                    child: CircularProgressIndicator(
                                      color: AppColors.accent,
                                      strokeWidth: 2,
                                    ),
                                  ),
                                );
                              }
                              return _ListMessage(
                                message: widget.controller.errorMessage!,
                                actionLabel: 'Thử lại',
                                onAction: _retryLoadMore,
                              );
                            }
                            final conversation = conversations[index];
                            return FocusTraversalOrder(
                              order: NumericFocusOrder(index + 1),
                              child: ConversationTile(
                                conversation: conversation,
                                isSelected: conversation.id == selectedId,
                                onTap: () =>
                                    widget.onOpenConversation(conversation.id),
                              ),
                            );
                          },
                        ),
                ),
              ],
            ),
          ),
        );
      },
    );
  }
}

class ConversationTile extends StatelessWidget {
  const ConversationTile({
    super.key,
    required this.conversation,
    required this.isSelected,
    required this.onTap,
  });

  final Conversation conversation;
  final bool isSelected;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.only(bottom: 3),
      child: Semantics(
        selected: isSelected,
        child: Material(
          color: isSelected ? AppColors.surfaceSelected : Colors.transparent,
          borderRadius: BorderRadius.circular(10),
          child: InkWell(
            onTap: onTap,
            borderRadius: BorderRadius.circular(10),
            child: Padding(
              padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 11),
              child: Row(
                children: [
                  AppAvatar(
                    initials: conversation.initials,
                    color: AppColors.avatar(conversation.avatarTone),
                    isOnline: conversation.isOnline,
                    semanticStatusLabel: conversation.isOnline
                        ? 'Đang hoạt động'
                        : null,
                    size: 43,
                  ),
                  const SizedBox(width: 11),
                  Expanded(
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Row(
                          children: [
                            Expanded(
                              child: Text(
                                conversation.name,
                                maxLines: 1,
                                overflow: TextOverflow.ellipsis,
                                style: const TextStyle(
                                  color: AppColors.text,
                                  fontSize: 13,
                                  fontWeight: FontWeight.w500,
                                ),
                              ),
                            ),
                            const SizedBox(width: 6),
                            Text(
                              conversation.updatedAt,
                              style: Theme.of(context).textTheme.bodySmall,
                            ),
                          ],
                        ),
                        const SizedBox(height: 5),
                        Text(
                          conversation.preview,
                          maxLines: 1,
                          overflow: TextOverflow.ellipsis,
                          style: Theme.of(context).textTheme.bodySmall,
                        ),
                      ],
                    ),
                  ),
                  if (conversation.unreadCount > 0) ...[
                    const SizedBox(width: 8),
                    Semantics(
                      label: '${conversation.unreadCount} tin nhắn chưa đọc',
                      child: Container(
                        width: 7,
                        height: 7,
                        decoration: const BoxDecoration(
                          color: AppColors.accent,
                          shape: BoxShape.circle,
                        ),
                      ),
                    ),
                  ],
                ],
              ),
            ),
          ),
        ),
      ),
    );
  }
}

class _ListMessage extends StatelessWidget {
  const _ListMessage({required this.message, this.actionLabel, this.onAction});

  final String message;
  final String? actionLabel;
  final VoidCallback? onAction;

  @override
  Widget build(BuildContext context) {
    return Center(
      child: Padding(
        padding: const EdgeInsets.all(AppSpacing.xl),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            Text(
              message,
              textAlign: TextAlign.center,
              style: Theme.of(context).textTheme.bodyMedium,
            ),
            if (actionLabel != null && onAction != null) ...[
              const SizedBox(height: AppSpacing.sm),
              TextButton(
                onPressed: onAction,
                style: TextButton.styleFrom(minimumSize: const Size(48, 48)),
                child: Text(actionLabel!),
              ),
            ],
          ],
        ),
      ),
    );
  }
}
