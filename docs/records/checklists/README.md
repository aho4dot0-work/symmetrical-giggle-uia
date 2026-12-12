# Hồ sơ danh sách kiểm tra

Lưu checklist cho một lần kiểm tra hoặc một phạm vi nghiệm thu cụ thể. Mỗi mục cần có kết quả, người hoặc thành phần thực hiện nếu biết, bằng chứng và thời điểm. Checklist tái sử dụng lâu dài thuộc tài liệu nền tảng; kết quả của từng lần chạy thuộc hồ sơ theo thời gian.

Dùng tên theo quy tắc chung trong [Danh mục hồ sơ](../README.md). Mẫu nội dung nằm tại [Mẫu hồ sơ](../RECORD_TEMPLATE.md).


## Bằng chứng giao diện Flutter

Sử dụng [Mẫu nghiệm thu giao diện Flutter](../../flutter/FLUTTER_UI_ACCEPTANCE_TEMPLATE.md) cho từng màn hình hoặc thay đổi bố cục thuộc phạm vi nghiệm thu.

Hồ sơ nghiệm thu giao diện Flutter lưu ảnh runtime mobile và desktop dưới `evidence/flutter/`, theo feature, màn hình và commit SHA. Hồ sơ checklist cần liên kết trực tiếp đến ảnh và ghi môi trường, kích thước viewport, trạng thái giao diện cùng revision được nghiệm thu. Mỗi revision có bộ ảnh bất biến và đường dẫn riêng. Để ghi bộ ảnh runtime vào Git, thêm marker `scripts/flutter/COMMIT_UI_EVIDENCE` vào revision cần nghiệm thu; runtime CI tạo checklist, cập nhật manifest, commit ảnh lên nhánh PR và xóa marker. Hồ sơ bắt đầu ở trạng thái blocked cho đến khi rà soát trực quan hoàn tất. Quy định chi tiết nằm trong [Thiết kế kỹ thuật ứng dụng Flutter](../../flutter/FLUTTER_DESIGN.md).

- [1.0.0.0_11122026_flutter-initial-ui-acceptance.md](1.0.0.0_11122026_flutter-initial-ui-acceptance.md) — bằng chứng runtime Flutter mobile và desktop.
- [1.0.0.1_11122026_flutter-initial-ui-acceptance.md](1.0.0.1_11122026_flutter-initial-ui-acceptance.md) — kết quả rà soát ảnh và điều kiện nghiệm thu còn thiếu.

- [1.0.0.2_11122026_flutter-initial-ui-acceptance.md](1.0.0.2_11122026_flutter-initial-ui-acceptance.md) — bằng chứng runtime Flutter mobile và desktop.
- [1.0.0.3_11122026_flutter-initial-ui-acceptance.md](1.0.0.3_11122026_flutter-initial-ui-acceptance.md) — rà soát trực quan và xác minh tính toàn vẹn bộ ảnh runtime.

- [1.0.0.4_11122026_flutter-initial-ui-acceptance.md](1.0.0.4_11122026_flutter-initial-ui-acceptance.md) — bằng chứng runtime Flutter mobile và desktop.
- [1.0.0.5_11122026_flutter-initial-ui-acceptance.md](1.0.0.5_11122026_flutter-initial-ui-acceptance.md) — rà soát ảnh, tính toàn vẹn và phép đo tương phản màu.

- [1.0.0.6_11122026_flutter-initial-ui-acceptance.md](1.0.0.6_11122026_flutter-initial-ui-acceptance.md) — bằng chứng runtime Flutter mobile và desktop.

- [1.0.0.7_11122026_flutter-initial-ui-acceptance.md](1.0.0.7_11122026_flutter-initial-ui-acceptance.md) — bằng chứng runtime Flutter mobile và desktop.
- [1.0.0.8_11122026_flutter-initial-ui-acceptance-visual-review.md](1.0.0.8_11122026_flutter-initial-ui-acceptance-visual-review.md) — rà soát trực quan và xác minh tính toàn vẹn 19 ảnh runtime; các điều kiện nghiệm thu thiết bị thật còn mở.
- [1.0.0.9_11122026_flutter-ci-and-runtime-revalidation.md](1.0.0.9_11122026_flutter-ci-and-runtime-revalidation.md) — xác minh lại ba workflow CI và đối chiếu 19 ảnh runtime trên PR head dc554901.
- [1.0.0.10_11122026_flutter-final-ci-runtime-revalidation.md](1.0.0.10_11122026_flutter-final-ci-runtime-revalidation.md) — xác minh 3/3 CI, 32 Flutter tests và 19 ảnh runtime trên PR head 691fc66.
- [1.0.0.11_11122026_flutter-final-head-ci-runtime-review.md](1.0.0.11_11122026_flutter-final-head-ci-runtime-review.md) — xác minh 3/3 CI trên final head 2e25eda, rà soát và đối chiếu pixel 19 ảnh runtime.
- [1.0.0.12_11122026_flutter-current-head-ci-runtime-review.md](1.0.0.12_11122026_flutter-current-head-ci-runtime-review.md) — xác minh 3/3 CI, 32 Flutter tests và đối chiếu pixel 19 ảnh runtime trên PR head 9f407b2.
- [1.0.0.13_11122026_flutter-runtime-revalidation-after-record-update.md](1.0.0.13_11122026_flutter-runtime-revalidation-after-record-update.md) — xác minh 3/3 CI, 32 Flutter tests và đối chiếu pixel 19 ảnh runtime trên PR head 2311b31.
- [1.0.0.14_11122026_flutter-final-ci-runtime-evidence-review.md](1.0.0.14_11122026_flutter-final-ci-runtime-evidence-review.md) — xác minh 3/3 CI, 33 Flutter tests và rà soát pixel 19 ảnh runtime trên PR head c46e9f0.
- [1.0.0.15_11122026_flutter-presence-indicator-cleanup-and-runtime-review.md](1.0.0.15_11122026_flutter-presence-indicator-cleanup-and-runtime-review.md) — loại bỏ chỉ báo hiện diện dư thừa, xác minh 34 Flutter tests và rà soát 19 ảnh runtime.

- [1.0.0.8_12122026_flutter-initial-ui-acceptance.md](1.0.0.8_12122026_flutter-initial-ui-acceptance.md) — bằng chứng runtime Flutter mobile và desktop.

- [1.0.0.9_12122026_flutter-initial-ui-acceptance.md](1.0.0.9_12122026_flutter-initial-ui-acceptance.md) — bằng chứng runtime Flutter mobile và desktop.

- [1.0.0.10_12122026_flutter-initial-ui-acceptance.md](1.0.0.10_12122026_flutter-initial-ui-acceptance.md) — bằng chứng runtime Flutter mobile và desktop.


- [1.0.0.16_12122026_flutter-current-head-ci-runtime-review.md](1.0.0.16_12122026_flutter-current-head-ci-runtime-review.md) — xác minh 3/3 CI, 39 Flutter tests và 21 ảnh runtime pixel-identical trên PR head e1dff1d.
- [1.0.0.17_12122026_flutter-people-keyboard-accessibility-and-runtime-review.md](1.0.0.17_12122026_flutter-people-keyboard-accessibility-and-runtime-review.md) — sửa keyboard focus và semantics của People, xác minh 42 Flutter tests, 3/3 CI và 21 ảnh runtime pixel-identical trên PR head b32c1f0.

- [1.0.0.18_12122026_flutter-inbox-workspace-keyboard-accessibility.md](1.0.0.18_12122026_flutter-inbox-workspace-keyboard-accessibility.md) — bổ sung keyboard focus và semantics cho Inbox/Workspace; xác minh 43 Flutter tests, 3/3 CI và 21 ảnh runtime pixel-identical trên PR head a967b4f.
