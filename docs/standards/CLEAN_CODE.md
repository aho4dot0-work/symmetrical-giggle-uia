# Tiêu chuẩn mã nguồn và kiến trúc

**Trạng thái:** Định hướng kỹ thuật đang áp dụng  
**Phạm vi:** Backend, Android Native và Flutter

Các tiêu chuẩn này định hướng quá trình cải thiện mã nguồn theo từng phần. Mọi thay đổi về hành vi quan sát được từ API hoặc giao diện cần được đánh giá cùng kiểm thử và khả năng tương thích.

Đối với Dart và Flutter, áp dụng thêm [Nguyên tắc chất lượng mã nguồn Flutter](../flutter/FLUTTER_CODE_QUALITY.md) để lựa chọn quy ước tên, phân lớp, quản lý trạng thái và kiểm thử phù hợp với nền tảng.

## Ngôn ngữ mã nguồn

Tên package, module, class, interface, enum, method, field, biến, hằng số và tham số sử dụng tiếng Anh. Tên cần thể hiện ý nghĩa kỹ thuật hoặc nghiệp vụ bằng thuật ngữ nhất quán trong toàn bộ dự án.

Chú thích trong mã nguồn, JavaDoc, thông báo log, thông báo lỗi dành cho người phát triển và nội dung cấu hình được viết bằng tiếng Anh. Nội dung hiển thị cho người dùng được quản lý theo cơ chế bản địa hóa của ứng dụng; mỗi ngôn ngữ cần nằm trong tài nguyên theo từng ngôn ngữ thay vì đặt nội dung bản địa hóa trực tiếp trong mã xử lý.

## Đặt tên

Tên kiểu, trường và phương thức cần thể hiện rõ ý nghĩa và mục đích sử dụng. Kiểu và giá trị thường dùng danh từ hoặc cụm danh từ; phương thức dùng cụm động từ mô tả hành động. Các tên viết tắt cần có ý nghĩa quen thuộc trong phạm vi dự án. Những tên chung chung như `Manager`, `Helper` hoặc `Util` cần được thay bằng tên thể hiện trách nhiệm thực tế khi tiến hành chỉnh sửa.

Trong Java, lớp và giao diện sử dụng `UpperCamelCase`, phương thức và trường sử dụng `lowerCamelCase`, hằng số sử dụng `UPPER_SNAKE_CASE`. Việc đổi tên trường API, thuộc tính JSON, cột cơ sở dữ liệu, tài nguyên Android hoặc giá trị enum đã lưu cần đi cùng kế hoạch tương thích và migration.

## Phương thức

Mỗi phương thức nên tập trung vào một mục đích rõ ràng và giữ cùng một mức độ trừu tượng trong phần xử lý. Đầu vào và đầu ra cần thể hiện qua tham số và kiểu trả về. Những tác động như ghi dữ liệu, gửi thông báo hoặc phát sự kiện cần được thể hiện rõ trong hợp đồng của phương thức.

Kiểm tra dữ liệu đầu vào được thực hiện tại ranh giới tiếp nhận. Những điều kiện có ý nghĩa nghiệp vụ cần được bảo vệ trong mô hình miền. Trạng thái dùng chung cần có phạm vi sở hữu và cách đồng bộ phù hợp để người đọc hiểu được thời điểm thay đổi.

## Lớp và trách nhiệm

Một lớp nên có một nhóm lý do thay đổi liên quan chặt chẽ. Hành vi nên nằm gần dữ liệu và điều kiện mà nó quản lý. Application service điều phối ca sử dụng; khi một service tích lũy nhiều trách nhiệm hoặc dependency, cần tách theo nhóm hành vi có ý nghĩa.

DTO, entity lưu trữ, mô hình miền và sự kiện truyền tải cần được phân biệt khi vòng đời hoặc hợp đồng của chúng khác nhau. Cách phân chia này giúp thay đổi cấu trúc lưu trữ mà vẫn giữ được hợp đồng giao tiếp phù hợp.

## Chiều phụ thuộc

Backend được tổ chức theo kiến trúc nguyên khối mô-đun. Trong mỗi miền, lớp trình bày chuyển đổi dữ liệu giao tiếp và gọi ca sử dụng. Lớp ứng dụng điều phối quy trình và dựa vào các hợp đồng nghiệp vụ. Lớp miền chứa quy tắc và điều kiện hợp lệ. Lớp hạ tầng triển khai lưu trữ, nhắn tin và tích hợp hệ thống bên ngoài.

Mã miền nghiệp vụ cần giữ độc lập với Spring MVC, JPA, Redis, RabbitMQ và chi tiết framework khác trong phạm vi có thể. Giao tiếp giữa các miền nên qua hợp đồng hẹp và rõ ràng. Android cần giữ phần giao diện trong presentation, điều phối nghiệp vụ bên ngoài lớp hiển thị và đặt chi tiết mạng hoặc lưu trữ sau các abstraction phù hợp.

## Xử lý lỗi

Lỗi cần được biểu diễn bằng loại ngoại lệ phù hợp với ý nghĩa nghiệp vụ hoặc ứng dụng. Lớp trình bày chịu trách nhiệm chuyển lỗi thành phản hồi HTTP theo hợp đồng API. Nhật ký cần chứa đủ ngữ cảnh chẩn đoán tại ranh giới phù hợp, đồng thời bảo vệ mật khẩu, token và thông tin bí mật.

## Cấu hình và bảo mật

Giá trị phụ thuộc môi trường cần được đưa ra cấu hình. Thông tin xác thực, khóa riêng, access token và bí mật môi trường thật cần được quản lý ngoài mã nguồn. Cấu hình JWT cần có giá trị được kiểm tra rõ ràng. Thay đổi cấu trúc cơ sở dữ liệu được quản lý qua migration để giữ lịch sử thay đổi có thể kiểm tra.

## Kiểm thử và tái cấu trúc

Trước khi thay đổi mã cũ, cần có kiểm thử mô tả hành vi hiện tại ở những khu vực quan trọng. Quy tắc miền nên được kiểm thử độc lập với Spring hoặc Android khi phù hợp. Thành phần tích hợp cần được kiểm tra tại ranh giới giao tiếp. Bộ kiểm thử cần ổn định, dễ lặp lại và độc lập với thứ tự chạy.

Tái cấu trúc theo từng thay đổi nhỏ giúp việc rà soát và xác định nguyên nhân lỗi rõ ràng hơn. Sau mỗi nhóm thay đổi, cần chạy bộ kiểm thử liên quan và kiểm tra CI của revision mới nhất.
