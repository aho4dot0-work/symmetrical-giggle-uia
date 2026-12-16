# Hướng dẫn tập lệnh phát triển

Tài liệu này mô tả cách sử dụng các tập lệnh hỗ trợ môi trường phát triển Backend. Các lệnh được chạy từ thư mục gốc repository.

## Chuẩn bị ban đầu

Cài đặt Docker Engine cùng Docker Compose, JDK 27 cho Backend và Git. Có thể cài thêm curl để gọi các endpoint kiểm tra dịch vụ. Trên Windows, sử dụng PowerShell. Trên Linux, macOS hoặc WSL, sử dụng các tập lệnh shell.

Tạo tệp môi trường từ mẫu bằng lệnh PowerShell `Copy-Item backend\.env.template backend\.env` hoặc lệnh shell `cp backend/.env.template backend/.env`. Điền giá trị phù hợp cho máy phát triển. Trên hệ điều hành Unix, có thể cần cấp quyền thực thi cho Gradle wrapper bằng `chmod +x backend/gradlew`.

## Khởi chạy dịch vụ hạ tầng

Các dịch vụ hạ tầng được khai báo trong `backend/docker-compose.yml`. Có thể khởi chạy bằng lệnh:

```bash
docker compose -f backend/docker-compose.yml up -d
```

Kiểm tra container đang chạy bằng `docker compose -f backend/docker-compose.yml ps`. Xem nhật ký một dịch vụ bằng lệnh `docker logs --tail 200 postgres_db`, trong đó tên container cần khớp với cấu hình Compose hiện tại.

PostgreSQL, RabbitMQ, Redis và Elasticsearch sử dụng các cổng được cấu hình trong tệp môi trường. Khi thay đổi cổng, cần dùng cùng giá trị trong cấu hình Backend và công cụ kiểm tra.

## Khởi chạy Backend

Trên Windows, chạy `backend\gradlew.bat bootRun`. Trên Linux, macOS hoặc WSL, chạy `./backend/gradlew bootRun`. Tập lệnh `start-dev.ps1` và `start-dev.sh` thiết lập profile `local` trước khi khởi chạy ứng dụng. Profile này nạp cấu hình phát triển và điều chỉnh một số bước kiểm tra dịch vụ phù hợp với môi trường cục bộ.

Có thể build ứng dụng bằng `./backend/gradlew clean build`. Tệp JAR được tạo trong `backend/build/libs/`; tên tệp phụ thuộc cấu hình phiên bản của dự án.

## Migration cơ sở dữ liệu

Flyway thực hiện migration khi ứng dụng khởi động theo cấu hình Backend. Lịch sử migration được lưu trong bảng `flyway_schema_history` của PostgreSQL. Khi cần xác minh các migration đã chạy, truy vấn bảng này trong cơ sở dữ liệu phát triển.

## Kiểm thử

Chạy unit test và integration test bằng `./backend/gradlew test`. Bộ kiểm thử đầu cuối được chạy bằng `./backend/gradlew e2eTest` và có thể cần một Backend đang hoạt động cùng các dịch vụ hạ tầng. Địa chỉ máy chủ có thể được truyền qua biến môi trường `BASE_URL` hoặc Gradle property `baseUrl`.

Tập lệnh `run-e2e.sh` và `run-e2e.ps1` điều phối việc kiểm tra cấu hình, khởi chạy hạ tầng, Backend, chờ health endpoint và chạy bộ kiểm thử. Tệp `backend/.env` được chuẩn bị trước khi Docker Compose đọc biến cấu hình. Profile `e2e` gửi email xác minh đến Mailpit; bộ kiểm thử đọc thư qua API Mailpit rồi xác minh tài khoản qua API Backend trước khi kiểm tra các luồng đăng nhập. Cả hai tập lệnh đều thực hiện dọn dẹp khi kiểm thử thành công, thất bại hoặc bị ngắt; mã thoát của kiểm thử được giữ để CI nhận biết kết quả.

Sau khi chạy E2E, Docker container được dừng và Docker volume được giữ lại để bảo toàn dữ liệu phát triển. Chỉ khi truyền `--remove-volumes` trên shell hoặc `-RemoveVolumes` trên PowerShell, tập lệnh mới xóa volume. Tham số `--base-url` hoặc `-BaseUrl` xác định địa chỉ Backend dùng cho kiểm tra sức khỏe và kiểm thử; `--timeout` hoặc `-TimeoutSeconds` điều chỉnh thời gian chờ.

## Kiểm thử Realtime nhiều tiến trình

Tập lệnh `scripts/run-realtime-multi-instance-e2e.sh` khởi chạy hai tiến trình Backend JVM độc lập để kiểm tra RabbitMQ fan-out và WebSocket session registry ở ranh giới tiến trình. Trên Windows, có thể gọi cùng kịch bản qua `scripts/run-realtime-multi-instance-e2e.ps1`; tập lệnh PowerShell chuyển tiếp tham số đến Bash của Git for Windows. Hai ứng dụng dùng chung các dịch vụ Docker Compose, chạy trên hai cổng HTTP và sử dụng hai giá trị `APP_REALTIME_BROKER_INSTANCE_ID` khác nhau.

Chạy từ thư mục gốc repository. Trên Linux, macOS hoặc WSL:

```bash
bash scripts/run-realtime-multi-instance-e2e.sh --timeout 300
```

Trên Windows PowerShell:

```powershell
.\scripts\run-realtime-multi-instance-e2e.ps1 -TimeoutSeconds 300
```

Windows cần Git for Windows và `bash.exe` trên PATH.

Tập lệnh sử dụng profile `local` để bật tích hợp RabbitMQ, cấu hình Mailpit cho email xác minh, chờ PostgreSQL, RabbitMQ, Redis, Elasticsearch và Mailpit sẵn sàng trước khi chạy Backend. Tập lệnh dừng hai JVM do nó khởi chạy và chỉ dừng các dịch vụ Docker Compose được khởi động trong lần chạy hiện tại. Docker volume tiếp tục được giữ lại. Nhật ký hai tiến trình và báo cáo kiểm thử nằm trong `backend/build/multi-instance-e2e/` và `backend/build/reports/tests/e2eTest/`.
