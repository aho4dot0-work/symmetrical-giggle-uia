# Cấu trúc tệp trên Windows

Tài liệu này hướng dẫn tìm các thành phần chính của repository khi làm việc bằng Windows PowerShell. Cấu trúc thư mục giống nhau trên các hệ điều hành; điểm khác biệt chủ yếu nằm ở cách viết đường dẫn và lệnh thực thi.

## Các thư mục cấp cao

```text
symmetrical-giggle/
├── backend/       # Backend Spring Boot và dữ liệu
├── android/       # Ứng dụng Android gốc
├── flutter/       # Vị trí dành cho ứng dụng Flutter tương lai
├── docs/          # Tài liệu kỹ thuật và nghiệp vụ
├── scripts/       # Tập lệnh shell và PowerShell
├── README.md
└── GETTING_STARTED.md
```

## Tập lệnh PowerShell

Các tập lệnh chạy trên Windows nằm trong `scripts/`. `start-dev.ps1` khởi chạy Backend và hạ tầng. `stop-dev.ps1` dừng dịch vụ. `restart-dev.ps1` thực hiện dừng và khởi chạy lại. `reset-dev.ps1` đặt lại môi trường theo các tùy chọn được cung cấp. `health-check.ps1` kiểm tra tình trạng dịch vụ. `run-e2e.ps1` điều phối kiểm thử đầu cuối.

## Tệp cấu hình

`backend/.env.template` là mẫu cấu hình cho Backend. `backend/.env` chứa giá trị riêng của máy phát triển. `android/local.properties` lưu cấu hình Android cục bộ. Các tệp chứa thông tin xác thực và khóa bí mật cần được giữ ngoài Git.

## Tìm tài liệu theo mục đích

Tài liệu kỹ thuật nằm trong [docs/ky-thuat](../../technical/README.md) và các thư mục chuyên môn. Mô tả chức năng và quy tắc nghiệp vụ nằm trong [docs/nghiep-vu](../../business/README.md). Hướng dẫn thao tác PowerShell nằm trong [Tích hợp PowerShell](integration-guide.md) và [Tra cứu lệnh nhanh](quick-reference.md).
