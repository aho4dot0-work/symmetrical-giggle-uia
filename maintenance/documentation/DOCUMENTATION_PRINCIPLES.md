# Nguyên tắc biên soạn và bảo trì tài liệu

Tài liệu Markdown là một phần của repository và cần giúp người đọc hiểu đúng hệ thống, chức năng cũng như quy trình làm việc. Mỗi tài liệu cần có mục đích rõ ràng, ngôn ngữ nhất quán, nội dung được sắp xếp hợp lý và đường dẫn đến những tài liệu được nhắc đến.

Trang này hội tụ các nguyên tắc biên soạn và bảo trì tài liệu. Nội dung chi tiết được chia theo từng chủ đề để người đọc có thể tra cứu đúng quy tắc cần áp dụng.

## Nguyên tắc về nội dung và cách viết

[Phân tách tài liệu kỹ thuật và tài liệu chức năng, nghiệp vụ](TECHNICAL_AND_FUNCTIONAL_DOCUMENTS.md) quy định cách mô tả hệ thống từ góc nhìn kỹ thuật và góc nhìn người sử dụng.

[Ngôn ngữ và cách diễn đạt](LANGUAGE_AND_WRITING.md) quy định tiếng Việt cho nội dung Markdown, tiếng Anh cho các thành phần nằm ngoài phần diễn giải, cùng cách viết văn xuôi rõ ràng, gần gũi và dễ hiểu.

[Cấu trúc và phạm vi tài liệu](DOCUMENT_STRUCTURE_AND_SCOPE.md) quy định mỗi file tập trung vào một chủ đề, tên file phản ánh đúng nội dung và các phần được sắp xếp theo trình tự hợp lý.

## Nguyên tắc về phân loại và tham chiếu

[Tài liệu nền tảng và Hồ sơ diễn tiến](STABLE_DOCUMENTS_AND_EVOLUTION_RECORDS.md) quy định cách phân biệt tài liệu ổn định với kế hoạch, checklist, ghi chú, cập nhật, lỗi, báo cáo và phát hành gắn với thời điểm.

[Liên kết và tham chiếu tài liệu](DOCUMENT_LINKS.md) quy định mọi chỗ nhắc đến một tài liệu cụ thể cần có hyperlink trực tiếp đến tài liệu đó. Hồ sơ diễn tiến sau khi hợp nhất vào `main` là bất biến; đính chính được ghi bằng hồ sơ mới và việc đổi tên tài liệu nền tảng phải giữ đường dẫn tương thích cho liên kết lịch sử.

## Nguyên tắc về hồ sơ cập nhật và tài liệu thành phần

[Quan hệ hồ sơ cập nhật và tài liệu thành phần](RECORD_ASSOCIATION_AND_VERSIONING.md) quy định mỗi đợt phải có một update làm bản ghi gốc; checklist và các hồ sơ thành phần dùng cùng phiên bản, liên kết hai chiều và được kiểm tra tự động. Không tạo checklist hoặc báo cáo có phiên bản độc lập.

## Quy trình áp dụng và kiểm tra

Các nguyên tắc được áp dụng theo [quy trình quản lý vòng đời tài liệu](DOCUMENTATION_LIFECYCLE.md). Trước khi công bố, người thực hiện đối chiếu [danh sách kiểm tra chất lượng tài liệu](DOCUMENTATION_REVIEW_CHECKLIST.md), ghi rõ các mục chưa đạt hoặc chưa kiểm chứng và cập nhật trang danh mục liên quan.

## Cách duy trì bộ nguyên tắc

Khi bổ sung hoặc điều chỉnh nguyên tắc, hãy cập nhật tài liệu chi tiết thuộc chủ đề tương ứng, trang tổng hợp này, danh mục [Bảo trì tài liệu](README.md) và [Quy chuẩn biên soạn và quản lý tài liệu](../../docs/standards/DOCUMENTATION_GOVERNANCE.md). Nội dung nguyên tắc chỉ ghi nhận cách làm ổn định. Diễn biến của từng lần thay đổi được ghi trong [Hồ sơ diễn tiến](../../docs/records/README.md).

Khi một nguyên tắc có nội dung chồng lấn với tài liệu khác, cần xác định một nơi làm nguồn tham chiếu chính và tạo liên kết từ các trang còn lại. Cách tổ chức này giúp người đọc tìm thấy nội dung đầy đủ mà vẫn giữ mỗi tài liệu đúng mục đích.
