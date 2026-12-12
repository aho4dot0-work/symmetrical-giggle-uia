# Kết nối Android Emulator với Backend localhost

Trong Android Emulator, localhost trỏ đến chính máy ảo. Android Emulator dành địa chỉ host alias 10.0.2.2 cho loopback interface của máy phát triển. Vì vậy, ứng dụng cần dùng http://10.0.2.2:8081/ thay vì localhost.

Khởi chạy Backend từ repository root bằng scripts/start-dev.sh hoặc scripts/start-dev.ps1. Xác nhận trên máy phát triển:

~~~bash
curl http://localhost:8081/actuator/health
~~~

Từ thư mục android/, build và cài ứng dụng:

~~~bash
./gradlew installDebug
~~~

Windows PowerShell:

~~~powershell
.\gradlew.bat installDebug
~~~

API URL được đóng gói tại build time vào BuildConfig.API_BASE_URL. Khi không đặt CHATAPP_API_BASE_URL, build Debug dùng mặc định http://10.0.2.2:8081/. Nếu cần đổi endpoint, truyền CHATAPP_API_BASE_URL qua môi trường; biến này có độ ưu tiên cao hơn Gradle properties.

Android 9 trở lên chặn HTTP cleartext theo mặc định. Ứng dụng có Network Security Config; do đó thuộc tính usesCleartextTraffic không thay thế cấu hình mạng. Build Debug được cấu hình riêng để cho phép HTTP phục vụ local emulator. Release vẫn yêu cầu HTTPS.

Nếu kết nối thất bại, kiểm tra Backend health, AVD trong adb devices -l, API URL, firewall máy tính và cài lại APK sau khi thay đổi URL. Địa chỉ 10.0.2.2 chỉ dùng trong Android Emulator. Điện thoại thật cần địa chỉ LAN hoặc HTTPS tunnel.

Tham khảo [Android Emulator networking](https://developer.android.com/studio/run/emulator-networking-address) và [Network Security Config](https://developer.android.com/privacy-and-security/security-config).