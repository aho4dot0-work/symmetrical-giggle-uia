# Tra cứu lệnh nhanh trên Windows

Các lệnh dưới đây được chạy trong PowerShell tại thư mục gốc repository.

| Công việc | Lệnh |
|---|---|
| Tạo tệp môi trường Backend | `Copy-Item backend/.env.template backend/.env` |
| Khởi chạy Backend và Docker | `.\scripts\start-dev.ps1` |
| Kiểm tra Backend và hạ tầng | `.\scripts\health-check.ps1` |
| Hiển thị địa chỉ dịch vụ | `.\scripts\health-check.ps1 -Endpoints` |
| Dừng dịch vụ và giữ volume | `.\scripts\stop-dev.ps1` |
| Đặt lại dữ liệu và kết quả build | `.\scripts\reset-dev.ps1` |
| Đặt lại và giữ cơ sở dữ liệu | `.\scripts\reset-dev.ps1 -KeepDatabase` |
| Chạy kiểm thử đầu cuối Backend | `.\scripts\run-e2e.ps1` |
| Kiểm thử Realtime hai Backend process | `.\scripts\run-realtime-multi-instance-e2e.ps1 -TimeoutSeconds 300` |

## Địa chỉ dịch vụ

Backend API sử dụng `http://localhost:8081`. Swagger UI nằm tại `http://localhost:8081/swagger-ui/index.html`, còn health endpoint nằm tại `http://localhost:8081/actuator/health`. PostgreSQL sử dụng cổng `5432`, Redis sử dụng cổng `6379` và RabbitMQ sử dụng cổng `5672`.

## Android

Mở thư mục `android/` trong Android Studio và cấu hình thông tin theo môi trường phát triển. Khi Android Emulator kết nối đến Backend đang chạy trên cùng máy tính, sử dụng `10.0.2.2` thay cho `localhost`.
