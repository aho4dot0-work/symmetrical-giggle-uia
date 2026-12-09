# Phân tách tài liệu kỹ thuật và tài liệu chức năng, nghiệp vụ

Tài liệu dự án được chia thành hai nhóm theo góc nhìn mô tả. Tài liệu kỹ thuật giải thích phần mềm được tổ chức và vận hành như thế nào. Tài liệu chức năng và nghiệp vụ giải thích sản phẩm phục vụ ai, giải quyết nhu cầu gì và người sử dụng nhận được kết quả nào.

## Tài liệu kỹ thuật

Tài liệu kỹ thuật mô tả kiến trúc, thành phần phần mềm, cấu trúc dữ liệu, API, giao thức, xác thực, phân quyền, cấu hình, môi trường, build, kiểm thử và vận hành. Nội dung cần phản ánh đúng mã nguồn, cấu hình, migration, kiểm thử và các quyết định kỹ thuật đã được chấp thuận.

Khi giải thích một quy trình kỹ thuật, tài liệu cần chỉ ra thành phần tham gia, trách nhiệm của từng thành phần, dữ liệu được trao đổi và cách hệ thống xử lý. Tên class, method, bảng dữ liệu, endpoint và định danh kỹ thuật được giữ nguyên theo mã nguồn.

## Tài liệu chức năng và nghiệp vụ

Tài liệu chức năng và nghiệp vụ mô tả mục tiêu của chức năng, vai trò người dùng, điều kiện sử dụng, trình tự thao tác, quy tắc nghiệp vụ và kết quả người dùng có thể quan sát. Nội dung tập trung vào hành vi của sản phẩm thay vì cấu trúc triển khai bên trong.

Một mô tả chức năng cần giúp người đọc hiểu người dùng bắt đầu từ đâu, thực hiện thao tác gì, hệ thống phản hồi ra sao và những điều kiện nào làm thay đổi kết quả. Khi cần giải thích chi tiết triển khai, tài liệu dẫn đến trang kỹ thuật tương ứng.

## Ranh giới và liên kết

Một tài liệu có thể nhắc đến cả chức năng lẫn thành phần kỹ thuật, nhưng cần giữ một góc nhìn chính. Ví dụ, tài liệu nghiệp vụ có thể nói rằng người dùng gửi tệp trong hội thoại và nhận được thông báo khi tệp được gửi thành công. Cách Backend kiểm tra quyền sở hữu tệp, lưu metadata và phát sự kiện được trình bày trong tài liệu kỹ thuật.

Khi một nội dung cần giải thích cả hai góc nhìn, hãy đặt phần mô tả chính trong nhóm phù hợp và liên kết sang nhóm còn lại. Không ghép toàn bộ mô tả nghiệp vụ và chi tiết triển khai vào cùng một file chỉ để giữ chúng gần nhau.
