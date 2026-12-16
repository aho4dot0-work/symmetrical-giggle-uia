# Yêu cầu môi trường phát triển

## Backend

Backend cần JDK 27 và Gradle wrapper 9.9.2 đi kèm trong thư mục `backend/`. JDK 27 là bản phát hành non-LTS, dự kiến kết thúc cập nhật vào tháng 3/2027; cần lập kế hoạch nâng cấp trước thời điểm đó. Spring Boot 4.2.0 đã công bố tương thích đến Java 27. JDK 27 là non-LTS, Oracle dự kiến cung cấp cập nhật đến tháng 3/2027; cân nhắc mốc này khi lên kế hoạch vận hành dài hạn. Docker Engine hoặc Docker Desktop cùng Docker Compose được dùng để chạy các dịch vụ hạ tầng. Git phục vụ quản lý mã nguồn. Lần build đầu tiên cần kết nối mạng để tải dependency từ Gradle và Maven repository.

## Android

Phát triển Android cần Android Studio có Gradle JDK tương thích Android Gradle Plugin 9.2.1; repository dùng Gradle wrapper 9.4.1, Compile SDK 36, Target SDK 36 và Minimum SDK 24. Cài Android SDK Platform 36 cùng Platform-Tools. Android SDK cùng platform tools cần đáp ứng cấu hình trong `android/app/build.gradle.kts`. JDK sử dụng khi build cần tương thích với Android Gradle Plugin; nên dùng Gradle JDK đã cấu hình trong Android Studio. Việc chạy ứng dụng và kiểm thử instrumentation cần trình giả lập hoặc thiết bị Android.

## Cấu hình cục bộ

Sao chép `backend/.env.template` thành `backend/.env` và điền thông tin dịch vụ cùng khóa bí mật dành cho môi trường phát triển. Android nhận cấu hình theo môi trường qua Gradle properties, biến môi trường hoặc tệp `android/local.properties`. Thông tin xác thực, khóa riêng, tệp service account và dữ liệu người dùng tải lên cần được quản lý ngoài mã nguồn.

## Flutter

Phát triển ứng dụng Flutter cần Flutter SDK stable cùng Dart SDK đi kèm. Cần có Android SDK và thiết bị Android hoặc Android Emulator để chạy ứng dụng trên Android. Nghiệm thu giao diện desktop cần một target đã được tạo trong project: Chrome và web scaffold cho Flutter Web, hoặc toolchain tương ứng với runner native Windows, macOS hay Linux. Kiểm tra môi trường và target bằng `flutter doctor -v` và `flutter devices`; dependency được khai báo trong `flutter/pubspec.yaml`.
