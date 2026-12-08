# API Danh tính

Tài liệu này mô tả các REST API phục vụ tài khoản, xác thực, hồ sơ và phiên đăng nhập. Các đường dẫn và ví dụ cần được đối chiếu với controller, DTO, cấu hình bảo mật và OpenAPI của Backend đang chạy trước khi tích hợp.

Địa chỉ Backend trong môi trường phát triển là `http://localhost:8081`. Những endpoint yêu cầu xác thực nhận JWT access token trong tiêu đề `Authorization: Bearer <access-token>`. Mỗi endpoint có quy tắc truy cập riêng theo cấu hình Spring Security.

## Đăng ký và xác thực

| Phương thức | Đường dẫn | Mục đích |
|---|---|---|
| POST | `/api/v1/auth/register` | Tạo tài khoản bằng email, mật khẩu và tên người dùng |
| POST | `/api/v1/auth/login` | Xác thực tài khoản và cấp token |
| POST | `/api/v1/auth/refresh` | Đổi refresh token lấy cặp token mới |
| POST | `/api/v1/auth/verify-email` | Xác minh địa chỉ email bằng mã xác nhận |
| POST | `/api/v1/auth/resend-verification` | Gửi lại mã xác minh email |

Đăng ký tiếp nhận thông tin email, mật khẩu và username. Đăng nhập tiếp nhận email cùng mật khẩu. Kết quả xác thực có thể chứa mã người dùng, access token, refresh token và thời hạn sử dụng. Cấu trúc phản hồi cụ thể được xác định trong DTO của Backend.

## Khôi phục mật khẩu

| Phương thức | Đường dẫn | Mục đích |
|---|---|---|
| POST | `/api/v1/auth/password-reset` | Khởi tạo yêu cầu khôi phục mật khẩu |
| POST | `/api/v1/auth/password-reset/confirm` | Xác nhận mã khôi phục và đặt mật khẩu mới |

Quy trình khôi phục bắt đầu từ thông tin email của tài khoản. Sau khi nhận được thông tin khôi phục, người dùng gửi token cùng mật khẩu mới để hoàn tất thao tác. Backend kiểm tra hiệu lực token và các điều kiện mật khẩu trước khi cập nhật tài khoản.

## Quản lý phiên đăng nhập

| Phương thức | Đường dẫn | Mục đích |
|---|---|---|
| GET | `/api/v1/auth/sessions` | Xem các phiên đang hoạt động |
| POST | `/api/v1/auth/sessions/{sessionId}/logout` | Kết thúc một phiên cụ thể |
| POST | `/api/v1/auth/logout-all` | Kết thúc các phiên của tài khoản |

Thông tin phiên có thể gồm thiết bị, địa chỉ IP, thời điểm tạo và thời điểm hoạt động gần nhất. Các thao tác quản lý phiên cần được thực hiện trong ngữ cảnh tài khoản đã xác thực.

## Hồ sơ người dùng

| Phương thức | Đường dẫn | Mục đích |
|---|---|---|
| GET | `/api/v1/users/me` | Xem hồ sơ của tài khoản hiện tại |
| GET | `/api/v1/users/{userId}` | Xem hồ sơ theo mã người dùng |
| PUT | `/api/v1/users/me` | Cập nhật hồ sơ của tài khoản hiện tại |

Thông tin hồ sơ được trả về theo DTO công khai của API. Dữ liệu nhạy cảm phục vụ xác thực, chẳng hạn mật khẩu đã băm hoặc bí mật phiên, thuộc phạm vi xử lý nội bộ của Backend.

## Mã phản hồi và lỗi

Các mã HTTP thường gặp gồm 200 khi thao tác thành công, 201 khi tạo tài nguyên, 400 khi dữ liệu gửi lên không hợp lệ, 401 khi thông tin xác thực chưa hợp lệ, 404 khi tài nguyên được yêu cầu không tồn tại và 409 khi thao tác xung đột với trạng thái hiện tại. Mã phản hồi thực tế cần được xác nhận theo từng controller và xử lý ngoại lệ của phiên bản đang chạy.

## Tài liệu liên quan

[Danh mục API](README.md) giới thiệu các miền API. [Quy tắc nghiệp vụ](../nghiep-vu/quy-tac-nghiep-vu.md) giải thích vai trò của tài khoản và phiên đăng nhập. [Hướng dẫn kiểm thử](../development/testing.md) trình bày cách chạy bộ kiểm thử Backend.
