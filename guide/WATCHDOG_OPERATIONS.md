# Hướng dẫn cài đặt và vận hành WatchDog

## Mục đích và phạm vi

WatchDog ghi nhận HTTP response do Backend Spring Boot trả về vào file JSON Lines (JSONL). Nó không phải chương trình terminal riêng. WatchDog được khởi tạo cùng Backend và tự tạo thư mục log khi ứng dụng bật.

Logging này chỉ áp dụng cho Backend. Không thay đổi Flutter, Android Native hoặc log của các client. Các dòng request summary do `RequestLoggingFilter` ghi qua SLF4J vẫn xuất hiện trên console; WatchDog bổ sung file log có response metadata và body JSON có cấu trúc đã redaction.

Đọc [Đặc tả kỹ thuật WatchDog](../docs/technical/WATCHDOG_LOGGING.md) trước khi thay đổi cấu trúc event, redaction hoặc chính sách retention.

## Yêu cầu cài đặt

- JDK 27 cho Backend.
- Gradle wrapper 9.9.4 và Spring Boot 4.2.0 được cấu hình trong `backend/`; không cần cài Gradle toàn hệ thống.
- Git và Docker Engine/Desktop cùng Docker Compose để chạy đầy đủ hạ tầng.
- Tài khoản chạy Backend có quyền tạo và ghi file tại thư mục WatchDog.
- Dung lượng volume phù hợp với `APP_WATCHDOG_MAX_TOTAL_SIZE_BYTES`.

Java 27 là bản phát hành non-LTS. Đây là yêu cầu toolchain của Backend trong nhánh này; Android Gradle JDK và Flutter/Dart không bị thay đổi. Theo dõi vòng đời hỗ trợ JDK 27 và lập kế hoạch nâng cấp trước khi hết thời hạn hỗ trợ.

## Cài đặt và khởi chạy

Từ repository root:

```bash
git clone https://github.com/rango-udi/symmetrical-giggle.git
cd symmetrical-giggle
cp backend/.env.template backend/.env
```

Điền các giá trị PostgreSQL, RabbitMQ, JWT và các dịch vụ phụ trợ theo môi trường. WatchDog mặc định được bật; các giá trị mẫu đã có trong `backend/.env.template`. Khởi chạy Backend và hạ tầng:

```bash
./scripts/start-dev.sh
```

Trên Windows PowerShell:

```powershell
Copy-Item backend/.env.template backend/.env
.\scripts\start-dev.ps1
```

Khi Backend khởi động, WatchDog tạo thư mục từ `APP_WATCHDOG_LOG_DIRECTORY` nếu chưa tồn tại. Mặc định Spring dùng `${user.dir}/logs/watchdog`; nếu dùng đường dẫn tương đối trong `backend/.env`, đường dẫn được tính từ working directory của JVM. Nên đặt đường dẫn tuyệt đối trên máy chủ và mount persistent volume.

## Vị trí và tên file

File active mặc định:

```text
logs/watchdog/backend-watchdog-{instance}.jsonl
```

Tên thực tế thay `{instance}` bằng instance ID. Ví dụ:

```text
logs/watchdog/backend-watchdog-local.jsonl
logs/watchdog/backend-watchdog-api-a.jsonl
logs/watchdog/backend-watchdog-api-b.jsonl
```

Archive nằm cùng thư mục, có timestamp UTC nối vào tên file. Không chỉnh sửa, đổi tên hoặc xóa active file khi Backend đang chạy. Dùng cấu hình retention để quản lý archive. File log bị Git ignore và không được commit.

## Cấu hình nhanh

Ví dụ `backend/.env`:

```dotenv
APP_WATCHDOG_ENABLED=true
APP_WATCHDOG_LOG_DIRECTORY=/var/log/chat-backend/watchdog
APP_WATCHDOG_LOG_FILENAME=backend-watchdog-{instance}.jsonl
APP_WATCHDOG_INSTANCE_ID=backend-local-a
APP_WATCHDOG_MAX_FILE_SIZE_BYTES=52428800
APP_WATCHDOG_MAX_TOTAL_SIZE_BYTES=1073741824
APP_WATCHDOG_CLEANUP_THRESHOLD_PERCENT=80
APP_WATCHDOG_ROTATION=12H
APP_WATCHDOG_LOG_RESPONSE_BODY=true
APP_WATCHDOG_MAX_BODY_BYTES=10485760
APP_WATCHDOG_REDACT_FIELDS=password,passwordHash,accessToken,refreshToken,refreshTokenHash,token,authorization,secret,secretKey,privateKey,otp,otpCode,verificationCode,verificationToken,resetCode,apiKey,cookie,credential,firebaseToken
```

Ý nghĩa các biến:

| Biến | Giá trị hợp lệ | Tác dụng |
|---|---|---|
| `APP_WATCHDOG_ENABLED` | `true` / `false` | Bật/tắt file logger |
| `APP_WATCHDOG_LOG_DIRECTORY` | Path | Nơi lưu file active và archive |
| `APP_WATCHDOG_LOG_FILENAME` | Filename | Tên file; cho phép token `{instance}` |
| `APP_WATCHDOG_INSTANCE_ID` | Chuỗi | Phân biệt process/replica |
| `APP_WATCHDOG_MAX_FILE_SIZE_BYTES` | Số byte, 0 hoặc lớn hơn | Xoay file khi đạt ngưỡng |
| `APP_WATCHDOG_MAX_TOTAL_SIZE_BYTES` | Số byte, 0 hoặc lớn hơn | Giới hạn tổng active + archive |
| `APP_WATCHDOG_CLEANUP_THRESHOLD_PERCENT` | 50–95 | Ngưỡng bắt đầu xóa archive cũ |
| `APP_WATCHDOG_ROTATION` | `6H`, `12H`, `24H`, `DAILY`, `WEEKLY`, `YEARLY` | Chu kỳ archive theo UTC |
| `APP_WATCHDOG_LOG_RESPONSE_BODY` | Boolean | Lưu hoặc bỏ response body |
| `APP_WATCHDOG_MAX_BODY_BYTES` | Số byte, 0 hoặc lớn hơn | Giới hạn body sample lưu trong mỗi event |
| `APP_WATCHDOG_REDACT_FIELDS` | Danh sách phân cách bằng dấu phẩy | Field JSON cần che giá trị |

Các giá trị mặc định, cú pháp và comment đầy đủ nằm trong [Tra cứu biến môi trường](ENVIRONMENT_VARIABLES.md). Khi dùng nhiều Backend process đồng thời, bắt buộc đặt instance ID khác nhau; nếu không, các tiến trình có thể cùng ghi vào một file và cùng thực hiện rollover.

## Xem log trên Linux/macOS

Liệt kê file:

```bash
ls -lh logs/watchdog
```

Xem 100 event gần nhất:

```bash
tail -n 100 logs/watchdog/backend-watchdog-local.jsonl
```

Theo dõi event mới:

```bash
tail -F logs/watchdog/backend-watchdog-local.jsonl
```

Lọc response lỗi HTTP 5xx bằng `jq`:

```bash
jq 'select(.status >= 500)' logs/watchdog/backend-watchdog-local.jsonl
```

Tìm request ID:

```bash
grep 'request-test-01' logs/watchdog/backend-watchdog-local.jsonl
```

## Xem log trên Windows PowerShell

Liệt kê file và kích thước:

```powershell
Get-ChildItem .\logs\watchdog | Select-Object Name, Length, LastWriteTime
```

Xem 100 dòng cuối:

```powershell
Get-Content .\logs\watchdog\backend-watchdog-local.jsonl -Tail 100
```

Theo dõi file đang ghi:

```powershell
Get-Content .\logs\watchdog\backend-watchdog-local.jsonl -Wait
```

Tìm HTTP 5xx:

```powershell
Get-Content .\logs\watchdog\backend-watchdog-local.jsonl |
  ForEach-Object { $_ | ConvertFrom-Json } |
  Where-Object { $_.status -ge 500 }
```

## Đọc một JSONL event

Mỗi dòng là một JSON object. Các trường thường dùng:

- `timestamp`: thời điểm UTC.
- `requestId`: mã tương quan request.
- `method`, `path`: HTTP method và URI.
- `status`: HTTP status.
- `durationMs`: thời gian xử lý.
- `responseHeaders`: response headers; cookie, authorization, location và các header xác thực được che.
- `responseBody`: JSON có cấu trúc đã che field nhạy cảm.
- `bodyBytes`, `bodyCapturedBytes`, `bodyTruncated`: kích thước và trạng thái capture.
- `bodySha256`: digest của toàn bộ response.
- `bodyOmittedReason`: lý do body không được lưu.

Response binary hoặc body không có cấu trúc JSON không có `responseBody`; chỉ có content type, số byte và digest. Khi `bodyTruncated=true`, body bị bỏ qua để tránh ghi bí mật chưa được che. SHA-256 vẫn tính trên tất cả byte response.

## Cập nhật và thay đổi cấu hình

1. Pull branch/revision đã được duyệt và kiểm tra JDK bằng `java -version`.
2. Thay đổi biến trong `backend/.env` hoặc environment của process; không chỉnh trực tiếp file log.
3. Dừng Backend theo quy trình của repository.
4. Khởi chạy lại Backend để Spring Boot nạp cấu hình mới.
5. Xác minh active file, instance ID, permissions và một request thử nghiệm.
6. Chạy `cd backend && ./gradlew --no-daemon test` khi thay đổi mã nguồn hoặc policy.

Thay đổi cấu hình qua environment chỉ có hiệu lực sau khi restart Backend. Không cần rebuild khi chỉ đổi biến môi trường; thay đổi Java code cần build và test lại.

## Chỉnh sửa hoặc bổ sung WatchDog

- **Thêm field cần che:** bổ sung qua `APP_WATCHDOG_REDACT_FIELDS`; khi thêm trường bảo mật bắt buộc, cập nhật mặc định trong `application.yaml`, `WatchDogProperties`, `backend/.env.template`, rồi bổ sung test redaction.
- **Thêm trường event:** sửa `WatchDog.logResponse`, cập nhật schema trong [đặc tả kỹ thuật](../docs/technical/WATCHDOG_LOGGING.md), ví dụ vận hành và test.
- **Thêm chu kỳ xoay vòng:** bổ sung giá trị trong `WatchDog.Rotation.parse`, xử lý period key, comment ở `backend/.env.template`, bảng môi trường và test boundary UTC.
- **Thay đổi retention:** sửa `cleanupOldArchives`, bổ sung test xác nhận xóa archive cũ nhất và không xóa active file.
- **Thay đổi đường dẫn/tên file:** giữ kiểm tra filename không chứa path, bảo đảm instance ID an toàn và cập nhật hướng dẫn nơi lưu.
- **Thêm loại content type:** cập nhật `isTextual`; loại binary phải tiếp tục được xử lý theo chính sách metadata/digest, không vô tình ghi file người dùng vào log.

Mọi thay đổi WatchDog phải giữ nguyên response body gửi đến client và không được để lỗi file I/O làm thất bại request.

## Chính sách xoay vòng và xóa file

- `6H`, `12H`, `24H`: mốc UTC cố định theo epoch interval.
- `DAILY`: 00:00 UTC mỗi ngày.
- `WEEKLY`: 00:00 UTC thứ Hai.
- `YEARLY`: 00:00 UTC ngày 1 tháng 1.
- Khi active file vượt kích thước, file được archive trước record tiếp theo.
- Khi tổng file đạt cleanup threshold, archive cũ nhất bị xóa cho đến khi dung lượng giảm ít nhất 10 điểm phần trăm dưới threshold.
- Active file không bị cleanup xóa. Nếu active file tự nó vượt cap, WatchDog ghi cảnh báo và cần người vận hành điều chỉnh cấu hình hoặc xử lý thủ công sau khi dừng Backend.

Không đặt `MAX_TOTAL_SIZE_BYTES=0` trong môi trường có lưu lượng cao trừ khi có chính sách retention bên ngoài. Không dùng `MAX_BODY_BYTES=0` nếu response có thể chứa payload lớn mà RAM không đủ.

## Sự cố thường gặp

| Hiện tượng | Kiểm tra và xử lý |
|---|---|
| Không có thư mục log | Kiểm tra `APP_WATCHDOG_ENABLED`, working directory, `APP_WATCHDOG_LOG_DIRECTORY` và quyền ghi |
| Backend không khởi động | Kiểm tra filename có path separator không, rotation enum có hợp lệ không, cleanup threshold có trong 50–95 không |
| File không chứa body | Kiểm tra `APP_WATCHDOG_LOG_RESPONSE_BODY`, content type, `MAX_BODY_BYTES` và `bodyOmittedReason` |
| Body bị bỏ vì quá dài | Kiểm tra `bodyTruncated` và `bodyOmittedReason=truncated`; tăng `APP_WATCHDOG_MAX_BODY_BYTES` khi có ngân sách RAM |
| Không thấy nội dung attachment | Hành vi chủ đích: binary chỉ ghi byte count và SHA-256 |
| Archive không xuất hiện | Rollover chạy khi có response kế tiếp sau boundary; kiểm tra `ROTATION` và `MAX_FILE_SIZE_BYTES` |
| File lớn hơn retention cap | Active file không bị xóa; giảm size/response volume hoặc tăng retention cap |
| Nhiều process ghi chung file | Đặt `APP_WATCHDOG_INSTANCE_ID` khác nhau cho từng process |
| Không ghi được file | Kiểm tra ACL/POSIX permissions, volume mount, dung lượng đĩa và log lỗi SLF4J trên console |

## Kiểm tra hạ tầng và nghiệm thu

Dùng tài khoản dịch vụ riêng; tạo thư mục log chuyên dụng và cấp quyền 0700/ACL trước khi khởi động. Với container, mount volume bền vững tại đường dẫn tuyệt đối, cấp đúng UID/GID. Kiểm tra `java -version`, health endpoint `http://localhost:8081/actuator/health`, file mới, quyền đọc và dung lượng. Với mỗi replica, cấu hình instance ID riêng và xác nhận file không trùng. Không publish log thô lên CI artifact; dùng test fixture và test report khi cần bằng chứng.

## Sao lưu và bảo vệ

Dừng Backend hoặc sao lưu archive đã đóng trước khi di chuyển. Không copy active file khi cần snapshot nhất quán nếu hệ thống backup không hỗ trợ file đang ghi. Log có thể chứa thông tin cá nhân và nội dung hội thoại; áp dụng quyền truy cập tối thiểu, mã hóa volume, thời hạn lưu và quy trình xóa phù hợp chính sách dữ liệu. Không commit log vào Git và không đính kèm log thật vào issue công khai.
