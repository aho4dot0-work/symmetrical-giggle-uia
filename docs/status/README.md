# Trạng thái hệ thống

Thư mục này là điểm tra cứu các Hồ sơ diễn tiến. Mỗi hồ sơ lưu một bản ghi độc lập có phiên bản, ngày ghi nhận, thời điểm cập nhật và bằng chứng tương ứng. Hồ sơ cũ không bị ghi đè khi trạng thái thay đổi.

## Hồ sơ cập nhật gần nhất

- [Chuẩn hóa tên tài liệu nền tảng và thiết lập phát hành GitHub – 09/12/2026](../records/updates/1.0.1.1_09122026_documentation-normalization-and-github-release.md)

- [Khôi phục ứng dụng Flutter và chuẩn hóa tài liệu nền tảng – 09/12/2026](../records/updates/1.0.1.0_09122026_flutter-platform-and-documentation-release.md)

- [Bổ sung kiểm chứng Realtime giữa hai tiến trình Backend độc lập – 09/12/2026](../records/updates/1.0.1.6_09122026_realtime-multi-process-verification.md)
- [Ổn định định danh queue và kiểm chứng phục hồi RabbitMQ Realtime – 09/12/2026](../records/updates/1.0.1.5_09122026_realtime-instance-queue-recovery.md)
- [Hoàn thiện kiểm chứng WebSocket handshake và phục hồi kết nối Android – 09/12/2026](../records/updates/1.0.1.4_09122026_realtime-websocket-handshake-and-android-reconnect.md)
- [Kiểm chứng độ tin cậy transactional outbox Realtime – 09/12/2026](../records/updates/1.0.1.3_09122026_realtime-outbox-reliability.md)
- [Chuẩn hóa kiểm tra envelope sự kiện Realtime – 09/12/2026](../records/updates/1.0.1.2_09122026_realtime-event-envelope-validation.md)
- [Hoàn thiện và kiểm chứng công cụ vận hành dead-letter queue Realtime – 09/12/2026](../records/updates/1.0.1.1_09122026_realtime-dlq-operations-validation.md)
- [Công cụ vận hành dead-letter queue cho Realtime – 09/12/2026](../records/updates/1.0.1.0_09122026_realtime-dlq-operations.md)
- [Kiểm thử đồng thời cho vòng đời refresh token – 09/12/2026](../records/updates/1.0.0.9_09122026_refresh-token-concurrency.md)
- [Hoàn thiện kiểm thử HTTP E2E và vòng đời danh tính – 09/12/2026](../records/updates/1.0.0.8_09122026_backend-e2e-and-identity-lifecycle.md)
- [Giới hạn thử lại và lưu giữ sự kiện Realtime thất bại – 09/12/2026](../records/updates/1.0.0.7_09122026_realtime-broker-retry-and-dead-letter.md)
- [Giai đoạn khởi tạo kiểm thử HTTP E2E cho Backend – 08/12/2026](../records/updates/1.0.0.6_08122026_backend-e2e-ci.md)
- [Rà soát tài liệu hướng dẫn và sai lệch kiến trúc – 08/12/2026](../records/updates/1.0.0.5_08122026_onboarding-and-architecture-docs.md)
- [Sửa lỗi tập lệnh phát triển và vòng đời E2E – 08/12/2026](../records/updates/1.0.0.4_08122026_dev-scripts-e2e-lifecycle.md)
- [Chuẩn hóa quy trình quản lý và kiểm soát tài liệu – 08/12/2026](../records/updates/1.0.0.1_08122026_documentation-governance-lifecycle.md)
- [Trạng thái Backend – 08/12/2026](../records/updates/1.0.0.0_08122026_backend-status.md)
- [Trạng thái Android – 08/12/2026](../records/updates/1.0.0.0_08122026_android-status.md)
- [Trạng thái nhắn tin thời gian thực – 08/12/2026](../records/updates/1.0.0.0_08122026_realtime-messaging-status.md)
- [Kết quả CI – 08/12/2026](../records/updates/1.0.0.0_08122026_ci-status.md)
- [Rà soát công việc còn lại – 08/12/2026](../records/updates/1.0.0.0_08122026_remaining-work-review.md)

## Tài liệu nền tảng

Thiết kế hệ thống và hợp đồng kỹ thuật được duy trì trong [Tài liệu kỹ thuật](../technical/README.md). Quy tắc chức năng và hành vi sản phẩm được duy trì trong [Tài liệu nghiệp vụ](../business/README.md).

## Quy tắc cập nhật

Khi trạng thái thay đổi, tạo hồ sơ mới trong `docs/records/updates/` theo quy tắc phiên bản và ngày. Không sửa đè hồ sơ đã ghi nhận. Khi kết quả làm thay đổi kiến trúc, API hoặc quy tắc nghiệp vụ ổn định, cập nhật tài liệu nền tảng tương ứng và liên kết hồ sơ làm bằng chứng.
