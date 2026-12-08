# Báo cáo đánh giá hỗ trợ Windows PowerShell

**Ngày đánh giá ban đầu:** 2026-06-16  
**Phạm vi:** Tập lệnh phát triển trên Windows  
**Tính chất:** Hồ sơ lịch sử

## Mục tiêu

Đợt triển khai bổ sung cách chạy các tác vụ phát triển trực tiếp bằng PowerShell. Trọng tâm là quản lý tiến trình Windows, điều khiển Docker Compose, truyền tham số và giữ mã thoát của lệnh để hỗ trợ kiểm tra tự động.

## Các tập lệnh được ghi nhận

| Tập lệnh | Công việc |
|---|---|
| `start-dev.ps1` | Khởi chạy Backend và dịch vụ hạ tầng |
| `stop-dev.ps1` | Dừng môi trường phát triển |
| `restart-dev.ps1` | Khởi động lại môi trường |
| `reset-dev.ps1` | Đặt lại dữ liệu và tài nguyên cục bộ |
| `health-check.ps1` | Kiểm tra tình trạng dịch vụ |
| `run-e2e.ps1` | Chạy kiểm thử đầu cuối |

Báo cáo gốc cũng ghi nhận module hỗ trợ PowerShell `WinDevHelper.psm1` và các tập lệnh shell dùng chung. Tên và chức năng thực tế cần được đối chiếu với thư mục `scripts/` hiện tại.

## Tài liệu hiện hành

Cách sử dụng lệnh được duy trì trong [scripts/README.md](../../../scripts/README.md) và các trang [hướng dẫn Windows](../../platform-guides/windows/README.md). Báo cáo này giữ lại lịch sử triển khai; những chi tiết về số dòng hoặc trạng thái từng tập lệnh phản ánh thời điểm đánh giá ban đầu.
