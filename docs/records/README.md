# Hồ sơ diễn tiến

Đây là kho Hồ sơ diễn tiến của repository, lưu các bản ghi gắn với thời điểm, sự kiện hoặc giai đoạn thực hiện. Mỗi hồ sơ có phiên bản, ngày trong tên file và thời điểm cập nhật đầy đủ trong nội dung. Hồ sơ cũ được giữ nguyên để bảo toàn lịch sử; cập nhật mới tạo hồ sơ mới thay vì ghi đè. Sau khi hợp nhất vào `main`, không sửa, đổi tên hoặc xóa hồ sơ. Đính chính được ghi trong hồ sơ mới, liên kết đến hồ sơ gốc và nêu rõ nội dung cần hiệu chỉnh. Khi đổi tên tài liệu nền tảng, giữ đường dẫn cũ bằng trang tương thích để liên kết lịch sử tiếp tục hoạt động.

Tính toàn vẹn của hồ sơ được kiểm tra bằng [manifest record-integrity.json](../../.github/documentation/record-integrity.json) và [validator tài liệu](../../scripts/check-documentation.py). Manifest chỉ nhận mục mới; Git blob SHA của hồ sơ đã đăng ký không được thay đổi hoặc xóa.

## Phân loại hồ sơ

- [Kế hoạch](plans/README.md): mục tiêu, phạm vi dự kiến, mốc và điều kiện thực hiện
- [Danh sách kiểm tra](checklists/README.md): các bước và kết quả kiểm tra theo từng lần thực hiện
- [Ghi chú](notes/README.md): ghi nhận quan sát, trao đổi và quyết định tạm thời
- [Cập nhật](updates/README.md): thay đổi trạng thái, triển khai hoặc tiến độ tại một thời điểm
- [Lỗi](errors/README.md): sự cố, điều kiện tái hiện, chẩn đoán và xử lý
- [Báo cáo](reports/README.md): kết quả đánh giá, kiểm chứng và tổng kết một phạm vi công việc
- [Phát hành](releases/README.md): hồ sơ phiên bản phát hành và bằng chứng bàn giao

## Quy tắc tên

Tên hồ sơ có cấu trúc `<big-update>.<major-update>.<feature-module-update>.<small-update>_ddmmyyyy_<document-name>.md`. Phiên bản được cấp tại hồ sơ update cha của mỗi đợt công việc. Mọi hồ sơ thành phần như plan, checklist, note, error, report và release phải dùng cùng phiên bản với hồ sơ update cha, đồng thời liên kết trực tiếp đến hồ sơ đó; không tạo chuỗi phiên bản độc lập cho hồ sơ thành phần. Nhiều checklist hoặc báo cáo trong cùng đợt có thể dùng chung phiên bản; ngày và document-name phân biệt từng bản ghi. Chỉ tăng phiên bản khi tạo đợt cập nhật mới theo chuỗi tương ứng. Xem [Quy tắc quan hệ hồ sơ cập nhật và tài liệu thành phần](../../maintenance/documentation/RECORD_ASSOCIATION_AND_VERSIONING.md). Thành phần thứ tư có thể vượt quá 9; ví dụ, cập nhật nhỏ từ `1.0.0.9` tăng thành `1.0.0.10`. Khi thay đổi thuộc cấp chức năng hoặc mô-đun, thành phần thứ ba tăng một đơn vị và thành phần thứ tư trở về 0; ví dụ, `1.0.0.14` tăng thành `1.0.1.0`. Số lượng hồ sơ hoặc việc thành phần cuối đạt đến 9 không tự quyết định cấp tăng. Phần ngày dùng định dạng `ddmmyyyy`; tên mô tả dùng tiếng Anh, chữ thường và dấu gạch ngang. Quy tắc đầy đủ nằm trong [Quy chuẩn biên soạn và quản lý tài liệu](../standards/DOCUMENTATION_GOVERNANCE.md).

## Quan hệ giữa update và hồ sơ thành phần

Mỗi đợt công việc phải có một hồ sơ update làm bản ghi gốc. Checklist, plan, note, error, report và release thuộc đợt đó kế thừa cùng phiên bản, liên kết đến hồ sơ cha và được liệt kê ngược trong hồ sơ update. Không chấp nhận checklist độc lập không có update cha. Quy trình và cách xử lý lịch sử cũ được quy định trong [Quy tắc quan hệ hồ sơ cập nhật và tài liệu thành phần](../../maintenance/documentation/RECORD_ASSOCIATION_AND_VERSIONING.md).

## Thời điểm và nội dung

Mỗi hồ sơ sử dụng đầy đủ cấu trúc trong [Mẫu hồ sơ](RECORD_TEMPLATE.md), giữ nguyên các tiêu đề bắt buộc và ghi thời điểm cập nhật theo định dạng 24 giờ `hh:mm:ss dd:mm:yyyy` kèm múi giờ. Nội dung cần nêu mục tiêu, nguyên nhân hoặc lý do, mô tả, phạm vi, chẩn đoán, kết quả, bằng chứng và vấn đề còn tồn tại. Những trường không áp dụng cần ghi rõ “Không áp dụng”. Trước khi công bố, đối chiếu [Danh sách kiểm tra chất lượng tài liệu](../../maintenance/documentation/DOCUMENTATION_REVIEW_CHECKLIST.md).

Hồ sơ diễn tiến ghi nhận sự kiện và kết quả, không thay thế tài liệu đặc tả hoặc tài liệu nền tảng. Khi một kết quả làm thay đổi kiến trúc, hợp đồng API hoặc quy tắc nghiệp vụ, cập nhật tài liệu nền tảng tương ứng và liên kết đến hồ sơ này.
