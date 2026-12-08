# Yêu cầu môi trường phát triển

## Backend

Backend cần Java 21 trở lên và Gradle wrapper đi kèm trong thư mục `backend/`. Docker Engine hoặc Docker Desktop cùng Docker Compose được dùng để chạy các dịch vụ hạ tầng. Git phục vụ quản lý mã nguồn. Lần build đầu tiên cần kết nối mạng để tải dependency từ Gradle và Maven repository.

## Android

Phát triển Android cần Android Studio tương thích với phiên bản Android Gradle Plugin trong repository. Android SDK cùng platform tools cần đáp ứng cấu hình trong `android/app/build.gradle.kts`. JDK sử dụng khi build cần tương thích với Android Gradle Plugin; nên dùng Gradle JDK đã cấu hình trong Android Studio. Việc chạy ứng dụng và kiểm thử instrumentation cần trình giả lập hoặc thiết bị Android.

## Flutter

Thư mục `flutter/` hiện dành cho ứng dụng trong tương lai. Yêu cầu Flutter SDK và Dart sẽ được bổ sung khi ứng dụng được khởi tạo.

## Cấu hình cục bộ

Sao chép `backend/.env.template` thành `backend/.env` và điền thông tin dịch vụ cùng khóa bí mật dành cho môi trường phát triển. Android nhận cấu hình riêng qua Gradle properties, biến môi trường hoặc tệp `android/local.properties`. Thông tin xác thực, khóa riêng, tệp service account và dữ liệu người dùng tải lên cần được quản lý ngoài mã nguồn.
