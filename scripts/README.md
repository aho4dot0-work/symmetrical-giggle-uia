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

Lệnh đặt lại môi trường có thể xóa Docker volume chứa dữ liệu cục bộ. Trước khi sử dụng, hãy đọc nội dung tập lệnh và xác nhận dữ liệu cần giữ lại.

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

## Kết nối Android với Backend

Mở thư mục `android/` trong Android Studio và cấu hình API base URL phù hợp. Trên Android Emulator, địa chỉ `10.0.2.2` thường được dùng để truy cập Backend đang chạy trên máy tính.

## Tình trạng nhắn tin thời gian thực

Backend và Android đã tích hợp kết nối WebSocket có xác thực để phân phối sự kiện tin nhắn. Android sử dụng REST để tải lịch sử và đối chiếu dữ liệu sau khi kết nối lại. Bộ quản lý phiên hiện lưu trong bộ nhớ của một tiến trình; triển khai nhiều bản sao Backend cần bổ sung cơ chế phân phối sự kiện dùng chung. Chi tiết được trình bày trong [tài liệu nhắn tin thời gian thực](../docs/architecture/realtime-messaging.md).
