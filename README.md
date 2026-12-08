# Ứng dụng trò chuyện

Dự án gồm máy chủ Backend sử dụng Spring Boot và ứng dụng Android viết bằng Java. Hai thành phần phục vụ chức năng tài khoản, kết nối bạn bè, hội thoại và trao đổi tin nhắn. Phần giao diện Web không thuộc phạm vi repository.

## Cấu trúc repository

| Thư mục | Nội dung |
|---|---|
| `backend/` | Máy chủ Spring Boot, các miền nghiệp vụ, lưu trữ dữ liệu, migration và thành phần hạ tầng |
| `android/` | Ứng dụng Android gốc |
| `docs/` | Tài liệu nền tảng và Hồ sơ diễn tiến |
| [maintenance/](maintenance/README.md) | Nguyên tắc và hướng dẫn bảo trì repository |
| `scripts/` | Các tập lệnh hỗ trợ phát triển và kiểm tra repository |

## Môi trường phát triển

Backend sử dụng Java 21. Docker Engine cùng Docker Compose cung cấp các dịch vụ hạ tầng phục vụ môi trường phát triển. Android được xây dựng bằng Android Studio và Android SDK. Git được sử dụng để quản lý mã nguồn.

## Khởi chạy Backend

Sao chép `backend/.env.template` thành `backend/.env`, sau đó điền thông tin kết nối phù hợp với môi trường máy cá nhân. Hướng dẫn cấu hình và khởi chạy được trình bày trong [Hướng dẫn bắt đầu](getting-started.md). Tệp môi trường chứa thông tin riêng của từng máy và cần được giữ ngoài lịch sử Git.

## Chạy ứng dụng Android

Mở thư mục `android/` bằng Android Studio. Cấu hình địa chỉ API và Google Web Client ID thông qua Gradle properties, biến môi trường hoặc tệp `android/local.properties`. Khi chạy trên Android Emulator, địa chỉ `10.0.2.2` thường được dùng để kết nối đến dịch vụ đang chạy trên máy chủ phát triển.

## Kiến trúc và trạng thái triển khai

Backend được tổ chức thành một ứng dụng Spring Boot duy nhất, chia theo năng lực nghiệp vụ và các lớp trách nhiệm. Có thể tìm hiểu cách tổ chức này trong [Tổng quan kiến trúc](docs/architecture/overview.md), [Danh mục trạng thái hệ thống](docs/status/README.md) và [Các quyết định kiến trúc](docs/architecture/decisions/README.md).

Chức năng nhắn tin thời gian thực đã được tích hợp giữa Backend và Android. Trạng thái triển khai, giới hạn hiện tại và công việc cần hoàn thiện được ghi thành hồ sơ có phiên bản trong [Danh mục Hồ sơ diễn tiến](docs/records/README.md). Thiết kế giao thức và trình tự xử lý được trình bày trong [Kiến trúc nhắn tin thời gian thực](docs/architecture/realtime-messaging.md).

## Tài liệu dự án

[Bộ nguyên tắc biên soạn và bảo trì tài liệu](maintenance/documentation/documentation-principles.md) tập hợp các quy tắc áp dụng cho toàn bộ tài liệu Markdown. Các hướng dẫn chi tiết được lưu trong [thư mục bảo trì tài liệu](maintenance/documentation/README.md).

Tài liệu được chia thành hai nhóm lớn: [Tài liệu kỹ thuật](docs/technical/README.md) mô tả kiến trúc, API, dữ liệu, mã nguồn, môi trường và kiểm thử; [Tài liệu chức năng và nghiệp vụ](docs/business/README.md) mô tả mục tiêu sản phẩm, vai trò người dùng, quy trình và hành vi chức năng. [Danh mục tài liệu](docs/README.md) là điểm bắt đầu để tra cứu toàn bộ nội dung. [Quy chuẩn biên soạn và quản lý tài liệu](docs/standards/DOCUMENTATION_GOVERNANCE.md) quy định cách phân loại và duy trì tài liệu nền tảng cùng Hồ sơ diễn tiến.

## Bản quyền và giấy phép

Dự án được Rango Udi quản lý tại [GitHub](https://github.com/rango-udi). Thông tin quyền tác giả đối với những nội dung do Rango Udi tạo ra hoặc sở hữu hợp pháp được ghi trong tệp [COPYRIGHT](COPYRIGHT). Dự án được phân phối theo GNU GPL phiên bản 3; điều khoản được trình bày trong [LICENSE](LICENSE). Các thư viện và đóng góp của bên thứ ba tiếp tục tuân theo quyền và thông báo bản quyền tương ứng.
