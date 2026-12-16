# Nền tảng công nghệ

Tài liệu này ghi nhận các nền tảng và phiên bản công nghệ được khai báo trong cấu hình Backend, Android và môi trường phát triển. Danh sách phản ánh cấu hình repository tại thời điểm rà soát; khi nâng cấp phiên bản, cần đối chiếu trực tiếp tệp build và cấu hình triển khai.

## Backend

Backend sử dụng Java 27, Gradle wrapper 9.8.2 và Spring Boot 4.2.0 cùng springdoc-openapi 3.3.0 theo cấu hình build được ghi nhận. RabbitMQ AMQP 0.9 sử dụng starter spring-boot-starter-rabbitmq; starter amqp chung trong Boot 4.2 dành cho AMQP 1.0. Spring Boot 4.2 hỗ trợ Java 27; springdoc 3.3.0 là nhánh tương thích Spring Boot 4.2. WatchDog là bộ ghi response HTTP của Backend, lưu JSONL theo chính sách xoay vòng và retention được cấu hình qua biến môi trường. Các nhóm thư viện được khai báo gồm Spring MVC, Spring Security, Spring Data JPA, Redis, Elasticsearch, Flyway, AMQP, Kafka, mail, Quartz và WebSocket.

Việc một thư viện xuất hiện trong cấu hình build xác nhận dự án khai báo thư viện đó. Mức độ sử dụng thực tế của từng thư viện cần được xác định qua cấu hình ứng dụng, mã nguồn tích hợp và kiểm thử tương ứng.

## Android

Ứng dụng Android sử dụng Android Gradle Plugin 9.2.1, Gradle wrapper 9.4.1, Compile SDK 36 và Minimum SDK 24. Mã nguồn Java đặt mức tương thích 11. Retrofit và OkHttp phục vụ giao tiếp mạng; OkHttp WebSocket được dùng cho kênh nhận sự kiện thời gian thực.

## Hạ tầng phát triển

Tệp Docker Compose trong Backend khai báo PostgreSQL 16, RabbitMQ 3.12-management, Redis 8.2 và Elasticsearch 9.2.8 cho môi trường phát triển. Những phiên bản này mô tả cấu hình container của repository tại thời điểm rà soát.

## Nguồn xác nhận

Phiên bản Backend được xác định trong các tệp Gradle của thư mục `backend/`. Phiên bản Android được xác định trong cấu hình Gradle của thư mục `android/`. Phiên bản dịch vụ hạ tầng được xác định trong `backend/docker-compose.yml` và các tệp môi trường liên quan.

Khi cập nhật tài liệu này, cần kiểm tra cấu hình thực tế trước khi ghi phiên bản mới. Kết quả build và CI giúp xác nhận cấu hình đã được sử dụng thành công trong workflow tương ứng.
