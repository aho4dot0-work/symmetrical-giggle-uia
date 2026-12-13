import '../../../core/design/avatar_tone.dart';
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
      avatarTone: AvatarTone.rose,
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
      avatarTone: AvatarTone.sage,
      isGroup: true,
    ),
    Conversation(
      id: 'release',
      name: 'Mobile release',
      initials: 'MR',
      preview: 'Linh: Bản build đã sẵn sàng để kiểm tra',
      updatedAt: 'Hôm qua',
      subtitle: '6 thành viên',
      avatarTone: AvatarTone.sand,
      isGroup: true,
    ),
    Conversation(
      id: 'minh',
      name: 'Minh Nguyễn',
      initials: 'MN',
      preview: 'Cảm ơn, mình sẽ kiểm tra lại phần này',
      updatedAt: 'T2',
      subtitle: 'Hoạt động 15 phút trước',
      avatarTone: AvatarTone.blue,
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
        text:
            'Phần công việc và bình chọn đã có dữ liệu mẫu để kiểm tra bố cục.',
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
  Future<ConversationPageData> loadConversations({
    int page = 0,
    int size = 20,
  }) async {
    final start = page * size;
    final end = (start + size).clamp(0, _conversations.length).toInt();
    final items = start >= _conversations.length
        ? const <Conversation>[]
        : _conversations.sublist(start, end);
    return ConversationPageData(
      items: List.unmodifiable(items),
      page: page,
      size: size,
      totalElements: _conversations.length,
    );
  }

  @override
  Future<MessagePage> loadMessages(
    String conversationId, {
    int page = 0,
    int size = 50,
  }) async {
    final thread = _messages[conversationId] ?? const <ChatMessage>[];
    final end = (thread.length - page * size).clamp(0, thread.length).toInt();
    final start = (end - size).clamp(0, thread.length).toInt();
    final items = end <= start
        ? const <ChatMessage>[]
        : thread.sublist(start, end);
    return MessagePage(
      items: List.unmodifiable(items),
      page: page,
      size: size,
      totalElements: thread.length,
    );
  }

  @override
  Future<ChatMessage> sendMessage({
    required String conversationId,
    required String text,
    required String clientMessageId,
  }) async {
    _messageSequence++;
    final now = DateTime.now();
    final timestamp =
        '${now.hour.toString().padLeft(2, '0')}:${now.minute.toString().padLeft(2, '0')}';
    final message = ChatMessage(
      id: 'preview-$_messageSequence',
      author: 'Bạn',
      initials: 'B',
      text: text,
      createdAt: timestamp,
      isMine: true,
    );
    final thread = _messages.putIfAbsent(conversationId, () => []);
    thread.add(message);
    return message;
  }

  @override
  void dispose() {}
}
