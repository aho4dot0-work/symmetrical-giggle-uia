import '../../../core/theme/app_colors.dart';
import '../domain/workspace.dart';

abstract final class PreviewWorkspaces {
  static const List<Workspace> all = [
    Workspace(
      id: 'product',
      name: 'Sản phẩm',
      description: 'Thiết kế, nghiên cứu và phát triển sản phẩm',
      initials: 'SP',
      color: AppColors.avatarSand,
      pendingMembers: 2,
      members: [
        WorkspaceMember(
          name: 'Mai Anh',
          initials: 'MA',
          role: 'Product designer',
          avatarColor: AppColors.avatarRose,
          isOnline: true,
        ),
        WorkspaceMember(
          name: 'Huy Lê',
          initials: 'HL',
          role: 'Product manager',
          avatarColor: AppColors.avatarSage,
        ),
        WorkspaceMember(
          name: 'Thảo Nguyễn',
          initials: 'TN',
          role: 'UX researcher',
          avatarColor: AppColors.avatarLilac,
          isOnline: true,
        ),
        WorkspaceMember(
          name: 'Minh Nguyễn',
          initials: 'MN',
          role: 'Backend engineer',
          avatarColor: AppColors.avatarBlue,
        ),
      ],
      tasks: [
        WorkspaceTask(
          id: 'p-1',
          title: 'Hoàn thiện luồng tạo Workspace',
          assignee: 'Mai Anh',
          dueLabel: 'Hạn 12/12',
          status: WorkspaceTaskStatus.inProgress,
          priority: 'Cao',
        ),
        WorkspaceTask(
          id: 'p-2',
          title: 'Rà soát permission cho thành viên',
          assignee: 'Minh Nguyễn',
          dueLabel: 'Hạn 13/12',
          status: WorkspaceTaskStatus.open,
          priority: 'Bình thường',
        ),
        WorkspaceTask(
          id: 'p-3',
          title: 'Chuẩn bị checklist nghiệm thu',
          assignee: 'Huy Lê',
          dueLabel: 'Hạn 14/12',
          status: WorkspaceTaskStatus.completed,
          priority: 'Bình thường',
        ),
      ],
    ),
    Workspace(
      id: 'engineering',
      name: 'Engineering',
      description: 'Kỹ thuật nền tảng và ứng dụng',
      initials: 'EN',
      color: AppColors.avatarSage,
      pendingMembers: 0,
      members: [
        WorkspaceMember(
          name: 'Minh Nguyễn',
          initials: 'MN',
          role: 'Backend engineer',
          avatarColor: AppColors.avatarBlue,
          isOnline: true,
        ),
        WorkspaceMember(
          name: 'Linh Phạm',
          initials: 'LP',
          role: 'Mobile engineer',
          avatarColor: AppColors.avatarRose,
        ),
        WorkspaceMember(
          name: 'Quang Trần',
          initials: 'QT',
          role: 'Platform engineer',
          avatarColor: AppColors.avatarSand,
        ),
      ],
      tasks: [
        WorkspaceTask(
          id: 'e-1',
          title: 'Kiểm tra quy trình đồng bộ sự kiện',
          assignee: 'Minh Nguyễn',
          dueLabel: 'Hạn 15/12',
          status: WorkspaceTaskStatus.inProgress,
          priority: 'Cao',
        ),
        WorkspaceTask(
          id: 'e-2',
          title: 'Chuẩn hóa cấu hình môi trường',
          assignee: 'Quang Trần',
          dueLabel: 'Hạn 17/12',
          status: WorkspaceTaskStatus.open,
          priority: 'Bình thường',
        ),
      ],
    ),
    Workspace(
      id: 'design',
      name: 'Design studio',
      description: 'Hệ thống thiết kế và trải nghiệm người dùng',
      initials: 'DS',
      color: AppColors.avatarLilac,
      pendingMembers: 1,
      members: [
        WorkspaceMember(
          name: 'Mai Anh',
          initials: 'MA',
          role: 'Product designer',
          avatarColor: AppColors.avatarRose,
          isOnline: true,
        ),
        WorkspaceMember(
          name: 'Thảo Nguyễn',
          initials: 'TN',
          role: 'UX researcher',
          avatarColor: AppColors.avatarLilac,
        ),
      ],
      tasks: [
        WorkspaceTask(
          id: 'd-1',
          title: 'Xây dựng bộ token giao diện',
          assignee: 'Mai Anh',
          dueLabel: 'Hạn 16/12',
          status: WorkspaceTaskStatus.blocked,
          priority: 'Cao',
        ),
      ],
    ),
  ];
}
