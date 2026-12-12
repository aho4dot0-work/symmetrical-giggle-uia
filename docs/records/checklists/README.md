# Hồ sơ danh sách kiểm tra

Lưu checklist cho một lần kiểm tra hoặc một phạm vi nghiệm thu cụ thể. Mỗi mục cần có kết quả, người hoặc thành phần thực hiện nếu biết, bằng chứng và thời điểm. Checklist tái sử dụng lâu dài thuộc tài liệu nền tảng; kết quả của từng lần chạy thuộc hồ sơ theo thời gian.

Dùng tên theo quy tắc chung trong [Danh mục hồ sơ](../README.md). Mẫu nội dung nằm tại [Mẫu hồ sơ](../RECORD_TEMPLATE.md).


## Rà soát bảo mật endpoint

- [1.0.0.0_12122026_ngrok-endpoint-security-scan.md](1.0.0.0_12122026_ngrok-endpoint-security-scan.md) — ghi nhận quét cấu hình trên branch/tag refs, rà soát Ngrok Authtoken và trạng thái xử lý Git history.

## Bằng chứng giao diện Flutter

Sử dụng [Mẫu nghiệm thu giao diện Flutter](../../flutter/FLUTTER_UI_ACCEPTANCE_TEMPLATE.md) cho từng màn hình hoặc thay đổi bố cục thuộc phạm vi nghiệm thu.

Hồ sơ nghiệm thu giao diện Flutter lưu ảnh runtime mobile và desktop dưới `evidence/flutter/`, theo feature, màn hình và commit SHA. Hồ sơ checklist cần liên kết trực tiếp đến ảnh và ghi môi trường, kích thước viewport, trạng thái giao diện cùng revision được nghiệm thu. Mỗi revision có bộ ảnh bất biến và đường dẫn riêng. Quy định chi tiết nằm trong [Thiết kế kỹ thuật ứng dụng Flutter](../../flutter/FLUTTER_DESIGN.md).
