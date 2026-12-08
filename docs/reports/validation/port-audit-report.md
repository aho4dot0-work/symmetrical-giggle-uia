# Báo cáo rà soát cổng và endpoint

**Ngày đánh giá ban đầu:** 2026-06-16  
**Tính chất:** Hồ sơ kiểm chứng lịch sử

## Cấu hình được ghi nhận

Báo cáo ban đầu xác nhận Backend HTTP sử dụng cổng 8081 trong cấu hình build tại thời điểm đánh giá, trong khi `application.yaml` khai báo giá trị 8080 bị ghi đè khi chạy tác vụ build. Các dịch vụ hạ tầng được ghi nhận gồm PostgreSQL tại cổng 5432, Redis tại 6379, RabbitMQ AMQP tại 5672, RabbitMQ Management tại 15672 và Elasticsearch tại 9200.

## Endpoint phát triển

Health endpoint được ghi nhận tại `http://localhost:8081/actuator/health`. Swagger UI nằm tại `http://localhost:8081/swagger-ui/index.html`, còn OpenAPI JSON nằm tại `http://localhost:8081/v3/api-docs`.

## Giới hạn lịch sử

Báo cáo gốc còn ghi nhận cổng Web Frontend 3000 theo cấu trúc cũ. Web Frontend đã được loại khỏi repository hiện tại, vì vậy tham chiếu này chỉ có ý nghĩa lịch sử.

Khi xác nhận cấu hình hiện tại, cần kiểm tra `backend/build.gradle.kts`, `application.yaml`, `backend/docker-compose.yml` và các tập lệnh phát triển. Địa chỉ trong tài liệu hướng dẫn cần đồng bộ với kết quả kiểm tra đó.
