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

## Kết nối Backend và đăng nhập

Flutter nhận địa chỉ Backend qua build define, không qua hằng số trong mã nguồn. Chạy preview không cần cấu hình API URL:

~~~bash
flutter run
~~~

Với Android Emulator, Backend trên máy phát triển thường được truy cập qua địa chỉ host loopback dành cho emulator:

~~~bash
flutter run --dart-define=CHATAPP_API_BASE_URL=http://10.0.2.2:8081
~~~

Với thiết bị Android thật hoặc môi trường tunnel, truyền đúng HTTPS endpoint công khai do người vận hành Backend cung cấp:

~~~bash
flutter run --dart-define=CHATAPP_API_BASE_URL=https://<backend-public-endpoint>
~~~

Không commit endpoint cá nhân hoặc credential. Không đưa Ngrok Authtoken vào Flutter; ứng dụng chỉ cần public base URL. `CHATAPP_API_BASE_URL` phải là URL HTTP(S) tuyệt đối và không được kèm query string hoặc fragment; client tự ghép đường dẫn endpoint. Môi trường public phải dùng HTTPS. Flutter Web secure storage chỉ hoạt động trên HTTPS hoặc localhost; CORS của Backend phải cho phép đúng origin Web đang chạy.

Khi có base URL, ứng dụng hiển thị màn hình đăng nhập local account. Tài khoản phải xác minh email trước khi đăng nhập. Khi không có base URL, ứng dụng tiếp tục chạy preview mode. Sau đăng nhập, Inbox kết nối Backend qua REST: tải danh sách hội thoại, tải lịch sử theo trang và gửi tin nhắn với Bearer access token cùng clientMessageId. Khi nhận HTTP 401, client làm mới phiên và thử lại request một lần. People và Workspace tiếp tục là dữ liệu xem trước; WebSocket và đồng bộ thời gian thực chưa được tích hợp.
