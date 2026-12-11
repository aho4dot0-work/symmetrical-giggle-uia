import 'package:flutter/material.dart';

import '../../../core/theme/app_colors.dart';
import '../domain/conversation.dart';
import '../domain/inbox_repository.dart';

class PreviewInboxRepository implements InboxRepository {
  final List<Conversation> _conversations = const [
    Conversation(
      id: 'mai',
      name: 'Mai Anh',
      initials: 'MA',
      preview: 'Mình đã cập nhật luồng trên tài liệu thiết kế',
      updatedAt: '09:42',
      subtitle: 'Đang hoạt động',
      avatarColor: AppColors.avatarRose,
      unreadCount: 2,
      isOnline: true,
    ),
    Conversation(
      id: 'product',
      name: 'Nhóm sản phẩm',
      initials: 'SP',
      preview: 'Huy: Mình đã gửi checklist nghiệm thu',
      updatedAt: '09:18',
      subtitle: '4 thành viên',
      avatarColor: AppColors.avatarSage,
      isGroup: true,
    ),
    Conversation(
      id: 'release',
      name: 'Mobile release',
      initials: 'MR',
      preview: 'Linh: Bản build đã sẵn sàng để kiểm tra',
      updatedAt: 'Hôm qua',
      subtitle: '6 thành viên',
      avatarColor: AppColors.avatarSand,
      isGroup: true,
    ),
    Conversation(
      id: 'minh',
      name: 'Minh Nguyễn',
      initials: 'MN',
      preview: 'Cảm ơn, mình sẽ kiểm tra lại phần này',
      updatedAt: 'T2',
      subtitle: 'Hoạt động 15 phút trước',
      avatarColor: AppColors.avatarBlue,
    ),
  ];

  final Map<String, List<ChatMessage>> _messages = {
    'mai': [
      const ChatMessage(
        id: 'mai-1',
        author: 'Mai Anh',
        initials: 'MA',
        text: 'Mình đã rà lại luồng tạo Workspace. Có hai điểm cần thống nhất trước khi chuyển sang phần giao diện.',
        createdAt: '09:21',
        isMine: false,
      ),
      const ChatMessage(
        id: 'mai-2',
        author: 'Bạn',
        initials: 'B',
        text: 'Mình đang tách trải nghiệm mobile và desktop, nhưng giữ chung cách tổ chức dữ liệu và trạng thái.',
        createdAt: '09:27',
        isMine: true,
        isRead: true,
      ),
      const ChatMessage(
        id: 'mai-3',
        author: 'Mai Anh',
        initials: 'MA',
        text: 'Vậy phần desktop có thể hiển thị danh sách và hội thoại song song. Trên mobile thì ưu tiên nội dung đang mở.',
        createdAt: '09:31',
        isMine: false,
      ),
      const ChatMessage(
        id: 'mai-4',
        author: 'Bạn',
        initials: 'B',
        text: 'Đúng. Mình sẽ giữ vùng nội dung tập trung, không đưa mọi thao tác vào các thẻ.',
        createdAt: '09:34',
        isMine: true,
        isRead: true,
      ),
      const ChatMessage(
        id: 'mai-5',
        author: 'Mai Anh',
        initials: 'MA',
        text: 'Mình đã cập nhật luồng trên tài liệu thiết kế.',
        createdAt: '09:42',
        isMine: false,
      ),
    ],
    'product': [
      const ChatMessage(
        id: 'product-1',
        author: 'Huy',
        initials: 'H',
        text: 'Mình đã gửi checklist nghiệm thu cho bản giao diện tiếp theo.',
        createdAt: '09:05',
        isMine: false,
      ),
      const ChatMessage(
        id: 'product-2',
        author: 'Bạn',
        initials: 'B',
        text: 'Mình sẽ rà lại từng trạng thái và đối chiếu với tiêu chí nghiệp vụ.',
        createdAt: '09:11',
        isMine: true,
        isRead: true,
      ),
      const ChatMessage(
        id: 'product-3',
        author: 'Linh',
        initials: 'L',
        text: 'Phần công việc và bình chọn đã có dữ liệu mẫu để kiểm tra bố cục.',
        createdAt: '09:18',
        isMine: false,
      ),
    ],
    'release': [
      const ChatMessage(
        id: 'release-1',
        author: 'Linh',
        initials: 'L',
        text: 'Bản build đã sẵn sàng để kiểm tra trên emulator.',
        createdAt: '16:40',
        isMine: false,
      ),
      const ChatMessage(
        id: 'release-2',
        author: 'Bạn',
        initials: 'B',
        text: 'Mình sẽ kiểm tra cả kích thước mobile và desktop trước khi gửi PR.',
        createdAt: '16:52',
        isMine: true,
        isRead: true,
      ),
    ],
    'minh': [
      const ChatMessage(
        id: 'minh-1',
        author: 'Minh Nguyễn',
        initials: 'MN',
        text: 'Mình đã xem phần thay đổi. Cảm ơn bạn đã ghi rõ điều kiện và kết quả.',
        createdAt: '14:12',
        isMine: false,
      ),
    ],
  };

  int _messageSequence = 0;

  @override
  Future<List<Conversation>> loadConversations() async {
    return List.unmodifiable(_conversations);
  }

  @override
  Future<List<ChatMessage>> loadMessages(String conversationId) async {
    return List.unmodifiable(_messages[conversationId] ?? const []);
  }

  @override
  Future<ChatMessage> sendMessage({
    required String conversationId,
    required String text,
  }) async {
    _messageSequence++;
    final message = ChatMessage(
      id: 'preview-' + _messageSequence.toString(),
      author: 'Bạn',
      initials: 'B',
      text: text,
      createdAt: TimeOfDay.now().format(const _TimeContext()),
      isMine: true,
    );
    final thread = _messages.putIfAbsent(conversationId, () => []);
    thread.add(message);
    return message;
  }
}

class _TimeContext implements BuildContext {
  const _TimeContext();

  @override
  dynamic noSuchMethod(Invocation invocation) => super.noSuchMethod(invocation);
}
