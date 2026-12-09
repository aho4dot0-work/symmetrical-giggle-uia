# Ứng dụng Flutter

Thư mục này chứa ứng dụng Flutter độc lập, được phát triển song song với ứng dụng Android Native trong `android/`. Hai ứng dụng sử dụng chung Backend và hợp đồng API, đồng thời duy trì mã nguồn, cấu hình build, kiểm thử và vòng đời phát hành theo nền tảng.

## Yêu cầu môi trường

Cài đặt Flutter SDK trên stable channel và cấu hình Android SDK để chạy ứng dụng trên Android Emulator hoặc thiết bị Android. Xác nhận môi trường bằng:

```bash
flutter doctor
```

## Khởi chạy

Chạy các lệnh từ thư mục `flutter/`:

```bash
flutter pub get
flutter run
```

## Kiểm tra chất lượng

```bash
flutter analyze
flutter test
```

## Kiến trúc và tích hợp

Tài liệu kiến trúc nằm trong [FLUTTER_DESIGN.md](../docs/flutter/FLUTTER_DESIGN.md). Địa chỉ Backend được cung cấp qua cấu hình build theo môi trường; không lưu token, mật khẩu hoặc khóa dịch vụ trong Git. Hợp đồng API và quy tắc nghiệp vụ được dùng chung với Backend, không sao chép logic nghiệp vụ máy chủ vào ứng dụng.
