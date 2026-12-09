# Hướng dẫn sử dụng tập lệnh

Các lệnh trong tài liệu được chạy từ thư mục gốc của repository. Tập lệnh hỗ trợ khởi chạy Backend và các dịch vụ Docker Compose. Ứng dụng Android được build và chạy thông qua Android Studio hoặc Gradle wrapper trong thư mục `android/`.

## Công cụ cần chuẩn bị

Môi trường phát triển cần Java 21, Docker Engine hoặc Docker Desktop kèm Docker Compose, curl và OpenSSL. Gradle wrapper được lưu trong thư mục `backend/`. Khi làm việc với Android, cần cài đặt Android Studio và Android SDK.

## Các lệnh thường dùng

| Công việc | Linux/macOS | Windows PowerShell |
|---|---|---|
| Khởi chạy Backend và hạ tầng | `./scripts/start-dev.sh` | `./scripts/start-dev.ps1` |
| Kiểm tra dịch vụ | `./scripts/health-check.sh` | `./scripts/health-check.ps1` |
| Dừng dịch vụ | `./scripts/stop-dev.sh` | `./scripts/stop-dev.ps1` |
| Đặt lại môi trường cục bộ | `./scripts/reset-dev.sh` | `./scripts/reset-dev.ps1` |
| Chạy kiểm thử đầu cuối Backend | `./scripts/run-e2e.sh` | `./scripts/run-e2e.ps1` |
| Kiểm thử Realtime hai Backend process | `./scripts/run-realtime-multi-instance-e2e.sh` | `.\scripts\run-realtime-multi-instance-e2e.ps1 -TimeoutSeconds 300` |

Lệnh đặt lại môi trường xóa Docker volume theo cấu hình của lệnh; dùng `--keep-database` hoặc `-KeepDatabase` để giữ dữ liệu. Lệnh chạy E2E chỉ dừng các dịch vụ sau khi kiểm thử; Docker volume được giữ lại. Chỉ dùng `--remove-volumes` hoặc `-RemoveVolumes` khi chủ động yêu cầu xóa dữ liệu. Các tập lệnh dừng Backend dựa trên PID file do chính tập lệnh khởi chạy tạo ra, thay vì kết thúc mọi tiến trình đang chiếm cổng 8081.

## Cấu hình môi trường

Sao chép `backend/.env.template` thành `backend/.env`. Đặt `POSTGRES_PASSWORD` thành mật khẩu mạnh dành cho máy phát triển và đặt `SPRING_DATASOURCE_PASSWORD` cùng giá trị. Tạo `JWT_SECRET` bằng `openssl rand -hex 32`. Backend yêu cầu JWT secret có độ dài tối thiểu 32 byte UTF-8.

Hai tập lệnh khởi chạy đọc cấu hình từ `backend/.env` và kiểm tra những giá trị cần thiết trước khi chạy ứng dụng. Tệp môi trường, khóa riêng, tệp service account, `android/local.properties` và dữ liệu tải lên trong lúc chạy cần được giữ ngoài Git.

## Địa chỉ dịch vụ

| Dịch vụ | Địa chỉ phát triển |
|---|---|
| Backend API | `http://localhost:8081` |
| Swagger UI | `http://localhost:8081/swagger-ui/index.html` |
| Kiểm tra tình trạng | `http://localhost:8081/actuator/health` |
| PostgreSQL | `localhost:5432` |
| Redis | `localhost:6379` |
| RabbitMQ | `localhost:5672` |
| RabbitMQ Management | `http://localhost:15672` |
| Elasticsearch | `http://localhost:9200` |
| Mailpit SMTP | `localhost:1025` |
| Mailpit Web/API | `http://localhost:8025` |

## Chạy kiểm thử đầu cuối

Trên Linux hoặc macOS, chạy `./scripts/run-e2e.sh`; trên Windows, chạy `./scripts/run-e2e.ps1`. Hai tập lệnh tạo `backend/.env` từ mẫu khi tệp chưa có, kiểm tra các giá trị bắt buộc, xác thực cấu hình Docker Compose, khởi chạy hạ tầng và Backend, chờ health endpoint rồi chạy `e2eTest`. Tập lệnh dùng profile `e2e` để tách cấu hình E2E khỏi profile phát triển trong `backend/.env`; có thể chọn profile khác qua `E2E_SPRING_PROFILE` khi cần. Email xác minh được gửi đến Mailpit trong Docker Compose; bộ kiểm thử đọc thư qua API Mailpit rồi xác minh tài khoản qua API Backend trước khi đăng nhập. Broker realtime được tắt để bộ E2E tập trung kiểm tra REST API. Profile khác có thể được chọn riêng bằng biến `E2E_SPRING_PROFILE`. Nếu kiểm thử thất bại hoặc bị ngắt, phần dọn dẹp vẫn được thực hiện. Mặc định, Docker volume được giữ lại. Dùng `--remove-volumes` hoặc `-RemoveVolumes` để xóa dữ liệu sau khi chạy. Có thể thay đổi thời gian chờ bằng `--timeout` hoặc `-TimeoutSeconds`, và địa chỉ Backend bằng `--base-url` hoặc `-BaseUrl`.

## Kiểm thử Realtime nhiều tiến trình

Trên Linux, macOS hoặc WSL, chạy `bash scripts/run-realtime-multi-instance-e2e.sh --timeout 300` từ thư mục gốc repository. Trên Windows PowerShell, chạy `.\scripts\run-realtime-multi-instance-e2e.ps1 -TimeoutSeconds 300`; tập lệnh PowerShell chuyển tiếp tham số đến Bash của Git for Windows, vì vậy máy cần cài Git for Windows và có `bash.exe` trên PATH. Tập lệnh cần Java 21, Docker Compose, curl, Gradle wrapper và `backend/.env` đã có PostgreSQL password cùng JWT secret hợp lệ. Tập lệnh khởi chạy PostgreSQL, RabbitMQ, Redis, Elasticsearch và Mailpit; build Backend; sau đó chạy hai JVM trên hai cổng khác nhau với hai định danh RabbitMQ riêng. Kịch bản kiểm tra fan-out đến hai WebSocket session và giới hạn phân phối theo subscription của từng tiến trình.

Tập lệnh sử dụng profile `local` để giữ RabbitMQ hoạt động, chờ các dịch vụ phụ trợ sẵn sàng, lưu log tại `backend/build/multi-instance-e2e/` và báo cáo tại `backend/build/reports/tests/e2eTest/`. Khi kết thúc, hai Backend process do tập lệnh tạo được dừng. Các dịch vụ Docker Compose đã chạy từ trước được giữ nguyên; dịch vụ được khởi động trong lần kiểm thử được dừng riêng. Docker volume được bảo toàn.

## Kết nối Android với Backend

Mở thư mục `android/` trong Android Studio và cấu hình API base URL phù hợp. Trên Android Emulator, địa chỉ `10.0.2.2` thường được dùng để truy cập Backend đang chạy trên máy tính.


## Kiểm tra tài liệu và Easter egg

Kiểm tra liên kết Markdown, Hồ sơ diễn tiến và manifest bằng `python scripts/check-documentation.py`. Kiểm tra chuỗi phiên bản Easter egg, các mảnh chú thích bất hoạt và manifest độc lập bằng `python scripts/check-easter-egg.py`. Hai validator được chạy trong Documentation CI; các mảnh chú thích không được nạp vào ứng dụng hoặc build.
