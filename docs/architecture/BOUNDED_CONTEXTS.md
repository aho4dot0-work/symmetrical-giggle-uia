# Các miền nghiệp vụ

Backend được chia thành những miền nghiệp vụ để mỗi nhóm chức năng có trách nhiệm và ngôn ngữ được xác định rõ. Các miền cùng chạy trong một ứng dụng Spring Boot và phối hợp thông qua những hợp đồng nội bộ.

## Miền Danh tính

Miền Danh tính quản lý tài khoản, thông tin người dùng và quá trình xác thực. Quy trình bao gồm đăng ký, đăng nhập, cấp và làm mới JWT, xác minh email, khôi phục mật khẩu, cập nhật hồ sơ và quản lý phiên đăng nhập.

Mô hình nghiệp vụ chính gồm người dùng, phiên đăng nhập và thông tin xác minh. Dữ liệu tài khoản được dùng để xác định chủ thể thực hiện các hoạt động trong những miền khác. Mật khẩu được lưu dưới dạng giá trị băm; token và thông tin phiên cần được quản lý theo chính sách bảo mật của Backend.

## Miền Quan hệ xã hội

Miền Quan hệ xã hội hỗ trợ tìm kiếm người dùng và quản lý mối quan hệ giữa các tài khoản. Người dùng có thể gửi, nhận, chấp nhận, từ chối hoặc hủy lời mời kết bạn. Khi quan hệ được thiết lập, hệ thống lưu thông tin bạn bè để các chức năng khác có thể xác định mối liên hệ giữa hai tài khoản.

Các thao tác chặn và tắt tiếng giúp người dùng quản lý tương tác. Những quy tắc này cần được xét khi tìm kiếm, hiển thị thông tin hoặc thực hiện thao tác giao tiếp theo chính sách sản phẩm.

## Miền Giao tiếp

Miền Giao tiếp quản lý hội thoại trực tiếp, hội thoại nhóm, thành viên, tin nhắn, tệp đính kèm, trạng thái gửi, cảm xúc và hiện diện. Mỗi tin nhắn thuộc về một hội thoại và gắn với tài khoản gửi. Quyền đọc, gửi, chỉnh sửa hoặc xóa được kiểm tra dựa trên thành viên và vai trò trong hội thoại.

Các chức năng tin nhắn sử dụng dịch vụ ứng dụng để điều phối tạo, cập nhật, xóa và đồng bộ dữ liệu. Trạng thái gửi được quản lý theo từng người nhận để hệ thống có thể phản ánh quá trình chuyển tin.

## Miền Tương tác

Miền Tương tác tập trung chức năng thông báo. Thông báo được tạo từ những hoạt động có ý nghĩa đối với người nhận, chẳng hạn lời mời kết bạn hoặc tin nhắn mới. Miền này kết nối với các quy trình tài khoản, quan hệ xã hội và giao tiếp thông qua hợp đồng ứng dụng phù hợp.

## Quan hệ giữa các miền

Danh tính cung cấp chủ thể đã xác thực cho mọi hoạt động cần kiểm tra quyền. Quan hệ xã hội cung cấp thông tin kết nối giữa người dùng. Giao tiếp sử dụng danh tính và trạng thái quan hệ để xác định phạm vi hội thoại. Tương tác tiếp nhận sự kiện từ những quy trình này để tạo thông báo.

Khi một miền cần thông tin từ miền khác, việc trao đổi nên đi qua dịch vụ hoặc hợp đồng có phạm vi rõ ràng. Cách tổ chức này giúp mỗi miền duy trì phạm vi trách nhiệm đã được xác định và hạn chế phụ thuộc trực tiếp vào chi tiết lưu trữ của miền khác.

## Tổ chức mã nguồn

Mã nguồn Backend được chia theo miền và lớp trách nhiệm. Các nhóm package chính nằm dưới `identity/`, `social/`, `communication/` và `engagement/`. Trong từng miền, các thư mục application, domain, infrastructure và presentation thể hiện vai trò của thành phần. Cấu trúc thực tế được đối chiếu trong [Tổng quan kiến trúc](OVERVIEW.md) và [Danh mục trạng thái hệ thống](../status/README.md).


## Miền Không gian cộng tác (Workspace)

Miền Workspace quản lý không gian làm việc có vòng đời độc lập với hội thoại nhóm. Một Workspace sở hữu một hội thoại Workspace để trao đổi nội dung, đồng thời quản lý danh sách thành viên, trạng thái tham gia, lời mời, liên kết tham gia, lệnh cấm và yêu cầu kiểm duyệt. Việc thêm hoặc loại thành viên được đồng bộ với danh sách người tham gia hội thoại Workspace.

Phân quyền Workspace dựa trên Role và Permission. Mỗi Workspace có các role hệ thống Owner, Admin và Member; quản trị viên có quyền phù hợp có thể tạo role tùy chỉnh, gán permission và cấp role cho thành viên. Quyền được kiểm tra ở Backend cho từng thao tác quản trị, quản lý nội dung, sticker, task, poll, reminder và mention. Một role không thể cấp những permission mà người thao tác không sở hữu.

Workspace sở hữu các tùy chọn tên, mô tả, ảnh đại diện, ảnh bìa, bộ nguyên tắc, thông tin liên hệ, chính sách phê duyệt thành viên và hình nền chat. Tệp ảnh được lưu trong vùng lưu trữ Workspace và chỉ thành viên đang hoạt động mới có thể đọc.

Miền này cũng quản lý task, người/role/nhóm được giao, thời gian bắt đầu, hạn hoàn thành, thời lượng làm việc, checklist, ghi chú và quan hệ task. Quan hệ phụ thuộc được kiểm tra để ngăn chu trình. Poll lưu các lựa chọn và phiếu bầu; reminder được lưu trước và phát thông báo theo người dùng, role hoặc toàn bộ thành viên. Mention trong chat hỗ trợ thành viên, role và toàn bộ Workspace, với permission tương ứng.

Dữ liệu chính gồm Workspace, WorkspaceMember, WorkspaceRole, WorkspacePermission, InviteLink, Ban, MediaAsset, Sticker, Task, TaskAssignee, ChecklistItem, TaskNote, TaskRelation, Poll, PollOption, PollVote, Reminder và AuditEvent. Các bảng có khóa ngoại và ràng buộc để giữ quan hệ trong cùng Workspace.

## Quan hệ Workspace với các miền khác

Workspace sử dụng Danh tính để xác định chủ tài khoản, người mời và thành viên. Workspace điều phối miền Giao tiếp để tạo hội thoại loại WORKSPACE và đồng bộ trạng thái tham gia. Miền Tương tác nhận các thông báo về lời mời, phê duyệt, giao task, mention và reminder. Các thao tác Workspace được lưu trong audit events để truy vết quản trị.

## Tổ chức mã nguồn Workspace

Mã nguồn Workspace nằm dưới collaboration/workspace/, được chia thành domain, application và presentation. Phần đồng bộ thành viên hội thoại nằm trong communication/conversation/application/service/WorkspaceConversationService.java. Migration của miền này được quản lý bằng Flyway. Hợp đồng REST được mô tả trong API Workspace (../api/WORKSPACE_API.md).
