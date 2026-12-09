# ADR-0002: Sử dụng WebSocket có xác thực cho nhắn tin thời gian thực

**Trạng thái:** Đã chấp thuận; triển khai đã tích hợp và đang tiếp tục hoàn thiện  
**Ngày:** 2026-12-08

## Bối cảnh

Trước khi triển khai WebSocket, Android gọi API đồng bộ tin nhắn theo chu kỳ ba giây. Cách làm này tạo lưu lượng mạng lặp lại khi hội thoại yên lặng và khiến tin nhắn mới phải chờ đến lần đồng bộ tiếp theo.

Backend và Android hiện đã có endpoint, xác thực kết nối, kiểm tra quyền đăng ký hội thoại, phát sự kiện sau khi giao dịch hoàn tất và cơ chế kết nối lại ở phía Android. Vì vậy, quyết định này đã chuyển từ giai đoạn thiết kế sang giai đoạn tích hợp và tăng cường kiểm chứng.

## Quyết định

Sử dụng kết nối WebSocket có xác thực để chuyển sự kiện thời gian thực từ Backend đến ứng dụng Android. REST tiếp tục phục vụ các thao tác gửi, chỉnh sửa, xóa tin nhắn, tải lịch sử, phân trang, tệp đính kèm và đối chiếu dữ liệu sau khi kết nối lại.

Sự kiện cần có phiên bản cấu trúc và dữ liệu truyền tải chuyên biệt. Backend chỉ cho phép đăng ký hội thoại sau khi xác minh người dùng đã xác thực là thành viên đang hoạt động của hội thoại đó.

## Phương án đã cân nhắc

Việc tiếp tục gọi REST theo chu kỳ tạo nhiều yêu cầu khi không có thay đổi và làm tăng độ trễ nhận tin. Server-Sent Events phù hợp với luồng dữ liệu một chiều nhưng không được chọn làm kênh sự kiện chính trong định hướng giao tiếp hai chiều của ứng dụng. Message broker có thể được dùng bên trong Backend để phân phối sự kiện giữa các tiến trình, trong khi thiết bị di động vẫn kết nối qua ranh giới ứng dụng có xác thực.

## Hệ quả

WebSocket giúp máy chủ gửi sự kiện ngay khi có thay đổi và giảm các yêu cầu đồng bộ lặp lại. REST vẫn giữ vai trò giao tiếp có phản hồi rõ ràng và truy vấn lịch sử.

Đổi lại, hệ thống cần quản lý thời hạn xác thực, vòng đời kết nối, quyền truy cập, kết nối lại, sự kiện trùng lặp, thứ tự sự kiện và lưu lượng gửi đến client. Khi Backend chạy nhiều bản sao, các tiến trình cần chia sẻ sự kiện thông qua một cơ chế phân phối chung.

## Hướng triển khai và kiểm chứng

Backend hiện cung cấp endpoint `/ws/conversations`, kiểm tra thành viên trước khi đăng ký và trước khi gửi sự kiện. Việc ghi sự kiện bền vững và phân phối giữa các Backend instance được thực hiện bằng transactional outbox cùng RabbitMQ fan-out theo [ADR-0003](ADR_0003_REALTIME_TRANSACTIONAL_OUTBOX.md). Android sử dụng OkHttp WebSocket, đăng ký hội thoại và đối chiếu lịch sử bằng REST sau khi kết nối lại.

Kiểm thử HTTP E2E xác nhận handshake chấp nhận access token hợp lệ và trả HTTP 401 khi thiếu token, token sai định dạng hoặc token hết hạn. Kiểm thử Android với MockWebServer xác nhận client kết nối lại sau khi máy chủ đóng socket, đọc access token mới nhất ở lần thử tiếp theo, gửi lại lệnh đăng ký và dừng kết nối lại khi người dùng rời màn hình. Kiểm thử vòng đời `ChatViewModel` xác nhận callback từ hội thoại cũ và callback đến muộn sau khi dừng kết nối được bỏ qua.

Kiểm thử RabbitMQ Testcontainers xác nhận sự kiện được chuyển đến hai queue cùng hai bộ listener/handler độc lập. Kiểm thử outbox mô phỏng kết nối đến endpoint broker không khả dụng, xác nhận bản ghi được giữ lại và được phát hành sau khi kết nối tới broker kiểm thử hoạt động. Đã bổ sung `RealtimeMultiInstanceEndToEndTests` để chạy hai Backend JVM độc lập, kết nối cùng PostgreSQL và RabbitMQ, rồi xác nhận fan-out đến hai WebSocket session cùng giới hạn phân phối theo subscription cục bộ. Kịch bản nhiều tiến trình đã thành công trên GitHub Actions tại [Backend E2E CI – Run #48264223663](https://github.com/rango-udi/symmetrical-giggle/actions/runs/48264223663), revision mã nguồn `67d4aa20cf531a558d6fb660e7f7a104934fea62`. Chi tiết được ghi trong [Hồ sơ cập nhật 1.0.1.6](../../records/updates/1.0.1.6_09122026_realtime-multi-process-verification.md).

Phạm vi kiểm chứng hai Backend process đã hoàn tất. Các công việc vận hành còn lại gồm publisher nack/timeout trên broker thực, thiết bị Android ngoại tuyến và nhận sự kiện trùng, retention trên PostgreSQL cùng giám sát backlog. Bằng chứng triển khai và trạng thái kiểm chứng nhiều tiến trình được lưu trong [Hồ sơ cập nhật 1.0.1.6](../../records/updates/1.0.1.6_09122026_realtime-multi-process-verification.md) và [Hồ sơ cập nhật 1.0.1.4](../../records/updates/1.0.1.4_09122026_realtime-websocket-handshake-and-android-reconnect.md).

Session registry vẫn được lưu trong bộ nhớ của từng Backend process. RabbitMQ fan-out chuyển cùng sự kiện đến queue của từng instance đang hoạt động, sau đó mỗi process kiểm tra quyền và phân phối đến session cục bộ. Kiểm thử nhiều tiến trình đã được bổ sung để xác nhận luồng này trên hai tiến trình JVM độc lập; kết quả nghiệm thu được xác định theo workflow gắn với revision của Pull Request.

Kết quả Backend CI tại revision `986c3eba80908dd0a39e772bd9a2bdcb931351cf` đã thành công. Kết quả được ghi tại [GitHub Actions](https://github.com/rango-udi/symmetrical-giggle/actions/runs/48056663765). Đây là bằng chứng cho bộ kiểm thử Backend của revision đó; các kiểm tra đầu cuối và vận hành nhiều bản sao tiếp tục được theo dõi trong các hồ sơ kiểm chứng tương ứng.
