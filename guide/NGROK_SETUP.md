# Dùng ngrok để truy cập Backend từ thiết bị khác

ngrok tạo một HTTPS endpoint công khai và chuyển tiếp request đến Backend đang chạy trên máy phát triển. Đây là cách dùng cho Android thật hoặc thiết bị ở mạng khác; Android Emulator cùng máy vẫn có thể dùng `http://10.0.2.2:8081/`.

## Chạy tunnel

Cài ngrok CLI theo [hướng dẫn chính thức](https://ngrok.com/docs/getting-started/), đăng nhập tại [ngrok Dashboard](https://dashboard.ngrok.com/) và cấu hình authtoken một lần:

~~~bash
ngrok config add-authtoken YOUR_NGROK_AUTHTOKEN
~~~

Khởi chạy Backend theo [hướng dẫn phát triển](DEVELOPMENT_SETUP.md). Mặc định Backend lắng nghe cổng 8081. Mở terminal khác và chạy:

~~~bash
ngrok http 8081
~~~

Sao chép HTTPS forwarding endpoint mà ngrok hiển thị, ví dụ dạng `https://YOUR_NGROK_HOST`. Dùng đúng endpoint thực tế của phiên tunnel; không dùng hostname mẫu. Giữ terminal ngrok hoạt động trong lúc kiểm thử.

## Dùng endpoint cho Android

Từ thư mục `android/`, truyền endpoint qua biến môi trường `CHATAPP_API_BASE_URL`. Không cần sửa mã nguồn, XML, Gradle properties hoặc thêm hostname vào Network Security Config.

Linux/macOS:

~~~bash
CHATAPP_API_BASE_URL=https://YOUR_NGROK_HOST/ ./gradlew installDebug
~~~

Windows PowerShell:

~~~powershell
$env:CHATAPP_API_BASE_URL = "https://YOUR_NGROK_HOST/"
.\gradlew.bat installDebug
~~~

Để chỉ build APK Debug thay vì cài trực tiếp, thay `installDebug` bằng `assembleDebug`. URL được đóng gói vào `BuildConfig.API_BASE_URL`; sau khi endpoint thay đổi, cần build và cài lại ứng dụng. Biến môi trường có độ ưu tiên cao hơn Gradle properties. Khi không khai báo biến này, Debug mặc định dùng `http://10.0.2.2:8081/` cho Android Emulator. Release không dùng fallback localhost: `preReleaseBuild` chạy `validateReleaseApiBaseUrl` và từ chối endpoint thiếu hoặc không phải HTTPS. Build Release bằng `CHATAPP_API_BASE_URL=https://YOUR_NGROK_HOST/ ./gradlew assembleRelease`.

## Cấu hình Backend và CORS

ngrok chuyển tiếp request đến `localhost:8081`; Backend không cần biết hostname tunnel để nhận request. Nếu Backend tạo liên kết tuyệt đối cần mở từ thiết bị bên ngoài (chẳng hạn liên kết trong email), đặt `APP_PUBLIC_BASE_URL` trong `backend/.env` thành cùng HTTPS endpoint rồi khởi động lại Backend. Biến này đã được Backend đọc từ môi trường.

`APP_CORS_ALLOWED_ORIGINS` chỉ dành cho ứng dụng chạy trong trình duyệt. Android Native không gửi request theo cơ chế CORS của trình duyệt, vì vậy không cần thêm endpoint ngrok vào CORS để Android gọi REST API hoặc WebSocket. Nếu dùng Flutter Web hoặc một frontend trên trình duyệt, giá trị CORS phải là origin của frontend đang mở trong trình duyệt, không mặc định là endpoint API ngrok.

## Phạm vi bảo mật

Tunnel làm Backend có thể truy cập từ Internet. Chỉ mở cổng Backend cần thiết; không tạo tunnel cho PostgreSQL, RabbitMQ, Redis hoặc Elasticsearch. Dùng dữ liệu thử nghiệm, giữ xác thực JWT và phân quyền đang bật, không đưa secret vào log và dừng tunnel sau khi kiểm thử. Endpoint ngrok không thay thế bảo vệ production.

Tham khảo [ngrok Get Started](https://ngrok.com/docs/start).
