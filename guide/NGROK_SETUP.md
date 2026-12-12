# Thiết lập ngrok để truy cập Backend từ thiết bị

ngrok tạo HTTPS endpoint công khai và chuyển tiếp request đến Backend cục bộ. Cài ngrok CLI theo [hướng dẫn chính thức](https://ngrok.com/docs/getting-started/), đăng nhập tại [ngrok Dashboard](https://dashboard.ngrok.com/) và lấy authtoken.

Cấu hình token:

~~~bash
ngrok config add-authtoken YOUR_NGROK_AUTHTOKEN
~~~

Khởi chạy Backend tại cổng 8081, sau đó mở terminal khác:

~~~bash
ngrok http 8081
~~~

CLI hiển thị forwarding URL HTTPS. Dùng hostname thực tế được cấp, không dùng URL ví dụ trong tài liệu. Giữ tiến trình ngrok hoạt động trong lúc kiểm thử.

Build ứng dụng Android với endpoint ngrok:

~~~bash
cd android
./gradlew installDebug -PchatappApiBaseUrl=https://YOUR_NGROK_HOST/
~~~

Windows dùng .\gradlew.bat. API URL được đóng gói vào BuildConfig.API_BASE_URL; khi URL đổi, cần build và cài lại app.

Tunnel làm Backend có thể truy cập từ Internet. Chỉ mở cổng Backend cần thiết; không tạo tunnel cho PostgreSQL, RabbitMQ, Redis hoặc Elasticsearch. Dùng dữ liệu thử nghiệm, không đưa secret vào log và dừng tunnel sau khi kiểm thử. Endpoint ngrok không thay thế xác thực, phân quyền hoặc bảo vệ dữ liệu production.

Tham khảo [ngrok Get Started](https://ngrok.com/docs/start).