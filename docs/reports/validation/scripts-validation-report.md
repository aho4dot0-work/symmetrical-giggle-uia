# Báo cáo kiểm chứng và sửa chữa tập lệnh phát triển

**Ngày đánh giá ban đầu:** 2026-06-16  
**Tính chất:** Hồ sơ kiểm chứng lịch sử

## Phạm vi

Báo cáo ban đầu kiểm kê các tập lệnh shell và PowerShell dùng để khởi chạy, dừng, khởi động lại, đặt lại môi trường, kiểm tra dịch vụ và chạy kiểm thử đầu cuối. Các thư viện hàm dùng chung và tập lệnh hỗ trợ Backend cũng được xem xét.

## Kết quả được ghi nhận

Báo cáo ghi nhận các cặp tập lệnh shell và PowerShell cho những tác vụ phát triển chính. Một số nội dung được kiểm tra gồm phụ thuộc công cụ, cách truyền tham số, quản lý tiến trình, khởi chạy Docker Compose và giữ mã thoát của lệnh.

## Hướng dẫn hiện hành

Các lệnh được duy trì trong [scripts/README.md](../../../scripts/README.md). Tài liệu hướng dẫn theo Windows nằm trong [platform-guides/windows](../../platform-guides/windows/README.md). Những kết quả trong báo cáo này phản ánh môi trường và revision được kiểm tra vào ngày ghi nhận; khi cần xác nhận trạng thái mới, hãy chạy lại tập lệnh tương ứng.
