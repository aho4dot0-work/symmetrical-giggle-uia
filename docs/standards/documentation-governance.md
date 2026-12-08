# Quy chuẩn biên soạn và quản lý tài liệu

**Trạng thái:** Đang áp dụng  
**Phạm vi:** Toàn bộ repository  
**Ngôn ngữ tài liệu:** Tiếng Việt  
**Ngôn ngữ thành phần kỹ thuật:** Tiếng Anh

## Mục đích

Tài liệu là một phần của sản phẩm. Mỗi trang cần giúp người đọc hiểu đúng một chủ đề, tìm được thông tin liên quan và nhận biết đâu là chức năng đang hoạt động, đâu là thiết kế đã được thống nhất hoặc đang được xem xét. Cấu trúc tài liệu cần phân biệt rõ góc nhìn kỹ thuật với góc nhìn chức năng và nghiệp vụ.

## Quy tắc ngôn ngữ theo phạm vi

Nội dung diễn giải bên trong tệp Markdown được biên soạn bằng tiếng Việt. Quy tắc này áp dụng cho tiêu đề, đoạn văn, bảng, chú thích và nội dung hướng dẫn.

Những thành phần nằm ngoài phần diễn giải Markdown sử dụng tiếng Anh. Quy tắc này áp dụng cho tên file, tên thư mục, tên nhánh, tên commit, tên workflow, mã nguồn, chú thích trong mã nguồn, tên class, interface, method, field, biến, package, module, API, endpoint, JSON field, khóa cấu hình, biến môi trường và định danh kỹ thuật khác.

Tên riêng của công nghệ, thư viện, giao thức và sản phẩm được giữ theo cách viết chính thức. Các định danh được trích dẫn trong tài liệu Markdown phải giữ nguyên chính tả tiếng Anh để người đọc có thể tìm thấy chúng trong mã nguồn và cấu hình.

Tên file và thư mục cần dùng tiếng Anh, chữ thường khi phù hợp, các từ được phân tách bằng dấu gạch ngang. Tên file cần mô tả chủ đề chính của tài liệu. Tên viết tắt chỉ dùng khi đó là tên gọi kỹ thuật phổ biến hoặc định danh chính thức.

## Phân nhóm tài liệu

Tài liệu kỹ thuật được đặt trong `docs/technical/` và các thư mục chuyên môn như `architecture/`, `api/`, `android/`, `development/`, `platform-guides/` và `standards/`. Nhóm này mô tả cấu trúc phần mềm, thành phần, dữ liệu, giao tiếp, cấu hình, bảo mật, build, kiểm thử và vận hành.

Tài liệu chức năng và nghiệp vụ được đặt trong `docs/business/`. Nhóm này mô tả mục tiêu sản phẩm, vai trò người dùng, hành trình sử dụng, chức năng, quy trình, điều kiện nghiệp vụ và kết quả mà người dùng có thể quan sát. Tên lớp, phương thức, bảng dữ liệu và chi tiết giao thức được dẫn sang tài liệu kỹ thuật tương ứng.

Báo cáo đánh giá và hồ sơ triển khai được lưu trong `docs/reports/`. Nội dung đã được thay thế hoặc chỉ còn giá trị tham khảo được lưu trong `docs/archive/`. Các trang danh mục có trách nhiệm giới thiệu và liên kết đến tài liệu chuyên môn; phần mô tả ngắn trong danh mục không thay thế nội dung chuyên môn.

## Phạm vi và cấu trúc của từng tài liệu

Mỗi tệp Markdown cần có một chủ đề chính, một đối tượng đọc xác định và phạm vi nội dung rõ ràng. Tên tệp, tiêu đề cấp một và nội dung thực tế phải mô tả cùng một chủ đề. Một trang chỉ nên chứa những thông tin cần thiết để giải thích chủ đề đó.

Những nội dung có mục đích riêng cần được tách thành các tệp riêng. Ví dụ, tài liệu kiến trúc mô tả cấu trúc và mối quan hệ giữa thành phần; tài liệu API mô tả hợp đồng giao tiếp; tài liệu kiểm thử mô tả cách chạy và đánh giá kiểm thử; tài liệu nghiệp vụ mô tả hành vi sản phẩm. Một trang tổng quan có thể giới thiệu các nhóm nội dung và dẫn liên kết đến từng trang chuyên biệt, nhưng không thay thế hoặc sao chép toàn bộ các trang đó.

Nội dung trong một tài liệu được sắp xếp theo trình tự giúp người đọc tiếp nhận tự nhiên. Thông thường, phần mở đầu nêu mục đích và phạm vi; phần tiếp theo giải thích khái niệm và thành phần; phần sau trình bày quy trình, điều kiện hoặc cách thực hiện; phần cuối dẫn đến nội dung liên quan. Thứ tự này cần được điều chỉnh theo chủ đề thực tế thay vì áp dụng máy móc.

Một mục cấp hai cần phục vụ trực tiếp cho chủ đề của tài liệu. Nếu một mục phát triển thành một chủ đề độc lập, có phạm vi và nhu cầu tra cứu riêng, hãy tách thành tài liệu chuyên biệt rồi liên kết từ trang hiện tại.

## Căn cứ xác định hiện trạng

Khi mô tả hành vi đang hoạt động, mã nguồn, cấu hình, migration và kiểm thử là căn cứ trực tiếp. Quyết định kiến trúc đã được chấp thuận thể hiện hướng thiết kế và những ràng buộc đã thống nhất. Tài liệu hướng dẫn cần được đối chiếu với các căn cứ này trước khi công bố.

Một thư viện được khai báo trong cấu hình build chỉ cho biết dự án có khai báo thư viện đó. Để xác nhận chức năng đã hoạt động, cần kiểm tra phần tích hợp, cách sử dụng và kiểm thử tương ứng. Một kế hoạch kiểm thử mô tả công việc cần thực hiện; kết quả kiểm chứng chỉ được ghi nhận sau khi có bằng chứng thực thi.

## Cách diễn đạt

Câu văn cần gần gũi, rõ nghĩa và giải thích đầy đủ bối cảnh. Mỗi đoạn trình bày một ý chính có liên kết với các câu tiếp theo. Một câu độc lập chỉ nên đứng thành đoạn khi đó là tiêu đề phụ, chú thích trạng thái hoặc nội dung cần nhấn mạnh thực sự. Khi một nội dung có thể diễn đạt tự nhiên bằng văn xuôi, ưu tiên đoạn văn thay cho danh sách các câu rời.

Danh sách được dùng cho những mục độc lập cần tra cứu như tên thư mục, tham số, trạng thái, bước thao tác hoặc lựa chọn. Với các ý có quan hệ nguyên nhân, điều kiện và kết quả, hãy trình bày thành đoạn văn hoặc bảng có tiêu đề cột rõ nghĩa.

Hạn chế cách diễn đạt dựa trên phủ định, những từ rút gọn ý nghĩa hoặc từ ngữ khiến người đọc phải tự suy luận. Thay vì viết một câu ngắn nhưng thiếu bối cảnh, hãy giải thích trực tiếp điều gì xảy ra, trong điều kiện nào và kết quả ra sao. Từ ngữ như “mặc định”, “tương ứng”, “liên quan” hoặc “hỗ trợ” chỉ nên dùng khi nội dung thực sự cần ý nghĩa đó.

Tiêu đề cần mô tả chính xác nội dung của phần. Đoạn văn nên tập trung vào một chủ đề. Bảng phù hợp để so sánh các lựa chọn hoặc mô tả các trường có cấu trúc. Khối mã cần ghi rõ ngôn ngữ và có ví dụ phù hợp với mã nguồn hiện tại.

## Trạng thái triển khai

Dùng các cách gọi thống nhất: “Đã triển khai” khi chức năng có trong mã nguồn và có kiểm thử phù hợp; “Đang triển khai một phần” khi một số thành phần đã hoạt động nhưng hành trình chức năng còn thiếu; “Đã thống nhất thiết kế” khi hướng thực hiện được chấp thuận và đang chờ hoàn thiện; “Đề xuất” khi nội dung còn trong giai đoạn xem xét; “Đã kiểm chứng” khi lệnh hoặc bước kiểm tra đã chạy thành công và có kết quả; “Chưa kiểm chứng” khi chưa có bằng chứng thực thi; “Đã thay thế” khi nội dung mới đã thay cho hướng dẫn cũ; “Lịch sử” khi tài liệu được giữ để tham khảo quá trình phát triển.

Trạng thái cần gắn với revision hoặc thời điểm kiểm tra khi có thể. Kết quả CI phải dẫn đến đúng lần chạy và commit đã được kiểm tra.

## Liên kết và cập nhật

Dùng đường dẫn tương đối cho tài liệu trong cùng repository. Khi đổi tên hoặc di chuyển tài liệu, cập nhật tất cả liên kết trong trang danh mục và các trang có tham chiếu. Sau khi chỉnh sửa, kiểm tra đường dẫn, tiêu đề, ngôn ngữ và phạm vi nội dung.

Khi một tài liệu phát triển vượt ra ngoài chủ đề ban đầu, cần tách nội dung thành trang mới và cập nhật các liên kết. Tránh tạo nhiều bản mô tả cùng một thông tin ở những vị trí khác nhau. Trang danh mục chỉ nên giữ phần giới thiệu ngắn và đường dẫn đến tài liệu chuyên biệt.

## Quy trình rà soát

Người cập nhật cần xác định tài liệu thuộc nhóm kỹ thuật hay nghiệp vụ, kiểm tra tên file và đường dẫn theo quy tắc tiếng Anh, đối chiếu nội dung với nguồn tin cậy, biên tập phần diễn giải bằng tiếng Việt dễ hiểu và cập nhật trang danh mục.

Những thay đổi ảnh hưởng đến chức năng cần rà soát cả hai nhóm tài liệu để phần mô tả nghiệp vụ và phần giải thích kỹ thuật luôn thống nhất. Trước khi hoàn tất, cần kiểm tra tên file và thư mục, liên kết nội bộ, tiêu đề, phạm vi từng trang, thứ tự các phần và ngôn ngữ sử dụng trong mã nguồn cùng nội dung Markdown.
