# Quy tắc nghiệp vụ

## Tài khoản và danh tính

Mỗi tài khoản đại diện cho một người dùng trong hệ thống. Thông tin định danh được sử dụng để xác thực và liên kết các hoạt động như kết bạn, tham gia hội thoại, gửi tin nhắn và nhận thông báo. Các thao tác cần quyền người dùng phải gắn với danh tính đã được hệ thống xác thực.

Việc đăng ký, xác minh email, đăng nhập, làm mới phiên và khôi phục mật khẩu tạo thành một quy trình liên tục. Kết quả của từng bước cần được thể hiện rõ để người dùng biết họ có thể tiếp tục thao tác nào.

## Quan hệ xã hội

Lời mời kết bạn thể hiện mong muốn thiết lập quan hệ giữa hai tài khoản. Người nhận có thể chấp nhận hoặc từ chối lời mời đang chờ xử lý. Người gửi có thể hủy lời mời của mình khi quan hệ chưa được xác lập. Một tài khoản có thể quản lý người khác thông qua thao tác chặn hoặc tắt tiếng. Quan hệ chặn có hướng từ tài khoản thực hiện đến tài khoản đích. Khi một trong hai tài khoản chặn tài khoản còn lại, hai bên không thể tạo lời mời kết bạn mới hoặc chấp nhận lời mời đang chờ giữa họ. Gỡ chặn chỉ xóa quan hệ do tài khoản hiện tại tạo; thao tác chặn không xóa quan hệ bạn bè hoặc hội thoại đã tồn tại. Tắt tiếng có thể có thời hạn hoặc kéo dài đến khi tài khoản thực hiện bỏ tắt tiếng. Khi người nhận đã tắt tiếng người gửi, hệ thống vẫn lưu trạng thái gửi tin nhắn nhưng không tạo thông báo tin nhắn cho người nhận đó.

## Hội thoại và thành viên

Cuộc trò chuyện trực tiếp gắn với hai người tham gia. Cuộc trò chuyện nhóm có thể chứa nhiều thành viên và có thông tin nhận diện của nhóm. Thành viên chỉ được đọc và gửi nội dung trong những hội thoại mà tài khoản của họ đang có quyền tham gia.

Vai trò trong hội thoại quyết định phạm vi quản lý nhóm và nội dung. Người gửi có quyền chỉnh sửa hoặc xóa tin nhắn của mình theo chính sách hiện hành. Người quản trị có thể thực hiện những thao tác quản lý nội dung và thành viên được giao cho vai trò đó.

## Tin nhắn và tệp đính kèm

Tin nhắn được lưu trong phạm vi một cuộc trò chuyện và gắn với người gửi. Mỗi thao tác tạo, chỉnh sửa hoặc xóa tin nhắn cần giữ đúng quan hệ giữa tin nhắn, cuộc trò chuyện và tài khoản thực hiện. Tệp đính kèm cần được xác nhận quyền sở hữu và trạng thái trước khi gắn vào tin nhắn.

Trạng thái gửi, đã nhận và đã đọc phản ánh tiến trình xử lý tin nhắn theo từng người nhận. Dữ liệu trạng thái cần gắn đúng người nhận và tin nhắn tương ứng để thông tin hiển thị có ý nghĩa.

## Thông báo và hiện diện

Thông báo giúp người dùng nhận biết hoạt động có liên quan đến tài khoản của họ. Trạng thái hiện diện phản ánh thông tin kết nối được hệ thống ghi nhận tại thời điểm xử lý. Các chức năng này bổ trợ cho quy trình giao tiếp và cần sử dụng cùng danh tính, quyền truy cập và phạm vi hội thoại tương ứng.

Các quy tắc trong tài liệu này được mô tả ở mức nghiệp vụ. Cách hệ thống kiểm tra quyền, lưu trữ dữ liệu và trao đổi sự kiện được trình bày trong nhóm [tài liệu kỹ thuật](../technical/README.md).

## Workspace và membership

Workspace có một Owner duy nhất được ghi nhận trong thuộc tính owner. Owner không thể bị xóa khỏi Workspace hoặc bị ban bằng các thao tác quản trị thành viên thông thường. Một Workspace liên kết với một hội thoại loại WORKSPACE; quyền tham gia hội thoại được đồng bộ với membership đang hoạt động.

Membership có các trạng thái PENDING, ACTIVE, SUSPENDED, BANNED và LEFT. Workspace có thể yêu cầu phê duyệt thành viên. Chỉ thành viên ACTIVE được truy cập nội dung Workspace và chat. Người có permission phù hợp có thể mời tài khoản, phê duyệt thành viên đang chờ, xóa thành viên hoặc ban thành viên. Ban có thể không thời hạn hoặc có thời hạn; tài khoản đang bị ban không thể tham gia Workspace.

Liên kết tham gia dùng token ngẫu nhiên. Backend chỉ lưu hash của token, kiểm tra trạng thái thu hồi, thời hạn và số lượt sử dụng trước khi chấp nhận. Liên kết có thể yêu cầu phê duyệt và giới hạn số lần sử dụng.

## Role và permission

Role thuộc về đúng một Workspace và có tập permission. Workspace tạo sẵn Owner, Admin và Member. Role hệ thống được bảo vệ khỏi thao tác sửa/xóa tùy ý. Người quản trị chỉ có thể cấp cho role những permission mà chính họ đang sở hữu; việc gán role chỉ áp dụng cho thành viên ACTIVE. Owner có toàn quyền trong phạm vi Workspace.

## Tùy chọn và tài nguyên Workspace

Tên, mô tả, ảnh đại diện, ảnh bìa, nguyên tắc, thông tin liên hệ, chính sách phê duyệt và hình nền chat thuộc cấu hình Workspace. Ảnh Workspace chỉ được truy cập bởi thành viên ACTIVE. Sticker riêng là tài nguyên có metadata và tệp ảnh thuộc Workspace; chỉ người có permission quản lý sticker mới được tải lên hoặc xóa.

## Task và quan hệ công việc

Task thuộc một Workspace. Người tạo hoặc người có permission quản lý task có thể cập nhật task. Đối tượng được giao có thể là một người dùng ACTIVE, một role trong Workspace hoặc toàn bộ thành viên. Task có trạng thái, độ ưu tiên, thời điểm bắt đầu, hạn hoàn thành và thời lượng làm việc. Checklist và ghi chú gắn với task. Quan hệ task hỗ trợ RELATED và DEPENDS_ON; quan hệ phụ thuộc không được tạo chu trình.

## Poll, reminder và mention

Poll thuộc một Workspace và có ít nhất hai lựa chọn phân biệt. Poll có thể cho phép chọn nhiều phương án hoặc chỉ một phương án, có thể ẩn danh và có thời điểm đóng. Chỉ thành viên ACTIVE có permission biểu quyết mới được gửi phiếu.

Reminder có thời điểm gửi trong tương lai và có thể hướng đến một thành viên, một role hoặc toàn bộ thành viên. Bộ xử lý reminder dùng khóa hàng SKIP LOCKED để tránh nhiều Backend instance cùng phát một reminder. Việc tạo notification và chuyển trạng thái reminder được thực hiện trong cùng giao dịch.

Mention hỗ trợ @user:<userId>, @role:<roleId>, @all và @everyone. Mention role yêu cầu permission MENTION_ROLES; mention toàn bộ thành viên yêu cầu MENTION_EVERYONE. Backend xác thực người nhận phải là thành viên ACTIVE và chỉ phát thông báo cho những thành viên có quyền tham gia Workspace.

## Audit

Các thao tác quản trị quan trọng như tạo Workspace, cập nhật cấu hình, mời/phê duyệt/xóa/ban thành viên, tạo hoặc gán role, tạo task, poll và reminder được ghi vào audit events của Workspace. Việc đọc audit log yêu cầu permission VIEW_AUDIT_LOG.
