# Kiến trúc phân lớp Backend

Backend được tổ chức theo các lớp trách nhiệm để quy trình ứng dụng, quy tắc nghiệp vụ, giao tiếp bên ngoài và lưu trữ dữ liệu có phạm vi trách nhiệm được xác định. Các miền Danh tính, Quan hệ xã hội, Giao tiếp và Tương tác áp dụng cách phân lớp này theo nhu cầu của từng miền.

## Lớp trình bày

Lớp trình bày tiếp nhận yêu cầu HTTP hoặc thông điệp từ bên ngoài. Thành phần tại lớp này đọc thông tin xác thực, kiểm tra cấu trúc dữ liệu đầu vào và chuyển yêu cầu đến lớp ứng dụng. Khi trả kết quả, lớp trình bày chuyển đổi dữ liệu ứng dụng thành phản hồi theo hợp đồng API.

## Lớp ứng dụng

Lớp ứng dụng điều phối ca sử dụng. Thành phần ở lớp này phối hợp các dịch vụ miền, quản lý ranh giới giao dịch và thực hiện những bước cần thiết để hoàn thành một yêu cầu. Lớp ứng dụng là nơi kết nối các quy tắc nghiệp vụ với cơ chế lưu trữ hoặc tích hợp.

## Lớp miền nghiệp vụ

Lớp miền nghiệp vụ chứa mô hình, quy tắc và điều kiện hợp lệ của miền. Những chính sách như quyền chỉnh sửa tin nhắn, điều kiện tham gia hội thoại và trạng thái quan hệ cần được thể hiện thông qua các thành phần có trách nhiệm rõ ràng.

## Lớp hạ tầng

Lớp hạ tầng triển khai các hợp đồng cần truy cập cơ sở dữ liệu, bộ nhớ đệm, message broker, hệ thống tệp hoặc dịch vụ bên ngoài. Chi tiết framework và công nghệ lưu trữ được giữ trong lớp này để các quy tắc nghiệp vụ tập trung vào mục đích của chúng.

## Quan hệ giữa các lớp

Yêu cầu đi từ lớp trình bày đến lớp ứng dụng. Lớp ứng dụng điều phối quy tắc miền và sử dụng các hợp đồng hạ tầng khi cần lưu trữ hoặc tích hợp. Kết quả được chuyển ngược qua lớp ứng dụng để lớp trình bày tạo phản hồi.

Cách phân lớp này là nguyên tắc tổ chức cần được duy trì. Mức độ tuân thủ của từng package cần được xác nhận qua việc rà soát mã nguồn và kiểm thử; tài liệu kiến trúc mô tả trách nhiệm thiết kế, còn kết quả kiểm toán cần được ghi trong báo cáo kiểm toán tương ứng.

## Tài liệu liên quan

[Tổng quan kiến trúc](OVERVIEW.md) mô tả hình dạng hệ thống. [Các miền nghiệp vụ](BOUNDED_CONTEXTS.md) giải thích phạm vi của từng miền. [Cấu trúc repository](PROJECT_STRUCTURE.md) mô tả vị trí mã nguồn theo ứng dụng và trách nhiệm.
