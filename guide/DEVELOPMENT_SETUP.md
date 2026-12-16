# Thiết lập môi trường phát triển

## Chuẩn bị công cụ

Cài Git, JDK 27 cho Backend, Docker Engine hoặc Docker Desktop cùng Docker Compose, Android Studio và Android SDK. Android Native tiếp tục sử dụng Gradle JDK tương thích Android Gradle Plugin, không bị nâng toolchain theo Backend. Android Native dùng Android Gradle Plugin 9.2.1, Gradle wrapper 9.4.1, Compile SDK 36 và Minimum SDK 24. Flutter SDK stable cần thiết khi phát triển Flutter. Xem [Yêu cầu môi trường](ENVIRONMENT_REQUIREMENTS.md).

## Lấy mã nguồn

~~~bash
git clone https://github.com/rango-udi/symmetrical-giggle.git
cd symmetrical-giggle
~~~

## Cấu hình Backend

Tạo backend/.env từ backend/.env.template bằng cp trên Linux/macOS hoặc Copy-Item trên PowerShell. Đặt POSTGRES_PASSWORD và SPRING_DATASOURCE_PASSWORD cùng giá trị. Tạo JWT_SECRET bằng openssl rand -hex 32. Giữ tệp backend/.env ngoài Git.

## Khởi chạy Backend

Từ repository root, chạy ./scripts/start-dev.sh trên Linux/macOS hoặc .\scripts\start-dev.ps1 trên Windows PowerShell. Backend sử dụng cổng 8081. Kiểm tra tại http://localhost:8081/actuator/health; Swagger UI tại http://localhost:8081/swagger-ui/index.html. Dùng scripts/stop-dev.sh hoặc scripts/stop-dev.ps1 để dừng dịch vụ và giữ Docker volume.

## Chạy Android

Mở thư mục android/ trong Android Studio. Bổ sung google.web_client_id vào android/local.properties; giữ lại sdk.dir do Android Studio tạo. Để cài lên Emulator và kết nối Backend local, từ android/ chạy:

~~~bash
./gradlew installDebug
~~~

Trên Windows dùng .\gradlew.bat installDebug. API URL được đóng gói vào BuildConfig tại thời điểm build; thay đổi URL cần build và cài lại. Khi dùng Android Emulator, mặc định là http://10.0.2.2:8081/. Với thiết bị thật hoặc ngrok, đặt CHATAPP_API_BASE_URL trong môi trường của terminal trước khi chạy Gradle; biến môi trường được ưu tiên hơn Gradle properties. Không cần sửa mã nguồn hoặc android/gradle.properties.

Tiếp tục theo [Thiết lập Android](ANDROID_SETUP.md), [Android Emulator](ANDROID_EMULATOR.md) và [Kết nối localhost](EMULATOR_LOCALHOST.md).

## Firebase và thiết bị thật

Google Sign-In cần Firebase Android config, Web Client ID và Firebase Admin service account cho Backend. Xem [Hướng dẫn Firebase](FIREBASE_SETUP.md). Điện thoại thật dùng địa chỉ LAN có thể truy cập hoặc HTTPS endpoint; [Hướng dẫn ngrok](NGROK_SETUP.md) trình bày cách tạo tunnel.

## Chạy Flutter

Từ flutter/, chạy flutter pub get, flutter doctor -v, flutter devices, flutter analyze, flutter test và flutter run. Xem [Thiết lập Flutter](FLUTTER_SETUP.md).