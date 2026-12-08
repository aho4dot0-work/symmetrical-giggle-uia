# ADR-0003: Transactional outbox và RabbitMQ fan-out cho sự kiện thời gian thực

**Trạng thái:** Đã chấp thuận; triển khai và kiểm thử tự động cơ bản đã tích hợp, kiểm chứng vận hành production còn chờ  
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
- Khi `APP_REALTIME_BROKER_ENABLED=false`, dispatcher và listener không được khởi tạo. Giá trị mặc định của ứng dụng là `true`; test profile đặt `false` để không phụ thuộc broker. Môi trường triển khai cần RabbitMQ hoạt động và cấu hình các biến kết nối tương ứng.

## Trạng thái kiểm chứng

Đã được kiểm chứng tự động trong Backend CI:
- Migration V34 và persistence outbox trên PostgreSQL qua E2E test.
- Sự kiện tạo tin nhắn được ghi vào outbox; chỉnh sửa và xóa cũng tạo event tương ứng.
- Gửi lại yêu cầu tạo tin nhắn idempotent không tạo thêm outbox event.
- RabbitMQ fan-out chuyển một thông điệp đến hai queue độc lập đại diện cho hai Backend instance.

Các kiểm chứng vẫn cần thực hiện trước khi bật trong môi trường production:
1. Transaction rollback không để lại outbox record.
2. Broker outage, publisher nack/timeout và retry.
3. Hai Backend process thực tế cùng nhận một event, không bỏ lỡ session cục bộ.
4. Client deduplication và REST reconciliation sau reconnect.
5. Thu hồi membership và xác thực JWT trên mọi instance.
6. Retention chỉ xóa record đã publish quá hạn.
7. Giám sát backlog và xử lý bản ghi lỗi kéo dài.

Backend CI thành công trên PR revision `1ee866278e90ba59fd632a0aa90b163ccf43efe3` tại [Run 48078614773](https://github.com/rango-udi/symmetrical-giggle/actions/runs/48078614773), trên merge commit `746fcf806f5e894db569d536b0a0591e95ea0447` tại [Run 48079120233](https://github.com/rango-udi/symmetrical-giggle/actions/runs/48079120233), và trên revision cuối cùng có batch publisher confirms `fd5ad7d0e66d54fa5103f1caa9b4d794d4ad954c` tại [Run 48080480864](https://github.com/rango-udi/symmetrical-giggle/actions/runs/48080480864). Việc mã nguồn và kiểm thử tự động cơ bản đã hoàn tất không đồng nghĩa việc triển khai production nhiều instance đã được nghiệm thu.
