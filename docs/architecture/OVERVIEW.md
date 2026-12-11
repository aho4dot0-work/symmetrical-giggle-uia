# Tổng quan kiến trúc

**Kiểu kiến trúc Backend:** Ứng dụng nguyên khối mô-đun  
**Hiện trạng hệ thống:** [Danh mục trạng thái triển khai](../status/README.md)  
**Quyết định kiến trúc:** [Hồ sơ quyết định kiến trúc](decisions/README.md)

## Hình dạng hệ thống

Repository gồm một ứng dụng Backend sử dụng Spring Boot, một ứng dụng Android Native và một ứng dụng Flutter độc lập. Backend được triển khai như một ứng dụng duy nhất. Mã nguồn được chia theo năng lực nghiệp vụ và lớp trách nhiệm, giúp các phần của hệ thống có phạm vi rõ ràng trong khi vẫn dùng chung tiến trình và cơ sở dữ liệu.

Phần giao diện Web đã được loại khỏi phạm vi repository. Cấu trúc hiện hành tập trung vào Backend Spring Boot, hai ứng dụng di động độc lập Android Native và Flutter cùng các thư mục hỗ trợ phát triển, tài liệu và bảo trì.

## Trách nhiệm của các ứng dụng

Backend cung cấp API, xác thực, xử lý quy tắc nghiệp vụ, lưu trữ dữ liệu và phát sự kiện cho các ứng dụng kết nối. Android Native và Flutter cung cấp hai giao diện di động độc lập, quản lý trạng thái hiển thị và thực hiện các thao tác của người dùng thông qua Backend.

## Các miền nghiệp vụ

Backend được chia thành miền Danh tính, Quan hệ xã hội, Giao tiếp, Tương tác và Không gian cộng tác (Workspace). Workspace quản lý thành viên, role, permission, chat, task, poll, reminder và tài nguyên tùy biến; miền Giao tiếp cung cấp hội thoại loại WORKSPACE và đồng bộ thành viên. Mỗi miền tập trung vào một nhóm năng lực của sản phẩm và phối hợp với các miền khác thông qua những hợp đồng ứng dụng có phạm vi rõ ràng. Chi tiết trách nhiệm và mối quan hệ giữa các miền được trình bày trong [Các miền nghiệp vụ](BOUNDED_CONTEXTS.md).

## Cách tổ chức mã nguồn

Mã nguồn Backend được tổ chức theo miền nghiệp vụ và lớp trách nhiệm. Các lớp trình bày, ứng dụng, miền nghiệp vụ và hạ tầng đảm nhiệm các trách nhiệm đã được phân định trong quá trình xử lý yêu cầu. Chi tiết về trách nhiệm của từng lớp được trình bày trong [Kiến trúc phân lớp Backend](LAYERED_ARCHITECTURE.md).

Android được tổ chức theo các nhóm chức năng và thành phần giao diện, trạng thái, điều hướng cùng giao tiếp dữ liệu. Vị trí các ứng dụng và thư mục cấp cao được mô tả trong [Cấu trúc repository](PROJECT_STRUCTURE.md).

## Giao tiếp giữa Android và Backend

Android sử dụng REST để đăng nhập, tải dữ liệu, gửi tin nhắn và quản lý các tài nguyên hội thoại. WebSocket có xác thực được dùng để nhận sự kiện tin nhắn trong hội thoại đang mở. Sau khi kết nối được khôi phục, Android tải lịch sử gần nhất qua REST để đối chiếu dữ liệu.

Thiết kế kết nối, xác thực, đăng ký hội thoại và cấu trúc sự kiện được trình bày trong [Kiến trúc nhắn tin thời gian thực](REALTIME_MESSAGING.md).

## Nền tảng công nghệ

Các nền tảng, thư viện và phiên bản được khai báo trong cấu hình dự án được tổng hợp tại [Nền tảng công nghệ](TECHNOLOGY_STACK.md). Tài liệu này là nơi tra cứu phiên bản Backend, Android và dịch vụ hạ tầng phát triển.

## Tài liệu liên quan

[Tổng quan các miền nghiệp vụ](BOUNDED_CONTEXTS.md) mô tả ranh giới chức năng trong Backend. [Kiến trúc phân lớp Backend](LAYERED_ARCHITECTURE.md) giải thích trách nhiệm của các lớp. [Cấu trúc repository](PROJECT_STRUCTURE.md) giúp tìm vị trí mã nguồn. [Hồ sơ quyết định kiến trúc](decisions/README.md) lưu lại những lựa chọn thiết kế quan trọng.
