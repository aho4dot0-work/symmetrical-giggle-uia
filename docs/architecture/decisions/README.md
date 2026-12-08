# Hồ sơ quyết định kiến trúc

Hồ sơ quyết định kiến trúc ghi lại những lựa chọn ảnh hưởng đến ranh giới hệ thống, hợp đồng giao tiếp, quan hệ phụ thuộc và cách vận hành lâu dài. Mỗi hồ sơ tập trung vào một quyết định để người đọc hiểu bối cảnh, lý do lựa chọn và những hệ quả đi kèm.

## Cách hiểu trạng thái

“Đề xuất” là nội dung đang được xem xét. “Đã chấp thuận” nghĩa là hướng thiết kế đã được thống nhất; phần triển khai có thể vẫn đang thực hiện. “Đã thay thế” nghĩa là một quyết định mới đã thay cho quyết định trước đó. Trạng thái quyết định cần được đọc cùng [hồ sơ cập nhật theo thời gian](../../records/updates/README.md).

## Danh mục quyết định

| Mã | Nội dung | Trạng thái |
|---|---|---|
| [ADR-0001](ADR-0001-modular-monolith.md) | Duy trì Backend theo kiến trúc nguyên khối mô-đun | Đã chấp thuận |
| [ADR-0002](ADR-0002-realtime-messaging.md) | Sử dụng WebSocket có xác thực để phân phối sự kiện thời gian thực | Đã chấp thuận; triển khai đang tiếp tục hoàn thiện |
| [ADR-0003](ADR-0003-realtime-transactional-outbox.md) | Dùng transactional outbox và RabbitMQ fan-out cho phân phối sự kiện liên tiến trình | Đã chấp thuận; kiểm thử tự động cơ bản đã đạt, kiểm chứng production còn chờ |

## Cấu trúc hồ sơ mới

Một hồ sơ mới cần có tên quyết định và trạng thái, bối cảnh dẫn đến nhu cầu lựa chọn, nội dung quyết định, các phương án đã cân nhắc, hệ quả, hướng triển khai, cách kiểm chứng và liên kết đến những hồ sơ liên quan. Mã hồ sơ được tăng tuần tự theo danh mục hiện tại.

Khi một quyết định đã được chấp thuận thay đổi, hãy tạo hồ sơ mới để ghi lại hướng thay thế và liên kết đến hồ sơ cũ. Cách làm này giữ được lịch sử lý do và giúp người đọc theo dõi quá trình phát triển kiến trúc.
