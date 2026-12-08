# Tổng quan kiến trúc

**Kiểu kiến trúc Backend:** Ứng dụng nguyên khối mô-đun  
**Hiện trạng triển khai:** [Hiện trạng hệ thống](../status/README.md)  
**Quyết định đã thống nhất:** [Hồ sơ quyết định kiến trúc](decisions/README.md)

## Hình dạng hệ thống

Repository gồm một ứng dụng Backend sử dụng Spring Boot và một ứng dụng Android gốc. Backend được triển khai như một ứng dụng duy nhất. Mã nguồn được chia theo năng lực nghiệp vụ và lớp trách nhiệm, giúp các phần của hệ thống có phạm vi rõ ràng trong khi vẫn dùng chung tiến trình và cơ sở dữ liệu.

Thư mục `flutter/` được dành cho một ứng dụng Flutter độc lập trong tương lai. Phần giao diện Web đã được loại khỏi phạm vi repository.

## Các luồng giao tiếp

Android sử dụng REST để đăng nhập, tải thông tin hội thoại, truy vấn lịch sử, phân trang, gửi tin nhắn và quản lý tệp đính kèm. Kênh WebSocket được dùng để nhận sự kiện tin nhắn do Backend phát ra. Khi kết nối được thiết lập lại, Android gọi REST để đối chiếu lịch sử gần nhất và bổ sung những thay đổi phát sinh trong thời gian mất kết nối.

| Luồng | Cách thực hiện |
|---|---|
| Android gọi Backend | REST có xác thực |
| Tải lịch sử và phân trang tin nhắn | REST |
| Gửi, chỉnh sửa và xóa tin nhắn | REST |
| Nhận sự kiện tin nhắn mới và thay đổi vòng đời tin nhắn | WebSocket có xác thực |
| Đối chiếu dữ liệu sau khi kết nối lại | REST |
| Dịch vụ hạ tầng trong môi trường phát triển | Docker Compose |

## Các miền nghiệp vụ Backend

### Danh tính

Miền Danh tính quản lý vòng đời tài khoản, xác thực, thông tin hồ sơ, xác minh email và phiên đăng nhập. Đây là nơi cung cấp thông tin định danh được các chức năng khác sử dụng khi kiểm tra quyền.

### Quan hệ xã hội

Miền Quan hệ xã hội phục vụ tìm kiếm người dùng, lời mời kết bạn, quan hệ bạn bè và các thao tác quản lý tương tác như chặn hoặc tắt tiếng.

### Giao tiếp

Miền Giao tiếp quản lý hội thoại, thành viên, tin nhắn, tệp đính kèm, trạng thái gửi và thông tin hiện diện. Đây là miền thực hiện phần lớn quy trình trao đổi giữa người dùng.

### Tương tác

Chức năng thông báo được tổ chức trong miền Tương tác. Miền này kết nối với các quy trình tài khoản, quan hệ xã hội và giao tiếp để cung cấp thông tin đến người dùng.

## Trách nhiệm của các lớp

| Lớp | Trách nhiệm |
|---|---|
| Trình bày | Tiếp nhận yêu cầu HTTP, kiểm tra dữ liệu đầu vào, lấy thông tin xác thực và chuyển đổi dữ liệu phản hồi |
| Ứng dụng | Điều phối ca sử dụng, quản lý ranh giới giao dịch và phối hợp các thành phần nghiệp vụ |
| Miền nghiệp vụ | Chứa quy tắc, điều kiện hợp lệ, mô hình nghiệp vụ và hợp đồng truy cập dữ liệu |
| Hạ tầng | Cung cấp triển khai lưu trữ, tích hợp dịch vụ bên ngoài và thành phần phụ thuộc framework |

Các lớp này là hướng tổ chức cần được duy trì trong quá trình chuẩn hóa. Một số khu vực mã nguồn vẫn cần được rà soát để xác nhận mức độ tuân thủ, vì vậy bảng trên mô tả trách nhiệm mục tiêu chứ chưa phải kết quả kiểm toán toàn bộ repository.

## Cấu trúc ứng dụng

Thư mục `backend/` chứa ứng dụng Spring Boot, migration và kiểm thử Backend. Thư mục `android/` chứa ứng dụng Android gốc. Thư mục `docs/` chứa tài liệu kỹ thuật và nghiệp vụ. Thư mục `scripts/` chứa các công cụ hỗ trợ phát triển. Cấu trúc chi tiết được trình bày trong [Tài liệu cấu trúc repository](project-structure.md).

## Nền tảng công nghệ

Backend sử dụng Java 21, Gradle 9.5.1 và Spring Boot 4.0.6 theo cấu hình build hiện tại. Các thư viện được khai báo gồm Spring MVC, Spring Security, Spring Data JPA, Redis, Elasticsearch, Flyway, AMQP, Kafka, mail, Quartz và WebSocket. Việc một thư viện xuất hiện trong build chưa đủ để xác nhận toàn bộ tích hợp đang được sử dụng; cần đối chiếu cấu hình và mã nguồn của từng chức năng.

Android sử dụng Android Gradle Plugin 9.2.1, Compile SDK 36 và Minimum SDK 24. Mã nguồn Java đặt mức tương thích 11. Retrofit và OkHttp phục vụ giao tiếp mạng.

Tệp Docker Compose trong Backend khai báo PostgreSQL 16, RabbitMQ 3.12-management, Redis 8.2 và Elasticsearch 9.2.8 cho môi trường phát triển. Phiên bản trong cấu hình này mô tả môi trường cục bộ của dự án.

## Tương tác giữa các miền

Các thao tác xã hội và giao tiếp đều gắn với danh tính đã xác thực. Quy trình giao tiếp cần xét đến trạng thái tài khoản, quan hệ giữa người dùng và quyền tham gia hội thoại. Chức năng thông báo được gọi từ các ca sử dụng phù hợp để người nhận biết những hoạt động liên quan đến mình.

Việc trao đổi giữa các miền nên thông qua những hợp đồng có phạm vi rõ ràng. Khi cần dùng dữ liệu của miền khác, lớp ứng dụng nên gọi qua dịch vụ hoặc giao diện nghiệp vụ phù hợp thay vì truy cập trực tiếp repository lưu trữ của miền đó.

## Nhắn tin thời gian thực

Khi người dùng gửi tin nhắn, Android gửi yêu cầu REST đến Backend. Backend xác thực người gửi, kiểm tra quyền tham gia hội thoại, lưu tin nhắn và tạo sự kiện nghiệp vụ trong cùng luồng xử lý. Sự kiện chỉ được chuyển đến bộ xử lý WebSocket sau khi giao dịch lưu dữ liệu hoàn tất. Backend kiểm tra lại quyền thành viên trước khi gửi sự kiện đến từng phiên đang đăng ký.

Android nhận sự kiện, kiểm tra phiên bản và hội thoại, sau đó cập nhật nội dung hiển thị. Khi kết nối lại, ứng dụng tải lịch sử gần nhất qua REST để đối chiếu dữ liệu. Cách triển khai hiện tại dùng bộ quản lý phiên trong bộ nhớ của một tiến trình; việc phân phối sự kiện giữa nhiều bản sao Backend cần một cơ chế dùng chung như transactional outbox kết hợp message broker.

Chi tiết giao thức, bảo mật và các giới hạn triển khai được trình bày trong [Tài liệu nhắn tin thời gian thực](realtime-messaging.md).
