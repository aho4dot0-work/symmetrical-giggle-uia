# Cấu trúc repository

Repository hiện có ứng dụng Backend và ứng dụng Android gốc. Hai ứng dụng được đặt ở cấp thư mục cao nhất để mỗi nền tảng có thể phát triển, build và kiểm thử theo quy trình riêng.

```text
symmetrical-giggle/
├── backend/       # Ứng dụng Spring Boot, dữ liệu và migration
├── android/       # Ứng dụng Android gốc
├── flutter/       # Vị trí dành cho ứng dụng Flutter trong tương lai
├── docs/          # Tài liệu kỹ thuật và chức năng, nghiệp vụ
├── scripts/       # Tập lệnh phát triển và kiểm tra
├── README.md
├── GETTING_STARTED.md
└── LICENSE
```

## Trách nhiệm theo nền tảng

Backend quản lý quy tắc nghiệp vụ, dữ liệu, REST API, xác thực và phân phối sự kiện tin nhắn thời gian thực. Android cung cấp giao diện di động, tiếp nhận thao tác của người dùng và giao tiếp với Backend qua REST cùng WebSocket.

Thư mục Flutter được dành cho một ứng dụng độc lập. Khi triển khai nền tảng này, mã nguồn Flutter sẽ có quy trình build và kiểm thử riêng. Các thư mục `docs/` và `scripts/` phục vụ chung cho repository, trừ những nội dung được ghi rõ dành cho một nền tảng cụ thể.

## Dữ liệu chạy và tệp được tạo

Tệp đính kèm, ảnh đại diện và hình nền do người dùng tải lên là dữ liệu phát sinh trong quá trình vận hành. Môi trường phát triển sử dụng vùng lưu trữ cục bộ được Git bỏ qua; môi trường triển khai thực tế cần dùng dịch vụ lưu trữ phù hợp. Kết quả build, bộ nhớ đệm, nhật ký, thông tin xác thực và cấu hình riêng của máy phát triển được quản lý theo quy tắc trong `.gitignore`.

## Tài liệu liên quan

Cấu trúc các thành phần Backend được trình bày trong [Tổng quan kiến trúc](overview.md) và [Kiến trúc phân lớp Backend](layered-architecture.md). Thiết kế giao tiếp WebSocket được trình bày riêng trong [Kiến trúc nhắn tin thời gian thực](realtime-messaging.md). Trạng thái triển khai của từng thành phần được duy trì trong [Danh mục trạng thái hệ thống](../status/README.md).
