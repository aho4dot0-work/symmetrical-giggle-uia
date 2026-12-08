# Tra cứu biến môi trường

Danh mục biến môi trường được đối chiếu với [tệp cấu hình mẫu](../../backend/.env.template) và [hồ sơ đánh giá cấu hình môi trường](../records/reports/1.0.0.0_08122026_environment-validation-audit.md).

Tài liệu này giới thiệu các nhóm biến môi trường được dùng trong Docker Compose, Backend và những dịch vụ tích hợp. Giá trị minh họa chỉ dành cho máy phát triển. Mật khẩu, JWT secret và khóa dịch vụ cần được tạo riêng cho từng môi trường.

## Dịch vụ Docker Compose

| Biến | Ý nghĩa |
|---|---|
| `POSTGRES_DB` | Tên cơ sở dữ liệu PostgreSQL |
| `POSTGRES_USER` | Tài khoản kết nối PostgreSQL |
| `POSTGRES_PASSWORD` | Mật khẩu PostgreSQL |
| `POSTGRES_PORT` | Cổng PostgreSQL trên máy phát triển |
| `RABBITMQ_DEFAULT_USER` | Tài khoản RabbitMQ |
| `RABBITMQ_DEFAULT_PASS` | Mật khẩu RabbitMQ |
| `RABBITMQ_AMQP_PORT` | Cổng giao tiếp AMQP |
| `RABBITMQ_MANAGEMENT_PORT` | Cổng giao diện quản trị RabbitMQ |
| `REDIS_PORT` | Cổng Redis |
| `ELASTICSEARCH_HTTP_PORT` | Cổng HTTP Elasticsearch |

Mẫu cấu hình được duy trì trong [backend/.env.template](../../backend/.env.template). Khi thay đổi tên hoặc cách dùng biến, cần cập nhật cả cấu hình Docker Compose và cấu hình Spring Boot.

## Backend Spring Boot

Backend nhận thông tin kết nối cơ sở dữ liệu qua `SPRING_DATASOURCE_USERNAME` và `SPRING_DATASOURCE_PASSWORD`. RabbitMQ sử dụng các biến `SPRING_RABBITMQ_HOST`, `SPRING_RABBITMQ_PORT`, `SPRING_RABBITMQ_USERNAME` và `SPRING_RABBITMQ_PASSWORD`. Redis sử dụng `SPRING_REDIS_HOST` và `SPRING_REDIS_PORT`. Elasticsearch sử dụng `SPRING_ELASTICSEARCH_URIS`. Nhắn tin thời gian thực liên tiến trình dùng RabbitMQ khi `APP_REALTIME_BROKER_ENABLED=true`; giá trị mặc định là `true`; môi trường không có RabbitMQ cần chủ động đặt `false` (các test profile đã tắt listener). Khi bật, mọi Backend instance cần truy cập cùng RabbitMQ cluster.

Các biến bảo mật gồm `JWT_SECRET`, `JWT_ACCESS_TOKEN_TTL_SECONDS` và `JWT_REFRESH_TOKEN_TTL_SECONDS`. JWT secret cần được tạo ngẫu nhiên và đáp ứng độ dài tối thiểu do ứng dụng kiểm tra. Môi trường phát hành cần dùng giá trị riêng được quản lý an toàn.

## Nhắn tin thời gian thực

| Biến | Mặc định | Ý nghĩa |
|---|---|---|
| `APP_REALTIME_BROKER_ENABLED` | `true` | Bật RabbitMQ fan-out và outbox dispatcher; đặt `true` trong môi trường đã cấu hình RabbitMQ |
| `APP_REALTIME_OUTBOX_POLL_INTERVAL` | `PT1S` | Khoảng nghỉ giữa các lần polling outbox, theo định dạng ISO-8601 Duration |
| `APP_REALTIME_OUTBOX_ROUTING_KEY` | `message.lifecycle` | Routing key gửi đến fan-out exchange; fan-out không lọc theo routing key |

Outbox được ghi cùng transaction với thay đổi tin nhắn. RabbitMQ publisher confirm được bật khi broker integration hoạt động. Sự kiện được phát theo at-least-once; client cần loại trùng bằng event ID. Bản ghi đã phát hành được giữ bảy ngày. Queue của mỗi Backend instance là queue tạm thời, do đó Android vẫn phải đối chiếu lịch sử qua REST sau khi kết nối lại.

## Dịch vụ tích hợp

Một số chức năng có thể sử dụng thông tin cấu hình của Firebase hoặc nhà cung cấp bên ngoài. Tên biến và cách đọc giá trị cần được đối chiếu với `backend/.env.template`, cấu hình Spring Boot và mã nguồn trước khi thêm vào môi trường.

## Nguyên tắc quản lý

Tệp `backend/.env` chứa giá trị riêng của máy phát triển. Tệp này cần được giữ ngoài Git. Không đưa mật khẩu, token, khóa riêng hoặc thông tin tài khoản dịch vụ vào tài liệu, ví dụ commit hay nhật ký CI. Khi bổ sung biến mới, cần ghi rõ ý nghĩa, nơi sử dụng, yêu cầu bắt buộc và cách tạo giá trị an toàn.
