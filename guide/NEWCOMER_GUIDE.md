# Hướng dẫn dành cho thành viên mới

Tài liệu này giúp người mới tham gia làm quen với repository, chuẩn bị môi trường và chạy các thành phần chính. Dự án gồm Backend Spring Boot, ứng dụng Android Native và ứng dụng Flutter.

## Tìm hiểu cấu trúc repository

| Đường dẫn | Nội dung |
|---|---|
| `backend/` | Ứng dụng Spring Boot, các miền nghiệp vụ, REST API, lưu trữ và cấu hình hạ tầng |
| `android/` | Ứng dụng Android Native |
| `flutter/` | Ứng dụng Flutter độc lập |
| `docs/` | Tài liệu nền tảng và nghiệp vụ |
| `guide/` | Hướng dẫn thao tác |
| `scripts/` | Tập lệnh phát triển Backend và hạ tầng |
| `maintenance/` | Quy trình và hướng dẫn bảo trì repository |

Nên bắt đầu từ [Tổng quan kiến trúc](../docs/architecture/OVERVIEW.md), [Các miền nghiệp vụ](../docs/architecture/BOUNDED_CONTEXTS.md) và [Cấu trúc repository](../docs/architecture/PROJECT_STRUCTURE.md). Những tài liệu này giúp hiểu cách các phần của hệ thống được phân chia và phối hợp.

## Tra cứu ngôn ngữ mã nguồn

Để xem những ngôn ngữ GitHub nhận diện trong repository, mở [GitHub Languages API](https://api.github.com/repos/rango-udi/symmetrical-giggle/languages). Endpoint trả về một JSON object; mỗi khóa là tên ngôn ngữ và giá trị là số byte mã nguồn được GitHub phân loại cho ngôn ngữ đó. Vì vậy, đây là dữ liệu thống kê mã nguồn của repository, không phải danh sách ngôn ngữ mà Backend, Android Native hoặc Flutter hỗ trợ trong sản phẩm.

Có thể truy vấn từ terminal bằng cURL:

```bash
curl -L -H "Accept: application/vnd.github+json" "https://api.github.com/repos/rango-udi/symmetrical-giggle/languages"
```

Trên Windows PowerShell:

```powershell
Invoke-RestMethod -Uri "https://api.github.com/repos/rango-udi/symmetrical-giggle/languages" -Headers @{ Accept = "application/vnd.github+json" }
```

Repository công khai có thể truy vấn endpoint này mà không cần access token. Giá trị trả về là số byte, không phải phần trăm; GitHub dùng dữ liệu phân loại mã nguồn của repository để tạo thống kê Languages.

## Chuẩn bị môi trường

Phát triển Backend cần JDK 27, Gradle wrapper 9.8.1, Docker có Docker Compose và Git. Phát triển Android cần thêm Android Studio cùng Android SDK. Danh sách công cụ và yêu cầu phiên bản được trình bày trong [Yêu cầu môi trường](ENVIRONMENT_REQUIREMENTS.md).

## Cấu hình và khởi chạy Backend

Tạo tệp cấu hình cục bộ từ mẫu:

```bash
cp backend/.env.template backend/.env
```

Điền thông tin dịch vụ phù hợp với máy phát triển rồi chạy:

```bash
./scripts/start-dev.sh
```

Trên Windows PowerShell, dùng lệnh:

```powershell
Copy-Item backend/.env.template backend/.env
.\scripts\start-dev.ps1
```

Backend cung cấp API tại `http://localhost:8081`. Swagger UI nằm tại `http://localhost:8081/swagger-ui/index.html`, còn endpoint kiểm tra sức khỏe là `http://localhost:8081/actuator/health`.

## Chạy Android

Mở thư mục `android/` trong Android Studio. Cấu hình Google Web Client ID trong Gradle properties, biến môi trường hoặc `android/local.properties`. API base URL được cấu hình bằng Gradle property `chatappApiBaseUrl` hoặc `CHATAPP_API_BASE_URL`; không đặt giá trị này trong `android/local.properties`. Dùng `-PchatappApiBaseUrl=...` để chọn endpoint cho một lần build. Khi Android Emulator kết nối Backend trên máy tính, dùng `10.0.2.2`. Xem [Hướng dẫn Android](ANDROID_SETUP.md).

Chi tiết cấu trúc và cấu hình Android nằm trong [Tài liệu kỹ thuật Android](../docs/android/DESIGN.md).

## Chạy Flutter

Từ thư mục `flutter/`, chạy `flutter pub get`, `flutter run`, `flutter analyze` và `flutter test`. Tham khảo [Tài liệu kỹ thuật Flutter](../docs/flutter/FLUTTER_DESIGN.md).

## Chạy kiểm thử

Có thể chạy kiểm thử đầu cuối bằng `./scripts/run-e2e.sh` trên Linux/macOS hoặc `./scripts/run-e2e.ps1` trên Windows. Hai tập lệnh giữ lại Docker volume sau khi chạy; chỉ dùng tùy chọn xóa volume khi chủ động muốn loại bỏ dữ liệu phát triển. Chi tiết tham số nằm trong [Hướng dẫn sử dụng tập lệnh](../scripts/README.md).

Kiểm thử Backend nằm trong `backend/src/test/`; kiểm thử đầu cuối nằm trong `backend/src/e2eTest/`. Kiểm thử JVM của Android nằm trong `android/app/src/test/`, còn kiểm thử instrumentation nằm trong `android/app/src/androidTest/`. Các lệnh chạy được trình bày trong [Hướng dẫn kiểm thử](TESTING.md).

## Cách hoạt động của nhắn tin

Android dùng REST để gửi tin nhắn và tải lịch sử. WebSocket có xác thực chuyển sự kiện tin nhắn đến các thiết bị đang kết nối. Khi kết nối được khôi phục, ứng dụng tải lịch sử gần nhất qua REST để đối chiếu dữ liệu. Chi tiết kỹ thuật nằm trong [Tài liệu nhắn tin thời gian thực](../docs/architecture/REALTIME_MESSAGING.md).
