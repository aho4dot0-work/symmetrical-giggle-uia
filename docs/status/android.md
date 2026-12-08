# Hiện trạng Android

**Ngày rà soát:** 2026-12-08

Android là ứng dụng gốc sử dụng Java. Ứng dụng dùng Retrofit và OkHttp để giao tiếp REST, đồng thời sử dụng OkHttp WebSocket để nhận sự kiện tin nhắn trong hội thoại.

## Đồng bộ tin nhắn

Khi kết nối thời gian thực được thiết lập, ứng dụng nhận sự kiện tin nhắn và cập nhật dữ liệu hiển thị. Khi kết nối bị gián đoạn, ứng dụng thử kết nối lại với khoảng chờ tăng dần. Sau khi kết nối thành công, ứng dụng tải lịch sử gần nhất qua REST để đối chiếu dữ liệu. Cơ chế gọi API đồng bộ tin nhắn theo chu kỳ ba giây đã được loại bỏ.

## Kiểm chứng

Android CI gần nhất được xác nhận thành công trong đợt rà soát này là [Android CI – Run 48040579815](https://github.com/rango-udi/symmetrical-giggle/actions/runs/48040579815), trên revision `8214ef6aa2001d7a44e721c98c23131bac260470`. Workflow chạy `testDebugUnitTest assembleDebug`, bao gồm kiểm thử JVM và tạo debug APK.

Kết quả này thuộc revision được nêu trong báo cáo. Kiểm thử instrumentation trên thiết bị, ký bản phát hành và xác thực trực tiếp với dịch vụ bên ngoài cần được đánh giá trong những lượt kiểm chứng riêng.
