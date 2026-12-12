# Thiết lập Android Studio và ứng dụng

## Cấu hình dự án

| Thành phần | Giá trị |
|---|---|
| Application ID | com.app.chatapp |
| Minimum SDK | 24 |
| Compile SDK / Target SDK | 36 |
| Android Gradle Plugin | 9.2.1 |
| Gradle wrapper | 9.4.1 |
| Java source/target | 11 |

Cài Android Studio từ [trang chính thức](https://developer.android.com/studio). Trong SDK Manager, cài Android SDK Platform 36, Android SDK Platform-Tools và Android Emulator. Chọn Gradle JDK tương thích với AGP 9.2.1.

## Mở project

Mở thư mục android/ bằng Android Studio, chờ Gradle Sync hoàn tất. Android Studio lưu sdk.dir trong android/local.properties. Giữ dòng này khi thêm cấu hình cục bộ.

## Cấu hình Google Web Client ID

Build yêu cầu google.web_client_id. Thêm vào android/local.properties:

~~~properties
google.web_client_id=YOUR_WEB_APPLICATION_CLIENT_ID
giphy.api_key=YOUR_GIPHY_API_KEY
klipy.api_key=YOUR_KLIPY_API_KEY
~~~

Có thể dùng Gradle property -Pgoogle.web_client_id=... hoặc biến môi trường GOOGLE_WEB_CLIENT_ID. Dùng OAuth Web application client ID, không dùng Android client ID. Cấu hình Firebase xem [Hướng dẫn Firebase](FIREBASE_SETUP.md).

## API base URL

API URL được đóng gói vào BuildConfig.API_BASE_URL. Build script ưu tiên biến môi trường CHATAPP_API_BASE_URL, sau đó mới đến Gradle properties chatappApiBaseUrl/chatAppApiBaseUrl. Khi không khai báo, Debug mặc định dùng http://10.0.2.2:8081/ cho Android Emulator. Để dùng ngrok hoặc endpoint HTTPS trên thiết bị thật, chỉ cần truyền endpoint qua biến môi trường:

~~~bash
CHATAPP_API_BASE_URL=https://YOUR_NGROK_HOST/ ./gradlew installDebug
~~~

Trên Windows PowerShell:

~~~powershell
$env:CHATAPP_API_BASE_URL = "https://YOUR_NGROK_HOST/"
.\gradlew.bat installDebug
~~~

Release build yêu cầu `CHATAPP_API_BASE_URL` là endpoint HTTPS; `validateReleaseApiBaseUrl` được chạy trước `preReleaseBuild` và từ chối thiếu endpoint hoặc HTTP. Ví dụ build Release: `CHATAPP_API_BASE_URL=https://YOUR_NGROK_HOST/ ./gradlew assembleRelease`. Không đặt hostname ngrok cố định trong Gradle hoặc Network Security Config. URL thay đổi cần build và cài lại ứng dụng. Xem [Hướng dẫn ngrok](NGROK_SETUP.md).

## Build và test

~~~bash
./gradlew testDebugUnitTest assembleDebug

# Release yêu cầu CHATAPP_API_BASE_URL là HTTPS
CHATAPP_API_BASE_URL=https://YOUR_NGROK_HOST/ ./gradlew assembleRelease
~~~

Để cài lên thiết bị đang kết nối, dùng ./gradlew installDebug. Hướng dẫn tạo máy ảo ở [Android Emulator](ANDROID_EMULATOR.md); hướng dẫn thiết bị thật ở [Cài đặt APK](ANDROID_DEVICE_INSTALL.md).

## Xử lý lỗi

Nếu thiếu google.web_client_id, bổ sung cấu hình và chạy Gradle Sync. Nếu thiếu Android SDK, cài Platform 36 và kiểm tra sdk.dir. Nếu không kết nối Backend, kiểm tra health endpoint, API URL và firewall. Google Sign-In cần đúng package name, SHA-1, provider Google và google-services.json.