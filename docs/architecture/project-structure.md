# Cấu trúc repository

Repository hiện có ứng dụng Backend và ứng dụng Android gốc. Hai ứng dụng được đặt ở cấp thư mục cao nhất để mỗi nền tảng có thể phát triển, build và kiểm thử theo quy trình riêng.

```text
chat-app/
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

## Giao tiếp thời gian thực

Android nhận sự kiện tin nhắn qua kết nối WebSocket có xác thực. REST tiếp tục phục vụ lịch sử tin nhắn, phân trang, tải tệp và những thao tác cần phản hồi trực tiếp. Backend kiểm tra danh tính và quyền thành viên hội thoại trước khi phân phối sự kiện. Khi kết nối được khôi phục, Android tải lịch sử qua REST để đối chiếu dữ liệu.

Bộ quản lý phiên WebSocket hiện lưu trong bộ nhớ của một tiến trình. Khi triển khai nhiều bản sao Backend, hệ thống cần thêm cơ chế phân phối sự kiện dùng chung để các phiên kết nối ở những tiến trình khác nhau nhận được cùng một sự kiện.
