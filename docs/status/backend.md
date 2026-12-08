# Hiện trạng Backend

**Ngày rà soát:** 2026-12-08

Backend được tổ chức thành ứng dụng Spring Boot theo kiến trúc nguyên khối mô-đun. Các miền chính gồm Danh tính, Quan hệ xã hội, Giao tiếp và Tương tác. Các lớp trình bày, ứng dụng, miền nghiệp vụ và hạ tầng được chuẩn hóa theo trách nhiệm riêng.

## Tệp đính kèm

Quy trình tải tệp tạo bản ghi chờ gắn với chủ sở hữu. Khi gửi tin nhắn, Backend kiểm tra mã tệp, quyền sở hữu và thời hạn, sau đó sử dụng metadata đã lưu ở máy chủ để gắn tệp vào tin nhắn. Công việc dọn dữ liệu tạm giữ lại những tệp còn hạn và những tệp đã được tin nhắn sử dụng.

## Thông báo người nhận

`MessageApplicationService` giao việc tạo thông báo cho `MessageRecipientNotificationService`. Thành phần này tạo trạng thái gửi theo từng người nhận và lựa chọn loại thông báo phù hợp với tin nhắn thường, tin trả lời hoặc nội dung nhắc đến người dùng. Tác vụ được thực hiện trong giao dịch tạo tin nhắn để dữ liệu thông báo và tin nhắn giữ được tính nhất quán.

## Trạng thái gửi và đọc

`MessageDeliveryService` quản lý trạng thái đã nhận và đã đọc theo từng người nhận. Dịch vụ kiểm tra người nhận có phải thành viên phù hợp của hội thoại và tin nhắn thuộc đúng hội thoại trước khi cập nhật dữ liệu. `MessageApplicationService` tập trung vào quy trình tin nhắn; việc quản lý trạng thái gửi được giao cho dịch vụ chuyên trách.

## Quyền chỉnh sửa và xóa tin nhắn

`MessageAuthorizationService` tập trung chính sách quyền chỉnh sửa và xóa. Người gửi được thao tác trên tin nhắn của mình theo điều kiện nghiệp vụ. Người quản trị hội thoại có thể thực hiện thao tác quản lý trong phạm vi vai trò được cấp. Dịch vụ cũng kiểm tra mã hội thoại trên đường dẫn có khớp với hội thoại của tin nhắn hay không.

## Kiểm chứng

Backend CI đã hoàn thành thành công trên revision `986c3eba80908dd0a39e772bd9a2bdcb931351cf`. Workflow chạy kiểm thử Backend trên Java 21 và kết thúc với trạng thái SUCCESS. Kết quả được lưu tại [Backend CI – Run 48056663765](https://github.com/rango-udi/symmetrical-giggle/actions/runs/48056663765).

Kết quả CI xác nhận revision được nêu trong báo cáo. Khi mã nguồn Backend thay đổi, cần kiểm tra workflow mới nhất để cập nhật trạng thái hiện hành.
