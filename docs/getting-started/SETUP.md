# Thiết lập môi trường phát triển

## Lấy mã nguồn

Sao chép repository về máy và chuyển vào thư mục dự án:

```bash
git clone <repository-url>
cd symmetrical-giggle
```

Danh sách công cụ cần chuẩn bị được trình bày trong [Yêu cầu môi trường](REQUIREMENTS.md). Hướng dẫn dành cho thành viên mới nằm trong [Hướng dẫn bắt đầu dành cho thành viên mới](NEWCOMER_GUIDE.md).

## Cấu hình Backend

Tạo tệp cấu hình cục bộ. Trên Linux hoặc macOS, chạy:

```bash
cp backend/.env.template backend/.env
```

Trên Windows PowerShell, chạy:

```powershell
Copy-Item backend/.env.template backend/.env
```

Điền thông tin cơ sở dữ liệu, bộ nhớ đệm, message broker, email và JWT theo các trường trong tệp mẫu. Tệp `backend/.env` chứa cấu hình của máy phát triển.

## Khởi chạy hạ tầng và Backend

Trên Linux hoặc macOS:

```bash
./scripts/start-dev.sh
```

Trên Windows PowerShell:

```powershell
.\scripts\start-dev.ps1
```

Các tập lệnh khởi chạy dịch vụ Docker Compose và ứng dụng Spring Boot. Có thể kiểm tra trạng thái bằng `./scripts/health-check.sh` hoặc `./scripts/health-check.ps1`.

## Cấu hình Android

Mở thư mục `android/` trong Android Studio. Đặt `chatappApiBaseUrl` và `google.web_client_id` trong Gradle properties, biến môi trường hoặc `android/local.properties`. Android Emulator thường truy cập máy chủ trên máy tính qua `10.0.2.2`. Với thiết bị thật, sử dụng địa chỉ mạng nội bộ có thể truy cập hoặc endpoint HTTPS đã cấu hình.

## Các địa chỉ hữu ích

Backend health nằm tại `http://localhost:8081/actuator/health`. Swagger UI nằm tại `http://localhost:8081/swagger-ui/index.html`.

## Chạy kiểm thử đầu cuối

Chạy `./scripts/run-e2e.sh` trên Linux/macOS hoặc `./scripts/run-e2e.ps1` trên Windows PowerShell. Tập lệnh chuẩn bị cấu hình, khởi chạy dịch vụ, chờ Backend sẵn sàng và thực hiện bộ kiểm thử đầu cuối. Sau khi hoàn tất, container được dừng và dữ liệu trong Docker volume được giữ lại. Chỉ truyền `--remove-volumes` hoặc `-RemoveVolumes` khi chủ động muốn xóa dữ liệu dịch vụ. Profile E2E sử dụng Mailpit trong Docker Compose để nhận email xác minh; dịch vụ này chỉ được dùng cho kiểm thử và không thay thế máy chủ SMTP của môi trường phát triển thông thường.

## Dừng và đặt lại môi trường

Dùng các tập lệnh `scripts/stop-dev.*` để dừng Backend và hạ tầng trong khi vẫn giữ Docker volume chứa dữ liệu. Khi cần tạo lại dữ liệu cục bộ, sử dụng `scripts/reset-dev.*` sau khi đọc các tùy chọn của tập lệnh. Tham số `--keep-database` hoặc `-KeepDatabase` giúp giữ lại volume cơ sở dữ liệu.


## Thiết lập Flutter

Cài đặt Flutter SDK stable và xác nhận môi trường bằng `flutter doctor`. Từ project root, chạy:

```bash
cd flutter
flutter pub get
flutter analyze
flutter test
flutter run
```

Mở thư mục `flutter/` trong IDE có hỗ trợ Dart và Flutter khi phát triển giao diện. Trước khi phát triển màn hình sản phẩm, chọn desktop target và tạo platform scaffold từ thư mục `flutter/`. Ví dụ, với Flutter Web chạy:

```bash
flutter create --platforms=web .
flutter devices
flutter run -d chrome
```

Với runner native, thay `web` bằng `windows`, `macos` hoặc `linux` phù hợp với hệ điều hành build. Kiểm tra `flutter devices` và khởi chạy target trước khi bắt đầu nghiệm thu. Hướng dẫn kiến trúc và bằng chứng giao diện nằm trong [Tài liệu kỹ thuật Flutter](../flutter/FLUTTER_DESIGN.md).
