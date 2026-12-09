# Các miền nghiệp vụ

Backend được chia thành những miền nghiệp vụ để mỗi nhóm chức năng có trách nhiệm và ngôn ngữ được xác định rõ. Các miền cùng chạy trong một ứng dụng Spring Boot và phối hợp thông qua những hợp đồng nội bộ.

## Miền Danh tính

Miền Danh tính quản lý tài khoản, thông tin người dùng và quá trình xác thực. Quy trình bao gồm đăng ký, đăng nhập, cấp và làm mới JWT, xác minh email, khôi phục mật khẩu, cập nhật hồ sơ và quản lý phiên đăng nhập.

Mô hình nghiệp vụ chính gồm người dùng, phiên đăng nhập và thông tin xác minh. Dữ liệu tài khoản được dùng để xác định chủ thể thực hiện các hoạt động trong những miền khác. Mật khẩu được lưu dưới dạng giá trị băm; token và thông tin phiên cần được quản lý theo chính sách bảo mật của Backend.

## Miền Quan hệ xã hội

Miền Quan hệ xã hội hỗ trợ tìm kiếm người dùng và quản lý mối quan hệ giữa các tài khoản. Người dùng có thể gửi, nhận, chấp nhận, từ chối hoặc hủy lời mời kết bạn. Khi quan hệ được thiết lập, hệ thống lưu thông tin bạn bè để các chức năng khác có thể xác định mối liên hệ giữa hai tài khoản.

Các thao tác chặn và tắt tiếng giúp người dùng quản lý tương tác. Những quy tắc này cần được xét khi tìm kiếm, hiển thị thông tin hoặc thực hiện thao tác giao tiếp theo chính sách sản phẩm.

## Miền Giao tiếp

Miền Giao tiếp quản lý hội thoại trực tiếp, hội thoại nhóm, thành viên, tin nhắn, tệp đính kèm, trạng thái gửi, cảm xúc và hiện diện. Mỗi tin nhắn thuộc về một hội thoại và gắn với tài khoản gửi. Quyền đọc, gửi, chỉnh sửa hoặc xóa được kiểm tra dựa trên thành viên và vai trò trong hội thoại.

Các chức năng tin nhắn sử dụng dịch vụ ứng dụng để điều phối tạo, cập nhật, xóa và đồng bộ dữ liệu. Trạng thái gửi được quản lý theo từng người nhận để hệ thống có thể phản ánh quá trình chuyển tin.

## Miền Tương tác

Miền Tương tác tập trung chức năng thông báo. Thông báo được tạo từ những hoạt động có ý nghĩa đối với người nhận, chẳng hạn lời mời kết bạn hoặc tin nhắn mới. Miền này kết nối với các quy trình tài khoản, quan hệ xã hội và giao tiếp thông qua hợp đồng ứng dụng phù hợp.

## Quan hệ giữa các miền

Danh tính cung cấp chủ thể đã xác thực cho mọi hoạt động cần kiểm tra quyền. Quan hệ xã hội cung cấp thông tin kết nối giữa người dùng. Giao tiếp sử dụng danh tính và trạng thái quan hệ để xác định phạm vi hội thoại. Tương tác tiếp nhận sự kiện từ những quy trình này để tạo thông báo.

Khi một miền cần thông tin từ miền khác, việc trao đổi nên đi qua dịch vụ hoặc hợp đồng có phạm vi rõ ràng. Cách tổ chức này giúp mỗi miền duy trì phạm vi trách nhiệm đã được xác định và hạn chế phụ thuộc trực tiếp vào chi tiết lưu trữ của miền khác.

## Tổ chức mã nguồn

Mã nguồn Backend được chia theo miền và lớp trách nhiệm. Các nhóm package chính nằm dưới `identity/`, `social/`, `communication/` và `engagement/`. Trong từng miền, các thư mục application, domain, infrastructure và presentation thể hiện vai trò của thành phần. Cấu trúc thực tế được đối chiếu trong [Tổng quan kiến trúc](OVERVIEW.md) và [Danh mục trạng thái hệ thống](../status/README.md).
