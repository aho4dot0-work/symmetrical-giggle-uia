# Hướng dẫn tích hợp PowerShell trên Windows

Các tập lệnh phát triển của repository có thể chạy trực tiếp bằng PowerShell. Quy trình hướng dẫn trong tài liệu này sử dụng Docker Desktop, Java và Git for Windows.

## Công cụ cần chuẩn bị

Máy phát triển Backend cần JDK 27, Docker Desktop có bật Docker Compose và Git for Windows. Android Studio cùng Android SDK chỉ cần khi làm việc với ứng dụng Android; Gradle JDK Android được cấu hình độc lập.

## Khởi chạy Backend

Tạo tệp môi trường từ mẫu và điền các giá trị dành cho máy phát triển:

```powershell
Copy-Item backend/.env.template backend/.env
```

Sau đó chạy:

```powershell
.\scripts\start-dev.ps1
```

Tập lệnh khởi chạy các dịch vụ trong `backend/docker-compose.yml`, sau đó chạy ứng dụng Spring Boot với profile `local`.

## Kiểm tra và dừng dịch vụ

```powershell
.\scripts\health-check.ps1 -Endpoints
.\scripts\stop-dev.ps1
```

Lệnh dừng dịch vụ giữ lại Docker volume của cơ sở dữ liệu. Khi cần tạo lại dữ liệu cục bộ, sử dụng `.\scripts\reset-dev.ps1`. Tham số `-KeepDatabase` giúp giữ lại volume cơ sở dữ liệu.

## Chạy kiểm thử đầu cuối

Chạy `./scripts/run-e2e.ps1` để chuẩn bị cấu hình, khởi chạy dịch vụ, chờ Backend sẵn sàng và thực hiện kiểm thử đầu cuối. Docker volume được giữ lại sau khi chạy. Tham số `-RemoveVolumes` chỉ được dùng khi chủ động yêu cầu xóa dữ liệu; `-BaseUrl` và `-TimeoutSeconds` điều chỉnh địa chỉ cùng thời gian chờ.

## Kiểm thử Realtime nhiều tiến trình

Sau khi cấu hình `backend/.env`, chạy lệnh sau trong PowerShell:

```powershell
.\scripts\run-realtime-multi-instance-e2e.ps1 -TimeoutSeconds 300
```

Tập lệnh PowerShell chuyển tiếp kịch bản đến Bash của Git for Windows. Cần bảo đảm `bash.exe` có trên PATH. Hai Backend JVM dùng chung PostgreSQL và RabbitMQ, đồng thời chạy trên hai cổng cùng hai định danh broker không trùng lặp. Docker volume được giữ lại sau khi kiểm thử.

## Cấu hình Android

Mở `android/` trong Android Studio. Đặt `google.web_client_id` và khóa nhà cung cấp bên ngoài qua Gradle properties, biến môi trường hoặc `android/local.properties`. API base URL dùng Gradle property `chatappApiBaseUrl` hoặc `CHATAPP_API_BASE_URL`, không dùng `android/local.properties`; tham số `-PchatappApiBaseUrl=...` ghi đè endpoint theo lần build. Android Emulator truy cập Backend trên máy tính qua `10.0.2.2`.

## Xử lý sự cố thường gặp

Khi Docker service khởi chạy lỗi, kiểm tra Docker Desktop và kết quả của lệnh `docker compose version`. Khi Gradle gặp lỗi tải dependency, kiểm tra kết nối mạng và Gradle JDK. Khi Android chưa kết nối được Backend, kiểm tra health endpoint và địa chỉ máy chủ phù hợp với emulator hoặc thiết bị thật. Nhật ký khởi chạy Backend được lưu trong `logs/backend.log` theo cấu hình tập lệnh.
