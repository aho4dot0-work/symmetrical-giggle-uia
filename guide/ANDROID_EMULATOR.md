# Tạo và chạy Android Emulator

Cài Android Studio, Android SDK Platform 36, Platform-Tools và Android Emulator. Khi thử Google Sign-In, chọn system image có Google Play services.

Trong Android Studio, mở Tools > Device Manager > Create Device. Chọn hardware profile, chọn system image phù hợp, tải image nếu cần rồi hoàn tất cấu hình AVD. Xem [hướng dẫn AVD chính thức](https://developer.android.com/studio/run/managing-avds).

Khởi chạy AVD từ Device Manager. Kiểm tra kết nối:

~~~bash
adb devices -l
emulator -list-avds
~~~

Cài ứng dụng cùng Backend local:

~~~bash
cd android
./gradlew installDebug -PchatappApiBaseUrl=http://10.0.2.2:8081/
~~~

Windows dùng .\gradlew.bat. Khởi chạy Backend từ repository root bằng scripts/start-dev.sh hoặc scripts/start-dev.ps1. Xem [Kết nối Emulator với localhost](EMULATOR_LOCALHOST.md).

Nếu Emulator không khởi động, kiểm tra virtualization và dung lượng đĩa. Nếu ADB không nhận thiết bị, chạy adb kill-server rồi adb start-server. Nếu Google Sign-In không mở tài khoản, chọn system image có Google Play services.