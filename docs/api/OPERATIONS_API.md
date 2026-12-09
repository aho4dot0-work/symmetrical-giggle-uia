# API vận hành Realtime

Tài liệu này mô tả các endpoint hỗ trợ theo dõi và xử lý sự kiện trong dead-letter queue (DLQ) của hệ thống Realtime. API dành cho người vận hành Backend trong môi trường đã được bảo vệ. Các endpoint chỉ được đăng ký khi cấu hình vận hành DLQ được bật.

## Điều kiện truy cập

Mỗi yêu cầu cần có JWT access token trong tiêu đề `Authorization: Bearer <access-token>` và khóa vận hành trong tiêu đề `X-Operations-Token`. Khóa được cấu hình bằng biến `APP_REALTIME_DLQ_OPERATIONS_TOKEN`, có độ dài tối thiểu 32 byte UTF-8 và cần được tạo độc lập cho từng môi trường.

Để bật API, đặt `APP_REALTIME_DLQ_OPERATIONS_ENABLED=true` và bảo đảm `APP_REALTIME_BROKER_ENABLED=true`. Giá trị cấu hình trong tệp `application.yaml` giữ API vận hành ở trạng thái tắt. Khóa vận hành cần được lưu trong hệ thống quản lý bí mật và chỉ cấp cho người có trách nhiệm vận hành. Mỗi Backend instance cần có `APP_REALTIME_BROKER_INSTANCE_ID` riêng biệt; cùng instance cần dùng lại giá trị này sau khi khởi động lại. Khi biến chưa được khai báo, Backend sử dụng `HOSTNAME` hoặc giá trị `local` nếu hostname chưa có.

Đường dẫn cơ sở của API là `/api/v1/operations/realtime/dead-letter`. Các endpoint tiếp tục chịu sự kiểm soát JWT của Backend. Khóa vận hành là lớp kiểm tra bổ sung cho những thao tác có thể tác động đến DLQ.

## Xem trạng thái hàng đợi

Yêu cầu `GET /api/v1/operations/realtime/dead-letter` trả về số lượng bản tin đang chờ trong DLQ, số consumer và tên queue của instance Backend hiện tại.

| Trường | Kiểu dữ liệu | Ý nghĩa |
|---|---|---|
| `queueName` | Chuỗi | Tên durable dead-letter queue |
| `messagesReady` | Số nguyên | Số bản tin đang sẵn sàng được nhận tại thời điểm truy vấn |
| `consumers` | Số nguyên | Số consumer đang đăng ký với DLQ |
| `localInstanceQueueName` | Chuỗi | Tên queue Realtime của Backend instance hiện tại |

Số lượng được lấy trực tiếp từ RabbitMQ tại thời điểm yêu cầu. Endpoint này cung cấp dữ liệu để hệ thống giám sát bên ngoài thu thập và xây dựng cảnh báo. Backend hiện chưa cung cấp dashboard hoặc cơ chế cảnh báo chủ động.

## Xem sự kiện đầu hàng đợi

Yêu cầu `GET /api/v1/operations/realtime/dead-letter/peek` xem metadata của bản tin đầu DLQ. Backend nhận bản tin ở chế độ chưa xác nhận, đọc metadata rồi đưa bản tin trở lại hàng đợi. Vì vậy, thao tác xem giữ lại bản tin để người vận hành có thể quyết định bước tiếp theo.

Phản hồi HTTP 200 có các trường sau:

| Trường | Kiểu dữ liệu | Ý nghĩa |
|---|---|---|
| `valid` | Boolean | Cho biết payload có envelope sự kiện được hỗ trợ |
| `eventId` | Chuỗi hoặc null | Định danh sự kiện |
| `eventType` | Chuỗi hoặc null | Loại sự kiện vòng đời tin nhắn |
| `occurredAt` | Thời điểm hoặc null | Thời điểm tạo sự kiện |
| `conversationId` | Chuỗi hoặc null | Mã hội thoại liên quan |
| `messageId` | Chuỗi hoặc null | Mã tin nhắn liên quan |
| `messageVersion` | Số nguyên hoặc null | Phiên bản tin nhắn trong payload |
| `originalQueue` | Chuỗi hoặc null | Queue instance đã chuyển sự kiện vào DLQ |
| `deathReason` | Chuỗi hoặc null | Lý do dead-letter gần nhất do RabbitMQ ghi nhận |
| `replayCount` | Số nguyên | Số lần phát lại thủ công đã ghi trong header |
| `messageStateMatches` | Boolean | Cho biết payload có trùng với trạng thái tin nhắn hiện tại |
| `stateAssessment` | Chuỗi | Kết quả đối chiếu: `MATCH`, `MESSAGE_NOT_FOUND`, `MESSAGE_STATE_CHANGED` hoặc `INVALID_EVENT` |

Khi DLQ rỗng, endpoint trả về HTTP 204. Payload tin nhắn và nội dung hội thoại không được trả về API vận hành.

## Phát lại sự kiện

Yêu cầu `POST /api/v1/operations/realtime/dead-letter/replay` phát lại bản tin đầu DLQ. Nội dung yêu cầu cần chứa event ID đã được xác nhận qua thao tác peek:

```json
{
  "eventId": "event-identifier"
}
```

Backend xác minh event ID, phiên bản envelope, loại sự kiện, queue nguồn, số lần phát lại và trạng thái tin nhắn hiện tại. API hiện hỗ trợ `schemaVersion = 1` cùng ba loại `MESSAGE_CREATED`, `MESSAGE_UPDATED` và `MESSAGE_DELETED`. Payload cần có mã tin nhắn, mã hội thoại trùng với envelope và phiên bản tin nhắn là số không âm; toàn bộ payload cần khớp với biểu diễn tin nhắn hiện tại trong cơ sở dữ liệu. Backend chỉ gửi lại đến queue gốc của instance, sử dụng publisher confirm và chỉ xác nhận bản tin khỏi DLQ sau khi broker xác nhận việc gửi. Tên queue được tạo từ `APP_REALTIME_BROKER_INSTANCE_ID`, vì vậy cùng instance có thể khởi động lại với định danh cũ để tạo lại queue và tiếp nhận bản tin đang lưu trong DLQ.

Mỗi bản tin có tối đa ba lần phát lại thủ công. Nếu queue gốc thuộc instance khác, instance đó đã bị loại bỏ, payload đã thay đổi, tin nhắn đã bị xóa hoặc giới hạn phát lại đã đạt, Backend từ chối thao tác và giữ bản tin trong DLQ. Khi đó, người vận hành cần đối chiếu dữ liệu qua REST và xử lý trường hợp tương ứng theo quy trình vận hành.

Phản hồi HTTP 200 có các trường `eventId`, `messageId`, `targetQueue`, `replayCount` và `replayedAt`. Phản hồi chỉ xác nhận broker đã nhận bản tin vào queue đích; việc xử lý tiếp theo của listener vẫn tuân theo chính sách retry và dead-letter hiện hành.

## Mã phản hồi

| HTTP | Ý nghĩa |
|---|---|
| 200 | Trạng thái, metadata hoặc kết quả phát lại đã được trả về |
| 204 | DLQ hiện không có bản tin để xem |
| 400 | Dữ liệu yêu cầu thiếu hoặc sai định dạng |
| 401 | JWT access token chưa được cung cấp hoặc không hợp lệ |
| 403 | Khóa vận hành thiếu hoặc không khớp |
| 409 | Điều kiện phát lại chưa đạt hoặc sự kiện đầu hàng đợi đã thay đổi |
| 503 | RabbitMQ chưa sẵn sàng phục vụ thao tác DLQ |

## Giới hạn vận hành

Queue của từng Backend instance là exclusive; RabbitMQ xóa queue khi kết nối sở hữu kết thúc. Tên queue được giữ ổn định theo `APP_REALTIME_BROKER_INSTANCE_ID`; khi cùng instance khởi động lại với định danh cũ, queue được tạo lại và có thể nhận sự kiện đang lưu trong DLQ. Các instance chạy đồng thời cần có định danh không trùng lặp. Khi instance đã bị loại bỏ hoặc định danh cũ không còn được sử dụng, sự kiện vẫn được giữ trong DLQ nhưng không thể phát lại đến một queue instance khác; REST reconciliation giúp Android khôi phục trạng thái tin nhắn sau khi kết nối lại, còn bản ghi DLQ cần được xử lý theo quy trình quản trị RabbitMQ của môi trường.

API hiện chỉ xem và phát lại bản tin đầu hàng đợi. API chưa cung cấp danh sách phân trang, thao tác xóa, chuyển vùng lưu trữ hoặc dashboard. Các chức năng này cần được thiết kế cùng chính sách lưu giữ và kiểm toán phù hợp trước khi triển khai.

## Tài liệu liên quan

[Nhắn tin thời gian thực](../architecture/REALTIME_MESSAGING.md) mô tả topology, giao dịch outbox, retry và dead-letter. [Tra cứu biến môi trường](../development/ENVIRONMENT_VARIABLES.md) mô tả cấu hình bật API và cung cấp khóa vận hành. [Danh mục API](README.md) dẫn đến các nhóm endpoint theo miền chức năng.
