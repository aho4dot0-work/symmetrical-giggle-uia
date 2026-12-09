# API Danh tính

Tài liệu này mô tả các REST API phục vụ tài khoản, xác thực, hồ sơ và phiên đăng nhập. Đường dẫn, quyền truy cập và cấu trúc dữ liệu được đối chiếu với controller, DTO và cấu hình bảo mật của Backend.

Địa chỉ Backend trong môi trường phát triển là `http://localhost:8081`. Những endpoint yêu cầu xác thực nhận JWT access token trong tiêu đề `Authorization: Bearer <access-token>`. Các endpoint công khai và endpoint yêu cầu xác thực được phân biệt theo cấu hình Spring Security.

## Đăng ký và xác thực

| Phương thức | Đường dẫn | Mục đích |
|---|---|---|
| POST | `/api/v1/auth/register` | Tạo tài khoản bằng email, mật khẩu và tên hiển thị |
| POST | `/api/v1/auth/login` | Xác thực tài khoản và cấp token |
| POST | `/api/v1/auth/refresh` | Đổi refresh token lấy cặp token mới |
| POST | `/api/v1/auth/verify-email` | Xác minh email bằng token trong phần thân yêu cầu |
| GET | `/api/v1/auth/verify-email?token={token}` | Xác minh email qua liên kết gửi trong thư |
| POST | `/api/v1/auth/resend-verification` | Gửi lại thư xác minh email |
| POST | `/api/v1/auth/request-reactivation` | Yêu cầu kích hoạt lại tài khoản |

Đăng ký tiếp nhận email, mật khẩu và tên hiển thị. Sau khi tạo tài khoản, người dùng cần xác minh địa chỉ email trước khi đăng nhập. Phản hồi đăng ký chứa mã tài khoản và email chính. Đăng nhập trả về mã tài khoản, thông tin hồ sơ, session ID, access token, refresh token và thời hạn sử dụng.

Refresh token có vòng đời 30 ngày và được sử dụng một lần cho mỗi lần đổi token thành công. Backend khóa bản ghi token trong giao dịch, thu hồi token cũ và tạo token thay thế. Việc gửi lại token đã sử dụng sẽ bị từ chối. Cơ chế này bảo vệ phiên đăng nhập trước các yêu cầu đổi token trùng lặp hoặc phát lại. Khi hai yêu cầu đồng thời gửi cùng một refresh token, chỉ một yêu cầu được cấp token mới; yêu cầu còn lại nhận HTTP 401 vì token nguồn đã được sử dụng. Bộ kiểm thử tích hợp xác nhận hành vi này trên PostgreSQL.

## Khôi phục mật khẩu

| Phương thức | Đường dẫn | Mục đích |
|---|---|---|
| POST | `/api/v1/auth/password-reset` | Khởi tạo yêu cầu khôi phục mật khẩu |
| POST | `/api/v1/auth/verify-reset-otp` | Xác minh mã dùng một lần đã gửi qua email |
| POST | `/api/v1/auth/reset-password` | Đặt mật khẩu mới sau khi xác minh mã |

Quy trình khôi phục bắt đầu từ email của tài khoản có thông tin đăng nhập bằng mật khẩu. Backend gửi mã dùng một lần có thời hạn 15 phút. Sau khi xác minh mã, người dùng gửi mã yêu cầu khôi phục cùng mật khẩu mới để hoàn tất thao tác. Mỗi mã chỉ được sử dụng một lần.

## Quản lý phiên đăng nhập

| Phương thức | Đường dẫn | Mục đích |
|---|---|---|
| GET | `/api/v1/auth/sessions?page=0&size=20` | Xem các phiên đăng nhập theo trang |
| DELETE | `/api/v1/auth/sessions/{id}` | Thu hồi một phiên cụ thể |
| POST | `/api/v1/auth/sessions/revoke-all` | Thu hồi tất cả phiên của tài khoản |

Thông tin phiên có thể gồm thiết bị, địa chỉ IP, thời điểm tạo và thời điểm hoạt động gần nhất. Các thao tác quản lý phiên cần được thực hiện trong ngữ cảnh tài khoản đã xác thực. Khi phiên bị thu hồi, refresh token gắn với phiên đó được xóa khỏi kho lưu trữ.

## Nhà cung cấp đăng nhập

| Phương thức | Đường dẫn | Mục đích |
|---|---|---|
| POST | `/api/v1/auth/google` | Đăng nhập bằng Google/Firebase |
| POST | `/api/v1/auth/register-google` | Tạo tài khoản bằng Google/Firebase |
| POST | `/api/v1/auth/link/google` | Liên kết Google với tài khoản hiện tại |
| POST | `/api/v1/auth/bind/local` | Bổ sung thông tin đăng nhập cục bộ |
| POST | `/api/v1/auth/unlink/google` | Hủy liên kết Google |
| GET | `/api/v1/auth/providers` | Xem các nhà cung cấp đăng nhập đã liên kết |

## Trạng thái và vòng đời tài khoản

| Phương thức | Đường dẫn | Mục đích |
|---|---|---|
| GET | `/api/v1/auth/status?email={email}` | Xem trạng thái xác minh và trạng thái tài khoản |
| POST | `/api/v1/auth/deactivate` | Tạm ngưng tài khoản |
| POST | `/api/v1/auth/schedule-deletion` | Lên lịch xóa tài khoản |
| POST | `/api/v1/auth/cancel-deletion` | Hủy lịch xóa tài khoản |
| GET | `/api/v1/auth/cancel-deletion-link?email={email}` | Hủy lịch xóa qua liên kết email |
| POST | `/api/v1/auth/delete` | Xóa vĩnh viễn tài khoản |

Các thao tác thay đổi trạng thái tài khoản yêu cầu xác thực, ngoại trừ những thao tác được thiết kế để thực hiện qua liên kết email. Kết quả thực tế phụ thuộc vào trạng thái hiện tại của tài khoản và các quy tắc nghiệp vụ tương ứng.

## Hồ sơ người dùng

| Phương thức | Đường dẫn | Mục đích |
|---|---|---|
| GET | `/api/v1/users/me` | Xem hồ sơ của tài khoản hiện tại |
| GET | `/api/v1/users/{userId}` | Xem hồ sơ theo mã người dùng |
| PUT | `/api/v1/users/me` | Cập nhật hồ sơ của tài khoản hiện tại |
| POST | `/api/v1/users/me/avatar` | Tải ảnh đại diện lên |
| GET | `/api/v1/users/avatars/{fileName}` | Tải ảnh đại diện theo tên do máy chủ cấp |

Thông tin hồ sơ được trả về theo DTO công khai của API. Dữ liệu nhạy cảm phục vụ xác thực, chẳng hạn mật khẩu đã băm hoặc bí mật phiên, thuộc phạm vi xử lý nội bộ của Backend.

## Mã phản hồi và lỗi

Các mã HTTP thường gặp gồm 200 khi thao tác thành công, 201 khi tạo tài nguyên, 204 khi thao tác hoàn tất mà không cần phần thân phản hồi, 400 khi dữ liệu gửi lên chưa hợp lệ, 401 khi thông tin xác thực chưa hợp lệ, 403 khi tài khoản chưa đủ điều kiện thực hiện thao tác, 404 khi tài nguyên được yêu cầu chưa tồn tại và 409 khi thao tác xung đột với trạng thái hiện tại. Mã phản hồi thực tế được xác định theo từng controller và xử lý ngoại lệ.

## Tài liệu liên quan

[Danh mục API](README.md) giới thiệu các miền API. [Quy tắc nghiệp vụ](../business/BUSINESS_RULES.md) giải thích vai trò của tài khoản và phiên đăng nhập. [Hướng dẫn kiểm thử](../development/TESTING.md) trình bày cách chạy bộ kiểm thử Backend.
