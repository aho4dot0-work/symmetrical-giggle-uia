# API Giao tiếp

Tài liệu này giới thiệu các REST API phục vụ hội thoại, tin nhắn, tệp đính kèm, trạng thái gửi và hiện diện. Địa chỉ Backend trong môi trường phát triển là `http://localhost:8081`. Các endpoint cần được đối chiếu với controller, DTO, cấu hình bảo mật và OpenAPI của phiên bản đang chạy trước khi tích hợp.

Các thao tác hội thoại yêu cầu JWT access token trong tiêu đề `Authorization: Bearer <access-token>`. Backend sử dụng danh tính đã xác thực để kiểm tra quyền truy cập hội thoại và tin nhắn.

## Quản lý hội thoại

| Phương thức | Đường dẫn | Mục đích |
|---|---|---|
| POST | `/api/v1/communication/conversations` | Tạo hoặc lấy hội thoại trực tiếp |
| POST | `/api/v1/communication/conversations/groups` | Tạo hội thoại nhóm |
| GET | `/api/v1/communication/conversations?page=0&size=20&sortBy=RECENT` | Xem danh sách hội thoại |
| GET | `/api/v1/communication/conversations/{conversationId}` | Xem thông tin hội thoại |
| PUT | `/api/v1/communication/conversations/{conversationId}` | Cập nhật thông tin hội thoại nhóm |
| DELETE | `/api/v1/communication/conversations/{conversationId}` | Rời khỏi hội thoại nhóm |

Hội thoại trực tiếp kết nối hai tài khoản. Hội thoại nhóm lưu tên nhóm, mô tả, người tạo và danh sách thành viên. Danh sách hội thoại hỗ trợ phân trang và sắp xếp theo dữ liệu mà API cung cấp. Quyền xem hoặc thay đổi thông tin hội thoại được xác định từ trạng thái thành viên và vai trò của người thực hiện.

## Tin nhắn

| Phương thức | Đường dẫn | Mục đích |
|---|---|---|
| POST | `/api/v1/communication/conversations/{conversationId}/messages` | Gửi tin nhắn |
| GET | `/api/v1/communication/conversations/{conversationId}/messages?page=0&size=50&sortBy=DESC` | Tải lịch sử tin nhắn |
| PUT | `/api/v1/communication/conversations/{conversationId}/messages/{messageId}` | Chỉnh sửa tin nhắn |
| DELETE | `/api/v1/communication/conversations/{conversationId}/messages/{messageId}` | Xóa tin nhắn |
| POST | `/api/v1/communication/conversations/{conversationId}/messages/read` | Ghi nhận tin nhắn đã đọc |

Mỗi tin nhắn thuộc một hội thoại và có người gửi. Khi gửi, Backend kiểm tra quyền tham gia, dữ liệu nội dung và những tệp đính kèm được liên kết. Khi chỉnh sửa hoặc xóa, Backend xác minh tin nhắn thuộc đúng hội thoại và người thực hiện có quyền tương ứng.

## Tệp đính kèm

| Phương thức | Đường dẫn | Mục đích |
|---|---|---|
| POST | `/api/v1/communication/attachments` | Tải tệp lên |
| GET | `/api/v1/communication/attachments/files/{fileName}` | Tải tệp theo tên được máy chủ cấp |

Quy trình tải tệp tạo thông tin tạm gắn với chủ sở hữu. Khi gửi tin nhắn, ứng dụng sử dụng mã tệp do Backend cấp. Backend kiểm tra quyền sở hữu, thời hạn và metadata đã lưu trước khi gắn tệp vào tin nhắn.

## Trạng thái gửi

| Phương thức | Đường dẫn | Mục đích |
|---|---|---|
| GET | `/api/v1/communication/conversations/{conversationId}/messages/{messageId}/delivery` | Xem trạng thái gửi theo người nhận |

Trạng thái gửi được quản lý theo từng người nhận để phản ánh tiến trình chuyển tin. Người dùng chỉ được xem dữ liệu trong phạm vi hội thoại mà họ có quyền tham gia.

## Trạng thái hiện diện

| Phương thức | Đường dẫn | Mục đích |
|---|---|---|
| PUT | `/api/v1/communication/presence` | Cập nhật trạng thái hiện diện |
| GET | `/api/v1/communication/presence/{userId}` | Xem trạng thái hiện diện của một người |
| POST | `/api/v1/communication/presence/batch` | Xem trạng thái của nhiều người |

Thông tin hiện diện phản ánh trạng thái kết nối do Backend ghi nhận. Giao diện cần hiển thị dữ liệu theo thời điểm và quy tắc cập nhật của dịch vụ.

## Nhắn tin thời gian thực

REST tiếp tục đảm nhiệm việc gửi tin nhắn, tải lịch sử và phân trang. Android nhận sự kiện vòng đời tin nhắn qua WebSocket tại `/ws/conversations`. Sau khi kết nối lại, ứng dụng tải lịch sử qua REST để đối chiếu dữ liệu. Chi tiết xác thực, đăng ký hội thoại và cấu trúc sự kiện nằm trong [Tài liệu nhắn tin thời gian thực](../architecture/realtime-messaging.md).

## Mã phản hồi

Các mã HTTP có thể gồm 200, 201, 204, 400, 401, 403, 404 và 409 tùy theo thao tác và điều kiện nghiệp vụ. Cấu trúc phản hồi cụ thể cần được kiểm tra từ DTO và kiểm thử của phiên bản Backend đang chạy.

## Tài liệu liên quan

[Danh mục API](README.md) giới thiệu các miền API. [Hành trình người dùng](../nghiep-vu/hanh-trinh-nguoi-dung.md) mô tả cách người dùng tạo hội thoại và trao đổi tin nhắn.
