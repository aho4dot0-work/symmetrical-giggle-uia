import 'dart:async';

import 'package:flutter/material.dart';

import '../../../core/theme/app_colors.dart';
import '../../../core/theme/app_spacing.dart';
import '../../../core/widgets/app_avatar.dart';
import '../../../core/widgets/page_heading.dart';
import '../data/preview_workspaces.dart';
import '../domain/workspace.dart';
import 'workspace_detail_page.dart';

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
          MaterialPageRoute<void>(
            builder: (context) => WorkspaceDetailPage(workspace: workspace),
          ),
        ),
      );
    }
  }

  @override
  Widget build(BuildContext context) {
    return LayoutBuilder(
      builder: (context, constraints) {
        final compact = constraints.maxWidth < 760;
        return Row(
          children: [
            SizedBox(
              width: compact ? constraints.maxWidth : 318,
              child: _WorkspaceList(
                selectedId: _selectedWorkspaceId,
                onSelected: (workspace) => _openWorkspace(
                  context,
                  workspace,
                  isCompact: compact,
                ),
              ),
            ),
            if (!compact) ...[
              const VerticalDivider(width: 1, color: AppColors.line),
              Expanded(
                child: WorkspaceDetailContent(
                  workspace: _selectedWorkspace,
                ),
              ),
            ],
          ],
        );
      },
    );
  }
}

class _WorkspaceList extends StatelessWidget {
  const _WorkspaceList({
    required this.selectedId,
    required this.onSelected,
  });

  final String selectedId;
  final ValueChanged<Workspace> onSelected;

  @override
  Widget build(BuildContext context) {
    return DecoratedBox(
      decoration: const BoxDecoration(
        color: AppColors.surface,
        border: Border(right: BorderSide(color: AppColors.line)),
      ),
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
                return _WorkspaceListTile(
                  workspace: workspace,
                  selected: workspace.id == selectedId,
                  onTap: () => onSelected(workspace),
                );
              },
            ),
          ),
        ],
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
    return Material(
      color: selected ? AppColors.surfaceSelected : Colors.transparent,
      borderRadius: BorderRadius.circular(10),
      child: InkWell(
        onTap: onTap,
        borderRadius: BorderRadius.circular(10),
        child: Padding(
          padding: const EdgeInsets.all(AppSpacing.sm),
          child: Row(
            children: [
              Container(
                width: 44,
                height: 44,
                decoration: BoxDecoration(
                  color: workspace.color,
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
                      workspace.members.length.toString() +
                          ' thành viên · ' +
                          workspace.openTaskCount.toString() +
                          ' việc đang mở',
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
    );
  }
}
