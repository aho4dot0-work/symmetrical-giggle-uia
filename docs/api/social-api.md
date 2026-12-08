# API Quan hệ xã hội

Tài liệu này mô tả các REST API phục vụ tìm kiếm người dùng và quản lý quan hệ giữa các tài khoản. Địa chỉ Backend trong môi trường phát triển là `http://localhost:8081`. Các endpoint trong tài liệu cần được đối chiếu với controller, DTO, cấu hình bảo mật và OpenAPI của phiên bản đang chạy.

Các thao tác trong miền Quan hệ xã hội yêu cầu JWT access token trong tiêu đề `Authorization: Bearer <access-token>`. Backend xác định người thực hiện từ thông tin xác thực của yêu cầu.

## Tìm kiếm người dùng

| Phương thức | Đường dẫn | Mục đích |
|---|---|---|
| GET | `/api/v1/social/search?query=john&page=0&size=20` | Tìm tài khoản theo thông tin tìm kiếm và phân trang |

Kết quả tìm kiếm có thể hiển thị mã người dùng, username, tên hiển thị, ảnh đại diện và trạng thái quan hệ với tài khoản hiện tại. Thông tin quan hệ giúp giao diện thể hiện người đó đã là bạn bè, đang có lời mời hoặc đang nằm trong danh sách chặn hay tắt tiếng theo dữ liệu Backend trả về.

## Lời mời kết bạn

| Phương thức | Đường dẫn | Mục đích |
|---|---|---|
| POST | `/api/v1/social/friend-requests` | Gửi lời mời kết bạn |
| GET | `/api/v1/social/friend-requests?page=0&size=20` | Xem lời mời đang chờ xử lý |
| POST | `/api/v1/social/friend-requests/{requestId}/accept` | Chấp nhận lời mời |
| POST | `/api/v1/social/friend-requests/{requestId}/reject` | Từ chối lời mời |
| DELETE | `/api/v1/social/friend-requests/{requestId}` | Hủy lời mời đã gửi |

Khi gửi lời mời, người dùng chọn tài khoản nhận. Người nhận có thể chấp nhận hoặc từ chối lời mời đang chờ. Người gửi có thể hủy lời mời của mình khi quy trình chưa hoàn tất. Backend kiểm tra quan hệ hiện tại để xử lý những trường hợp gửi trùng hoặc gửi lời mời đến chính tài khoản đang đăng nhập.

## Danh sách bạn bè

| Phương thức | Đường dẫn | Mục đích |
|---|---|---|
| GET | `/api/v1/social/friends?page=0&size=20` | Xem danh sách bạn bè |
| DELETE | `/api/v1/social/friends/{friendId}` | Xóa quan hệ bạn bè |
| GET | `/api/v1/social/friends/{userId}/mutual?page=0&size=20` | Xem bạn chung với một tài khoản |

Danh sách bạn bè hỗ trợ phân trang để giao diện tải dữ liệu theo từng phần. Thông tin bạn chung giúp người dùng hiểu thêm mối liên hệ giữa hai tài khoản.

## Chặn người dùng

| Phương thức | Đường dẫn | Mục đích |
|---|---|---|
| POST | `/api/v1/social/blocks` | Chặn một tài khoản |
| DELETE | `/api/v1/social/blocks/{blockId}` | Gỡ chặn |
| GET | `/api/v1/social/blocks?page=0&size=20` | Xem danh sách tài khoản đã chặn |

## Tắt tiếng người dùng

| Phương thức | Đường dẫn | Mục đích |
|---|---|---|
| POST | `/api/v1/social/mutes` | Tắt tiếng một tài khoản |
| DELETE | `/api/v1/social/mutes/{muteId}` | Bỏ tắt tiếng |
| GET | `/api/v1/social/mutes?page=0&size=20` | Xem danh sách tài khoản đã tắt tiếng |

## Trạng thái và mã phản hồi

Trạng thái quan hệ được biểu diễn bằng các giá trị do Backend định nghĩa, chẳng hạn lời mời đang chờ, đã chấp nhận hoặc đã từ chối. Các mã HTTP thường gặp gồm 200, 201, 204, 400, 401 và 409 tùy thao tác. Cấu trúc phản hồi và mã lỗi cần được xác nhận với DTO cùng bộ kiểm thử hiện tại.

## Tài liệu liên quan

[Danh mục API](README.md) giới thiệu các nhóm endpoint. [Quy tắc nghiệp vụ](../nghiep-vu/quy-tac-nghiep-vu.md) mô tả ý nghĩa của quan hệ bạn bè, chặn và tắt tiếng.
