# ADR-0003: Transactional outbox và RabbitMQ fan-out cho sự kiện thời gian thực

**Trạng thái:** Đã chấp thuận; triển khai và kiểm thử cơ bản đã được tích hợp trong CI, kiểm chứng vận hành production còn chờ  
**Ngày:** 2026-12-08

## Bối cảnh

WebSocket session được quản lý trong bộ nhớ của từng Backend instance. Spring Application Event chỉ phân phối trong một tiến trình, vì vậy không thể chuyển sự kiện đến các thiết bị đang kết nối với instance khác. Việc phát sự kiện trực tiếp sau commit cũng có khoảng mất dữ liệu nếu tiến trình dừng giữa lúc transaction commit và lúc gửi thông điệp.

## Quyết định

Dùng transactional outbox trong PostgreSQL làm nguồn sự kiện bền vững. Thao tác tạo, chỉnh sửa hoặc xóa tin nhắn ghi một envelope sự kiện phiên bản 1 vào bảng `realtime_outbox_events` trong cùng transaction với thay đổi nghiệp vụ.

Một dispatcher định kỳ lấy batch bằng `FOR UPDATE SKIP LOCKED`, gửi đến RabbitMQ fan-out exchange `chat.realtime.events`, đợi publisher confirm rồi mới đánh dấu outbox record đã phát hành. Khi gửi thất bại, record được giữ lại và retry theo backoff có giới hạn.

Mỗi Backend instance khai báo một exclusive auto-delete queue độc lập cho từng instance và bind vào fan-out exchange. Tên queue được tạo từ định danh `APP_REALTIME_BROKER_INSTANCE_ID`, không trùng lặp giữa các instance đang chạy đồng thời và ổn định qua lần khởi động lại của cùng instance. Khi kết nối sở hữu kết thúc, RabbitMQ xóa queue; instance có thể khai báo lại queue với tên cũ để tiếp nhận sự kiện được phát lại từ DLQ. Mỗi instance nhận được sự kiện để phân phối cho các WebSocket session cục bộ đã đăng ký và còn quyền truy cập.

## Phương án đã cân nhắc

Spring Application Event không đáp ứng phân phối liên tiến trình. Shared work queue không phù hợp vì RabbitMQ chỉ giao mỗi thông điệp cho một consumer trong nhóm, trong khi mọi instance có thể đang giữ các WebSocket session cần nhận cùng sự kiện. Kafka cũng có thể hỗ trợ fan-out bằng consumer group riêng từng instance, nhưng RabbitMQ đã có trong stack và phù hợp với luồng sự kiện này.

## Hệ quả và bảo đảm giao nhận

- Thay đổi tin nhắn và outbox record cùng commit hoặc cùng rollback.
- Dispatcher có thể chạy trên nhiều instance; row lock với `SKIP LOCKED` tránh hai dispatcher cùng claim một record tại cùng thời điểm.
- Publisher confirm giảm nguy cơ đánh dấu đã phát hành trước khi broker nhận thông điệp.
- Giao nhận là at-least-once. Tiến trình có thể phát lại sự kiện nếu dừng sau broker confirm nhưng trước khi transaction đánh dấu record đã phát hành commit.
- Consumer và Android client phải loại trùng bằng `eventId` hoặc message ID. Không tuyên bố exactly-once.
- Queue của từng instance là exclusive và tự xóa khi kết nối sở hữu kết thúc. Định danh ổn định cho phép cùng instance khai báo lại queue với tên cũ để nhận sự kiện còn trong DLQ; sự kiện fan-out phát trong thời gian instance offline vẫn cần REST đồng bộ lại.
- Tác vụ dọn dẹp xóa bản ghi đã phát hành sau bảy ngày. Bản ghi pending hoặc lỗi được giữ lại.
- Khi `APP_REALTIME_BROKER_ENABLED=false`, dispatcher và listener không được khởi tạo. Cấu hình `application.yaml` đặt giá trị `true`; test profile đặt `false` để không phụ thuộc broker. Môi trường triển khai cần RabbitMQ hoạt động và cấu hình các biến kết nối tương ứng.

## Trạng thái kiểm chứng

### Đã kiểm chứng bằng kiểm thử

Backend CI và các kiểm thử tích hợp bao phủ migration V34, lưu outbox trên PostgreSQL, sự kiện tạo/chỉnh sửa/xóa, yêu cầu gửi tin nhắn idempotent và fan-out đến hai queue độc lập. `ApiEndToEndTests.realtimeOutboxEventRollsBackWithOwningTransaction` xác nhận outbox record cùng rollback với transaction sở hữu. `RealtimeOutboxDispatcherTest` xác nhận dispatcher chờ publisher confirm, ghi nhận lỗi broker, lên lịch retry theo backoff, xử lý publisher confirmation timeout và giới hạn thời gian chờ ở 300 giây.

`RealtimeBrokerFanoutIntegrationTest` sử dụng RabbitMQ Testcontainers và hai `AnnotationConfigApplicationContext` độc lập. Mỗi context có connection factory, định danh instance, queue và listener container riêng; kiểm thử xác nhận một sự kiện đến hai queue và được hai `ConversationWebSocketHandler` cục bộ tiếp nhận. Phép thử này xác nhận cấu hình của hai Backend application context độc lập. Để kiểm chứng ranh giới tiến trình, `RealtimeMultiInstanceEndToEndTests` bổ sung một kịch bản đầu cuối chạy hai Backend JVM, hai cổng HTTP và hai định danh broker riêng, cùng sử dụng một PostgreSQL và RabbitMQ. Kiểm thử `deadLetterDeliverySurvivesBrokerRestartAndReachesRecreatedInstanceQueue` dùng `rabbitmqctl stop_app` và `start_app` để khởi động lại RabbitMQ. Kiểm thử xác nhận bản tin persistent tiếp tục nằm trong durable DLQ, metadata `x-first-death-queue` giữ tên queue nguồn và queue được tạo lại với cùng định danh có thể tiếp nhận bản tin phát lại. Cùng bộ kiểm thử này mô phỏng kết nối đến endpoint broker không khả dụng, xác nhận outbox ghi nhận lần thất bại và giữ bản ghi; sau khi dùng kết nối đến RabbitMQ kiểm thử, dispatcher phát hành thành công sự kiện còn lại. `RealtimeDeadLetterOperationsIntegrationTest` tiếp tục xác nhận listener adapter, hàng đợi lỗi và thao tác phát lại có kiểm soát. `ApiEndToEndTests.realtimeOutboxRetentionDeletesExpiredPublishedRecordsOnly` chạy trên PostgreSQL Testcontainers, xác nhận bản ghi đã phát hành quá bảy ngày được xóa trong khi bản ghi mới hơn và bản ghi pending tiếp tục được giữ.

`ApiEndToEndTests.webSocketHandshakeRequiresValidAccessToken` kiểm tra HTTP upgrade thực tế: token hợp lệ được chấp nhận, yêu cầu thiếu token, token sai định dạng và token hết hạn bị từ chối. `ConversationWebSocketHandlerTest` xác nhận quyền thành viên được kiểm tra khi đăng ký và trước khi gửi. Android có kiểm thử ánh xạ envelope, từ chối schema không hỗ trợ, thay đổi subscription, callback cũ và kết nối lại bằng MockWebServer. Những kiểm thử Android này xác nhận hành vi transport và thành phần độc lập; nghiệm thu trên thiết bị thật vẫn cần được nghiệm thu trên thiết bị thật.

### Phạm vi còn cần kiểm chứng trước khi nghiệm thu production

Cần thử nghiệm publisher nack và publisher confirmation timeout trực tiếp trên broker thực. Kiểm thử hiện tại đã xác nhận kết nối broker không khả dụng, RabbitMQ restart và publisher confirmation timeout ở tầng dispatcher; tình huống nack và timeout trên broker thực vẫn cần nghiệm thu.

Kiểm thử hai tiến trình Backend đầy đủ đã được bổ sung trong `RealtimeMultiInstanceEndToEndTests` cùng tập lệnh `scripts/run-realtime-multi-instance-e2e.sh` và job `Backend Multi-Instance Realtime E2E` trong workflow `Backend E2E CI`. Kiểm thử đã build và chạy thành công trong [Backend E2E CI – Run #48264223663](https://github.com/rango-udi/symmetrical-giggle/actions/runs/48264223663) trên revision mã nguồn `67d4aa20cf531a558d6fb660e7f7a104934fea62`. Kịch bản xác nhận fan-out đến cả hai session và lọc sự kiện theo subscription cục bộ. Kiểm thử Android trên thiết bị hoặc trình giả lập khi mất mạng, nhận sự kiện trùng và đối chiếu dữ liệu REST sau nhiều lần kết nối lại vẫn cần nghiệm thu riêng. Hệ thống cũng cần bổ sung giám sát backlog, tuổi bản ghi lỗi lâu nhất và quy trình xử lý khi số lần retry kéo dài.

Backend CI – Run #305, Backend HTTP E2E CI – Run #154, Android CI – Run #103 và Documentation CI – Run #181 đã thành công trên revision PR `818f335b9690ac187892ed8ddbaa63d896ac2ba4`. Kết quả kiểm thử và trạng thái nghiệm thu theo phạm vi được lưu trong [Hồ sơ cập nhật 1.0.1.4](../../records/updates/1.0.1.4_09122026_realtime-websocket-handshake-and-android-reconnect.md). Việc các workflow hoàn tất thành công không đồng nghĩa triển khai production nhiều tiến trình đã được nghiệm thu.
