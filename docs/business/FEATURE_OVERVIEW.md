# Tổng quan chức năng

Ứng dụng trò chuyện giúp người dùng duy trì kết nối và trao đổi thông tin trong các cuộc hội thoại cá nhân hoặc nhóm. Người dùng bắt đầu bằng việc tạo tài khoản, xác thực thông tin đăng nhập và thiết lập hồ sơ. Sau đó, họ có thể tìm kiếm người quen, gửi lời mời kết bạn và quản lý các mối quan hệ trong ứng dụng.

Khi đã có kết nối phù hợp, người dùng có thể mở cuộc trò chuyện trực tiếp hoặc tham gia cuộc trò chuyện nhóm. Mỗi cuộc trò chuyện lưu giữ lịch sử tin nhắn, thông tin người tham gia và những thay đổi liên quan đến nội dung trao đổi. Người dùng có thể gửi văn bản, đính kèm tệp, trả lời tin nhắn, chỉnh sửa hoặc xóa nội dung theo quyền được cấp.

Ứng dụng theo dõi trạng thái của tin nhắn để người gửi hiểu tiến trình chuyển tin đến người nhận. Trạng thái hiện diện giúp người dùng có thêm thông tin về khả năng kết nối của bạn bè. Các thông báo hỗ trợ người dùng nhận biết những hoạt động cần chú ý như lời mời kết bạn hoặc tin nhắn mới.

Các nhóm chức năng có mối liên hệ với nhau thông qua tài khoản và quyền tham gia. Danh tính xác định người đang sử dụng ứng dụng; quan hệ xã hội cung cấp thông tin về kết nối giữa các tài khoản; hội thoại xác định phạm vi trao đổi; còn tin nhắn lưu lại nội dung và trạng thái của hoạt động giao tiếp.

Nội dung trong tài liệu này mô tả mục tiêu và hành vi sản phẩm ở mức tổng quan. Trạng thái triển khai cụ thể của từng chức năng được đối chiếu với [hiện trạng hệ thống](../status/README.md), còn đường dẫn và cấu trúc dữ liệu trao đổi được trình bày trong [tài liệu API](../api/README.md).


## Không gian cộng tác (Workspace)

Workspace là không gian cộng tác có danh tính, thành viên, quyền hạn và vòng đời độc lập với hội thoại nhóm. Người tạo Workspace trở thành Owner; các thành viên có thể được mời trực tiếp hoặc tham gia bằng liên kết. Workspace có thể yêu cầu phê duyệt trước khi thành viên được truy cập chat. Người có quyền phù hợp có thể quản lý thành viên, ban, role và permission.

Workspace hỗ trợ tùy chọn nhận diện gồm tên, mô tả, ảnh đại diện, ảnh bìa, bộ nguyên tắc, thông tin liên hệ, danh sách quản trị và hình nền chat. Thành viên có quyền quản lý có thể tải sticker riêng lên Workspace.

Không gian làm việc hỗ trợ task giao cho một hoặc nhiều thành viên, role hoặc toàn bộ thành viên; task có lịch bắt đầu, hạn hoàn thành, thời lượng làm việc, checklist, ghi chú, task liên quan và quan hệ phụ thuộc. Thành viên có quyền có thể tạo poll với các lựa chọn và biểu quyết, cũng như thiết lập reminder theo thành viên, role hoặc toàn bộ Workspace. Chat Workspace hỗ trợ mention thành viên, role và toàn bộ thành viên theo permission được cấp.

Backend là nơi thực thi quyền và lưu trữ các tài nguyên Workspace. Việc tích hợp đầy đủ màn hình, luồng tương tác và đồng bộ trạng thái trên Android Native và Flutter là phần triển khai ứng dụng tiếp theo; không được suy ra từ việc API Backend đã tồn tại.
