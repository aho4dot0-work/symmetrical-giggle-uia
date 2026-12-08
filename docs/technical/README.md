# Tài liệu kỹ thuật

Nhóm tài liệu này giải thích cách hệ thống được tổ chức, cách các thành phần trao đổi dữ liệu và cách đội ngũ phát triển xây dựng, kiểm tra, triển khai phần mềm. Nội dung hướng đến lập trình viên, người rà soát mã nguồn và người chịu trách nhiệm vận hành hệ thống.

## Kiến trúc và cấu trúc hệ thống

[Tổng quan kiến trúc](../architecture/overview.md) mô tả hình dạng hệ thống và trách nhiệm của các ứng dụng. [Các miền nghiệp vụ](../architecture/bounded-contexts.md) giải thích ranh giới và trách nhiệm của từng miền. [Kiến trúc phân lớp Backend](../architecture/layered-architecture.md) trình bày vai trò của các lớp xử lý. [Cấu trúc repository](../architecture/project-structure.md) mô tả các thư mục và phạm vi của từng ứng dụng. [Nền tảng công nghệ](../architecture/technology-stack.md) tổng hợp phiên bản công nghệ trong cấu hình dự án. [Các quyết định kiến trúc](../architecture/decisions/README.md) lưu lại lý do lựa chọn những hướng thiết kế quan trọng.

## API và giao tiếp thời gian thực

[Tài liệu API](../api/README.md) giới thiệu các hợp đồng HTTP theo miền chức năng. [Kiến trúc nhắn tin thời gian thực](../architecture/realtime-messaging.md) giải thích kết nối WebSocket, xác thực, đăng ký hội thoại và đồng bộ lịch sử.

## Ứng dụng Android

[Tài liệu kỹ thuật Android](../android/DESIGN.md) mô tả cấu trúc ứng dụng, thư viện, điều hướng, cấu hình môi trường và kết nối Backend. [Hướng dẫn thiết lập Android](../development/android-setup.md) trình bày các bước chuẩn bị môi trường trên máy phát triển.

## Phát triển và kiểm thử

[Hướng dẫn bắt đầu](../../GETTING_STARTED.md) trình bày cách chuẩn bị môi trường. [Hướng dẫn kiểm thử](../development/testing.md) trình bày vị trí bộ kiểm thử và lệnh chạy. [Tiêu chuẩn JavaDoc](../development/java-documentation.md) và [tiêu chuẩn mã nguồn](../standards/clean-code.md) quy định cách mô tả và tổ chức mã.

## Cấu hình và công cụ

[Hướng dẫn biến môi trường](../development/environment-variables.md) mô tả các nhóm cấu hình được dùng trong môi trường phát triển. [Hướng dẫn scripts](../../scripts/README.md) mô tả các lệnh hỗ trợ phát triển. [Hướng dẫn Windows](../platform-guides/windows/README.md) tập hợp cách làm việc trên Windows PowerShell.

## Trạng thái triển khai

[Danh mục trạng thái hệ thống](../status/README.md) dẫn đến thông tin riêng về Backend, Android, nhắn tin thời gian thực, CI và công việc còn lại. Các báo cáo trong [thư mục báo cáo](../reports/README.md) lưu kết quả kiểm tra theo từng revision.

Tài liệu kỹ thuật lấy mã nguồn, cấu hình, migration và kiểm thử làm căn cứ khi mô tả trạng thái hiện tại. Thiết kế đã được phê duyệt nhưng đang chờ triển khai cần được ghi rõ để người đọc phân biệt với chức năng đã hoạt động.
