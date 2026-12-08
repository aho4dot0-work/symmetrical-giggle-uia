# Bắt đầu phát triển dự án

Tài liệu này hướng dẫn chuẩn bị môi trường, cấu hình dịch vụ và chạy Backend cùng ứng dụng Android. Repository hiện gồm Backend Spring Boot và ứng dụng Android gốc. Thư mục Flutter được dành cho một ứng dụng riêng trong giai đoạn tiếp theo.

## Công cụ cần chuẩn bị

Máy phát triển cần có Java 21, Docker Engine hoặc Docker Desktop kèm Docker Compose, Android Studio, Android SDK, Git và OpenSSL. Android Studio cần cài đặt phiên bản SDK phù hợp với cấu hình của dự án.

## Cấu hình môi trường cục bộ

Tạo tệp cấu hình riêng từ mẫu có sẵn:

```bash
cp backend/.env.template backend/.env
```

Đặt `POSTGRES_PASSWORD` và `SPRING_DATASOURCE_PASSWORD` cùng một mật khẩu mạnh dành cho môi trường phát triển. Tạo giá trị `JWT_SECRET` bằng lệnh `openssl rand -hex 32`. Các giá trị trong tệp mẫu cần được thay bằng thông tin phù hợp trước khi khởi chạy dịch vụ. Tệp `backend/.env` chứa cấu hình riêng của máy phát triển và cần được giữ ngoài Git.

## Khởi chạy Backend

Trên Linux hoặc macOS, chạy:

```bash
./scripts/start-dev.sh
```

Trên Windows PowerShell, chạy:

```powershell
.\scripts\start-dev.ps1
```

Sau khi ứng dụng khởi động, API sử dụng địa chỉ `http://localhost:8081`. Giao diện Swagger UI nằm tại `http://localhost:8081/swagger-ui/index.html`, còn endpoint kiểm tra tình trạng dịch vụ nằm tại `http://localhost:8081/actuator/health`.

## Chạy ứng dụng Android

Mở thư mục `android/` bằng Android Studio. Cấu hình `chatappApiBaseUrl`, `google.web_client_id` và các khóa dịch vụ bên ngoài thông qua Gradle properties, biến môi trường hoặc tệp `android/local.properties`. Khi ứng dụng chạy trên Android Emulator và Backend chạy trên máy tính, địa chỉ `10.0.2.2` được dùng để truy cập dịch vụ từ máy chủ phát triển.

Hướng dẫn chi tiết về Android nằm trong [Tài liệu thiết kế Android](docs/android/DESIGN.md). Các tập lệnh hỗ trợ được mô tả tại [Hướng dẫn sử dụng scripts](scripts/README.md).
