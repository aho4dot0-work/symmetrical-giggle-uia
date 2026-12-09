# Hồ sơ Easter egg

Đây là chuỗi Hồ sơ diễn tiến độc lập, không thuộc `docs/records/` và không sử dụng phiên bản sản phẩm.

Tên hồ sơ theo cấu trúc `EASTER_EGG_<big>_<major>_<feature>_<small>_ddmmyyyy.md`. Trường phiên bản bên trong dùng tiền tố `easter.egg.`, ví dụ `easter.egg.1.0.0.1`.

Mỗi hồ sơ giữ cấu trúc chín mục bắt buộc của repository, kèm thời điểm có múi giờ, bằng chứng và câu đố gợi ý. Sau khi hợp nhất, hồ sơ không được sửa hoặc xóa. Git blob SHA được lưu trong [manifest Easter egg](../../../.github/documentation/easter-egg-integrity.json) và kiểm tra bằng [validator Easter egg](../../../scripts/check-easter-egg.py).

Quy tắc tăng phiên bản và nội dung được quy định trong [EASTER_EGG_GOVERNANCE.md](../EASTER_EGG_GOVERNANCE.md).
