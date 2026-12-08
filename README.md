# Ứng dụng trò chuyện

Dự án xây dựng một ứng dụng trò chuyện gồm máy chủ Backend sử dụng Spring Boot và ứng dụng Android viết bằng Java. Hai thành phần cùng phục vụ các chức năng tài khoản, kết nối bạn bè, hội thoại và trao đổi tin nhắn. Thư mục Flutter hiện được dành cho một ứng dụng độc lập trong giai đoạn phát triển tiếp theo. Phần giao diện Web đã được loại khỏi phạm vi repository.

## Cấu trúc repository

| Thư mục | Nội dung |
|---|---|
| `backend/` | Máy chủ Spring Boot, các miền nghiệp vụ, lưu trữ dữ liệu, migration và thành phần hạ tầng |
| `android/` | Ứng dụng Android gốc |
| `flutter/` | Vị trí dành cho ứng dụng Flutter trong tương lai |
| `docs/` | Tài liệu kỹ thuật, chức năng, nghiệp vụ và hướng dẫn dự án |
| `scripts/` | Các tập lệnh hỗ trợ phát triển và kiểm tra repository |

## Môi trường phát triển

Backend sử dụng Java 21. Docker Engine cùng Docker Compose cung cấp các dịch vụ hạ tầng phục vụ môi trường phát triển. Android được xây dựng bằng Android Studio và Android SDK. Git được sử dụng để quản lý mã nguồn.

## Khởi chạy Backend

Sao chép `backend/.env.template` thành `backend/.env`, sau đó điền thông tin kết nối phù hợp với môi trường máy cá nhân. Hướng dẫn cấu hình và khởi chạy được trình bày trong [Hướng dẫn bắt đầu](GETTING_STARTED.md). Tệp môi trường chứa thông tin riêng của từng máy và cần được giữ ngoài lịch sử Git.

## Chạy ứng dụng Android

Mở thư mục `android/` bằng Android Studio. Cấu hình địa chỉ API và Google Web Client ID thông qua Gradle properties, biến môi trường hoặc tệp `android/local.properties`. Khi chạy trên Android Emulator, địa chỉ `10.0.2.2` thường được dùng để kết nối đến dịch vụ đang chạy trên máy chủ phát triển.

## Ứng dụng Flutter

Thư mục `flutter/` hiện là vị trí dành cho ứng dụng Flutter độc lập. Mã nguồn ứng dụng Flutter sẽ được bổ sung khi phạm vi triển khai và cấu trúc dự án được xác lập.

## Kiến trúc và trạng thái triển khai

Backend được tổ chức thành một ứng dụng Spring Boot duy nhất, chia theo năng lực nghiệp vụ và các lớp trách nhiệm. Có thể tìm hiểu cách tổ chức này trong [Tổng quan kiến trúc](docs/architecture/overview.md), [Hiện trạng triển khai](docs/architecture/current-state.md) và [Các quyết định kiến trúc](docs/architecture/decisions/README.md).

Chức năng nhắn tin thời gian thực đã được tích hợp giữa Backend và Android. Backend cung cấp endpoint WebSocket có xác thực tại `/ws/conversations`, kiểm tra thành viên đang hoạt động của hội thoại và phát sự kiện vòng đời tin nhắn sau khi giao dịch dữ liệu hoàn tất. Android sử dụng OkHttp WebSocket có xác thực, kiểm tra phiên bản sự kiện và phạm vi hội thoại, kết nối lại theo khoảng chờ tăng dần, đồng thời đối chiếu lịch sử gần nhất qua REST. Cơ chế đồng bộ tin nhắn theo chu kỳ ba giây đã được gỡ khỏi luồng trò chuyện. Bộ quản lý phiên WebSocket hiện lưu trong bộ nhớ của một tiến trình, vì vậy việc chạy nhiều bản sao Backend cần bổ sung cơ chế phân phối sự kiện dùng chung. Các yêu cầu tăng cường bảo mật, theo dõi vòng đời kết nối và phục hồi dữ liệu vẫn thuộc kế hoạch hoàn thiện trước khi phát hành rộng rãi. Chi tiết được trình bày trong [Tài liệu nhắn tin thời gian thực](docs/architecture/realtime-messaging.md).

## Tài liệu dự án

Tài liệu được chia thành hai nhóm lớn: [Tài liệu kỹ thuật](docs/technical/README.md) mô tả kiến trúc, API, dữ liệu, mã nguồn, môi trường và kiểm thử; [Tài liệu chức năng và nghiệp vụ](docs/business/README.md) mô tả mục tiêu sản phẩm, vai trò người dùng, quy trình và hành vi chức năng. [Danh mục tài liệu](docs/README.md) là điểm bắt đầu để tra cứu toàn bộ nội dung.

## Bản quyền và giấy phép

Dự án được Rango Udi quản lý tại [GitHub](https://github.com/rango-udi). Thông tin quyền tác giả đối với những nội dung do Rango Udi tạo ra hoặc sở hữu hợp pháp được ghi trong tệp [COPYRIGHT](COPYRIGHT). Dự án được phân phối theo GNU GPL phiên bản 3; điều khoản được trình bày trong [LICENSE](LICENSE). Các thư viện và đóng góp của bên thứ ba tiếp tục tuân theo quyền và thông báo bản quyền tương ứng.
