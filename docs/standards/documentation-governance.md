# Quy chuẩn biên soạn và quản lý tài liệu

**Trạng thái:** Đang áp dụng  
**Phạm vi:** Toàn bộ tệp Markdown trong repository  
**Ngôn ngữ:** Tiếng Việt

## Mục đích

Tài liệu là một phần của sản phẩm. Mỗi trang cần giúp người đọc hiểu đúng nội dung, tìm được thông tin liên quan và nhận biết đâu là chức năng đang hoạt động, đâu là thiết kế đã được thống nhất hoặc đang được xem xét. Cách tổ chức tài liệu cần phân biệt rõ góc nhìn kỹ thuật với góc nhìn chức năng và nghiệp vụ.

## Phân nhóm tài liệu

Tài liệu kỹ thuật được đặt trong nhóm `docs/ky-thuat/` và các thư mục chuyên môn liên quan như `architecture/`, `api/`, `development/` và `standards/`. Nhóm này mô tả cấu trúc phần mềm, thành phần, dữ liệu, giao tiếp, cấu hình, bảo mật, build, kiểm thử và vận hành.

Tài liệu chức năng và nghiệp vụ được đặt trong `docs/nghiep-vu/`. Nhóm này mô tả mục tiêu sản phẩm, vai trò người dùng, hành trình sử dụng, quy trình, điều kiện nghiệp vụ và kết quả mà người dùng có thể quan sát. Tên lớp, phương thức, bảng dữ liệu và chi tiết giao thức được dẫn sang tài liệu kỹ thuật tương ứng.

Báo cáo đánh giá và hồ sơ triển khai được lưu trong `docs/reports/`. Nội dung đã được thay thế hoặc chỉ còn giá trị tham khảo được lưu trong `docs/archive/`. Các trang danh mục ở thư mục gốc của tài liệu cần dẫn người đọc đến đúng nhóm nội dung.

## Căn cứ xác định hiện trạng

Khi mô tả hành vi đang hoạt động, mã nguồn, cấu hình, migration và kiểm thử là căn cứ trực tiếp. Quyết định kiến trúc đã được chấp thuận thể hiện hướng thiết kế và những ràng buộc đã thống nhất. Tài liệu hướng dẫn cần được đối chiếu với hai nhóm căn cứ trên trước khi công bố.

Một thư viện được khai báo trong cấu hình build chỉ cho biết dự án có khai báo thư viện đó. Để xác nhận chức năng đã hoạt động, cần kiểm tra phần tích hợp, cách sử dụng và kiểm thử tương ứng. Một kế hoạch kiểm thử cũng chỉ mô tả việc cần làm cho đến khi có kết quả thực thi.

## Cách diễn đạt

Tất cả nội dung Markdown do dự án duy trì được biên soạn bằng tiếng Việt. Tên lớp, tên phương thức, tên biến, đường dẫn, lệnh, khóa cấu hình, trường JSON và thuật ngữ kỹ thuật cần giữ nguyên khi chúng là định danh trong mã nguồn hoặc giao thức.

Câu văn cần gần gũi, rõ nghĩa và giải thích đầy đủ bối cảnh. Mỗi đoạn trình bày một ý chính có liên kết với các câu tiếp theo. Một câu độc lập chỉ nên đứng thành đoạn khi đó là tiêu đề phụ, chú thích trạng thái hoặc nội dung cần nhấn mạnh thực sự. Khi một nội dung có thể diễn đạt tự nhiên bằng văn xuôi, ưu tiên đoạn văn thay cho danh sách các câu rời.

Danh sách được dùng cho những mục độc lập cần tra cứu như tên thư mục, tham số, trạng thái, bước thao tác hoặc lựa chọn. Với các ý có quan hệ nguyên nhân, điều kiện và kết quả, hãy trình bày thành đoạn văn hoặc bảng có tiêu đề cột rõ nghĩa.

Hạn chế cách diễn đạt dựa trên phủ định, những từ rút gọn ý nghĩa hoặc từ ngữ khiến người đọc phải tự suy luận. Thay vì viết một câu ngắn nhưng thiếu bối cảnh, hãy giải thích trực tiếp điều gì xảy ra, trong điều kiện nào và kết quả ra sao. Từ ngữ như “mặc định”, “tương ứng”, “liên quan” hoặc “hỗ trợ” chỉ nên dùng khi nội dung thực sự cần ý nghĩa đó.

Tiêu đề cần mô tả chính xác nội dung của phần. Đoạn văn nên tập trung vào một chủ đề. Bảng phù hợp để so sánh các lựa chọn hoặc mô tả các trường có cấu trúc. Khối mã cần ghi rõ ngôn ngữ và có ví dụ phù hợp với mã nguồn hiện tại.

## Trạng thái triển khai

Dùng các cách gọi thống nhất: “Đã triển khai” khi chức năng có trong mã nguồn và có kiểm thử phù hợp; “Đang triển khai một phần” khi một số thành phần đã hoạt động nhưng hành trình chức năng còn thiếu; “Đã thống nhất thiết kế” khi hướng thực hiện được chấp thuận và đang chờ hoàn thiện; “Đề xuất” khi nội dung còn trong giai đoạn xem xét; “Đã kiểm chứng” khi lệnh hoặc bước kiểm tra đã chạy thành công và có kết quả; “Chưa kiểm chứng” khi chưa có bằng chứng thực thi; “Đã thay thế” khi nội dung mới đã thay cho hướng dẫn cũ; “Lịch sử” khi tài liệu được giữ để tham khảo quá trình phát triển.

Trạng thái cần gắn với revision hoặc thời điểm kiểm tra khi có thể. Kết quả CI phải dẫn đến đúng lần chạy và commit đã được kiểm tra.

## Liên kết và cập nhật

Dùng đường dẫn tương đối cho tài liệu trong cùng repository. Khi đổi tên hoặc di chuyển tài liệu, cập nhật tất cả liên kết trong trang danh mục và các trang có tham chiếu. Sau khi chỉnh sửa, kiểm tra đường dẫn, tiêu đề, ngôn ngữ và nội dung liên quan.

## Quy trình rà soát

Người cập nhật cần xác định tài liệu thuộc nhóm kỹ thuật hay nghiệp vụ, đối chiếu nội dung với nguồn tin cậy, biên tập thành tiếng Việt dễ hiểu và cập nhật trang danh mục. Những thay đổi ảnh hưởng đến chức năng cần rà soát cả hai nhóm tài liệu để phần mô tả nghiệp vụ và phần giải thích kỹ thuật luôn thống nhất.
