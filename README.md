# Ứng dụng trò chuyện

Dự án gồm máy chủ Backend Spring Boot, ứng dụng Android Native viết bằng Java và ứng dụng Flutter viết bằng Dart. Android Native và Flutter là hai client độc lập, sử dụng chung Backend và hợp đồng giao tiếp. Flutter Web được dùng làm desktop target của ứng dụng Flutter; repository không bao gồm một website độc lập.

## Cấu trúc repository

| Thư mục | Nội dung |
|---|---|
| `backend/` | Máy chủ Spring Boot, các miền nghiệp vụ, lưu trữ dữ liệu, migration và thành phần hạ tầng |
| `android/` | Ứng dụng Android Native |
| `flutter/` | Ứng dụng Flutter độc lập |
| `docs/` | Tài liệu nền tảng và Hồ sơ diễn tiến |
| `guide/` | Hướng dẫn cài đặt, chạy, kiểm thử và tích hợp |
| [maintenance/](maintenance/README.md) | Nguyên tắc và hướng dẫn bảo trì repository |
| `scripts/` | Các tập lệnh hỗ trợ phát triển và kiểm tra repository |

## Ngôn ngữ mã nguồn

Danh sách ngôn ngữ mà GitHub nhận diện trong repository có thể xem trực tiếp qua [GitHub Languages API](https://api.github.com/repos/rango-udi/symmetrical-giggle/languages). API trả về JSON gồm tên ngôn ngữ và số byte mã nguồn được phân loại cho từng ngôn ngữ. Đây là thống kê mã nguồn của repository, không phải danh sách ngôn ngữ mà các ứng dụng tuyên bố hỗ trợ. Cách đọc và truy vấn dữ liệu được trình bày trong [Hướng dẫn dành cho thành viên mới](guide/NEWCOMER_GUIDE.md).

## Môi trường phát triển

Backend sử dụng Java 27, Gradle wrapper 9.8.2 và Spring Boot 4.2.0. Docker Engine cùng Docker Compose cung cấp các dịch vụ hạ tầng phục vụ môi trường phát triển. WatchDog ghi response của Backend vào file JSONL trong `logs/watchdog/`; Flutter và Android không thuộc phạm vi logging này. Xem [Tài liệu kỹ thuật WatchDog](docs/technical/WATCHDOG_LOGGING.md) và [Hướng dẫn vận hành WatchDog](guide/WATCHDOG_OPERATIONS.md). Android Native được xây dựng bằng Android Studio và Android SDK. Flutter sử dụng Flutter SDK cùng Dart SDK. Git được sử dụng để quản lý mã nguồn.

## Khởi chạy Backend

Sao chép `backend/.env.template` thành `backend/.env`, sau đó điền thông tin kết nối phù hợp với môi trường máy cá nhân. Hướng dẫn cấu hình và khởi chạy được trình bày trong [Thiết lập môi trường phát triển](guide/DEVELOPMENT_SETUP.md). Tệp môi trường lưu cấu hình dành cho từng máy phát triển và cần được giữ ngoài lịch sử Git.

## Chạy ứng dụng Android

Mở thư mục `android/` bằng Android Studio. Cấu hình Google Web Client ID trong `android/local.properties`; API base URL dùng Gradle property `chatappApiBaseUrl` hoặc `CHATAPP_API_BASE_URL`. Android Emulator kết nối Backend local qua `10.0.2.2`. Xem [Hướng dẫn Android](guide/ANDROID_SETUP.md).

## Chạy ứng dụng Flutter

Chạy các lệnh sau từ thư mục `flutter/`:

```bash
flutter pub get
flutter run
```

Kiểm tra mã nguồn và widget test bằng `flutter analyze` và `flutter test`. Chi tiết kiến trúc nằm trong [Tài liệu kỹ thuật Flutter](docs/flutter/FLUTTER_DESIGN.md).

## Kiến trúc và trạng thái triển khai

Backend được tổ chức thành một ứng dụng Spring Boot duy nhất, chia theo năng lực nghiệp vụ và các lớp trách nhiệm. Có thể tìm hiểu cách tổ chức này trong [Tổng quan kiến trúc](docs/architecture/OVERVIEW.md), [Danh mục trạng thái hệ thống](docs/status/README.md) và [Các quyết định kiến trúc](docs/architecture/decisions/README.md).

Chức năng nhắn tin thời gian thực đã được tích hợp giữa Backend và Android. Trạng thái triển khai, giới hạn hiện tại và công việc cần hoàn thiện được ghi thành hồ sơ có phiên bản trong [Danh mục Hồ sơ diễn tiến](docs/records/README.md). Thiết kế giao thức và trình tự xử lý được trình bày trong [Kiến trúc nhắn tin thời gian thực](docs/architecture/REALTIME_MESSAGING.md).

## Tài liệu dự án

[Hướng dẫn phát triển và sử dụng ứng dụng](guide/README.md) tập hợp quy trình thiết lập môi trường, Android Studio, Emulator, localhost, cài APK, ngrok, Firebase, Flutter và kiểm thử. [Bộ nguyên tắc biên soạn và bảo trì tài liệu](maintenance/documentation/DOCUMENTATION_PRINCIPLES.md) tập hợp các quy tắc áp dụng cho toàn bộ tài liệu Markdown. Các hướng dẫn chi tiết được lưu trong [thư mục bảo trì tài liệu](maintenance/documentation/README.md).

Tài liệu được chia thành hai nhóm lớn: [Tài liệu kỹ thuật](docs/technical/README.md) mô tả kiến trúc, API, dữ liệu, mã nguồn, môi trường và kiểm thử; [Tài liệu chức năng và nghiệp vụ](docs/business/README.md) mô tả mục tiêu sản phẩm, vai trò người dùng, quy trình và hành vi chức năng. [Danh mục tài liệu](docs/README.md) là điểm bắt đầu để tra cứu toàn bộ nội dung. [Quy chuẩn biên soạn và quản lý tài liệu](docs/standards/DOCUMENTATION_GOVERNANCE.md) quy định cách phân loại và duy trì tài liệu nền tảng cùng Hồ sơ diễn tiến. [Quy tắc quan hệ hồ sơ cập nhật và tài liệu thành phần](maintenance/documentation/RECORD_ASSOCIATION_AND_VERSIONING.md) yêu cầu mỗi đợt có một hồ sơ update làm bản ghi gốc và checklist kế thừa cùng phiên bản.

## Bản quyền và giấy phép

Dự án được rango-udi quản lý tại [GitHub](https://github.com/rango-udi). Thông tin quyền tác giả đối với những nội dung do rango-udi tạo ra hoặc sở hữu hợp pháp được ghi trong tệp [COPYRIGHT](COPYRIGHT). Dự án được phân phối theo GNU GPL phiên bản 3; điều khoản được trình bày trong [LICENSE](LICENSE). Các thư viện và đóng góp của bên thứ ba tiếp tục tuân theo quyền và thông báo bản quyền tương ứng.
