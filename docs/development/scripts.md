# Hướng dẫn tập lệnh phát triển

Tài liệu này mô tả cách sử dụng các tập lệnh hỗ trợ môi trường phát triển Backend. Các lệnh được chạy từ thư mục gốc repository.

## Chuẩn bị ban đầu

Cài đặt Docker Engine cùng Docker Compose, Java 21 và Git. Có thể cài thêm curl để gọi các endpoint kiểm tra dịch vụ. Trên Windows, sử dụng PowerShell. Trên Linux, macOS hoặc WSL, sử dụng các tập lệnh shell.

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

Tập lệnh `run-e2e.sh` và `run-e2e.ps1` điều phối việc khởi chạy hạ tầng, Backend, chờ health endpoint và chạy bộ kiểm thử. Sau khi hoàn tất, tập lệnh dọn tiến trình và tài nguyên Docker theo cấu hình của nó.

## Swagger và OpenAPI

Khi Backend đang chạy, Swagger UI được cung cấp tại `http://localhost:8081/swagger-ui/index.html`. Tài liệu OpenAPI dạng JSON nằm tại `http://localhost:8081/v3/api-docs`. Có thể dùng hai địa chỉ này để kiểm tra các endpoint được ứng dụng công bố.

## Android

Ứng dụng Android được mở và build qua Android Studio hoặc Gradle wrapper trong thư mục `android/`. Cấu hình địa chỉ Backend phù hợp với emulator hoặc thiết bị thật. Trên Android Emulator, địa chỉ `10.0.2.2` thường được dùng để truy cập máy chủ đang chạy trên máy tính.
