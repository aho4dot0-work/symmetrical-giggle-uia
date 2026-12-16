# Đặc tả kỹ thuật WatchDog

**Phạm vi:** Backend Spring Boot  
**Định dạng lưu trữ:** JSON Lines (JSONL)  
**Trạng thái:** Đang áp dụng cùng PR triển khai WatchDog

## Mục đích và ranh giới

WatchDog là bộ ghi nhận response HTTP chạy bên trong tiến trình Backend. Đây không phải daemon riêng, không phải terminal watcher và không phải một dịch vụ Docker. Servlet filter bọc response, chuyển byte đến client như bình thường, đồng thời giữ một mẫu body có giới hạn để bộ ghi tạo sự kiện JSONL.

Trước thay đổi này, `RequestLoggingFilter` ghi method, URI, remote address và HTTP status qua SLF4J. Với cấu hình Spring Boot mặc định, các dòng đó xuất hiện trên console và được tập lệnh khởi chạy chuyển hướng vào log tiến trình. Cơ chế cũ không lưu response body. WatchDog bổ sung file log có cấu trúc; không thay thế các dòng metadata hiện có.

WatchDog chỉ áp dụng cho Backend tại `backend/src/main/java/com/ec/chat_backend/observability/`. Không thêm interceptor, logger, dependency hay biến cấu hình vào Flutter hoặc Android.

## Kiến trúc và luồng xử lý

1. `WatchDogResponseLoggingFilter` chạy ở đầu servlet filter chain để quan sát cả response do Spring Security tạo ra.
2. `WatchDogResponseCaptureWrapper` chuyển byte trực tiếp đến response gốc, đếm tổng byte, tính SHA-256 và giữ tối đa `APP_WATCHDOG_MAX_BODY_BYTES` byte đầu.
3. Sau khi filter chain hoàn tất, WatchDog tạo một JSON event có timestamp, request ID, method, path, status, thời lượng, content type và metadata body.
4. Nếu response là JSON có cấu trúc hoàn chỉnh, WatchDog parse và che các field nhạy cảm trước khi ghi. Nếu response là nhị phân, text không có cấu trúc hoặc body bị cắt, WatchDog chỉ ghi metadata và SHA-256.
5. Mỗi event được append thành một dòng JSON độc lập. Khi đến hạn thời gian hoặc dung lượng, file hiện hành được đổi tên thành archive.
6. Khi tổng dung lượng chạm ngưỡng retention, archive cũ nhất bị xóa trước. File hiện hành không bao giờ bị xóa trong cleanup. Cleanup chỉ nhận archive khớp đúng timestamp và hậu tố số do WatchDog tạo, không xóa file khác hoặc symlink.

WatchDog không đọc request body, không ghi query string hoặc request Authorization/Cookie header. Response headers được ghi cùng event; các header nhạy cảm như Authorization, Set-Cookie, WWW-Authenticate, X-API-Key, CSRF token và Location được che. WatchDog không thay đổi status hoặc body trả về cho client. Nếu file logging gặp lỗi, HTTP response vẫn tiếp tục; lỗi được ghi qua SLF4J trên console.

## Cấu trúc một event

Các trường hiện được ghi gồm:

| Trường | Ý nghĩa |
|---|---|
| `timestamp` | Thời điểm ghi event theo ISO-8601 UTC |
| `requestId` | Giá trị `X-Request-ID` nếu có; nếu không, UUID được tạo tại Backend |
| `method` | HTTP method |
| `path` | Request URI, không chứa query string |
| `remoteAddress` | Địa chỉ remote mà servlet container quan sát |
| `status` | HTTP response status cuối cùng |
| `durationMs` | Thời gian xử lý request tính bằng millisecond |
| `contentType` | Response Content-Type |
| `responseHeaders` | Response headers; giá trị của header nhạy cảm được thay bằng `[REDACTED]` |
| `bodyBytes` | Tổng byte response thực tế đã ghi đến client |
| `bodyCapturedBytes` | Số byte được giữ lại trong event |
| `bodyTruncated` | `true` nếu body log vượt giới hạn lưu mẫu |
| `bodySha256` | SHA-256 tính trên toàn bộ byte response, kể cả phần không lưu trong body sample |
| `asyncStarted` | Cho biết servlet request đã chuyển sang async trước khi filter kết thúc |
| `responseBody` | JSON có cấu trúc đã được che field nhạy cảm, khi có thể ghi |
| `bodyOmittedReason` | Lý do không lưu body: `disabled`, `non-textual-content-type`, `truncated` hoặc `unparseable-or-unstructured` |

Một file JSONL có một JSON object trên mỗi dòng; không bọc nhiều event trong một JSON array. Có thể đọc bằng `jq`, Python hoặc trình xem JSON Lines.

## Phạm vi dữ liệu và bảo vệ thông tin

WatchDog chỉ lưu body nếu parse thành JSON object hoặc array hoàn chỉnh. Với text, XML, form hoặc JSON không hoàn chỉnh, chỉ lưu metadata/digest để tránh ghi bí mật thô. Các response khác như ảnh, attachment, archive hoặc binary stream chỉ ghi metadata và SHA-256. Response body được chuyển đến client nguyên vẹn, không phụ thuộc việc log body có bị cắt hay không. Không xuất bản file WatchDog dưới dạng CI artifact; kiểm thử dùng dữ liệu giả lập.

Các field JSON nhạy cảm được so khớp không phân biệt hoa thường sau khi bỏ dấu gạch ngang và gạch dưới; giá trị được thay bằng `[REDACTED]`. Danh sách mặc định bao gồm password, password hash, access/refresh token, token, authorization, secret, private key, OTP, verification/reset token, API key, cookie, credential và Firebase token. Có thể bổ sung field qua `APP_WATCHDOG_REDACT_FIELDS`. Danh sách cấu hình chỉ bổ sung danh sách mặc định, không thể loại bỏ trường bảo mật bắt buộc. Body không phải JSON object/array hoặc JSON không parse được bị bỏ qua, thay vì lưu text thô.

Redaction không thể nhận diện mọi bí mật được nhúng trong câu văn tự do, URL hoặc field chưa khai báo. Response body có thể chứa email, thông tin hồ sơ, nội dung tin nhắn và dữ liệu người dùng. Vì vậy:

- Chỉ cấp quyền đọc thư mục log cho người vận hành được ủy quyền.
- Dùng volume hoặc ổ đĩa được bảo vệ và mã hóa theo chính sách hạ tầng.
- Không gửi log chứa dữ liệu thật lên issue, chat, artifact công khai hoặc dịch vụ bên ngoài.
- Không dùng log thay thế audit trail hoặc kho lưu trữ dữ liệu nghiệp vụ.
- Đặt retention phù hợp với chính sách bảo vệ dữ liệu của môi trường.
- Không ghi thêm request body, Authorization header hoặc Cookie header nếu chưa có đánh giá bảo mật riêng.

Trên filesystem POSIX, WatchDog cố gắng đặt quyền owner-only (0700) cho thư mục mới; thư mục đã có phải được quản trị viên cấu hình quyền trước. File được tạo với quyền owner read/write (0600) khi filesystem hỗ trợ. Windows và một số volume không hỗ trợ POSIX permission; khi đó cần cấu hình ACL ở cấp hệ điều hành hoặc container.

## File, archive và retention

File hiện hành mặc định là:

```text
<working-directory>/logs/watchdog/backend-watchdog-{instance}.jsonl
```

`{instance}` được thay bằng `APP_WATCHDOG_INSTANCE_ID` đã sanitize. Nếu không cấu hình biến này, WatchDog dùng `APP_REALTIME_BROKER_INSTANCE_ID`, rồi `HOSTNAME`, cuối cùng là `local`. Mỗi Backend process chạy đồng thời cần instance ID riêng để tránh nhiều tiến trình xoay vòng cùng một file. Với nhiều replica, nên mount volume riêng hoặc dùng một thư mục log có phân vùng theo instance.

Archive được đặt cùng thư mục, có timestamp UTC gắn sau tên file. Ví dụ:

```text
backend-watchdog-api-a.jsonl
backend-watchdog-api-a.jsonl.20261217T000000000Z
backend-watchdog-api-a.jsonl.20261217T060000000Z
```

WatchDog hỗ trợ hai cơ chế xoay vòng:

- **Theo thời gian:** `6H`, `12H`, `24H`, `DAILY`, `WEEKLY`, `YEARLY`. Mốc tính theo UTC; tuần bắt đầu vào thứ Hai. `24H` dùng epoch interval 24 giờ, còn `DAILY` dùng ngày lịch UTC.
- **Theo kích thước:** khi file hiện hành cộng record sắp ghi vượt `APP_WATCHDOG_MAX_FILE_SIZE_BYTES`, file hiện hành được archive trước khi append. Một record đơn lẻ lớn hơn ngưỡng có thể khiến file archive/active vượt ngưỡng một lần; record không bị cắt chỉ vì giới hạn file.

Retention tính tổng dung lượng file active và archive thuộc cùng tên file. Khi tổng đạt `APP_WATCHDOG_CLEANUP_THRESHOLD_PERCENT` của `APP_WATCHDOG_MAX_TOTAL_SIZE_BYTES`, WatchDog xóa archive cũ nhất cho đến khi tổng dung lượng thấp hơn ngưỡng khoảng 10 điểm phần trăm. Nếu active file một mình vượt giới hạn, WatchDog phát cảnh báo và giữ file active thay vì xóa dữ liệu đang ghi. Đặt max total size bằng 0 để tắt cleanup tự động.

## Cấu hình

Nguồn cấu hình Spring Boot là `backend/src/main/resources/application.yaml`; mẫu biến môi trường có comment đầy đủ tại `backend/.env.template`. Danh sách, mặc định, đơn vị, cú pháp và ví dụ được duy trì tại [Tra cứu biến môi trường](../../guide/ENVIRONMENT_VARIABLES.md).

| Biến | Mặc định | Ràng buộc |
|---|---|---|
| `APP_WATCHDOG_ENABLED` | `true` | Boolean |
| `APP_WATCHDOG_LOG_DIRECTORY` | `${user.dir}/logs/watchdog` | Path; relative path dựa trên working directory |
| `APP_WATCHDOG_LOG_FILENAME` | `backend-watchdog-{instance}.jsonl` | Một filename, không chứa path |
| `APP_WATCHDOG_INSTANCE_ID` | Realtime ID / HOSTNAME / local | Dùng giá trị riêng cho mỗi process |
| `APP_WATCHDOG_MAX_FILE_SIZE_BYTES` | `52428800` | Integer bytes; 0 tắt size rotation |
| `APP_WATCHDOG_MAX_TOTAL_SIZE_BYTES` | `1073741824` | Integer bytes; 0 tắt cleanup |
| `APP_WATCHDOG_CLEANUP_THRESHOLD_PERCENT` | `80` | Integer từ 50 đến 95 |
| `APP_WATCHDOG_ROTATION` | `DAILY` | `6H`, `12H`, `24H`, `DAILY`, `WEEKLY`, `YEARLY` |
| `APP_WATCHDOG_LOG_RESPONSE_BODY` | `true` | Boolean |
| `APP_WATCHDOG_MAX_BODY_BYTES` | `10485760` | Integer bytes; 0 không giới hạn |
| `APP_WATCHDOG_REDACT_FIELDS` | Danh sách mặc định | Danh sách tên JSON field bổ sung phân cách bằng dấu phẩy |

Giới hạn body áp dụng cho phần body được giữ trong event, không làm thay đổi response gửi cho client. Wrapper chỉ giữ tối đa số byte cấu hình trong RAM và vẫn tính SHA-256 trên toàn bộ response.

## Hạ tầng và vận hành

WatchDog chạy trong mỗi JVM Backend, sử dụng filesystem của host hoặc volume mount bền vững. Không cần thêm container, database hay broker. Dùng thư mục riêng thuộc tài khoản Backend, không dùng thư mục hệ thống dùng chung; phân tách instance và đặt ACL/0700 trước khi chạy. Giám sát dung lượng và lỗi SLF4J, đặc biệt khi active file vượt cap. Chính sách retention áp dụng theo tên file/instance, không phải quota toàn volume. Việc ghi file đồng bộ có thể tăng độ trễ; kiểm thử tải trước production.

## Hạn chế đã biết

- Với servlet async, event ghi nhận `asyncStarted=true`; body có thể chưa hoàn tất tại thời điểm filter kết thúc. Không coi event này là bản sao đầy đủ của stream.
- Với response binary, chỉ có metadata và digest; không thể phục hồi file từ log.
- Redaction dựa trên tên field và mẫu key/value phổ biến; cần cập nhật danh sách khi API thêm trường bí mật.
- Một file lớn hơn giới hạn do một response/event đơn lẻ có thể vượt `MAX_FILE_SIZE_BYTES` một lần.
- File log không được đẩy vào Git. Repository đã ignore `logs/`, `backend/logs/` và `*.log`.

## Nâng cấp và kiểm thử

Backend sử dụng JDK 27, Gradle wrapper 9.9.4 và Spring Boot 4.2.0. Springdoc OpenAPI được nâng lên 3.3.0 để tương thích Spring Boot 4.2. JDK 27 là non-LTS, Oracle dự kiến cung cấp cập nhật đến tháng 3/2027. Spring Boot 4.2.0 công bố hỗ trợ đến Java 27; Gradle 9.9.4 hỗ trợ chạy daemon và Java toolchain 27. Gradle 9.9.4 là bản patch mới nhất tại thời điểm cập nhật và compatibility matrix xác nhận JVM 17–27. Tham khảo [Gradle compatibility matrix](https://docs.gradle.org/current/userguide/compatibility.html), [Spring Boot system requirements](https://docs.spring.io/spring-boot/system-requirements.html), [Gradle 9.9.4 release notes](https://docs.gradle.org/9.9.4/release-notes.html), [Java release support timeline](https://ops.java/releases/) và [springdoc compatibility matrix](https://springdoc.org/index.html). JDK 27 là non-LTS và dự kiến hết vòng đời cập nhật vào tháng 3/2027; cần lên kế hoạch nâng cấp trước mốc này. Thay đổi WatchDog cần chạy:

```bash
cd backend
./gradlew --no-daemon test
```

Kiểm thử E2E cần hạ tầng Docker Compose theo [Hướng dẫn kiểm thử](../../guide/TESTING.md). Khi thay đổi schema event, redaction, rotation hoặc retention, cần bổ sung test cho dữ liệu được ghi và bảo đảm response đến client vẫn nguyên vẹn.
