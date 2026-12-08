# Hiện trạng triển khai

**Ngày rà soát:** 2026-12-08  
**Nhánh được rà soát:** `main`  
**Phạm vi:** Backend, Android, giao tiếp thời gian thực và kết quả CI đã quan sát

## Revision đã kiểm chứng

Backend CI đã hoàn thành thành công trên revision `986c3eba80908dd0a39e772bd9a2bdcb931351cf`. Workflow đã chạy tác vụ kiểm thử Backend trên Java 21 và kết thúc với trạng thái SUCCESS. Có thể xem kết quả tại [Backend CI – Run 48056663765](https://github.com/rango-udi/symmetrical-giggle/actions/runs/48056663765).

Android CI gần nhất được xác nhận thành công trong phạm vi rà soát trước đó là [Run 48040579815](https://github.com/rango-udi/symmetrical-giggle/actions/runs/48040579815), trên revision `8214ef6aa2001d7a44e721c98c23131bac260470`. Workflow đã chạy `testDebugUnitTest assembleDebug`, bao gồm kiểm thử JVM và tạo debug APK.

Hai kết quả trên thuộc các revision khác nhau. Backend CI SUCCESS xác nhận revision `986c3eba`; Android CI SUCCESS xác nhận revision `8214ef6`. Cần chạy Android CI lại trên revision mới nhất khi có thay đổi ảnh hưởng đến Android hoặc khi cần xác nhận trạng thái tích hợp của toàn repository.

## Backend

Backend được tổ chức thành ứng dụng Spring Boot theo kiến trúc nguyên khối mô-đun. Các miền chính gồm danh tính, quan hệ xã hội, giao tiếp và tương tác. Các lớp ứng dụng, miền nghiệp vụ, trình bày và hạ tầng đang được chuẩn hóa theo trách nhiệm riêng.

### Tệp đính kèm

Quy trình tải tệp tạo bản ghi chờ gắn với chủ sở hữu. Khi gửi tin nhắn, Backend kiểm tra mã tệp, quyền sở hữu và thời hạn, sau đó sử dụng metadata đã lưu ở máy chủ để gắn tệp vào tin nhắn. Công việc dọn dữ liệu tạm giữ lại những tệp còn hạn và những tệp đã được tin nhắn sử dụng.

### Thông báo người nhận

`MessageApplicationService` giao việc tạo thông báo cho `MessageRecipientNotificationService`. Thành phần này tạo trạng thái gửi theo từng người nhận và lựa chọn loại thông báo phù hợp với tin nhắn thường, tin trả lời hoặc nội dung nhắc đến người dùng. Tác vụ được thực hiện trong giao dịch tạo tin nhắn để dữ liệu thông báo và tin nhắn giữ được tính nhất quán.

### Trạng thái gửi và đọc

`MessageDeliveryService` quản lý trạng thái đã nhận và đã đọc theo từng người nhận. Dịch vụ kiểm tra người nhận có phải thành viên phù hợp của hội thoại và tin nhắn thuộc đúng hội thoại trước khi cập nhật dữ liệu. `MessageApplicationService` tập trung vào quy trình tin nhắn thay vì trực tiếp quản lý repository trạng thái gửi.

### Quyền chỉnh sửa và xóa tin nhắn

`MessageAuthorizationService` tập trung chính sách quyền chỉnh sửa và xóa. Người gửi được thao tác trên tin nhắn của mình theo điều kiện nghiệp vụ. Người quản trị hội thoại có thể thực hiện thao tác quản lý trong phạm vi vai trò được cấp. Dịch vụ cũng kiểm tra mã hội thoại trên đường dẫn có khớp với hội thoại của tin nhắn hay không.

### WebSocket Backend

Backend cung cấp endpoint có xác thực `/ws/conversations`. Phiên kết nối sử dụng Principal do Spring Security xác thực. Lệnh `SUBSCRIBE` chỉ được chấp nhận sau khi kiểm tra thành viên đang hoạt động. Lệnh JSON sai định dạng, dữ liệu JSON không phải object và phiên thiếu Principal được xử lý bằng phản hồi lỗi chung.

Sự kiện tạo, chỉnh sửa và xóa tin nhắn được tạo trong luồng nghiệp vụ. `ConversationWebSocketHandler` nhận sự kiện sau khi giao dịch commit, kiểm tra lại quyền thành viên trước khi gửi và loại phiên khỏi danh sách khi người dùng mất quyền. Các kiểm thử mới bao phủ JSON sai định dạng, JSON null, Principal bị thiếu và trường hợp thành viên bị thu hồi quyền khi đang đăng ký.

Bộ quản lý phiên hiện sử dụng cấu trúc dữ liệu trong bộ nhớ của tiến trình. Cách triển khai này phục vụ một bản sao Backend. Việc chạy nhiều bản sao cần cơ chế phân phối sự kiện chung và phương án phục hồi đáng tin cậy hơn.

## Android

Android sử dụng OkHttp WebSocket để nhận sự kiện tin nhắn. Ứng dụng kiểm tra phiên bản sự kiện và mã hội thoại, kết nối lại với khoảng chờ tăng dần, sau đó tải lịch sử gần nhất qua REST để đối chiếu dữ liệu. Cơ chế gọi API đồng bộ tin nhắn theo chu kỳ ba giây đã được loại bỏ.

Android CI đã xác nhận kiểm thử JVM và tạo debug APK trên revision được nêu ở đầu tài liệu. Các kiểm thử instrumentation trên thiết bị, ký bản phát hành và xác thực trực tiếp với dịch vụ bên ngoài thuộc phạm vi kiểm tra riêng.

## Công việc còn lại

Các kiểm thử cần tiếp tục mở rộng gồm JWT handshake với token hợp lệ, hết hạn và sai định dạng; hành vi phát sự kiện khi giao dịch rollback; phân phối sự kiện trong nhiều phiên; kết nối lại sau thời gian ngoại tuyến; xử lý sự kiện trùng lặp; và vòng đời kết nối theo màn hình Android.

JavaDoc cho mọi class, field, constructor và method trong Backend cùng Android vẫn là mục tiêu chuẩn hóa đang thực hiện. Cần lập số liệu theo khai báo mã nguồn và kiểm tra chất lượng nội dung trước khi xác nhận hoàn thành.

Tài liệu API cần tiếp tục được đối chiếu với controller, DTO, cấu hình bảo mật và kiểm thử. Các báo cáo cũ trong `docs/reports/` phản ánh thời điểm đánh giá riêng; trạng thái hiện tại cần căn cứ vào mã nguồn và CI được dẫn trong tài liệu này.
