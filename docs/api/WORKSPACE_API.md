# API Workspace

## Phạm vi

Workspace là Bounded Context quản lý không gian cộng tác, membership, role, permission, chat, task, poll, reminder và tài nguyên tùy biến. Mỗi Workspace liên kết với một hội thoại loại WORKSPACE. Các thao tác dưới đây yêu cầu JWT access token trong tiêu đề Authorization.

Địa chỉ cơ sở trong môi trường phát triển là http://localhost:8081. Đường dẫn API cơ sở là /api/v1/workspaces.

## Phân quyền

Permission được cấp cho role trong phạm vi một Workspace. Những permission hiện có:

| Permission | Phạm vi |
|---|---|
| VIEW_WORKSPACE | Xem Workspace, thành viên, role, task, poll và reminder |
| MANAGE_WORKSPACE | Cập nhật cấu hình Workspace và media nhận diện |
| INVITE_MEMBERS | Mời tài khoản vào Workspace |
| APPROVE_MEMBERS | Phê duyệt hoặc từ chối yêu cầu tham gia |
| KICK_MEMBERS | Xóa thành viên hoặc cho phép thành viên tự rời |
| BAN_MEMBERS | Ban, gỡ ban và xem danh sách ban |
| MANAGE_ROLES | Tạo, sửa và xóa role tùy chỉnh |
| ASSIGN_ROLES | Gán hoặc gỡ role khỏi thành viên |
| MANAGE_INVITES | Tạo, xem và thu hồi link tham gia |
| MANAGE_STICKERS | Tải lên và xóa sticker riêng |
| SEND_MESSAGES | Quyền gửi nội dung trong chat Workspace |
| MANAGE_MESSAGES | Chỉnh sửa/xóa tin nhắn của người khác trong chat Workspace |
| CREATE_TASKS | Tạo task |
| MANAGE_TASKS | Quản lý task, assignment, checklist và quan hệ task |
| CREATE_POLLS | Tạo poll |
| VOTE_POLLS | Biểu quyết trong poll |
| MANAGE_POLLS | Đóng poll |
| CREATE_REMINDERS | Tạo reminder |
| MANAGE_REMINDERS | Hủy reminder của người khác |
| MENTION_EVERYONE | Mention toàn bộ thành viên |
| MENTION_ROLES | Mention role |
| VIEW_AUDIT_LOG | Xem lịch sử quản trị |
| DELETE_WORKSPACE | Quyền dự trữ cho thao tác xóa Workspace |
| TRANSFER_OWNERSHIP | Quyền dự trữ cho chuyển quyền sở hữu |

Workspace tạo sẵn ba role hệ thống Owner, Admin và Member. Owner có toàn bộ permission; Admin không có DELETE_WORKSPACE và TRANSFER_OWNERSHIP; Member có VIEW_WORKSPACE, SEND_MESSAGES, CREATE_TASKS và VOTE_POLLS. Người tạo role hoặc gán role không thể cấp permission vượt quá tập quyền họ đang sở hữu.

Membership có trạng thái PENDING, ACTIVE, SUSPENDED, BANNED hoặc LEFT. Chỉ ACTIVE membership được truy cập tài nguyên Workspace và hội thoại Workspace.

## Vòng đời Workspace

| Phương thức | Đường dẫn | Permission / hành vi |
|---|---|---|
| POST | / | Tạo Workspace; tài khoản tạo trở thành Owner |
| GET | / | Liệt kê Workspace mà tài khoản đang là thành viên ACTIVE |
| GET | /{workspaceId} | Xem cấu hình và danh sách quản trị |
| PATCH | /{workspaceId} | MANAGE_WORKSPACE; cập nhật tên, mô tả, ảnh, nguyên tắc, liên hệ, hình nền và chính sách phê duyệt |
| GET | /{workspaceId}/members | VIEW_WORKSPACE; liệt kê thành viên và role |
| GET | /{workspaceId}/audit?limit=100 | VIEW_AUDIT_LOG |

Các trường null trong PATCH được hiểu là không thay đổi trường tương ứng. Ảnh đại diện, ảnh bìa và hình nền có thể được cập nhật thông qua API upload media.

### Tạo Workspace

POST /api/v1/workspaces

Body ví dụ:

```json
{
  "name": "Product Team",
  "description": "Workspace của nhóm sản phẩm",
  "rules": "Tôn trọng thành viên và bảo vệ dữ liệu nội bộ.",
  "contactInfo": "product@example.com",
  "requireMemberApproval": true
}
```

Backend tạo Workspace, hội thoại WORKSPACE, membership Owner và các role hệ thống trong cùng giao dịch.

## Thành viên và kiểm duyệt

| Phương thức | Đường dẫn | Permission / hành vi |
|---|---|---|
| POST | /{workspaceId}/members/invitations | INVITE_MEMBERS; mời tài khoản theo userId |
| POST | /{workspaceId}/members/{userId}/approve | APPROVE_MEMBERS; phê duyệt membership PENDING |
| POST | /{workspaceId}/members/{userId}/reject | APPROVE_MEMBERS; từ chối membership PENDING |
| DELETE | /{workspaceId}/members/{userId} | KICK_MEMBERS; xóa thành viên; thành viên có thể tự rời |
| POST | /{workspaceId}/members/{userId}/ban | BAN_MEMBERS; ban có thể có thời hạn |
| DELETE | /{workspaceId}/members/{userId}/ban | BAN_MEMBERS; gỡ ban |
| GET | /{workspaceId}/bans | BAN_MEMBERS; xem danh sách ban đang có hiệu lực |

Owner không thể bị xóa hoặc ban thông qua các endpoint quản trị thành viên thông thường. Việc rời, xóa hoặc ban thành viên sẽ đồng bộ trạng thái người tham gia hội thoại Workspace.

## Liên kết tham gia

| Phương thức | Đường dẫn | Permission / hành vi |
|---|---|---|
| POST | /{workspaceId}/invites | MANAGE_INVITES; tạo link giới hạn lượt sử dụng và thời hạn |
| GET | /{workspaceId}/invites | MANAGE_INVITES; xem metadata link |
| DELETE | /{workspaceId}/invites/{inviteId} | MANAGE_INVITES; thu hồi link |
| POST | /join/{token} | Tài khoản đã xác thực đổi token lấy membership |

Token thô chỉ được trả về khi tạo link. Backend lưu SHA-256 hash, kiểm tra thời hạn, trạng thái thu hồi và số lượt sử dụng. Link có thể yêu cầu phê duyệt.

## Role và permission

| Phương thức | Đường dẫn | Permission |
|---|---|---|
| GET | /{workspaceId}/roles | VIEW_WORKSPACE |
| POST | /{workspaceId}/roles | MANAGE_ROLES |
| PATCH | /{workspaceId}/roles/{roleId} | MANAGE_ROLES |
| DELETE | /{workspaceId}/roles/{roleId} | MANAGE_ROLES |
| PUT | /{workspaceId}/members/{userId}/roles/{roleId} | ASSIGN_ROLES |
| DELETE | /{workspaceId}/members/{userId}/roles/{roleId} | ASSIGN_ROLES |

Body tạo role:

```json
{
  "name": "Project Lead",
  "color": "#5865F2",
  "position": 50,
  "permissions": [
    "VIEW_WORKSPACE",
    "MANAGE_TASKS",
    "CREATE_POLLS",
    "MENTION_ROLES"
  ]
}
```

Role hệ thống không thể được sửa hoặc xóa qua API role tùy chỉnh. Owner role không thể được gán hoặc gỡ khỏi thành viên khác.

## Media và sticker

| Phương thức | Đường dẫn | Permission |
|---|---|---|
| POST | /{workspaceId}/media?kind=AVATAR | MANAGE_WORKSPACE |
| POST | /{workspaceId}/media?kind=COVER | MANAGE_WORKSPACE |
| POST | /{workspaceId}/media?kind=CHAT_WALLPAPER | MANAGE_WORKSPACE |
| POST | /{workspaceId}/media?kind=STICKER&name=... | MANAGE_STICKERS |
| GET | /{workspaceId}/media/{assetId} | Membership ACTIVE |
| GET | /{workspaceId}/stickers | Membership ACTIVE |
| DELETE | /{workspaceId}/stickers/{stickerId} | MANAGE_STICKERS |

Upload dùng multipart/form-data với trường file. Kích thước tối đa 8 MiB; định dạng PNG, JPEG và GIF được chấp nhận. Backend kiểm tra nội dung ảnh, tạo tên lưu trữ ngẫu nhiên và chỉ công bố URL nội bộ. Tệp media được phục vụ sau khi xác thực membership Workspace.

## Task

| Phương thức | Đường dẫn | Permission / hành vi |
|---|---|---|
| POST | /{workspaceId}/tasks | CREATE_TASKS |
| GET | /{workspaceId}/tasks | VIEW_WORKSPACE |
| GET | /{workspaceId}/tasks/{taskId} | VIEW_WORKSPACE |
| PATCH | /{workspaceId}/tasks/{taskId} | MANAGE_TASKS hoặc người tạo task |
| DELETE | /{workspaceId}/tasks/{taskId} | MANAGE_TASKS |
| PUT | /{workspaceId}/tasks/{taskId}/assignees | MANAGE_TASKS hoặc người tạo task |
| POST | /{workspaceId}/tasks/{taskId}/checklist | MANAGE_TASKS hoặc người tạo task |
| PATCH | /{workspaceId}/tasks/{taskId}/checklist/{itemId} | MANAGE_TASKS hoặc người tạo task |
| POST | /{workspaceId}/tasks/{taskId}/notes | Membership ACTIVE |
| POST | /{workspaceId}/tasks/{taskId}/relations | MANAGE_TASKS hoặc người tạo task |
| DELETE | /{workspaceId}/tasks/{taskId}/relations/{relationId} | MANAGE_TASKS hoặc người tạo task |

Task có status OPEN, IN_PROGRESS, BLOCKED, COMPLETED hoặc CANCELLED; priority LOW, NORMAL, HIGH hoặc URGENT. Lịch task gồm startsAt, dueAt và workMinutes. Assignment hỗ trợ USER, ROLE và ALL_MEMBERS. Checklist có thứ tự và trạng thái hoàn thành. Notes lưu tác giả. Quan hệ task hỗ trợ RELATED và DEPENDS_ON; Backend từ chối dependency tạo chu trình.

Body tạo task:

```json
{
  "title": "Chuẩn bị bản phát hành",
  "description": "Hoàn thiện kiểm thử và tài liệu.",
  "startsAt": "2026-12-15T02:00:00Z",
  "dueAt": "2026-12-18T10:00:00Z",
  "workMinutes": 480,
  "assignees": [
    { "type": "ROLE", "id": "role-id" },
    { "type": "USER", "id": "member-id" },
    { "type": "ALL_MEMBERS" }
  ]
}
```

## Poll

| Phương thức | Đường dẫn | Permission |
|---|---|---|
| POST | /{workspaceId}/polls | CREATE_POLLS |
| GET | /{workspaceId}/polls | VIEW_WORKSPACE |
| POST | /{workspaceId}/polls/{pollId}/votes | VOTE_POLLS |
| POST | /{workspaceId}/polls/{pollId}/close | MANAGE_POLLS hoặc người tạo poll |

Poll yêu cầu ít nhất hai lựa chọn khác nhau. Có thể bật multipleChoice, anonymous và closesAt. Phiếu bầu được giới hạn theo poll và tài khoản; poll một lựa chọn chỉ giữ một phương án đang chọn cho mỗi người.

## Reminder

| Phương thức | Đường dẫn | Permission |
|---|---|---|
| POST | /{workspaceId}/reminders | CREATE_REMINDERS |
| GET | /{workspaceId}/reminders | VIEW_WORKSPACE |
| DELETE | /{workspaceId}/reminders/{reminderId} | MANAGE_REMINDERS hoặc người tạo reminder |

Reminder hỗ trợ targetType USER, ROLE hoặc ALL_MEMBERS. USER và ROLE yêu cầu targetId; ALL_MEMBERS không nhận targetId. remindAt phải là thời điểm tương lai. Bộ xử lý nền kiểm tra reminder đến hạn và tạo notification trong giao dịch; chu kỳ mặc định là 30 giây và có thể điều chỉnh bằng app.workspace.reminder-dispatch-delay-ms.

## Mention trong chat Workspace

Nội dung tin nhắn Workspace hỗ trợ các token:

- @user:<userId> — mention thành viên ACTIVE.
- @role:<roleId> — mention thành viên đang có role; yêu cầu MENTION_ROLES.
- @all hoặc @everyone — mention thành viên ACTIVE; yêu cầu MENTION_EVERYONE.

POST /{workspaceId}/mentions/resolve nhận body {"content":"@role:role-id"} và trả về recipientIds. Khi gửi tin nhắn trong hội thoại Workspace, Backend tự kiểm tra quyền mention và tạo notification cho người nhận được phân giải.

## Lỗi và bảo mật

Các lỗi nghiệp vụ dùng mã ổn định như WORKSPACE_NOT_FOUND, WORKSPACE_PERMISSION_DENIED, WORKSPACE_MEMBER_BANNED, WORKSPACE_INVITE_EXPIRED, WORKSPACE_TASK_NOT_FOUND và TASK_DEPENDENCY_CYCLE. Thông tin tài nguyên không tồn tại và tài nguyên không thuộc phạm vi người gọi không nên làm lộ dữ liệu của Workspace khác.

## Trạng thái tích hợp ứng dụng

Các API và mô hình Backend được triển khai trong bounded context Workspace. Các màn hình, ViewModel, repository và luồng tương tác Workspace trên Android Native và Flutter chưa được xác nhận hoàn tất bởi tài liệu API này; cần triển khai và nghiệm thu riêng trên từng ứng dụng.
