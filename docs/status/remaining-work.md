# Các hạng mục cần hoàn thiện

**Ngày rà soát:** 2026-12-08

## Kiểm thử nhắn tin thời gian thực

Cần mở rộng kiểm thử JWT handshake với token hợp lệ, token hết hạn và token sai định dạng. Các tình huống giao dịch rollback, phân phối sự kiện trong nhiều phiên, kết nối lại sau thời gian ngoại tuyến, xử lý sự kiện trùng lặp và vòng đời kết nối theo màn hình Android cũng cần được kiểm chứng.

## Khả năng mở rộng Backend

Bộ quản lý phiên WebSocket hiện lưu trong bộ nhớ của một tiến trình. Trước khi triển khai nhiều bản sao Backend, cần thiết kế cơ chế phân phối sự kiện dùng chung và phương án phục hồi phù hợp. Có thể đánh giá transactional outbox kết hợp message broker trong một quyết định kiến trúc riêng.

## JavaDoc

JavaDoc cho mọi class, field, constructor và method trong Backend cùng Android là hạng mục chuẩn hóa đang thực hiện. Cần thống kê theo khai báo mã nguồn, bổ sung nội dung còn thiếu và kiểm tra chất lượng mô tả trước khi xác nhận hoàn thành.

## Đối chiếu tài liệu API

Tài liệu API cần được kiểm tra với controller, DTO, cấu hình bảo mật và kiểm thử. Những đường dẫn, phương thức HTTP, trường dữ liệu và mã phản hồi cần có căn cứ từ triển khai hiện tại.

## Kiểm thử Android

Cần đánh giá thêm kiểm thử instrumentation trên thiết bị hoặc trình giả lập, vòng đời kết nối theo màn hình, phục hồi sau khi thiết bị ngoại tuyến và các tình huống phiên đăng nhập thay đổi. Việc ký bản phát hành và xác thực với dịch vụ bên ngoài cần được kiểm tra trong môi trường tương ứng.

## Cập nhật trạng thái

Khi một hạng mục hoàn thành, tài liệu này cần ghi lại kết quả, revision và liên kết kiểm chứng. Công việc mới phát sinh cần được mô tả bằng phạm vi và tiêu chí nghiệm thu cụ thể.
