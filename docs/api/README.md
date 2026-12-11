# Danh mục API

Tài liệu này giới thiệu các nhóm REST API của ứng dụng theo miền nghiệp vụ. Đường dẫn, phương thức HTTP, quyền truy cập, dữ liệu yêu cầu và dữ liệu phản hồi cần được đối chiếu với controller, DTO, cấu hình bảo mật, kiểm thử và tài liệu OpenAPI được tạo từ phiên bản Backend đang chạy.

## Các nhóm API

| Miền | Đường dẫn cơ sở | Nội dung |
|---|---|---|
| Danh tính | `/api/v1/auth/`, `/api/v1/users/` | Xác thực, tài khoản, hồ sơ và phiên đăng nhập |
| Quan hệ xã hội | `/api/v1/social/` | Tìm kiếm người dùng, quan hệ bạn bè và quản lý tương tác |
| Giao tiếp | `/api/v1/communication/` | Hội thoại, tin nhắn, tệp đính kèm và hiện diện |
| Workspace | `/api/v1/workspaces/` | Không gian cộng tác, membership, role, task, poll, reminder, sticker và mention |
| Vận hành | `/api/v1/operations/realtime/dead-letter` | Theo dõi, xem metadata và phát lại sự kiện Realtime lỗi |

## Địa chỉ môi trường phát triển

Backend sử dụng địa chỉ cơ sở `http://localhost:8081` trong môi trường phát triển cục bộ.

## Xác thực

Phần lớn tài nguyên API yêu cầu JWT access token trong tiêu đề HTTP:

```http
Authorization: Bearer <access-token>
```

Cấu hình `SecurityConfig` xác định những đường dẫn được truy cập công khai, những đường dẫn yêu cầu xác thực và các quy tắc áp dụng cho từng nhóm tài nguyên. Người đọc cần kiểm tra cấu hình này khi xác định một endpoint có yêu cầu token hay không. Việc endpoint nằm trong controller xác thực hoặc tài khoản chưa đủ để kết luận endpoint đó được truy cập công khai.

Quy trình cấp và làm mới token được mô tả trong [API Danh tính](IDENTITY_API.md). Những đường dẫn xác minh tài khoản và làm mới phiên cần được đối chiếu với cấu hình bảo mật hiện tại trước khi tích hợp.

## Tài liệu theo miền

[API Danh tính](IDENTITY_API.md) mô tả đăng ký, đăng nhập, xác minh, hồ sơ và phiên. [API Quan hệ xã hội](SOCIAL_API.md) mô tả tìm kiếm, lời mời kết bạn, quan hệ bạn bè, chặn và tắt tiếng. [API Giao tiếp](COMMUNICATION_API.md) mô tả hội thoại, tin nhắn, tệp đính kèm, cảm xúc và trạng thái hiện diện. [API Workspace](WORKSPACE_API.md) mô tả quản lý không gian cộng tác, phân quyền, thành viên, task, poll, reminder, sticker và mention.

## Tài liệu API tương tác

Khi Backend đang chạy, Swagger UI được cung cấp tại `http://localhost:8081/swagger-ui/index.html`, còn tài liệu OpenAPI dạng JSON nằm tại `http://localhost:8081/v3/api-docs`. Tài liệu được tạo từ ứng dụng đang chạy là ảnh chụp máy đọc được của các endpoint đã khai báo. Khi tích hợp, cần xem thêm quy tắc phân quyền và kiểm thử hành vi để hiểu đầy đủ cách endpoint hoạt động.

## API vận hành Realtime

[API vận hành Realtime](OPERATIONS_API.md) mô tả các endpoint theo dõi dead-letter queue, xem metadata sự kiện và phát lại có kiểm soát. Nhóm endpoint này yêu cầu JWT access token cùng khóa vận hành riêng và chỉ được bật trong môi trường đã được bảo vệ.

## Đồng bộ tin nhắn

Android nhận sự kiện tin nhắn mới qua WebSocket có xác thực. REST vẫn cung cấp lịch sử và điểm đồng bộ để ứng dụng đối chiếu dữ liệu sau khi kết nối lại. Chi tiết về handshake, đăng ký hội thoại, sự kiện và xử lý kết nối nằm trong [Tài liệu nhắn tin thời gian thực](../architecture/REALTIME_MESSAGING.md).

## Tài liệu liên quan

[Tổng quan kiến trúc](../architecture/OVERVIEW.md) giải thích vị trí của API trong hệ thống. [Danh mục trạng thái hệ thống](../status/README.md) dẫn đến các hồ sơ revision và kết quả kiểm thử theo từng thời điểm. [Hướng dẫn kiểm thử](../development/TESTING.md) mô tả cách chạy bộ kiểm thử Backend và Android.
