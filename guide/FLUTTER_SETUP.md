# Thiết lập Flutter SDK và chạy ứng dụng

Cài Flutter SDK stable theo [hướng dẫn chính thức](https://docs.flutter.dev/get-started/install), cấu hình Flutter và Dart trên PATH, sau đó xác minh:

~~~bash
flutter doctor -v
~~~

Nếu phát triển Flutter cho Android, cài Android Studio, Android SDK Platform-Tools và Android Emulator. Từ thư mục flutter/, chạy:

~~~bash
flutter pub get
flutter devices
flutter run
flutter analyze
flutter test
~~~

Chọn thiết bị từ flutter devices nếu có nhiều target. Xem [Tài liệu kỹ thuật Flutter](../docs/flutter/FLUTTER_DESIGN.md).