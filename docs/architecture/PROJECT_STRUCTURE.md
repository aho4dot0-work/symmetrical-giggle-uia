# Cấu trúc repository

Repository gồm Backend Spring Boot, ứng dụng Android Native và ứng dụng Flutter. Ba thành phần ứng dụng nằm ở cấp thư mục cao nhất; mỗi ứng dụng có mã nguồn, cấu hình build, kiểm thử và workflow CI theo nền tảng.

```text
symmetrical-giggle/
├── .github/workflows/  # Quy trình kiểm tra CI
├── android/            # Ứng dụng Android Native
├── backend/            # Ứng dụng Spring Boot, dữ liệu và migration
│   └── src/main/java/com/ec/chat_backend/
│       ├── collaboration/workspace/ # Bounded Context Workspace
│       │   ├── application/         # Điều phối nghiệp vụ và giao dịch
│       │   ├── domain/
│       │   │   ├── model/           # Permission và mô hình miền
│       │   │   └── repository/      # Persistence ports
│       │   ├── infrastructure/
│       │   │   └── repository/      # JDBC persistence adapters
│       │   └── presentation/        # REST controllers và request contracts
│       └── communication/           # Hội thoại, tin nhắn và chat Workspace
├── flutter/            # Ứng dụng Flutter độc lập
├── docs/               # Tài liệu nền tảng và Hồ sơ diễn tiến
├── maintenance/        # Quy trình và hướng dẫn bảo trì
├── scripts/            # Tập lệnh phát triển, kiểm tra và nghiệm thu runtime
│   └── flutter/         # Chụp ảnh mobile và ghi nhận hồ sơ nghiệm thu giao diện
├── CONTRIBUTING.md
├── COPYRIGHT
├── LICENSE
├── README.md
├── GETTING_STARTED.md
└── GIT_PUSH_GUIDE.md
```

## Ranh giới kiến trúc Workspace

Application services phụ thuộc vào hợp đồng repository trong domain; SQL và JDBC chỉ nằm trong infrastructure adapters. Tương tác với bounded context Conversation sử dụng các repository ports của Conversation, không truy cập trực tiếp persistence API từ application layer.

## Trách nhiệm theo nền tảng

Backend quản lý quy tắc nghiệp vụ, dữ liệu, REST API, xác thực và phân phối sự kiện tin nhắn thời gian thực. Android Native và Flutter cung cấp hai ứng dụng di động độc lập, tiếp nhận thao tác người dùng và giao tiếp với Backend qua các hợp đồng REST cùng WebSocket dùng chung.

Thư mục `docs/` chứa tài liệu nền tảng, được tổ chức theo chủ đề kỹ thuật và nghiệp vụ, cùng các hồ sơ có phiên bản trong `docs/records/`. Thư mục `scripts/` chứa các tập lệnh phục vụ phát triển và kiểm tra repository. Tài liệu kỹ thuật của Flutter nằm trong [FLUTTER_DESIGN.md](../flutter/FLUTTER_DESIGN.md); tài liệu Android Native nằm trong [DESIGN.md](../android/DESIGN.md).

## Dữ liệu chạy và tệp được tạo

Tệp đính kèm, ảnh đại diện và hình nền do người dùng tải lên là dữ liệu phát sinh trong quá trình vận hành. Môi trường phát triển sử dụng vùng lưu trữ cục bộ được Git bỏ qua; môi trường triển khai thực tế cần dùng dịch vụ lưu trữ phù hợp. Kết quả build, bộ nhớ đệm, nhật ký, thông tin xác thực và cấu hình gắn với máy phát triển được quản lý theo quy tắc trong `.gitignore`.

## Tài liệu liên quan

Cấu trúc các thành phần Backend được trình bày trong [Tổng quan kiến trúc](OVERVIEW.md) và [Kiến trúc phân lớp Backend](LAYERED_ARCHITECTURE.md). Thiết kế giao tiếp WebSocket được mô tả trong [Kiến trúc nhắn tin thời gian thực](REALTIME_MESSAGING.md). Hồ sơ trạng thái theo từng thời điểm được tra cứu trong [Danh mục trạng thái hệ thống](../status/README.md).
