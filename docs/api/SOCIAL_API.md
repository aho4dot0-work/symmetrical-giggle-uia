# API Quan hệ xã hội

Tài liệu này mô tả các REST API phục vụ tìm kiếm người dùng và quản lý quan hệ giữa các tài khoản. Địa chỉ Backend trong môi trường phát triển là `http://localhost:8081`. Các thao tác yêu cầu JWT access token trong tiêu đề `Authorization: Bearer <access-token>`. Backend lấy mã tài khoản thực hiện thao tác từ thông tin xác thực của yêu cầu.

## Tìm kiếm người dùng

| Phương thức | Đường dẫn | Mục đích |
|---|---|---|
| GET | `/api/v1/social/users/search?q={query}&page=0&size=20` | Tìm tài khoản theo tên hiển thị hoặc username |

Kết quả tìm kiếm có thông tin tài khoản, hồ sơ công khai và trạng thái quan hệ với tài khoản hiện tại. Backend loại tài khoản đang đăng nhập khỏi danh sách kết quả. Mỗi kết quả có thể chứa trạng thái bạn bè, lời mời đang chờ và số lượng bạn chung.

## Lời mời kết bạn

| Phương thức | Đường dẫn | Mục đích |
|---|---|---|
| POST | `/api/v1/social/friend-requests` | Gửi lời mời kết bạn |
| GET | `/api/v1/social/friend-requests?direction=incoming&page=0&size=20` | Xem lời mời nhận được |
| GET | `/api/v1/social/friend-requests?direction=outgoing&page=0&size=20` | Xem lời mời đã gửi |
| POST | `/api/v1/social/friend-requests/{id}/accept` | Chấp nhận lời mời |
| POST | `/api/v1/social/friend-requests/{id}/reject` | Từ chối lời mời |
| DELETE | `/api/v1/social/friend-requests/{id}` | Hủy lời mời do tài khoản hiện tại gửi |
| GET | `/api/v1/social/friend-requests/status/{userId}` | Xem trạng thái quan hệ với một tài khoản |

Khi gửi lời mời, phần thân yêu cầu chứa mã tài khoản nhận và lời nhắn tùy chọn. Người nhận có thể chấp nhận hoặc từ chối lời mời đang chờ. Người gửi có thể hủy lời mời của mình. Backend kiểm tra quan hệ hiện tại để xử lý trường hợp gửi trùng, tự gửi lời mời hoặc thao tác với tài khoản đã có quan hệ.

API trạng thái quan hệ trả về các trường sau theo góc nhìn của tài khoản đang xác thực:

| Trường | Ý nghĩa |
|---|---|
| `isFriend` | Hai tài khoản đã kết bạn |
| `requestStatus`, `requestId` | Trạng thái và mã lời mời đang chờ, nếu có |
| `blockedByCurrentUser` | Tài khoản đang xác thực đã chặn tài khoản đích |
| `blockedByOtherUser` | Tài khoản đích đã chặn tài khoản đang xác thực |
| `mutedByCurrentUser` | Tài khoản đang xác thực đang tắt tiếng tài khoản đích |
| `mutedUntil` | Thời điểm hết hạn theo ISO-8601; `null` biểu thị tắt tiếng không thời hạn hoặc không có quan hệ tắt tiếng đang hoạt động |

Trạng thái chặn được trả về theo cả hai hướng. Trạng thái tắt tiếng chỉ được xem là đang hoạt động khi không có thời điểm hết hạn hoặc thời điểm hết hạn nằm trong tương lai.

## Danh sách bạn bè

| Phương thức | Đường dẫn | Mục đích |
|---|---|---|
| GET | `/api/v1/social/friends?page=0&size=20` | Xem danh sách bạn bè |
| DELETE | `/api/v1/social/friends/{userId}` | Xóa quan hệ bạn bè với tài khoản |
| GET | `/api/v1/social/friends/{userId}/mutual` | Đếm số bạn chung |
| GET | `/api/v1/social/friends/suggestions?limit=10` | Lấy danh sách tài khoản được gợi ý |

Danh sách bạn bè hỗ trợ phân trang. API bạn chung trả về số lượng kết nối chung giữa tài khoản hiện tại và tài khoản được chỉ định. API gợi ý trả về những tài khoản phù hợp cùng thông tin quan hệ liên quan.

## Chặn người dùng

| Phương thức | Đường dẫn | Mục đích |
|---|---|---|
| POST | `/api/v1/social/blocks` | Chặn một tài khoản |
| DELETE | `/api/v1/social/blocks/{blockedId}` | Gỡ chặn tài khoản |

Yêu cầu chặn chứa mã tài khoản bị chặn và lý do tùy chọn. Quan hệ chặn có hướng từ tài khoản thực hiện đến tài khoản đích. Khi gỡ chặn, đường dẫn nhận mã tài khoản đã bị chặn. Khi một trong hai tài khoản chặn tài khoản còn lại, Backend từ chối việc tạo lời mời kết bạn mới và chấp nhận lời mời đang chờ giữa hai bên bằng phản hồi xung đột HTTP 409. Gỡ chặn chỉ xóa quan hệ do tài khoản hiện tại tạo.

## Tắt tiếng người dùng

| Phương thức | Đường dẫn | Mục đích |
|---|---|---|
| POST | `/api/v1/social/mutes` | Tắt tiếng một tài khoản |
| DELETE | `/api/v1/social/mutes/{mutedId}` | Bỏ tắt tiếng tài khoản |

Yêu cầu tắt tiếng có thể chứa mã tài khoản đích, lý do và thời điểm hết hạn. Quan hệ tắt tiếng được quản lý độc lập với quan hệ chặn. Khi người nhận tắt tiếng người gửi, Backend vẫn lưu trạng thái giao tin nhắn nhưng không tạo thông báo tin nhắn cho người nhận đó; nội dung tin nhắn vẫn được lưu và hiển thị trong hội thoại.

## Mã phản hồi

Các mã HTTP thường gặp gồm 200 khi truy vấn hoặc cập nhật thành công, 201 khi tạo lời mời, 204 khi hủy hoặc xóa quan hệ, 400 khi dữ liệu chưa hợp lệ, 401 khi thông tin xác thực chưa hợp lệ, 403 khi tài khoản chưa có quyền thực hiện thao tác và 409 khi thao tác xung đột với trạng thái quan hệ hiện tại.

## Tài liệu liên quan

[Danh mục API](README.md) giới thiệu các nhóm endpoint. [Quy tắc nghiệp vụ](../business/BUSINESS_RULES.md) mô tả ý nghĩa của quan hệ bạn bè, chặn và tắt tiếng.
