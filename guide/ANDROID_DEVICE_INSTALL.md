# Cài đặt ứng dụng lên thiết bị Android thật

Bật Developer options bằng cách nhấn nhiều lần vào Build number trong Settings > About phone. Bật USB debugging, kết nối điện thoại qua USB, mở khóa thiết bị và xác nhận quyền gỡ lỗi. Kiểm tra từ máy tính:

~~~bash
adb devices -l
~~~

Trạng thái thiết bị cần là device. Trên Windows, cài USB driver của nhà sản xuất nếu ADB không nhận điện thoại.

Điện thoại thật không dùng 10.0.2.2. Chọn địa chỉ LAN của máy phát triển khi cùng Wi-Fi và firewall cho phép cổng 8081, hoặc dùng HTTPS endpoint qua ngrok/API server. Release yêu cầu HTTPS.

Tạo debug APK từ thư mục android/:

~~~bash
CHATAPP_API_BASE_URL=https://YOUR_HTTPS_API_HOST/ ./gradlew assembleDebug
~~~

APK nằm tại android/app/build/outputs/apk/debug/app-debug.apk. Cài hoặc cập nhật:

~~~bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
~~~

Để tạo bản phát hành, trong Android Studio chọn Build > Generate Signed Bundle / APK. Chọn APK cho cài đặt trực tiếp hoặc Android App Bundle cho Google Play. Tạo hoặc chọn release keystore, nhập alias và mật khẩu, chọn release variant và hoàn tất wizard. Release cần API URL HTTPS. Cấu hình hiện tại có versionCode 1 và versionName 1.0; cập nhật versionCode/versionName theo quy trình phát hành trước khi phân phối phiên bản mới.

Chạy ./gradlew signingReport để xem SHA-1 debug/release key và đăng ký fingerprint tương ứng trong Firebase. Không commit keystore, mật khẩu hoặc signing properties vào Git. Xem [Hướng dẫn Firebase](FIREBASE_SETUP.md) và [Hướng dẫn ngrok](NGROK_SETUP.md).