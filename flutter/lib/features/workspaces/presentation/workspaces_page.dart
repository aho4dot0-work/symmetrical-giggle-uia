import 'dart:async';

import 'package:material_ui/material_ui.dart';

import '../../../core/theme/app_breakpoints.dart';
import '../../../core/theme/app_colors.dart';
import '../../../core/theme/app_spacing.dart';
import '../../../core/widgets/adaptive_page_route.dart';
import '../../../core/widgets/app_avatar.dart';
import '../../../core/widgets/page_heading.dart';
import '../../../core/widgets/preview_notice.dart';
import '../data/preview_workspaces.dart';
import '../domain/workspace.dart';

class WorkspacesPage extends StatefulWidget {
  const WorkspacesPage({super.key});

  @override
  State<WorkspacesPage> createState() => _WorkspacesPageState();
}

class _WorkspacesPageState extends State<WorkspacesPage> {
  String _selectedWorkspaceId = 'product';

  Workspace get _selectedWorkspace => PreviewWorkspaces.all.firstWhere(
    (workspace) => workspace.id == _selectedWorkspaceId,
  );

  void _openWorkspace(
    BuildContext context,
    Workspace workspace, {
    required bool isCompact,
  }) {
    setState(() => _selectedWorkspaceId = workspace.id);
    if (isCompact) {
      unawaited(
        Navigator.of(context).push(
          adaptivePageRoute<void>(
            context,
            (context) => WorkspaceDetailPage(workspace: workspace),
          ),
        ),
      );
    }
  }

  @override
  Widget build(BuildContext context) {
    return LayoutBuilder(
      builder: (context, constraints) {
        final compact = constraints.maxWidth < AppBreakpoints.inboxSplit;
        return Row(
          children: [
            SizedBox(
              width: compact ? constraints.maxWidth : 318,
              child: _WorkspaceList(
                selectedId: _selectedWorkspaceId,
                onSelected: (workspace) =>
                    _openWorkspace(context, workspace, isCompact: compact),
              ),
            ),
            if (!compact) ...[
              const VerticalDivider(width: 1, color: AppColors.line),
              Expanded(
                child: WorkspaceDetailContent(workspace: _selectedWorkspace),
              ),
            ],
          ],
        );
      },
    );
  }
}

class _WorkspaceList extends StatelessWidget {
  const _WorkspaceList({required this.selectedId, required this.onSelected});

  final String selectedId;
  final ValueChanged<Workspace> onSelected;

  @override
  Widget build(BuildContext context) {
    return DecoratedBox(
      decoration: const BoxDecoration(
        color: AppColors.surface,
        border: Border(right: BorderSide(color: AppColors.line)),
      ),
      child: FocusTraversalGroup(
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            const PageHeading(
              title: 'Workspace',
              description: 'Không gian cộng tác của bạn',
            ),
            Expanded(
              child: ListView.separated(
                padding: const EdgeInsets.fromLTRB(12, 0, 12, 20),
                itemCount: PreviewWorkspaces.all.length,
                separatorBuilder: (context, index) =>
                    const SizedBox(height: AppSpacing.xs),
                itemBuilder: (context, index) {
                  final workspace = PreviewWorkspaces.all[index];
                  return FocusTraversalOrder(
                    order: NumericFocusOrder(index + 1),
                    child: _WorkspaceListTile(
                      workspace: workspace,
                      selected: workspace.id == selectedId,
                      onTap: () => onSelected(workspace),
                    ),
                  );
                },
              ),
            ),
          ],
        ),
      ),
    );
  }
}

class _WorkspaceListTile extends StatelessWidget {
  const _WorkspaceListTile({
    required this.workspace,
    required this.selected,
    required this.onTap,
  });

  final Workspace workspace;
  final bool selected;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final semanticLabel = [
      workspace.name,
      '${workspace.members.length} thành viên',
      '${workspace.openTaskCount} việc đang mở',
      if (workspace.pendingMembers > 0)
        '${workspace.pendingMembers} lời mời đang chờ',
    ].join(', ');

    return MergeSemantics(
      child: Semantics(
        label: semanticLabel,
        button: true,
        selected: selected,
        child: Material(
          color: selected ? AppColors.surfaceSelected : Colors.transparent,
          borderRadius: BorderRadius.circular(10),
          child: InkWell(
            onTap: onTap,
            borderRadius: BorderRadius.circular(10),
            child: ExcludeSemantics(
              child: Padding(
                padding: const EdgeInsets.all(AppSpacing.sm),
                child: Row(
                  children: [
                    Container(
                      width: 44,
                      height: 44,
                      decoration: BoxDecoration(
                        color: AppColors.avatar(workspace.avatarTone),
                        borderRadius: BorderRadius.circular(11),
                      ),
                      alignment: Alignment.center,
                      child: Text(
                        workspace.initials,
                        style: const TextStyle(
                          color: AppColors.text,
                          fontWeight: FontWeight.w500,
                        ),
                      ),
                    ),
                    const SizedBox(width: AppSpacing.sm),
                    Expanded(
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          Text(
                            workspace.name,
                            style: Theme.of(context).textTheme.titleMedium,
                          ),
                          const SizedBox(height: 3),
                          Text(
                            '${workspace.members.length} thành viên · ${workspace.openTaskCount} việc đang mở',
                            style: Theme.of(context).textTheme.bodySmall,
                          ),
                        ],
                      ),
                    ),
                    if (workspace.pendingMembers > 0)
                      Text(
                        workspace.pendingMembers.toString(),
                        style: const TextStyle(
                          color: AppColors.warning,
                          fontSize: 12,
                          fontWeight: FontWeight.w500,
                        ),
                      ),
                  ],
                ),
              ),
            ),
          ),
        ),
      ),
    );
  }
}

class WorkspaceDetailPage extends StatelessWidget {
  const WorkspaceDetailPage({super.key, required this.workspace});

  final Workspace workspace;

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: AppColors.canvas,
      appBar: AppBar(
        backgroundColor: AppColors.surface,
        surfaceTintColor: Colors.transparent,
        title: Text(workspace.name),
      ),
      body: SafeArea(
        top: false,
        child: WorkspaceDetailContent(workspace: workspace),
      ),
    );
  }
}

class WorkspaceDetailContent extends StatelessWidget {
  const WorkspaceDetailContent({super.key, required this.workspace});

  final Workspace workspace;

  @override
  Widget build(BuildContext context) {
    return LayoutBuilder(
      builder: (context, constraints) {
        final compact = constraints.maxWidth < AppBreakpoints.inboxSplit;
        return DefaultTabController(
          length: 3,
          animationDuration: MediaQuery.disableAnimationsOf(context)
              ? Duration.zero
              : null,
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Padding(
                padding: const EdgeInsets.fromLTRB(28, 28, 28, 20),
                child: Row(
                  children: [
                    Container(
                      width: 58,
                      height: 58,
                      decoration: BoxDecoration(
                        color: AppColors.avatar(workspace.avatarTone),
                        borderRadius: BorderRadius.circular(14),
                      ),
                      alignment: Alignment.center,
                      child: Text(
                        workspace.initials,
                        style: const TextStyle(
                          color: AppColors.text,
                          fontSize: 17,
                          fontWeight: FontWeight.w500,
                        ),
                      ),
                    ),
                    const SizedBox(width: AppSpacing.md),
                    Expanded(
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          Text(
                            workspace.name,
                            style: Theme.of(context).textTheme.headlineSmall,
                          ),
                          const SizedBox(height: 4),
                          Text(
                            workspace.description,
                            style: Theme.of(context).textTheme.bodyMedium,
                          ),
                          if (compact) ...[
                            const SizedBox(height: AppSpacing.xs),
                            const PreviewNotice(),
                          ],
                        ],
                      ),
                    ),
                    if (!compact) ...[
                      const SizedBox(width: AppSpacing.sm),
                      Text(
                        'Dữ liệu xem trước',
                        style: Theme.of(context).textTheme.bodySmall,
                      ),
                    ],
                  ],
                ),
              ),
              const TabBar(
                isScrollable: true,
                tabAlignment: TabAlignment.start,
                labelColor: AppColors.accent,
                unselectedLabelColor: AppColors.secondaryText,
                indicatorColor: AppColors.accent,
                tabs: [
                  Tab(text: 'Tổng quan', height: 48),
                  Tab(text: 'Công việc', height: 48),
                  Tab(text: 'Thành viên', height: 48),
                ],
              ),
              Expanded(
                child: TabBarView(
                  children: [
                    _WorkspaceOverview(workspace: workspace),
                    _WorkspaceTasks(
                      key: ValueKey(workspace.id),
                      workspace: workspace,
                    ),
                    _WorkspaceMembers(workspace: workspace),
                  ],
                ),
              ),
            ],
          ),
        );
      },
    );
  }
}

class _WorkspaceOverview extends StatelessWidget {
  const _WorkspaceOverview({required this.workspace});

  final Workspace workspace;

  @override
  Widget build(BuildContext context) {
    final completed = workspace.tasks.length - workspace.openTaskCount;
    return ListView(
      padding: const EdgeInsets.all(AppSpacing.xl),
      children: [
        IntrinsicHeight(
          child: Row(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              Expanded(
                child: _SummaryMetric(
                  label: 'Thành viên',
                  value: workspace.members.length.toString(),
                ),
              ),
              const SizedBox(width: AppSpacing.sm),
              Expanded(
                child: _SummaryMetric(
                  label: 'Công việc đang mở',
                  value: workspace.openTaskCount.toString(),
                ),
              ),
              const SizedBox(width: AppSpacing.sm),
              Expanded(
                child: _SummaryMetric(
                  label: 'Đã hoàn thành',
                  value: completed.toString(),
                ),
              ),
            ],
          ),
        ),
        const SizedBox(height: AppSpacing.xxl),
        Text(
          'Công việc gần đây',
          style: Theme.of(context).textTheme.titleLarge,
        ),
        const SizedBox(height: AppSpacing.sm),
        for (final task in workspace.tasks.take(3)) _TaskRow(task: task),
        const SizedBox(height: AppSpacing.xl),
        Text(
          'Thành viên hoạt động',
          style: Theme.of(context).textTheme.titleLarge,
        ),
        const SizedBox(height: AppSpacing.md),
        Wrap(
          spacing: AppSpacing.md,
          runSpacing: AppSpacing.md,
          children: [
            for (final member in workspace.members.take(4))
              Column(
                mainAxisSize: MainAxisSize.min,
                children: [
                  AppAvatar(
                    initials: member.initials,
                    color: AppColors.avatar(member.avatarTone),
                    isOnline: member.isOnline,
                    semanticStatusLabel: member.isOnline
                        ? 'Đang hoạt động'
                        : null,
                    size: 42,
                  ),
                  const SizedBox(height: 6),
                  Text(
                    member.name.split(' ').first,
                    style: Theme.of(context).textTheme.bodySmall,
                  ),
                ],
              ),
          ],
        ),
      ],
    );
  }
}

class _SummaryMetric extends StatelessWidget {
  const _SummaryMetric({required this.label, required this.value});

  final String label;
  final String value;

  @override
  Widget build(BuildContext context) {
    return Container(
      padding: const EdgeInsets.all(AppSpacing.md),
      decoration: BoxDecoration(
        color: AppColors.surface,
        border: Border.all(color: AppColors.line),
        borderRadius: BorderRadius.circular(12),
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text(value, style: Theme.of(context).textTheme.headlineSmall),
          const SizedBox(height: 5),
          Text(label, style: Theme.of(context).textTheme.bodySmall),
        ],
      ),
    );
  }
}

class _WorkspaceTasks extends StatefulWidget {
  const _WorkspaceTasks({super.key, required this.workspace});

  final Workspace workspace;

  @override
  State<_WorkspaceTasks> createState() => _WorkspaceTasksState();
}

class _WorkspaceTasksState extends State<_WorkspaceTasks> {
  final Set<String> _completedTaskIds = {};

  @override
  Widget build(BuildContext context) {
    return ListView(
      padding: const EdgeInsets.all(AppSpacing.xl),
      children: [
        Text(
          'Danh sách công việc',
          style: Theme.of(context).textTheme.titleLarge,
        ),
        const SizedBox(height: AppSpacing.sm),
        for (final task in widget.workspace.tasks)
          _TaskRow(
            task: task,
            isCompleted: _completedTaskIds.contains(task.id),
            onChanged: task.status == WorkspaceTaskStatus.completed
                ? null
                : (value) {
                    setState(() {
                      if (value) {
                        _completedTaskIds.add(task.id);
                      } else {
                        _completedTaskIds.remove(task.id);
                      }
                    });
                  },
          ),
      ],
    );
  }
}

class _TaskRow extends StatelessWidget {
  const _TaskRow({
    required this.task,
    this.isCompleted = false,
    this.onChanged,
  });

  final WorkspaceTask task;
  final bool isCompleted;
  final ValueChanged<bool>? onChanged;

  @override
  Widget build(BuildContext context) {
    final completed =
        isCompleted || task.status == WorkspaceTaskStatus.completed;
    final statusLabel = switch (task.status) {
      WorkspaceTaskStatus.open => 'Chưa bắt đầu',
      WorkspaceTaskStatus.inProgress => 'Đang thực hiện',
      WorkspaceTaskStatus.blocked => 'Đang bị chặn',
      WorkspaceTaskStatus.completed => 'Hoàn thành',
    };
    final statusColor = switch (task.status) {
      WorkspaceTaskStatus.open => AppColors.secondaryText,
      WorkspaceTaskStatus.inProgress => AppColors.accent,
      WorkspaceTaskStatus.blocked => AppColors.warning,
      WorkspaceTaskStatus.completed => AppColors.positive,
    };
    final controlWidth = onChanged == null ? 19.0 : 48.0;
    final control = onChanged == null
        ? Icon(
            completed ? Icons.check_circle : Icons.circle_outlined,
            color: completed ? AppColors.positive : AppColors.mutedText,
            size: 19,
          )
        : Semantics(
            label: task.title,
            child: Checkbox(
              value: completed,
              onChanged: (value) => onChanged!(value ?? false),
              activeColor: AppColors.positive,
            ),
          );
    final description = Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Text(
          task.title,
          style: TextStyle(
            color: AppColors.text,
            fontSize: 13,
            fontWeight: FontWeight.w500,
            decoration: completed ? TextDecoration.lineThrough : null,
          ),
        ),
        const SizedBox(height: 5),
        Text(
          '${task.assignee} · ${task.dueLabel} · Ưu tiên ${task.priority}',
          style: Theme.of(context).textTheme.bodySmall,
        ),
      ],
    );
    final status = Text(
      completed ? 'Hoàn thành' : statusLabel,
      style: TextStyle(
        color: completed ? AppColors.positive : statusColor,
        fontSize: 11,
        fontWeight: FontWeight.w500,
      ),
    );

    return Container(
      margin: const EdgeInsets.only(bottom: AppSpacing.xs),
      padding: const EdgeInsets.symmetric(
        horizontal: AppSpacing.sm,
        vertical: AppSpacing.md,
      ),
      decoration: BoxDecoration(
        color: AppColors.surface,
        border: Border.all(color: AppColors.line),
        borderRadius: BorderRadius.circular(11),
      ),
      child: MergeSemantics(
        child: LayoutBuilder(
          builder: (context, constraints) {
            final textScale = MediaQuery.textScalerOf(context).scale(1);
            final useStackedLayout =
                constraints.maxWidth < 280 || textScale > 1.3;

            if (useStackedLayout) {
              return Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Row(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      control,
                      const SizedBox(width: AppSpacing.xs),
                      Expanded(child: description),
                    ],
                  ),
                  Padding(
                    padding: EdgeInsets.only(
                      left: controlWidth + AppSpacing.xs,
                    ),
                    child: status,
                  ),
                ],
              );
            }

            return Row(
              children: [
                control,
                const SizedBox(width: AppSpacing.xs),
                Expanded(child: description),
                const SizedBox(width: AppSpacing.xs),
                status,
              ],
            );
          },
        ),
      ),
    );
  }
}

class _WorkspaceMembers extends StatelessWidget {
  const _WorkspaceMembers({required this.workspace});

  final Workspace workspace;

  @override
  Widget build(BuildContext context) {
    return ListView(
      padding: const EdgeInsets.all(AppSpacing.xl),
      children: [
        Row(
          children: [
            Expanded(
              child: Text(
                'Thành viên',
                style: Theme.of(context).textTheme.titleLarge,
              ),
            ),
            Text(
              '${workspace.members.length} người',
              style: Theme.of(context).textTheme.bodySmall,
            ),
          ],
        ),
        const SizedBox(height: AppSpacing.md),
        for (final member in workspace.members)
          ListTile(
            contentPadding: EdgeInsets.zero,
            leading: AppAvatar(
              initials: member.initials,
              color: AppColors.avatar(member.avatarTone),
              isOnline: member.isOnline,
              semanticStatusLabel: member.isOnline ? 'Đang hoạt động' : null,
            ),
            title: Text(
              member.name,
              style: Theme.of(context).textTheme.titleMedium,
            ),
            subtitle: Text(
              member.role,
              style: Theme.of(context).textTheme.bodySmall,
            ),
          ),
        if (workspace.pendingMembers > 0) ...[
          const SizedBox(height: AppSpacing.lg),
          Text(
            'Đang chờ phê duyệt: ${workspace.pendingMembers}',
            style: const TextStyle(color: AppColors.warning, fontSize: 13),
          ),
        ],
      ],
    );
  }
}
