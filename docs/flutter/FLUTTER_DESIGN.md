# Thiết kế kỹ thuật ứng dụng Flutter

**Nền tảng:** Flutter  
**Ngôn ngữ mã nguồn:** Dart  
**Ứng dụng:** `flutter/`

## Vai trò

Flutter cung cấp một ứng dụng di động độc lập, phát triển song song với Android Native tại `android/`. Cả hai ứng dụng giao tiếp với Backend Spring Boot qua các hợp đồng REST và WebSocket được duy trì ở cấp hệ thống.

## Ranh giới nền tảng

Mã nguồn Flutter, dependency, cấu hình build, kiểm thử và tài nguyên giao diện được quản lý trong `flutter/`. Android Native tiếp tục được quản lý trong `android/` theo Gradle và Java. Không đặt mã nguồn Flutter bên trong Android project hoặc dùng Flutter để thay thế ứng dụng Android hiện có.

## Cấu trúc mã nguồn

- `lib/`: điểm khởi chạy và mã ứng dụng Dart.
- `test/`: kiểm thử widget và logic Dart.
- `pubspec.yaml`: metadata ứng dụng và dependency.
- `analysis_options.yaml`: quy tắc phân tích Dart.

Khi chức năng phát triển, tổ chức mã theo feature và phân lớp presentation, application, domain, data. Chỉ bổ sung tầng hoặc package khi có nhu cầu được xác nhận trong mã nguồn.

## Cấu hình môi trường

Địa chỉ Backend phải được cung cấp theo cấu hình build hoặc cấu hình môi trường phát triển. Bí mật, token và khóa dịch vụ được lưu ngoài Git. Không ghi giá trị xác thực vào mã nguồn, tài liệu ví dụ hoặc tệp cấu hình được commit.

## Build và kiểm thử

Chạy từ thư mục `flutter/`:

```bash
flutter pub get
flutter analyze
flutter test
flutter build apk
```

GitHub Actions kiểm tra dependency resolution, phân tích Dart và kiểm thử Flutter khi có thay đổi trong `flutter/**` hoặc workflow Flutter CI. Kiểm thử trên thiết bị, tích hợp Backend, ký ứng dụng và phát hành lên cửa hàng cần được xác nhận trong quy trình tương ứng.
