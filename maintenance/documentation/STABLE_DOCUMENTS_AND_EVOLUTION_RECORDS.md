# Tài liệu nền tảng và Hồ sơ diễn tiến

Repository sử dụng hai nhóm tài liệu có mục đích khác nhau. Tài liệu nền tảng mô tả kiến thức và quy tắc ổn định của hệ thống. Hồ sơ diễn tiến ghi nhận sự kiện, hoạt động, thay đổi hoặc kết quả gắn với một thời điểm.

## Tài liệu nền tảng

Tài liệu nền tảng chứa thông tin có giá trị ổn định, không phụ thuộc vào một lần thực hiện hoặc một giai đoạn cụ thể. Nội dung có thể gồm kiến trúc được chấp thuận, quy tắc nghiệp vụ đang có hiệu lực, hợp đồng kỹ thuật, hướng dẫn ổn định và nguyên tắc dùng chung.

Tên file của nhóm này sử dụng dạng SNAKE_UPPER_CASE.md. Nội dung không chứa kế hoạch tương lai, tiến độ, trạng thái tại một thời điểm hoặc kết quả của một lần kiểm tra. Ví dụ, cấu trúc repository chỉ mô tả các thư mục và thành phần đang tồn tại. Một ý định tạo ứng dụng Flutter trong giai đoạn tiếp theo thuộc Hồ sơ diễn tiến loại kế hoạch.

## Hồ sơ diễn tiến

Tên gọi chính thức của nhóm tài liệu gắn với thời gian là **Hồ sơ diễn tiến**. Nhóm này bao gồm kế hoạch, danh sách kiểm tra, ghi chú, cập nhật, lỗi, báo cáo, phát hành và những bản ghi tương tự. Mỗi hồ sơ mô tả một sự kiện hoặc phạm vi công việc cụ thể, có thời điểm cập nhật và bằng chứng phù hợp.

Hồ sơ diễn tiến được lưu trong [thư mục Hồ sơ diễn tiến](../../docs/records/README.md), chia thành các thư mục theo loại nội dung. Tên file sử dụng chữ thường, tiếng Anh và dấu gạch ngang, theo cấu trúc:

    <big-update>.<major-update>.<feature-module-update>.<small-update>_ddmmyyyy_<document-name>.md

Bốn thành phần phiên bản là số nguyên không âm. Thành phần thứ nhất biểu thị thay đổi quy mô lớn; thành phần thứ hai biểu thị thay đổi lớn ở cấp hệ thống hoặc phân hệ; thành phần thứ ba biểu thị cập nhật chức năng hoặc mô-đun; thành phần thứ tư biểu thị cập nhật nhỏ, sửa lỗi, tài liệu hoặc bảo trì. Phiên bản được cấp tại hồ sơ update cha của mỗi đợt. Các hồ sơ thành phần thuộc đợt đó kế thừa đúng phiên bản này và không tăng độc lập. Một đợt có thể có nhiều checklist hoặc báo cáo cùng phiên bản, phân biệt bằng ngày và document-name. Xem [Quan hệ hồ sơ cập nhật và tài liệu thành phần](RECORD_ASSOCIATION_AND_VERSIONING.md). Thành phần thứ tư có thể vượt quá 9: cập nhật nhỏ từ `1.0.0.9` tăng thành `1.0.0.10`. Khi thay đổi thuộc cấp chức năng hoặc mô-đun, thành phần thứ ba tăng một đơn vị và thành phần thứ tư trở về 0: `1.0.0.14` tăng thành `1.0.1.0`. Việc đạt đến 9 hoặc 10 không tự làm thay đổi cấp phiên bản. Ngày trong tên file dùng định dạng ddmmyyyy và phải khớp ngày cập nhật trong nội dung. Tham khảo quy tắc đầy đủ trong [Quy chuẩn biên soạn và quản lý tài liệu](../../docs/standards/DOCUMENTATION_GOVERNANCE.md).

## Quan hệ update cha và hồ sơ thành phần

Mỗi đợt công việc có một hồ sơ update làm bản ghi gốc. Checklist, plan, note, error, report và release của đợt phải dùng cùng phiên bản, liên kết về update cha và được update liệt kê ngược. Không được tạo chuỗi checklist độc lập. Các hồ sơ lịch sử đã hợp nhất trước khi quy tắc có hiệu lực được giữ nguyên; việc giải thích hoặc chuẩn hóa được ghi trong hồ sơ mới. Hồ sơ trên nhánh chưa hợp nhất có thể được chuẩn hóa bằng commit mới, giữ nguyên ancestor và không viết lại lịch sử Git. Xem [Quy tắc quan hệ hồ sơ cập nhật và tài liệu thành phần](RECORD_ASSOCIATION_AND_VERSIONING.md).

## Tính bất biến và đính chính

Sau khi hồ sơ được hợp nhất vào `main`, giữ nguyên toàn bộ nội dung và đường dẫn của hồ sơ đó. Không chỉnh sửa hồ sơ cũ để cập nhật trạng thái, sửa liên kết, bổ sung bằng chứng hoặc làm cho nội dung phù hợp với tài liệu hiện hành. Một sự kiện mới hoặc một đính chính phải được ghi thành hồ sơ mới, nêu rõ hồ sơ trước đó và lý do cần bổ sung.

Khi đổi tên tài liệu nền tảng, tạo trang tương thích tại đường dẫn cũ và dẫn đến file chính thức mới. Cách này giữ cho liên kết đã ghi trong hồ sơ lịch sử tiếp tục hoạt động mà không cần sửa hồ sơ. Danh sách các đường dẫn tương thích nằm trong `.github/documentation/legacy-paths.json`.

Mỗi hồ sơ được đăng ký bằng Git blob SHA trong `.github/documentation/record-integrity.json`. Validator xác nhận dấu vân tay nội dung và ngăn việc thay đổi hoặc xóa hồ sơ đã đăng ký. Manifest chỉ được bổ sung mục cho hồ sơ mới; các mục cũ không được thay thế.

## Nội dung của Hồ sơ diễn tiến

Mỗi hồ sơ ghi thời điểm cập nhật theo định dạng 24 giờ hh:mm:ss dd:mm:yyyy, kèm múi giờ. Nội dung trình bày mục tiêu cập nhật, nguyên nhân hoặc lý do, mô tả nội dung, phạm vi thực hiện, chẩn đoán hoặc đánh giá, kết quả, bằng chứng kiểm chứng và vấn đề còn tồn tại. Trường không áp dụng được ghi rõ để người đọc hiểu phạm vi ghi nhận.

Hồ sơ phân biệt dữ kiện đã xác minh với nhận định, giả thuyết và công việc dự kiến. Một kế hoạch phản ánh công việc dự định thực hiện; một báo cáo kết quả chỉ ghi nhận những gì đã thực hiện và có bằng chứng. Hồ sơ diễn tiến ghi nhận quá trình và kết quả, không thay thế tài liệu đặc tả hoặc tài liệu nền tảng.

## Mối quan hệ giữa hai nhóm

Khi một hoạt động trong Hồ sơ diễn tiến tạo ra quyết định hoặc thay đổi có giá trị ổn định, tài liệu nền tảng tương ứng được cập nhật để phản ánh nội dung đang có hiệu lực. Hồ sơ diễn tiến giữ lại bối cảnh, thời điểm và bằng chứng của lần thay đổi. Hai nhóm liên kết với nhau để người đọc hiểu cả quy tắc hiện hành lẫn quá trình hình thành quy tắc đó.
