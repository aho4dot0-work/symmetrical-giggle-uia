# Hiện trạng nhắn tin thời gian thực

**Ngày rà soát:** 2026-12-08

Backend cung cấp endpoint có xác thực `/ws/conversations`. Phiên kết nối sử dụng Principal do Spring Security xác thực. Lệnh `SUBSCRIBE` được chấp nhận sau khi Backend kiểm tra thành viên đang hoạt động của hội thoại. Lệnh JSON sai định dạng, dữ liệu JSON không phải object và phiên thiếu Principal được xử lý bằng phản hồi lỗi chung.

Sự kiện tạo, chỉnh sửa và xóa tin nhắn được tạo trong luồng nghiệp vụ. `ConversationWebSocketHandler` nhận sự kiện sau khi giao dịch commit, kiểm tra lại quyền thành viên trước khi gửi và loại phiên khỏi danh sách khi người dùng mất quyền. Các kiểm thử đã bổ sung bao phủ JSON sai định dạng, JSON null, Principal bị thiếu và trường hợp thành viên bị thu hồi quyền khi đang đăng ký.

Bộ quản lý phiên hiện sử dụng cấu trúc dữ liệu trong bộ nhớ của tiến trình. Cách triển khai này phục vụ một bản sao Backend. Việc chạy nhiều bản sao cần cơ chế phân phối sự kiện chung và phương án phục hồi đáng tin cậy hơn.

Android sử dụng OkHttp WebSocket để nhận sự kiện. Ứng dụng kiểm tra phiên bản sự kiện và mã hội thoại, kết nối lại với khoảng chờ tăng dần, sau đó tải lịch sử gần nhất qua REST để đối chiếu dữ liệu.

Thiết kế giao thức, xác thực, định dạng sự kiện và trình tự xử lý được mô tả trong [Kiến trúc nhắn tin thời gian thực](../architecture/realtime-messaging.md). Công việc kiểm thử còn lại được theo dõi trong [Các hạng mục cần hoàn thiện](remaining-work.md).
