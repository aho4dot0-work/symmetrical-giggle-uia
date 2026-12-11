# Thiết kế Bounded Context Workspace

## Mục tiêu

Workspace là không gian cộng tác độc lập với hội thoại nhóm. Mỗi Workspace sở hữu một hội thoại loại WORKSPACE, membership, hệ thống role/permission, tài nguyên media, task, poll, reminder và audit events.

Bounded Context được đặt tại backend package collaboration/workspace. Giao tiếp giữa Workspace và miền Conversation được điều phối qua WorkspaceConversationService. NotificationApplicationService là hợp đồng gửi thông báo cho các luồng Workspace.

## Ranh giới persistence

Application services Workspace chỉ điều phối nghiệp vụ và giao dịch; không phụ thuộc trực tiếp vào `JdbcTemplate`, câu lệnh SQL hoặc API JDBC. Hợp đồng `domain/repository/WorkspaceRepository` định nghĩa các thao tác lưu trữ và truy vấn cần thiết cho Workspace. `infrastructure/repository/WorkspaceRepositoryAdapter` triển khai hợp đồng bằng JDBC, chịu trách nhiệm câu lệnh SQL, ánh xạ kết quả truy vấn, xử lý trường hợp không có hàng và các chi tiết khóa dữ liệu.

Các thao tác cần tính nguyên tử như đổi invite link lấy membership, claim reminder và cập nhật task được gọi trong ranh giới `@Transactional` của application service. Cơ chế `FOR UPDATE` và `FOR UPDATE SKIP LOCKED` nằm trong adapter; application layer không cần biết cơ chế cơ sở dữ liệu được sử dụng.

Đồng bộ hội thoại Workspace đi qua `ConversationRepository` và `ConversationParticipantRepository` của bounded context Conversation. `ConversationRepositoryAdapter` bảo đảm hàng hội thoại cha được ghi trước khi adapter thành viên tạo tham chiếu participant. Application service không truy cập `EntityManager` hoặc gọi flush trực tiếp.

## Aggregate và dữ liệu

| Aggregate / entity | Trách nhiệm |
|---|---|
| Workspace | Tên, mô tả, owner, conversation, cấu hình và chính sách phê duyệt |
| WorkspaceMember | Trạng thái PENDING/ACTIVE/SUSPENDED/BANNED/LEFT |
| WorkspaceRole | Role hệ thống hoặc role tùy chỉnh trong một Workspace |
| WorkspaceRolePermission | Permission được cấp cho role |
| WorkspaceMemberRole | Quan hệ giữa thành viên và role |
| WorkspaceInviteLink | Hash token, thời hạn, giới hạn lượt dùng, trạng thái thu hồi |
| WorkspaceBan | Tài khoản bị ban, người thực hiện, lý do và thời hạn |
| WorkspaceMediaAsset / WorkspaceSticker | Media nhận diện và sticker do Workspace sở hữu |
| WorkspaceTask | Công việc, lịch, trạng thái và độ ưu tiên |
| WorkspaceTaskAssignee | Giao việc cho USER, ROLE hoặc ALL_MEMBERS |
| WorkspaceTaskChecklistItem / WorkspaceTaskNote | Checklist và ghi chú task |
| WorkspaceTaskRelation | Quan hệ RELATED hoặc DEPENDS_ON |
| WorkspacePoll / WorkspacePollOption / WorkspacePollVote | Câu hỏi, lựa chọn và biểu quyết |
| WorkspaceReminder | Lịch nhắc và đối tượng nhận |
| WorkspaceAuditEvent | Dấu vết thao tác quản trị |

Các bảng Workspace có workspace_id làm phạm vi dữ liệu. Những quan hệ đa bảng sử dụng khóa ngoại và unique constraint để hạn chế tham chiếu chéo Workspace.

## Permission model

Permission được lưu thành các giá trị ổn định trong workspace_role_permissions. WorkspaceAuthorizationService là điểm kiểm tra quyền dùng chung. Owner được xác định bằng workspaces.owner_id; các thành viên khác phải có membership ACTIVE và role chứa permission tương ứng.

Người quản trị không thể cấp permission vượt quá tập quyền mà họ đang có. Role hệ thống Owner, Admin và Member không được sửa hoặc xóa qua API role tùy chỉnh. Thành viên cần giữ ít nhất một role; khi xóa role tùy chỉnh cuối cùng, hệ thống gán role Member làm nền.

Các endpoint quản trị không dựa vào trạng thái hiển thị của client. Backend kiểm tra quyền tại mỗi thao tác. Chat Workspace yêu cầu VIEW_WORKSPACE để đọc và SEND_MESSAGES để gửi. MANAGE_MESSAGES cho phép role tùy chỉnh kiểm duyệt nội dung do thành viên khác tạo.

## Membership và hội thoại

Khi tạo Workspace, Backend tạo hội thoại WORKSPACE và gắn Owner làm participant quản trị. Khi membership chuyển sang ACTIVE, participant được thêm hoặc kích hoạt lại. Khi thành viên rời, bị xóa hoặc bị ban, participant bị đánh dấu rời hội thoại. Membership PENDING không có quyền truy cập hội thoại.

Workspace có thể mời trực tiếp hoặc dùng link tham gia. Invite link dùng token ngẫu nhiên; chỉ hash SHA-256 được lưu trong database. Hệ thống khóa hàng invite khi đổi token lấy membership, kiểm tra thời hạn, thu hồi và số lượt sử dụng. Membership đã ACTIVE hoặc PENDING khi đổi link không tạo thêm lượt sử dụng.

## Task và dependency

Task có trạng thái OPEN, IN_PROGRESS, BLOCKED, COMPLETED hoặc CANCELLED; độ ưu tiên LOW, NORMAL, HIGH hoặc URGENT. Lịch task dùng starts_at, due_at và work_minutes. Task có thể giao cho thành viên, role hoặc toàn bộ thành viên ACTIVE.

Checklist, note và relation thuộc task. DEPENDS_ON là đồ thị có hướng; trước khi thêm cạnh, Backend truy vấn đường đi hiện có để từ chối cạnh tạo chu trình. Các thao tác thay đổi task yêu cầu người tạo hoặc permission MANAGE_TASKS.

## Poll và reminder

Poll yêu cầu ít nhất hai lựa chọn khác nhau, hỗ trợ single-choice/multiple-choice, ẩn danh và thời điểm đóng. Mỗi phiếu được khóa theo poll, option và voter. Poll đã đóng hoặc đến thời điểm đóng không nhận phiếu mới.

Reminder được lưu ở trạng thái PENDING. Dispatcher chạy theo chu kỳ cấu hình, lấy các hàng đến hạn bằng FOR UPDATE SKIP LOCKED, chuyển trạng thái và tạo notification trong cùng giao dịch. Cách xử lý này tránh nhiều Backend instance cùng claim một reminder.

## Mention

Chat Workspace hỗ trợ @user:<userId>, @role:<roleId>, @all và @everyone. Mention role yêu cầu MENTION_ROLES; mention toàn bộ yêu cầu MENTION_EVERYONE. Người nhận được phân giải từ membership ACTIVE và role assignment hiện tại. MessageRecipientNotificationService dùng tập người nhận này để tạo notification WORKSPACE_MENTION.

## Media

WorkspaceMediaController nhận multipart upload cho AVATAR, COVER, CHAT_WALLPAPER và STICKER. Phiên bản hiện tại giới hạn 8 MiB và chấp nhận PNG, JPEG, GIF. Tên lưu trữ do Backend tạo, đường dẫn được chuẩn hóa và chỉ thành viên ACTIVE có thể tải media. Môi trường production cần mount vùng lưu trữ dùng chung hoặc thay thế bằng object storage để mọi Backend instance đọc được cùng tài nguyên.

## Audit và vận hành

Các thao tác quản trị quan trọng được ghi vào workspace_audit_events. Quyền VIEW_AUDIT_LOG điều khiển truy cập. Reminder dispatcher có chu kỳ mặc định 30 giây và có thể điều chỉnh qua app.workspace.reminder-dispatch-delay-ms.

## Trạng thái nền tảng

Backend cung cấp REST API và logic nghiệp vụ Workspace. Android Native và Flutter chưa được tích hợp màn hình, ViewModel, state management hoặc luồng upload/mention/task/poll/reminder trong phạm vi thay đổi này. Việc hoàn tất bounded context Backend không đồng nghĩa hoàn tất trải nghiệm Workspace trên hai ứng dụng.
