# ADR-0002: Sử dụng WebSocket có xác thực cho nhắn tin thời gian thực

**Trạng thái:** Đã chấp thuận; triển khai đã tích hợp và đang tiếp tục hoàn thiện  
**Ngày:** 2026-12-08

## Bối cảnh

Trước khi triển khai WebSocket, Android gọi API đồng bộ tin nhắn theo chu kỳ ba giây. Cách làm này tạo lưu lượng mạng lặp lại khi hội thoại yên lặng và khiến tin nhắn mới phải chờ đến lần đồng bộ tiếp theo.

Backend và Android hiện đã có endpoint, xác thực kết nối, kiểm tra quyền đăng ký hội thoại, phát sự kiện sau khi giao dịch hoàn tất và cơ chế kết nối lại ở phía Android. Vì vậy, quyết định này đã chuyển từ giai đoạn thiết kế sang giai đoạn tích hợp và tăng cường kiểm chứng.

## Quyết định

Sử dụng kết nối WebSocket có xác thực để chuyển sự kiện thời gian thực từ Backend đến ứng dụng Android. REST tiếp tục phục vụ các thao tác gửi, chỉnh sửa, xóa tin nhắn, tải lịch sử, phân trang, tệp đính kèm và đối chiếu dữ liệu sau khi kết nối lại.

Sự kiện cần có phiên bản cấu trúc và dữ liệu truyền tải riêng. Backend chỉ cho phép đăng ký hội thoại sau khi xác minh người dùng đã xác thực là thành viên đang hoạt động của hội thoại đó.

## Phương án đã cân nhắc

Việc tiếp tục gọi REST theo chu kỳ tạo nhiều yêu cầu khi không có thay đổi và làm tăng độ trễ nhận tin. Server-Sent Events phù hợp với luồng dữ liệu một chiều nhưng không được chọn làm kênh sự kiện chính trong định hướng giao tiếp hai chiều của ứng dụng. Message broker có thể được dùng bên trong Backend để phân phối sự kiện giữa các tiến trình, trong khi thiết bị di động vẫn kết nối qua ranh giới ứng dụng có xác thực.

## Hệ quả

WebSocket giúp máy chủ gửi sự kiện ngay khi có thay đổi và giảm các yêu cầu đồng bộ lặp lại. REST vẫn giữ vai trò giao tiếp có phản hồi rõ ràng và truy vấn lịch sử.

Đổi lại, hệ thống cần quản lý thời hạn xác thực, vòng đời kết nối, quyền truy cập, kết nối lại, sự kiện trùng lặp, thứ tự sự kiện và lưu lượng gửi đến client. Khi Backend chạy nhiều bản sao, các tiến trình cần chia sẻ sự kiện thông qua một cơ chế phân phối chung.

## Hướng triển khai và kiểm chứng

Backend hiện cung cấp endpoint `/ws/conversations`, kiểm tra thành viên trước khi đăng ký và trước khi gửi sự kiện. Việc ghi sự kiện bền vững và phân phối giữa các Backend instance được thực hiện bằng transactional outbox cùng RabbitMQ fan-out theo [ADR-0003](ADR-0003-realtime-transactional-outbox.md). Android sử dụng OkHttp WebSocket, đăng ký hội thoại và đối chiếu lịch sử bằng REST sau khi kết nối lại.

Các kiểm thử cần tiếp tục bao phủ xác thực JWT tại handshake, giao dịch rollback, thu hồi quyền thành viên, gửi sự kiện đến đúng người nhận, xử lý trùng lặp và phục hồi sau khi thiết bị mất kết nối. Bộ quản lý session trong bộ nhớ hiện phù hợp với một tiến trình; việc chạy nhiều bản sao cần bổ sung cơ chế phân phối sự kiện dùng chung.

Kết quả Backend CI tại revision `986c3eba80908dd0a39e772bd9a2bdcb931351cf` đã thành công. Kết quả được ghi tại [GitHub Actions](https://github.com/rango-udi/symmetrical-giggle/actions/runs/48056663765). Đây là bằng chứng cho bộ kiểm thử Backend của revision đó; các kiểm tra đầu cuối và vận hành nhiều bản sao tiếp tục được theo dõi riêng.
