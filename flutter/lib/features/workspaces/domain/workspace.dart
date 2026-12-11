import '../../../core/design/avatar_tone.dart';

enum WorkspaceTaskStatus {
  open,
  inProgress,
  blocked,
  completed,
}

class WorkspaceTask {
  const WorkspaceTask({
    required this.id,
    required this.title,
    required this.assignee,
    required this.dueLabel,
    required this.status,
    required this.priority,
  });

  final String id;
  final String title;
  final String assignee;
  final String dueLabel;
  final WorkspaceTaskStatus status;
  final String priority;
}

class WorkspaceMember {
  const WorkspaceMember({
    required this.name,
    required this.initials,
    required this.role,
    required this.avatarTone,
    this.isOnline = false,
  });

  final String name;
  final String initials;
  final String role;
  final AvatarTone avatarTone;
  final bool isOnline;
}

class Workspace {
  const Workspace({
    required this.id,
    required this.name,
    required this.description,
    required this.initials,
    required this.avatarTone,
    required this.members,
    required this.tasks,
    required this.pendingMembers,
  });

  final String id;
  final String name;
  final String description;
  final String initials;
  final AvatarTone avatarTone;
  final List<WorkspaceMember> members;
  final List<WorkspaceTask> tasks;
  final int pendingMembers;

  int get openTaskCount => tasks
      .where((task) => task.status != WorkspaceTaskStatus.completed)
      .length;
}
