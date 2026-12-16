# Tra cứu biến môi trường

Danh mục biến môi trường được đối chiếu với [tệp cấu hình mẫu](../backend/.env.template) và [hồ sơ đánh giá cấu hình môi trường](../docs/records/reports/1.0.0.0_08122026_environment-validation-audit.md).

Tài liệu này giới thiệu các nhóm biến môi trường được dùng trong Docker Compose, Backend và những dịch vụ tích hợp. Giá trị minh họa chỉ dành cho máy phát triển. Mật khẩu, JWT secret và khóa dịch vụ cần được tạo độc lập cho từng môi trường.

## Dịch vụ Docker Compose

| Biến | Ý nghĩa |
|---|---|
| `POSTGRES_DB` | Tên cơ sở dữ liệu PostgreSQL |
| `POSTGRES_USER` | Tài khoản kết nối PostgreSQL |
| `POSTGRES_PASSWORD` | Mật khẩu PostgreSQL |
| `POSTGRES_PORT` | Cổng PostgreSQL trên máy phát triển |
| `RABBITMQ_DEFAULT_USER` | Tài khoản RabbitMQ |
| `RABBITMQ_DEFAULT_PASS` | Mật khẩu RabbitMQ |
| `RABBITMQ_AMQP_PORT` | Cổng giao tiếp AMQP |
| `RABBITMQ_MANAGEMENT_PORT` | Cổng giao diện quản trị RabbitMQ |
| `REDIS_PORT` | Cổng Redis |
| `ELASTICSEARCH_HTTP_PORT` | Cổng HTTP Elasticsearch |
| `MAILPIT_SMTP_PORT` | Cổng SMTP Mailpit dùng trong kiểm thử E2E |
| `MAILPIT_HTTP_PORT` | Cổng giao diện và API Mailpit dùng trong kiểm thử E2E |

Mẫu cấu hình được duy trì trong [backend/.env.template](../backend/.env.template). Mailpit chỉ phục vụ kiểm thử E2E, nhận email qua SMTP và cung cấp API đọc email xác minh. Khi thay đổi tên hoặc cách dùng biến, cần cập nhật cả cấu hình Docker Compose và cấu hình Spring Boot.

## Kết nối dịch vụ từ Backend

Các biến dưới đây được đọc trong cấu hình Spring Boot. Giá trị ở cột mặc định phản ánh cấu hình trong `application.yaml`; một số giá trị bắt buộc được cung cấp từ tệp môi trường hoặc hệ thống triển khai.

| Nhóm | Biến | Ý nghĩa |
|---|---|---|
| Cơ sở dữ liệu | `SPRING_DATASOURCE_URL` | Địa chỉ kết nối PostgreSQL |
| Cơ sở dữ liệu | `SPRING_DATASOURCE_USERNAME` | Tài khoản kết nối PostgreSQL |
| Cơ sở dữ liệu | `SPRING_DATASOURCE_PASSWORD` | Mật khẩu kết nối PostgreSQL |
| RabbitMQ | `SPRING_RABBITMQ_HOST`, `SPRING_RABBITMQ_PORT` | Máy chủ và cổng AMQP |
| RabbitMQ | `SPRING_RABBITMQ_USERNAME`, `SPRING_RABBITMQ_PASSWORD` | Thông tin xác thực RabbitMQ |
| Redis | `SPRING_REDIS_HOST`, `SPRING_REDIS_PORT` | Máy chủ và cổng Redis |
| Elasticsearch | `SPRING_ELASTICSEARCH_URIS` | Địa chỉ Elasticsearch |
| Máy chủ | `BACKEND_PORT` | Cổng HTTP của Backend, mặc định `8081` |
| JPA | `SPRING_JPA_SHOW_SQL` | Bật hoặc tắt việc ghi câu lệnh SQL, mặc định `false` |

## Email và địa chỉ công khai

| Biến | Mặc định | Ý nghĩa |
|---|---|---|
| `SPRING_MAIL_HOST` | `localhost` | Máy chủ SMTP |
| `SPRING_MAIL_PORT` | `587` | Cổng SMTP |
| `SPRING_MAIL_USERNAME`, `SPRING_MAIL_PASSWORD` | Rỗng | Tài khoản và mật khẩu SMTP |
| `SPRING_MAIL_AUTH` | `true` | Bật xác thực SMTP |
| `SPRING_MAIL_STARTTLS_ENABLE` | `true` | Bật STARTTLS |
| `SPRING_MAIL_STARTTLS_REQUIRED` | `true` | Yêu cầu máy chủ hỗ trợ STARTTLS |
| `APP_MAIL_FROM` | `noreply@example.com` | Địa chỉ người gửi hiển thị |
| `APP_PUBLIC_BASE_URL` | `http://localhost:8081` | Địa chỉ Backend dùng trong liên kết tuyệt đối do Backend tạo; khi dùng ngrok, có thể đặt bằng HTTPS forwarding endpoint |
| `APP_CORS_ALLOWED_ORIGINS` | Rỗng | Danh sách origin của frontend trình duyệt được phép gọi REST/WebSocket; không cần cho Android Native |

## Lưu trữ tệp và thời hạn dữ liệu

| Biến | Mặc định | Ý nghĩa |
|---|---|---|
| `APP_ATTACHMENT_DIRECTORY` | `uploads/attachments` | Thư mục lưu tệp đính kèm |
| `APP_ATTACHMENT_ORPHAN_RETENTION` | `PT24H` | Thời gian giữ tệp tạm chưa được gắn vào tin nhắn |
| `APP_ATTACHMENT_CLEANUP_CRON` | `0 0 * * * *` | Lịch chạy tác vụ dọn tệp tạm |

Các giá trị thời lượng như `APP_ATTACHMENT_ORPHAN_RETENTION` sử dụng định dạng ISO-8601 Duration. Thư mục lưu trữ cần có quyền đọc và ghi phù hợp với tài khoản chạy Backend. Trong môi trường triển khai, vị trí lưu trữ cần được cấu hình theo chính sách lưu trữ dữ liệu của hệ thống.

## Bảo mật và phiên đăng nhập

Các biến bảo mật gồm `JWT_SECRET`, `JWT_ACCESS_TOKEN_TTL_SECONDS` và `JWT_REFRESH_TOKEN_TTL_SECONDS`. JWT secret là giá trị bắt buộc; thời hạn access token mặc định là 900 giây và refresh token là 2.592.000 giây. Secret cần được tạo ngẫu nhiên và lưu trong hệ thống quản lý bí mật của môi trường phát hành. Không dùng secret mẫu hoặc secret của máy phát triển cho môi trường thật.

## Nhắn tin thời gian thực

| Biến | Mặc định | Ý nghĩa |
|---|---|---|
| `APP_REALTIME_BROKER_ENABLED` | `true` | Bật RabbitMQ fan-out và outbox dispatcher; đặt `true` trong môi trường đã cấu hình RabbitMQ |
| `APP_REALTIME_BROKER_INSTANCE_ID` | `HOSTNAME` hoặc `local` | Định danh ổn định, không trùng lặp giữa các Backend instance đang chạy đồng thời |
| `APP_REALTIME_OUTBOX_POLL_INTERVAL` | `PT1S` | Khoảng nghỉ giữa các lần polling outbox, theo định dạng ISO-8601 Duration |
| `APP_REALTIME_OUTBOX_ROUTING_KEY` | `message.lifecycle` | Routing key gửi đến fan-out exchange; fan-out không lọc theo routing key |

Outbox được ghi cùng transaction với thay đổi tin nhắn. RabbitMQ publisher confirm được bật khi broker integration hoạt động. Sự kiện được phát theo at-least-once; Android đối chiếu tin nhắn theo message ID và client message ID, còn cơ chế lưu dấu event ID ở tầng client chưa được triển khai. Bản ghi đã phát hành được giữ bảy ngày. Queue của mỗi Backend instance là queue tạm thời; RabbitMQ xóa queue khi kết nối sở hữu kết thúc. Tên queue được tạo từ `APP_REALTIME_BROKER_INSTANCE_ID`; nếu biến này chưa được khai báo, Backend dùng `HOSTNAME`, sau đó dùng `local` khi môi trường chưa cung cấp hostname. Các instance chạy đồng thời cần dùng định danh không trùng lặp, còn lần khởi động lại của cùng một instance cần dùng lại định danh trước đó. Nhờ vậy, queue có thể được tạo lại với cùng tên để thao tác phát lại sự kiện đã vào DLQ trước khi tiến trình dừng. Sự kiện fan-out phát sinh trong thời gian instance offline vẫn cần được đối chiếu qua REST sau khi kết nối lại.

| Biến | Giá trị | Ý nghĩa |
|---|---|---|
| `APP_REALTIME_DLQ_OPERATIONS_ENABLED` | `false` | Bật API theo dõi, xem metadata và phát lại sự kiện trong DLQ |
| `APP_REALTIME_DLQ_OPERATIONS_TOKEN` | Rỗng | Khóa vận hành, bắt buộc khi bật API DLQ |

API vận hành dùng thêm JWT access token và tiêu đề `X-Operations-Token`. Khóa vận hành cần có ít nhất 32 byte UTF-8, được tạo độc lập cho từng môi trường và lưu trong hệ thống quản lý bí mật. Chỉ bật API trong môi trường được bảo vệ. API xem số lượng message và metadata; thao tác phát lại bị giới hạn ba lần cho mỗi delivery, chỉ gửi đến queue gốc còn hoạt động và yêu cầu payload khớp trạng thái message hiện tại. Nếu instance khởi động lại với cùng `APP_REALTIME_BROKER_INSTANCE_ID`, queue gốc được tạo lại và có thể nhận sự kiện phát lại. Khi instance gốc đã bị loại bỏ hoặc trạng thái message thay đổi, cần dùng REST reconciliation.

## Dịch vụ tích hợp

Ứng dụng Android nhận Google Web Client ID và khóa nhà cung cấp nội dung qua Gradle properties, biến môi trường hoặc `android/local.properties`. Android API base URL được đọc ưu tiên từ biến môi trường `CHATAPP_API_BASE_URL`, sau đó mới đến Gradle properties `chatappApiBaseUrl` hoặc `chatAppApiBaseUrl`; mặc định Debug là `http://10.0.2.2:8081/` cho Android Emulator. Flutter nhận cùng tên cấu hình qua `--dart-define=CHATAPP_API_BASE_URL=<base-url>`; không khai báo thì ứng dụng giữ preview mode. Flutter chấp nhận URL HTTP(S) tuyệt đối, không có query hoặc fragment; public endpoint phải dùng HTTPS, còn Flutter Web secure storage chỉ hoạt động trên HTTPS hoặc localhost. Endpoint ngrok/HTTPS chỉ được truyền qua cấu hình môi trường hoặc build define; không lưu hostname cá nhân hoặc Ngrok Authtoken trong Git. Build Android không đọc API URL từ `android/local.properties`. Backend có thể nhận đường dẫn Firebase service account qua `FIREBASE_SERVICE_ACCOUNT_JSON`. Các giá trị cần được quản lý riêng theo môi trường và ngoài Git.

## Nguyên tắc quản lý

Tệp `backend/.env` chứa giá trị cấu hình của máy phát triển. Tệp này cần được giữ ngoài Git. Không đưa mật khẩu, token, khóa riêng hoặc thông tin tài khoản dịch vụ vào tài liệu, ví dụ commit hay nhật ký CI. Khi bổ sung biến mới, cần ghi rõ ý nghĩa, nơi sử dụng, yêu cầu bắt buộc và cách tạo giá trị an toàn.


## WatchDog — logging response của Backend

WatchDog chỉ chạy trong servlet pipeline của Backend. Nó ghi một JSON object trên mỗi dòng vào file JSONL, bao gồm method, path, HTTP status, thời gian xử lý, request ID, content type, byte count, SHA-256 và response body dạng JSON có cấu trúc sau khi che trường nhạy cảm. Flutter và Android không được instrument hoặc ghi log bằng WatchDog.

| Biến | Mặc định | Cú pháp và ý nghĩa |
|---|---|---|
| `APP_WATCHDOG_ENABLED` | `true` | Boolean. `false` tắt file logging; RequestLoggingFilter hiện có vẫn ghi metadata ra console. |
| `APP_WATCHDOG_LOG_DIRECTORY` | `${user.dir}/logs/watchdog` | Đường dẫn thư mục; đường dẫn tương đối tính từ working directory của JVM. Nên dùng đường dẫn tuyệt đối và persistent volume trong production. |
| `APP_WATCHDOG_LOG_FILENAME` | `backend-watchdog-{instance}.jsonl` | Tên file đơn, không chứa dấu phân cách thư mục. Token `{instance}` được thay bằng instance ID đã sanitize. |
| `APP_WATCHDOG_INSTANCE_ID` | Realtime instance ID, HOSTNAME hoặc `local` | Chuỗi định danh duy nhất cho mỗi Backend process chạy đồng thời. Nếu bỏ trống/không khai báo, WatchDog dùng `APP_REALTIME_BROKER_INSTANCE_ID`, sau đó `HOSTNAME`, cuối cùng `local`. |
| `APP_WATCHDOG_MAX_FILE_SIZE_BYTES` | `52428800` | Số nguyên byte. Khi file hiện hành cộng record kế tiếp vượt giới hạn, file được archive. `0` tắt xoay vòng theo kích thước. |
| `APP_WATCHDOG_MAX_TOTAL_SIZE_BYTES` | `1073741824` | Số nguyên byte cho tổng file hiện hành và archive. `0` tắt cleanup tự động. |
| `APP_WATCHDOG_CLEANUP_THRESHOLD_PERCENT` | `80` | Số nguyên 50–95. Khi tổng dung lượng đạt tỷ lệ này của retention cap, xóa archive cũ nhất cho đến khi dung lượng giảm ít nhất 10 điểm phần trăm. File đang ghi không bao giờ bị xóa. |
| `APP_WATCHDOG_ROTATION` | `DAILY` | Enum: `6H`, `12H`, `24H`, `DAILY`, `WEEKLY`, `YEARLY`. Mốc thời gian tính theo UTC; tuần bắt đầu thứ Hai. `24H` dùng epoch interval 24 giờ, tương đương mốc ngày UTC. |
| `APP_WATCHDOG_LOG_RESPONSE_BODY` | `true` | Boolean. `false` chỉ lưu metadata, kích thước và digest, không lưu body. `true` lưu JSON object/array đầy đủ sau redaction; body không có cấu trúc hoặc bị cắt chỉ lưu metadata. |
| `APP_WATCHDOG_MAX_BODY_BYTES` | `10485760` | Số nguyên byte giữ trong response body sample. `0` không giới hạn. Nếu vượt ngưỡng, log bỏ body sample, đánh dấu `bodyTruncated=true`, nhưng `bodyBytes` và SHA-256 vẫn tính trên toàn bộ response. Response gửi cho client không bị cắt. |
| `APP_WATCHDOG_REDACT_FIELDS` | Danh sách trường bảo mật mặc định | Danh sách tên field bổ sung phân cách bằng dấu phẩy; so khớp không phân biệt hoa thường và bỏ dấu gạch dưới/dấu gạch ngang. Field JSON trùng tên được thay bằng `[REDACTED]`; cấu hình bổ sung, không thay thế danh sách bảo mật mặc định. |

Ví dụ cấu hình nhanh trong `backend/.env`:

```dotenv
APP_WATCHDOG_ENABLED=true
APP_WATCHDOG_LOG_DIRECTORY=/var/log/chat-backend/watchdog
APP_WATCHDOG_LOG_FILENAME=backend-watchdog-{instance}.jsonl
APP_WATCHDOG_INSTANCE_ID=backend-prod-a
APP_WATCHDOG_MAX_FILE_SIZE_BYTES=52428800
APP_WATCHDOG_MAX_TOTAL_SIZE_BYTES=1073741824
APP_WATCHDOG_CLEANUP_THRESHOLD_PERCENT=80
APP_WATCHDOG_ROTATION=12H
APP_WATCHDOG_LOG_RESPONSE_BODY=true
APP_WATCHDOG_MAX_BODY_BYTES=10485760
APP_WATCHDOG_REDACT_FIELDS=password,passwordHash,accessToken,refreshToken,refreshTokenHash,token,authorization,secret,secretKey,privateKey,otp,otpCode,verificationCode,verificationToken,resetCode,apiKey,cookie,credential,firebaseToken
```

Giá trị mẫu chỉ minh họa cú pháp. Cần tạo instance ID khác nhau cho các process chạy đồng thời và bảo đảm tài khoản Backend có quyền ghi vào thư mục. Xem [đặc tả kỹ thuật WatchDog](../docs/technical/WATCHDOG_LOGGING.md) để hiểu định dạng record, redaction, retention và [hướng dẫn vận hành WatchDog](WATCHDOG_OPERATIONS.md) để cài đặt, cập nhật, xem và xử lý sự cố.
