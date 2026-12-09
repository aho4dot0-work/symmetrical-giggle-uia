# Nhắn tin thời gian thực

Phạm vi tài liệu là phân phối sự kiện tin nhắn từ Backend và đồng bộ hội thoại trên Android. Các kết quả kiểm chứng gắn với revision và trạng thái triển khai theo thời điểm được lưu trong [Hồ sơ cập nhật transactional outbox](../records/updates/1.0.0.2_08122026_realtime-transactional-outbox.md) và [Danh mục trạng thái hệ thống](../status/README.md).

## Mục tiêu

Trước đây, màn hình trò chuyện trên Android gọi API đồng bộ tin nhắn theo chu kỳ ba giây. Cách làm này tạo ra nhiều yêu cầu khi hội thoại không có thay đổi và khiến người nhận phải chờ đến lần gọi tiếp theo mới thấy tin nhắn mới.

Giải pháp hiện tại sử dụng WebSocket có xác thực để Backend gửi sự kiện trực tiếp đến những phiên đã đăng ký hội thoại. Android nhận sự kiện qua OkHttp WebSocket và tải lại một phần lịch sử bằng REST sau khi kết nối được thiết lập. Luồng gọi API theo chu kỳ ba giây đã được loại bỏ.

## Phân chia trách nhiệm giữa REST và WebSocket

REST tiếp tục đảm nhiệm các thao tác cần phản hồi rõ ràng và truy vấn dữ liệu có phân trang. WebSocket đảm nhiệm việc gửi sự kiện từ máy chủ đến các thiết bị đang kết nối.

| Nghiệp vụ | Kênh giao tiếp |
|---|---|
| Tải thông tin hội thoại | REST |
| Tải lịch sử và phân trang tin nhắn | REST |
| Gửi, chỉnh sửa, xóa và bày tỏ cảm xúc với tin nhắn | REST |
| Tải tệp đính kèm và hình nền | REST |
| Nhận sự kiện vòng đời tin nhắn | WebSocket |
| Đối chiếu dữ liệu sau khi kết nối lại | REST |

## Xác thực và quyền truy cập

Kết nối WebSocket sử dụng cùng cơ chế xác thực JWT của REST API. Ứng dụng Android gửi access token trong tiêu đề `Authorization: Bearer <access-token>` của yêu cầu nâng cấp kết nối HTTP. Spring Security xác thực yêu cầu và chuyển thông tin Principal đã xác thực vào WebSocket session.

Khi đăng ký một hội thoại, Backend lấy danh tính từ Principal của phiên kết nối rồi kiểm tra tài khoản có đang là thành viên hoạt động của hội thoại hay không. Mã hội thoại do ứng dụng gửi lên chỉ xác định phạm vi muốn đăng ký; quyền truy cập luôn được quyết định từ dữ liệu thành viên phía máy chủ.

Backend kiểm tra lại quyền thành viên trước mỗi lần phân phối sự kiện. Khi người dùng đã mất quyền tham gia, phiên đăng ký sẽ bị loại khỏi danh sách nhận sự kiện và kết nối được đóng với trạng thái phù hợp. Các lệnh JSON sai định dạng hoặc yêu cầu đăng ký không hợp lệ nhận cùng một phản hồi lỗi chung để tránh tiết lộ thông tin về hội thoại.

Endpoint hiện tại là `/ws/conversations`. Danh sách nguồn truy cập trình duyệt được kiểm soát qua cấu hình `app.cors.allowed-origins`. Ứng dụng di động có thể gửi yêu cầu nâng cấp kết nối mà không kèm Origin.

## Cấu trúc sự kiện

Sự kiện phiên bản 1 có mã định danh, loại sự kiện, thời điểm phát sinh, mã hội thoại, phiên bản cấu trúc và dữ liệu tin nhắn. Mã định danh sự kiện giúp ứng dụng nhận biết sự kiện trùng lặp. Trường phiên bản giúp hai phía có cơ sở xử lý khi cấu trúc dữ liệu được mở rộng.

Dữ liệu gửi qua WebSocket được chuyển đổi thành đối tượng truyền tải chuyên biệt. Backend chỉ đưa các trường cần thiết cho ứng dụng vào payload, thay vì tuần tự hóa trực tiếp đối tượng lưu trữ hoặc mô hình miền.

Lệnh đăng ký và hủy đăng ký sử dụng hai giá trị `SUBSCRIBE` và `UNSUBSCRIBE`, kèm theo `conversationId`. Backend kiểm tra cấu trúc JSON, loại lệnh, mã hội thoại và Principal trước khi thay đổi danh sách phiên đăng ký.

## Giao dịch và phân phối sự kiện

Backend tạo một sự kiện phiên bản 1 trong cùng giao dịch với thao tác tạo, chỉnh sửa hoặc xóa tin nhắn. `MessageRealtimeEventPublisher` tuần tự hóa envelope và ghi vào bảng `realtime_outbox_events`. Vì bản ghi outbox và thay đổi nghiệp vụ cùng tham gia một giao dịch cơ sở dữ liệu, cả hai cùng commit hoặc cùng rollback.

`RealtimeOutboxDispatcher` định kỳ lấy tối đa 50 sự kiện chưa phát hành bằng truy vấn PostgreSQL `FOR UPDATE SKIP LOCKED`. Cơ chế khóa hàng cho phép nhiều Backend instance xử lý các batch khác nhau. Dispatcher gửi thông điệp đến RabbitMQ fan-out exchange `chat.realtime.events` và chỉ đánh dấu đã phát hành sau publisher confirm. Khi gửi thất bại, sự kiện được giữ lại và thử lại với backoff tăng dần, tối đa 300 giây.

Mỗi Backend instance tạo một exclusive auto-delete queue độc lập cho từng instance và bind vào fan-out exchange. Tên queue được tạo từ `APP_REALTIME_BROKER_INSTANCE_ID`, là định danh không trùng lặp giữa các instance đang chạy đồng thời. Khi một instance khởi động lại với cùng định danh, RabbitMQ tạo lại queue với tên cũ; bản tin đã chuyển vào DLQ trước khi tiến trình dừng vì vậy vẫn có thể được phát lại đến queue vừa tạo lại. Mọi instance đang hoạt động đều nhận được sự kiện, sau đó chỉ gửi đến các WebSocket session đã đăng ký hội thoại và đã vượt qua kiểm tra quyền thành viên. Không dùng một shared work queue vì cách đó chỉ chuyển một sự kiện đến một instance.

Cơ chế giao nhận là at-least-once, không phải exactly-once. Nếu tiến trình dừng sau khi RabbitMQ xác nhận nhưng trước khi transaction đánh dấu outbox commit, sự kiện có thể được phát lại. Android hiện đối chiếu và hợp nhất tin nhắn theo message ID cùng client message ID. Cơ chế lưu dấu `eventId` riêng ở tầng client chưa được triển khai, vì vậy không xem việc nhận sự kiện WebSocket là xử lý exactly-once. Bản ghi đã phát hành được giữ bảy ngày; tác vụ dọn dẹp xóa các bản ghi này sau thời hạn đó; bản ghi chưa phát hành không bị tác vụ dọn dẹp xóa.

Bật topology và dispatcher bằng `APP_REALTIME_BROKER_ENABLED=true`. Cấu hình `application.yaml` đặt giá trị `true`; test profile đặt `false` để không phụ thuộc RabbitMQ. Khi bật, Backend cần kết nối RabbitMQ bằng các biến `SPRING_RABBITMQ_*`. Poll interval và routing key có thể cấu hình qua `APP_REALTIME_OUTBOX_POLL_INTERVAL` và `APP_REALTIME_OUTBOX_ROUTING_KEY`.

Queue của mỗi instance là exclusive và tự xóa khi kết nối sở hữu kết thúc. `APP_REALTIME_BROKER_INSTANCE_ID` giữ tên queue ổn định qua các lần khởi động lại của cùng instance; các instance chạy đồng thời cần có định danh khác nhau. Khi instance offline, queue không nhận các thông điệp fan-out phát trong khoảng thời gian vắng mặt. Vì vậy REST vẫn là nguồn dữ liệu chuẩn; Android phải đối chiếu lịch sử sau khi kết nối lại để khôi phục các sự kiện đã bỏ lỡ.

Kiểm thử `RealtimeMultiInstanceEndToEndTests` bổ sung phép thử trên hai tiến trình Backend độc lập, thay vì chỉ tạo hai Spring application context trong cùng tiến trình. Tập lệnh `scripts/run-realtime-multi-instance-e2e.sh` khởi chạy hai JVM, cấp hai cổng HTTP và hai định danh broker không trùng lặp, rồi xác nhận sự kiện được chuyển đến cả hai WebSocket session và chỉ đến subscription cục bộ phù hợp. Kết quả chạy trên GitHub Actions được ghi trong [Hồ sơ cập nhật 1.0.1.6](../records/updates/1.0.1.6_09122026_realtime-multi-process-verification.md).

## Xử lý lỗi khi nhận sự kiện từ RabbitMQ

Mỗi Backend instance xử lý sự kiện từ queue của từng instance. Khi payload có JSON sai định dạng hoặc envelope thiếu trường bắt buộc, listener từ chối sự kiện ngay vì việc gửi lại cùng dữ liệu không thể khắc phục lỗi. Khi quá trình chuyển sự kiện đến WebSocket session gặp lỗi tạm thời, ngoại lệ được truyền về listener container để áp dụng chính sách thử lại.

Trước khi phân phối, listener xác minh envelope dùng `schemaVersion = 1`, `eventType` thuộc ba loại `MESSAGE_CREATED`, `MESSAGE_UPDATED` hoặc `MESSAGE_DELETED`, mã tin nhắn có giá trị, mã hội thoại trong payload trùng với envelope và phiên bản tin nhắn là số không âm. Envelope có phiên bản, loại sự kiện hoặc dữ liệu payload chưa được hỗ trợ sẽ bị reject và chuyển vào DLQ. Android áp dụng cùng giới hạn phiên bản và loại sự kiện trước khi ánh xạ dữ liệu.

Listener container thực hiện tối đa năm lần xử lý cho một lần nhận, với khoảng chờ tăng dần từ một giây, hệ số nhân hai và giới hạn mười giây. Khi hết số lần thử, RabbitMQ nhận lệnh reject không requeue và chuyển bản tin sang durable dead-letter exchange `chat.realtime.events.dlx`, sau đó lưu trong queue `chat.realtime.events.dead`. Queue này giữ lại sự kiện để vận hành viên kiểm tra nguyên nhân và quyết định cách phát lại.

Sự kiện ở dead-letter queue cần được đối chiếu với trạng thái message và event ID trước khi phát lại, vì một số Backend instance khác có thể đã xử lý thành công cùng sự kiện. Cơ chế này giới hạn vòng lặp nhận lại liên tục và giữ bằng chứng cho các trường hợp phân phối chưa thành công.

## Công cụ vận hành dead-letter queue

Backend có thể cung cấp API vận hành tại `/api/v1/operations/realtime/dead-letter` khi `APP_REALTIME_DLQ_OPERATIONS_ENABLED=true`. Các endpoint này tiếp tục yêu cầu JWT access token theo cấu hình Spring Security và một khóa vận hành trong tiêu đề `X-Operations-Token`. Khóa vận hành được cấu hình qua `APP_REALTIME_DLQ_OPERATIONS_TOKEN`, cần có ít nhất 32 byte UTF-8, được tạo độc lập cho từng môi trường và lưu trong hệ thống quản lý bí mật. Chỉ bật API trong môi trường vận hành được bảo vệ.

Yêu cầu GET tại đường dẫn gốc trả về số lượng bản tin đang chờ, số consumer và tên queue của instance hiện tại. GET `/peek` xem metadata của bản tin đầu hàng đợi mà vẫn giữ bản tin trong DLQ. Nội dung tin nhắn và payload đầy đủ không được trả về API vận hành.

POST `/replay` yêu cầu cung cấp `eventId` đã xem qua thao tác peek. Backend xác minh envelope, queue nguồn, số lần phát lại và đối chiếu toàn bộ payload với trạng thái message hiện tại. Khi trạng thái đã thay đổi, message đã bị xóa hoặc queue nguồn thuộc instance khác, thao tác phát lại bị từ chối và bản tin vẫn được giữ trong DLQ. Mỗi bản tin có giới hạn ba lần phát lại thủ công. Khi hợp lệ, Backend gửi đến queue gốc của instance, chờ publisher confirm rồi mới xác nhận bản tin đã được xử lý khỏi DLQ.

Cơ chế này hỗ trợ phát lại có kiểm soát cho queue của instance đang hoạt động. Queue instance là exclusive và tự xóa khi kết nối chủ sở hữu kết thúc, nhưng tên queue được giữ theo `APP_REALTIME_BROKER_INSTANCE_ID`. Khi cùng instance khởi động lại với định danh cũ, queue được tạo lại và có thể nhận bản tin còn trong DLQ. Nếu instance đã bị loại bỏ hoặc không còn được khởi động lại với định danh đó, sự kiện cần được xử lý bằng REST reconciliation thay vì chuyển tùy tiện sang instance khác. Số lượng bản tin trong DLQ có thể được dùng để xây dựng cảnh báo bên ngoài; API hiện cung cấp số lượng tại thời điểm truy vấn, chưa cung cấp dashboard hoặc hệ thống cảnh báo chủ động. Cấu trúc request, response và mã HTTP được mô tả trong [API vận hành Realtime](../api/OPERATIONS_API.md).

## Vòng đời kết nối trên Android

Android duy trì hai định danh khác nhau: mã hội thoại đang hiển thị và mã hội thoại đang được WebSocket đăng ký. Việc tải dữ liệu REST hoặc chuyển trang không được làm thay đổi danh tính subscription đang hoạt động; khi chuyển hội thoại, client phải đóng kết nối cũ và mở subscription mới. Callback từ subscription cũ bị bỏ qua để tránh ghi dữ liệu vào hội thoại mới.

Android tạo kết nối khi màn hình hội thoại cần nhận sự kiện và đăng ký mã hội thoại đang mở. Khi màn hình rời khỏi phạm vi sử dụng hoặc phiên đăng nhập thay đổi, ứng dụng cần hủy đăng ký và giải phóng tài nguyên kết nối phù hợp với vòng đời thành phần giao diện.

Khi kết nối gián đoạn, `ConversationRealtimeClient` thử kết nối lại với khoảng chờ tăng dần từ một giây và giới hạn ở 30 giây. Mỗi lần thử đọc access token mới nhất từ `AuthPreferences` rồi gửi trong tiêu đề `Authorization: Bearer` của yêu cầu nâng cấp kết nối. OkHttp tạo yêu cầu WebSocket từ URL HTTP hoặc HTTPS và thực hiện bước nâng cấp giao thức trong transport.

Sau khi handshake thành công, client gửi lại lệnh `SUBSCRIBE` cho hội thoại đang hoạt động. `ChatViewModel` kiểm tra danh tính subscription trước khi xử lý callback và tải lại lịch sử gần nhất qua REST để đối chiếu những thay đổi xảy ra trong thời gian mất kết nối. Khi màn hình dừng nhận sự kiện, client hủy tác vụ kết nối lại và đóng WebSocket hiện tại.

## Giới hạn thiết kế

Cơ chế giao nhận sự kiện sử dụng at-least-once. Sự kiện có thể được phát lại khi tiến trình dừng sau broker confirm nhưng trước khi transaction đánh dấu outbox commit. Client cần xử lý idempotent. Queue của mỗi Backend instance là tạm thời; instance offline không nhận lại các thông điệp đã fan-out trong thời gian vắng mặt. Vì vậy REST tiếp tục là nguồn dữ liệu chuẩn và Android cần đối chiếu lịch sử sau khi kết nối lại.

Session registry WebSocket được lưu trong bộ nhớ từng tiến trình. RabbitMQ fan-out chuyển sự kiện đến các tiến trình đang hoạt động, còn mỗi tiến trình chỉ gửi sự kiện đến các WebSocket session cục bộ đã đăng ký và vượt qua kiểm tra quyền thành viên. Các trạng thái kiểm thử, revision và công việc vận hành được ghi trong Hồ sơ diễn tiến liên quan.
