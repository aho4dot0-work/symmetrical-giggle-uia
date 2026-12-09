# ADR-0001: Duy trì Backend theo kiến trúc nguyên khối mô-đun

**Trạng thái:** Đã chấp thuận  
**Ngày:** 2026-12-08

## Bối cảnh

Repository hiện có một ứng dụng Spring Boot, dùng chung tiến trình chạy, cấu hình build, ranh giới bảo mật và lịch sử migration cơ sở dữ liệu. Mã nguồn Backend được tổ chức theo các năng lực nghiệp vụ như danh tính, quan hệ xã hội, giao tiếp, tương tác và hạ tầng dùng chung.

Việc tách các năng lực này thành nhiều dịch vụ triển khai độc lập sẽ làm phát sinh hợp đồng giao tiếp qua mạng, xử lý giao dịch phân tán, cấu hình triển khai, theo dõi vận hành và chi phí quản trị. Những ranh giới dữ liệu và triển khai hiện tại chưa tạo ra nhu cầu đủ rõ để áp dụng mức độ phức tạp đó.

## Quyết định

Backend tiếp tục được tổ chức thành một ứng dụng nguyên khối mô-đun. Mã nguồn được chia theo miền nghiệp vụ và lớp trách nhiệm. Mỗi miền quản lý quy tắc và dữ liệu thuộc phạm vi của mình, đồng thời giao tiếp với miền khác thông qua những hợp đồng có phạm vi rõ ràng.

Các nhóm package cấp cao hiện gồm `identity` cho tài khoản và xác thực, `social` cho quan hệ bạn bè, `communication` cho hội thoại và tin nhắn, `engagement` cho thông báo, cùng `api`, `config` và `shared` cho thành phần dùng chung.

Trong mỗi miền, mã nguồn được tổ chức theo trách nhiệm trình bày, ứng dụng, miền nghiệp vụ và hạ tầng. Quy tắc nghiệp vụ được giữ độc lập với chi tiết framework và lưu trữ trong phạm vi phù hợp.

## Phương án đã cân nhắc

Việc tách ngay thành microservices được đánh giá là chưa phù hợp vì ranh giới triển khai và quyền sở hữu dữ liệu của từng miền chưa được chứng minh qua nhu cầu thực tế. Cách tổ chức nguyên khối theo các lớp toàn cục cũng chưa phù hợp vì dễ khiến các năng lực nghiệp vụ phụ thuộc lẫn nhau thông qua những package service và repository dùng chung.

## Hệ quả

Một ứng dụng Backend duy nhất giúp quy trình phát triển cục bộ và triển khai đơn giản hơn. Ranh giới theo miền làm rõ trách nhiệm và giúp các quy trình dùng chung cơ sở dữ liệu giữ được tính nhất quán giao dịch. Khi một miền có nhu cầu triển khai độc lập rõ ràng trong tương lai, việc tách dịch vụ có thể được xem xét dựa trên ranh giới đã hình thành.

Kiến trúc này đòi hỏi quá trình rà soát mã nguồn phải chú ý đến chiều phụ thuộc giữa các lớp và miền. Việc nhiều miền cùng sử dụng một cơ sở dữ liệu vẫn có thể tạo ra liên kết chặt nếu một miền truy cập trực tiếp phần lưu trữ của miền khác. Backend cũng tiếp tục là một đơn vị triển khai và mở rộng.

## Hướng triển khai

Mỗi thay đổi cần giữ rõ trách nhiệm của miền và lớp đang được chỉnh sửa. Giao tiếp giữa các miền nên thông qua dịch vụ ứng dụng hoặc giao diện nghiệp vụ phù hợp. Các bài kiểm tra kiến trúc có thể được bổ sung sau khi quy tắc package và chiều phụ thuộc được xác định cụ thể.

## Kiểm chứng

Repository hiện có một điểm khởi chạy Spring Boot và các package được chia theo năng lực nghiệp vụ. Mức độ tuân thủ chiều phụ thuộc chưa được đo bằng kiểm thử kiến trúc chuyên biệt.
