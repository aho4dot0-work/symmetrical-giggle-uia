# Tài liệu nền tảng và Hồ sơ diễn tiến

Repository sử dụng hai nhóm tài liệu có mục đích khác nhau. Tài liệu nền tảng mô tả kiến thức và quy tắc ổn định của hệ thống. Hồ sơ diễn tiến ghi nhận sự kiện, hoạt động, thay đổi hoặc kết quả gắn với một thời điểm.

## Tài liệu nền tảng

Tài liệu nền tảng chứa thông tin có giá trị ổn định, không phụ thuộc vào một lần thực hiện hoặc một giai đoạn cụ thể. Nội dung có thể gồm kiến trúc được chấp thuận, quy tắc nghiệp vụ đang có hiệu lực, hợp đồng kỹ thuật, hướng dẫn ổn định và nguyên tắc dùng chung.

Tên file của nhóm này sử dụng dạng SNAKE_UPPER_CASE.md. Nội dung không chứa kế hoạch tương lai, tiến độ, trạng thái tại một thời điểm hoặc kết quả của một lần kiểm tra. Ví dụ, cấu trúc repository chỉ mô tả các thư mục và thành phần đang tồn tại. Một ý định tạo ứng dụng Flutter trong giai đoạn tiếp theo thuộc Hồ sơ diễn tiến loại kế hoạch.

## Hồ sơ diễn tiến

Tên gọi chính thức của nhóm tài liệu gắn với thời gian là **Hồ sơ diễn tiến**. Nhóm này bao gồm kế hoạch, danh sách kiểm tra, ghi chú, cập nhật, lỗi, báo cáo, phát hành và những bản ghi tương tự. Mỗi hồ sơ mô tả một sự kiện hoặc phạm vi công việc cụ thể, có thời điểm cập nhật và bằng chứng phù hợp.

Hồ sơ diễn tiến được lưu trong [thư mục Hồ sơ diễn tiến](../../docs/records/README.md), chia thành các thư mục theo loại nội dung. Tên file sử dụng chữ thường, tiếng Anh và dấu gạch ngang, theo cấu trúc:

    <big-update>.<major-update>.<feature-module-update>.<small-update>_ddmmyyyy_<document-name>.md

Bốn thành phần phiên bản là số nguyên không âm. Thành phần thứ nhất biểu thị thay đổi quy mô lớn; thành phần thứ hai biểu thị thay đổi lớn ở cấp hệ thống hoặc phân hệ; thành phần thứ ba biểu thị cập nhật chức năng hoặc mô-đun; thành phần thứ tư biểu thị cập nhật nhỏ, sửa lỗi, tài liệu hoặc bảo trì. Phiên bản tăng theo từng chuỗi hồ sơ cùng chủ đề và cấp tăng được chọn theo bản chất thay đổi. Thành phần thứ tư có thể vượt quá 9: cập nhật nhỏ từ `1.0.0.9` tăng thành `1.0.0.10`. Khi thay đổi thuộc cấp chức năng hoặc mô-đun, thành phần thứ ba tăng một đơn vị và thành phần thứ tư trở về 0: `1.0.0.14` tăng thành `1.0.1.0`. Việc đạt đến 9 hoặc 10 không tự làm thay đổi cấp phiên bản. Ngày trong tên file dùng định dạng ddmmyyyy và phải khớp ngày cập nhật trong nội dung. Tham khảo quy tắc đầy đủ trong [Quy chuẩn biên soạn và quản lý tài liệu](../../docs/standards/DOCUMENTATION_GOVERNANCE.md).

## Nội dung của Hồ sơ diễn tiến

Mỗi hồ sơ ghi thời điểm cập nhật theo định dạng 24 giờ hh:mm:ss dd:mm:yyyy, kèm múi giờ. Nội dung trình bày mục tiêu cập nhật, nguyên nhân hoặc lý do, mô tả nội dung, phạm vi thực hiện, chẩn đoán hoặc đánh giá, kết quả, bằng chứng kiểm chứng và vấn đề còn tồn tại. Trường không áp dụng được ghi rõ để người đọc hiểu phạm vi ghi nhận.

Hồ sơ phân biệt dữ kiện đã xác minh với nhận định, giả thuyết và công việc dự kiến. Một kế hoạch phản ánh công việc dự định thực hiện; một báo cáo kết quả chỉ ghi nhận những gì đã thực hiện và có bằng chứng. Hồ sơ diễn tiến ghi nhận quá trình và kết quả, không thay thế tài liệu đặc tả hoặc tài liệu nền tảng.

## Mối quan hệ giữa hai nhóm

Khi một hoạt động trong Hồ sơ diễn tiến tạo ra quyết định hoặc thay đổi có giá trị ổn định, tài liệu nền tảng tương ứng được cập nhật để phản ánh nội dung đang có hiệu lực. Hồ sơ diễn tiến giữ lại bối cảnh, thời điểm và bằng chứng của lần thay đổi. Hai nhóm liên kết với nhau để người đọc hiểu cả quy tắc hiện hành lẫn quá trình hình thành quy tắc đó.
