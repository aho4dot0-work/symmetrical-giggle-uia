# API Giao tiếp

Tài liệu này mô tả các REST API phục vụ hội thoại, tin nhắn, tệp đính kèm và trạng thái hiện diện. Địa chỉ Backend trong môi trường phát triển là `http://localhost:8081`. Các thao tác yêu cầu JWT access token trong tiêu đề `Authorization: Bearer <access-token>`. Backend kiểm tra danh tính và quyền thành viên trước khi truy cập dữ liệu hội thoại.

## Quản lý hội thoại

| Phương thức | Đường dẫn | Mục đích |
|---|---|---|
| POST | `/api/v1/communication/conversations/direct?with={userId}` | Tạo hoặc lấy hội thoại trực tiếp |
| GET | `/api/v1/communication/conversations/direct/exists?with={userId}` | Kiểm tra hội thoại trực tiếp đã tồn tại |
| POST | `/api/v1/communication/conversations/group` | Tạo hội thoại nhóm |
| GET | `/api/v1/communication/conversations?page=0&size=20&type={type}` | Xem danh sách hội thoại, có thể lọc theo loại |
| GET | `/api/v1/communication/conversations/{conversationId}` | Xem thông tin hội thoại |
| POST | `/api/v1/communication/conversations/{conversationId}/members/{userId}` | Thêm thành viên vào hội thoại nhóm |
| POST | `/api/v1/communication/conversations/{conversationId}/leave` | Rời khỏi hội thoại |
| POST | `/api/v1/communication/conversations/{conversationId}/wallpaper` | Tải ảnh nền hội thoại lên |
| GET | `/api/v1/communication/conversations/wallpapers/{fileName}` | Tải ảnh nền hội thoại |

Hội thoại trực tiếp kết nối tài khoản hiện tại với tài khoản được chỉ định. Hội thoại nhóm được tạo cùng tên, mô tả, ảnh đại diện và danh sách thành viên ban đầu. Danh sách hội thoại hỗ trợ phân trang và bộ lọc loại. Việc thêm thành viên chỉ dành cho quản trị viên của nhóm; thành viên đang hoạt động mới có thể xem nội dung hội thoại.

## Tin nhắn

| Phương thức | Đường dẫn | Mục đích |
|---|---|---|
| POST | `/api/v1/communication/conversations/{conversationId}/messages` | Gửi tin nhắn |
| GET | `/api/v1/communication/conversations/{conversationId}/messages?page=0&size=50` | Tải lịch sử tin nhắn |
| GET | `/api/v1/communication/conversations/{conversationId}/messages/sync?after={timestamp}&afterId={messageId}` | Đồng bộ tin nhắn theo cursor thời gian và định danh |
| PUT | `/api/v1/communication/conversations/{conversationId}/messages/{messageId}` | Chỉnh sửa tin nhắn |
| DELETE | `/api/v1/communication/conversations/{conversationId}/messages/{messageId}?reason={reason}` | Xóa tin nhắn |
| POST | `/api/v1/communication/conversations/{conversationId}/messages/{messageId}/delivered` | Xác nhận đã nhận tin nhắn |
| POST | `/api/v1/communication/conversations/{conversationId}/messages/{messageId}/read` | Xác nhận đã đọc tin nhắn |
| POST | `/api/v1/communication/conversations/{conversationId}/messages/{messageId}/reactions` | Thêm hoặc cập nhật cảm xúc |
| DELETE | `/api/v1/communication/conversations/{conversationId}/messages/{messageId}/reactions` | Gỡ cảm xúc của tài khoản hiện tại |

Khi gửi tin nhắn, phần thân yêu cầu có nội dung, mã tin nhắn phía ứng dụng dùng để chống tạo trùng, mã tin nhắn được trả lời và danh sách tệp đính kèm tùy chọn. API đồng bộ nhận thời điểm ISO-8601 qua tham số `after` và hỗ trợ thêm `afterId` là định danh của tin nhắn cuối đã xử lý tại thời điểm đó. Khi có `afterId`, Backend lấy các tin nhắn có `createdAt > after` hoặc có cùng `createdAt` và `id > afterId`, sau đó sắp xếp tăng dần theo cả hai trường. Client nên gửi cả hai giá trị để tránh bỏ sót tin nhắn có timestamp trùng nhau; request chỉ có `after` vẫn được hỗ trợ để tương thích ngược nhưng giữ ngữ nghĩa timestamp-only. API tải lịch sử trả về các trang theo thứ tự `createdAt` giảm dần, sau đó `id` giảm dần để thứ tự giữa các tin nhắn có cùng timestamp luôn xác định (mới nhất trước), kèm `page`, `size`, `totalElements` và `hasMore`. Giá trị `hasMore` đúng khi `(page + 1) * size < totalElements`; client có thể tự suy ra từ metadata phân trang để bảo vệ luồng tải tiếp. API tải lịch sử tự ghi nhận trạng thái đã đọc cho những tin nhắn do thành viên khác gửi.

Backend kiểm tra quyền thành viên và quyền sở hữu trước khi chỉnh sửa, xóa hoặc cập nhật trạng thái. Mã `clientMessageId` giúp ứng dụng gửi lại yêu cầu sau sự cố mạng mà vẫn nhận được kết quả của thao tác trước.

## Tệp đính kèm

| Phương thức | Đường dẫn | Mục đích |
|---|---|---|
| POST | `/api/v1/communication/attachments` | Tải tệp lên bằng multipart form |
| GET | `/api/v1/communication/attachments/files/{fileName}` | Tải tệp theo tên lưu trữ do máy chủ cấp |

Khi tải tệp lên, ứng dụng gửi trường multipart `file`. Backend tạo tên lưu trữ duy nhất, ghi nhận chủ sở hữu và trả về metadata cùng URL truy xuất. Tệp tạm chỉ được gắn vào tin nhắn khi Backend xác nhận quyền sở hữu và thời hạn sử dụng. Khi tải xuống, Backend kiểm tra quyền truy cập tệp theo hội thoại liên quan.

## Trạng thái hiện diện

| Phương thức | Đường dẫn | Mục đích |
|---|---|---|
| POST | `/api/v1/communication/presence/online` | Đánh dấu tài khoản đang trực tuyến |
| POST | `/api/v1/communication/presence/offline` | Đánh dấu tài khoản ngoại tuyến |
| POST | `/api/v1/communication/presence/away` | Đánh dấu tài khoản vắng mặt |
| POST | `/api/v1/communication/presence/update` | Cập nhật trạng thái theo phần thân yêu cầu |
| GET | `/api/v1/communication/presence/{userId}` | Xem trạng thái hiện diện của một tài khoản |
| POST | `/api/v1/communication/presence/heartbeat` | Cập nhật thời điểm hoạt động gần nhất |

Các thao tác thay đổi hiện diện áp dụng cho tài khoản đã xác thực. API truy vấn trả về trạng thái và thời điểm hoạt động gần nhất của tài khoản được chỉ định.

## Nhắn tin thời gian thực

REST tiếp tục đảm nhiệm việc gửi tin nhắn, tải lịch sử và đồng bộ dữ liệu theo thời điểm. Android nhận sự kiện vòng đời tin nhắn qua WebSocket tại `/ws/conversations`. Sau khi kết nối lại, ứng dụng tải lịch sử qua REST để đối chiếu dữ liệu. Chi tiết xác thực, đăng ký hội thoại và cấu trúc sự kiện nằm trong [Tài liệu nhắn tin thời gian thực](../architecture/REALTIME_MESSAGING.md).

## Mã phản hồi

Các mã HTTP có thể gồm 200, 201, 204, 400, 401, 403, 404 và 409 tùy thao tác và điều kiện nghiệp vụ. Cấu trúc phản hồi cụ thể được xác định trong DTO của từng endpoint.

## Tài liệu liên quan

[Danh mục API](README.md) giới thiệu các miền API. [Hành trình người dùng](../business/USER_JOURNEY.md) mô tả cách người dùng tạo hội thoại và trao đổi tin nhắn.
