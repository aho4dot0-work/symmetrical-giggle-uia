# Tài liệu kỹ thuật

Nhóm tài liệu này giải thích cách hệ thống được tổ chức, cách các thành phần trao đổi dữ liệu và cách đội ngũ phát triển xây dựng, kiểm tra, triển khai phần mềm. Nội dung hướng đến lập trình viên, người rà soát mã nguồn và người chịu trách nhiệm vận hành hệ thống.

## Kiến trúc và cấu trúc hệ thống

[Tổng quan kiến trúc](../architecture/OVERVIEW.md) mô tả hình dạng hệ thống và trách nhiệm của các ứng dụng. [Các miền nghiệp vụ](../architecture/BOUNDED_CONTEXTS.md) giải thích ranh giới và trách nhiệm của từng miền. [Kiến trúc phân lớp Backend](../architecture/LAYERED_ARCHITECTURE.md) trình bày vai trò của các lớp xử lý. [Cấu trúc repository](../architecture/PROJECT_STRUCTURE.md) mô tả các thư mục và phạm vi của từng ứng dụng. [Nền tảng công nghệ](../architecture/TECHNOLOGY_STACK.md) tổng hợp phiên bản công nghệ trong cấu hình dự án. [Các quyết định kiến trúc](../architecture/decisions/README.md) lưu lại lý do lựa chọn những hướng thiết kế quan trọng.

## Quan sát và vận hành Backend\n\n[Đặc tả WatchDog](WATCHDOG_LOGGING.md) mô tả cách ghi response HTTP vào JSONL, redaction, xoay vòng, retention, quyền file và giới hạn dữ liệu. Hướng dẫn thao tác nằm trong [guide vận hành WatchDog](../../guide/WATCHDOG_OPERATIONS.md).\n\n## API và giao tiếp thời gian thực

[Tài liệu API](../api/README.md) giới thiệu các hợp đồng HTTP theo miền chức năng. [Kiến trúc nhắn tin thời gian thực](../architecture/REALTIME_MESSAGING.md) giải thích kết nối WebSocket, xác thực, đăng ký hội thoại và đồng bộ lịch sử.

## Ứng dụng Android Native

[Tài liệu kỹ thuật Android](../android/DESIGN.md) mô tả cấu trúc ứng dụng, thư viện, điều hướng, cấu hình môi trường và kết nối Backend. [Hướng dẫn thiết lập Android](../development/ANDROID_SETUP.md) trình bày các bước chuẩn bị môi trường trên máy phát triển.

## Ứng dụng Flutter

[Tài liệu kỹ thuật Flutter](../flutter/FLUTTER_DESIGN.md) mô tả scaffold, cấu trúc Dart, cấu hình môi trường, phân tích mã nguồn, widget test và build ứng dụng. [Nguyên tắc thiết kế giao diện Flutter](../flutter/FLUTTER_INTERFACE_DESIGN_PRINCIPLES.md) quy định khảo sát sản phẩm, định hướng thị giác, responsive layout, accessibility và nghiệm thu. [Nguyên tắc chất lượng mã nguồn Flutter](../flutter/FLUTTER_CODE_QUALITY.md) bổ sung tiêu chuẩn phân lớp, dependency, quản lý trạng thái, bất đồng bộ và kiểm thử.

## Phát triển và kiểm thử

[Hướng dẫn bắt đầu](../../GETTING_STARTED.md) trình bày cách chuẩn bị môi trường. [Hướng dẫn kiểm thử](../development/TESTING.md) trình bày vị trí bộ kiểm thử và lệnh chạy. [Tiêu chuẩn JavaDoc](../development/JAVA_DOCUMENTATION.md) và [tiêu chuẩn mã nguồn](../standards/CLEAN_CODE.md) quy định cách mô tả và tổ chức mã.

## Cấu hình và công cụ

[Hướng dẫn biến môi trường](../development/ENVIRONMENT_VARIABLES.md) mô tả các nhóm cấu hình được dùng trong môi trường phát triển. [Hướng dẫn scripts](../../scripts/README.md) mô tả các lệnh hỗ trợ phát triển. [Hướng dẫn Windows](../platform-guides/windows/README.md) tập hợp cách làm việc trên Windows PowerShell.

## Ngôn ngữ mã nguồn trong repository

Danh sách ngôn ngữ được GitHub nhận diện trong repository có tại [GitHub Languages API](https://api.github.com/repos/rango-udi/symmetrical-giggle/languages). Phản hồi là JSON object: khóa là tên ngôn ngữ, giá trị là số byte mã nguồn GitHub tính cho ngôn ngữ đó. Dữ liệu được GitHub phân loại từ repository và có thể thay đổi khi mã nguồn thay đổi. Số byte không phải tỷ lệ phần trăm và cũng không khẳng định một ngôn ngữ được dùng trong ứng dụng ở thời gian chạy.

## Hồ sơ kiểm chứng và trạng thái

[Danh mục trạng thái hệ thống](../status/README.md) dẫn đến các hồ sơ cập nhật theo thời điểm. [Danh mục hồ sơ](../records/README.md) phân loại kế hoạch, checklist, ghi chú, cập nhật, lỗi, báo cáo và phát hành. Các hồ sơ CI phải ghi revision, workflow run và kết quả thực tế.

Tài liệu kỹ thuật lấy mã nguồn, cấu hình, migration và kiểm thử làm căn cứ khi mô tả hành vi ổn định. Trạng thái theo thời điểm và các công việc dự kiến phải được ghi trong hồ sơ riêng, không ghép vào tài liệu nền tảng.
