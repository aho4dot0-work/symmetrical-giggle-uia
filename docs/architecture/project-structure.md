# Cấu trúc repository

Repository gồm ứng dụng Backend và ứng dụng Android gốc. Hai ứng dụng được đặt ở cấp thư mục cao nhất để mỗi nền tảng có thể phát triển, build và kiểm thử theo quy trình riêng.

```text
symmetrical-giggle/
├── .github/workflows/  # Quy trình kiểm tra tự động
├── android/            # Ứng dụng Android gốc
├── backend/            # Ứng dụng Spring Boot, dữ liệu và migration
├── docs/               # Tài liệu nền tảng và Hồ sơ diễn tiến
├── maintenance/        # Quy trình và hướng dẫn bảo trì
├── scripts/            # Tập lệnh phát triển và kiểm tra
├── CONTRIBUTING.md
├── COPYRIGHT
├── LICENSE
├── README.md
├── getting-started.md
└── git-push-guide.md
```

## Trách nhiệm theo nền tảng

Backend quản lý quy tắc nghiệp vụ, dữ liệu, REST API, xác thực và phân phối sự kiện tin nhắn thời gian thực. Android cung cấp giao diện di động, tiếp nhận thao tác của người dùng và giao tiếp với Backend qua REST cùng WebSocket.

Thư mục `docs/` chứa tài liệu nền tảng, được tổ chức theo chủ đề kỹ thuật và nghiệp vụ, cùng các hồ sơ có phiên bản trong `docs/records/`. Thư mục `scripts/` chứa các tập lệnh phục vụ phát triển và kiểm tra repository.

## Dữ liệu chạy và tệp được tạo

Tệp đính kèm, ảnh đại diện và hình nền do người dùng tải lên là dữ liệu phát sinh trong quá trình vận hành. Môi trường phát triển sử dụng vùng lưu trữ cục bộ được Git bỏ qua; môi trường triển khai thực tế cần dùng dịch vụ lưu trữ phù hợp. Kết quả build, bộ nhớ đệm, nhật ký, thông tin xác thực và cấu hình riêng của máy phát triển được quản lý theo quy tắc trong `.gitignore`.

## Tài liệu liên quan

Cấu trúc các thành phần Backend được trình bày trong [Tổng quan kiến trúc](overview.md) và [Kiến trúc phân lớp Backend](layered-architecture.md). Thiết kế giao tiếp WebSocket được trình bày riêng trong [Kiến trúc nhắn tin thời gian thực](realtime-messaging.md). Hồ sơ trạng thái theo từng thời điểm được tra cứu trong [Danh mục trạng thái hệ thống](../status/README.md).
