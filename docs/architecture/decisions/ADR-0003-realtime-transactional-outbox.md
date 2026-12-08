# ADR-0003: Transactional outbox và RabbitMQ fan-out cho sự kiện thời gian thực

**Trạng thái:** Đã chấp thuận; triển khai mã nguồn ban đầu đã được thêm, cần kiểm thử tích hợp trước khi bật ở môi trường phát hành  
**Ngày:** 2026-12-08

## Bối cảnh

WebSocket session được quản lý trong bộ nhớ của từng Backend instance. Spring Application Event chỉ phân phối trong một tiến trình, vì vậy không thể chuyển sự kiện đến các thiết bị đang kết nối với instance khác. Việc phát sự kiện trực tiếp sau commit cũng có khoảng mất dữ liệu nếu tiến trình dừng giữa lúc transaction commit và lúc gửi thông điệp.

## Quyết định

Dùng transactional outbox trong PostgreSQL làm nguồn sự kiện bền vững. Thao tác tạo, chỉnh sửa hoặc xóa tin nhắn ghi một envelope sự kiện phiên bản 1 vào bảng `realtime_outbox_events` trong cùng transaction với thay đổi nghiệp vụ.

Một dispatcher định kỳ lấy batch bằng `FOR UPDATE SKIP LOCKED`, gửi đến RabbitMQ fan-out exchange `chat.realtime.events`, đợi publisher confirm rồi mới đánh dấu outbox record đã phát hành. Khi gửi thất bại, record được giữ lại và retry theo backoff có giới hạn.

Mỗi Backend instance khai báo một exclusive auto-delete queue riêng và bind vào fan-out exchange. Mỗi instance nhận được sự kiện để phân phối cho các WebSocket session cục bộ đã đăng ký và còn quyền truy cập.

## Phương án đã cân nhắc

Spring Application Event không đáp ứng phân phối liên tiến trình. Shared work queue không phù hợp vì RabbitMQ chỉ giao mỗi thông điệp cho một consumer trong nhóm, trong khi mọi instance có thể đang giữ các WebSocket session cần nhận cùng sự kiện. Kafka cũng có thể hỗ trợ fan-out bằng consumer group riêng từng instance, nhưng RabbitMQ đã có trong stack và phù hợp với luồng sự kiện này.

## Hệ quả và bảo đảm giao nhận

- Thay đổi tin nhắn và outbox record cùng commit hoặc cùng rollback.
- Dispatcher có thể chạy trên nhiều instance; row lock với `SKIP LOCKED` tránh hai dispatcher cùng claim một record tại cùng thời điểm.
- Publisher confirm giảm nguy cơ đánh dấu đã phát hành trước khi broker nhận thông điệp.
- Giao nhận là at-least-once. Tiến trình có thể phát lại sự kiện nếu dừng sau broker confirm nhưng trước khi transaction đánh dấu record đã phát hành commit.
- Consumer và Android client phải loại trùng bằng `eventId` hoặc message ID. Không tuyên bố exactly-once.
- Queue riêng của instance là tạm thời. Instance offline không nhận lại các thông điệp đã fan-out trong thời gian vắng mặt; REST vẫn là nguồn dữ liệu chuẩn để đồng bộ lại.
- Bản ghi đã phát hành được giữ bảy ngày. Bản ghi pending hoặc lỗi không bị dọn tự động.
- Khi `APP_REALTIME_BROKER_ENABLED=false`, dispatcher và listener không được khởi tạo. Giá trị mặc định này giúp các bộ kiểm thử không phụ thuộc broker; môi trường cần realtime liên tiến trình phải bật cờ và cấu hình RabbitMQ.

## Kiểm chứng bắt buộc trước phát hành

1. Kiểm thử migration V34 trên PostgreSQL.
2. Kiểm thử transaction rollback không để lại outbox record.
3. Kiểm thử broker outage, publisher nack/timeout và retry.
4. Kiểm thử hai Backend instance cùng nhận một event nhưng không nhận trùng từ dispatcher.
5. Kiểm thử client deduplication và REST reconciliation sau reconnect.
6. Kiểm thử thu hồi membership và xác thực JWT trên mọi instance.
7. Kiểm thử retention chỉ xóa record đã publish quá hạn.

Việc thêm schema, dispatcher, topology và publisher vào mã nguồn không tự động xác nhận các kiểm thử tích hợp trên đã hoàn thành. Trạng thái kiểm chứng phải được cập nhật theo kết quả CI và môi trường triển khai thực tế.
