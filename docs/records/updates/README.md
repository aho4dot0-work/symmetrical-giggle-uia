# Hồ sơ cập nhật

Lưu bản ghi về thay đổi trạng thái, tiến độ, nội dung triển khai hoặc cập nhật theo từng thời điểm. Mỗi hồ sơ phải xác định phần thay đổi, revision liên quan, phạm vi và bằng chứng. Trang này không phải bản trạng thái hiện hành; hãy xem hồ sơ mới nhất trong chuỗi tương ứng.

Dùng tên theo quy tắc chung trong [Danh mục hồ sơ](../README.md). Mọi hồ sơ cập nhật phải giữ đầy đủ các mục trong [Mẫu hồ sơ](../RECORD_TEMPLATE.md), bao gồm thời điểm có múi giờ, phạm vi, kết quả, bằng chứng và công việc còn lại. Trước khi công bố, đối chiếu [Danh sách kiểm tra chất lượng tài liệu](../../../maintenance/documentation/DOCUMENTATION_REVIEW_CHECKLIST.md).

## WatchDog và Java 27

- [Xác nhận hậu hợp nhất quy trình recovery GitHub Release VDSpace — 1.0.7.6](1.0.7.6_17122026_post-merge-release-workflow-confirmation.md): PR #37 đã hợp nhất; Publish GitHub Release recovery xác minh đúng release record và immutable target, giữ nguyên metadata VDSpace 1.0.7.1.

- [Xác nhận đổi tên GitHub Release VDSpace và hoàn thiện điều kiện kích hoạt workflow — 1.0.7.5](1.0.7.5_17122026_vdspace-release-display-name-confirmation.md): ghi nhận thay đổi của PR #37 trước merge; kết quả hậu hợp nhất và việc hoàn tất các bước recovery được xác nhận trong hồ sơ 1.0.7.6.

- [Chuẩn hóa tên hiển thị GitHub Release thành VDSpace — 1.0.7.4](1.0.7.4_17122026_vdspace-release-display-name.md): hồ sơ gốc của PR #36; kết quả đổi tên sau merge được xác nhận trong hồ sơ 1.0.7.5.

- [Khôi phục phát hành bằng workflow do contributor kích hoạt — 1.0.7.3](1.0.7.3_17122026_release-workflow-contributor-trigger.md): loại bỏ phụ thuộc PAT; PR #35 có Documentation CI, Flutter CI và runtime acceptance thành công trên exact HEAD, chờ merge và phát hành v1.0.7.1.

- [Ghi nhận lỗi credential khi xuất bản WatchDog và Java 27 — 1.0.7.2](1.0.7.2_17122026_watchdog-java27-release-credential-blocker.md): ghi nhận Documentation CI và Flutter CI thành công trên merge commit PR #33, đồng thời xác định Publish GitHub Release bị chặn do action không nhận được đầu vào `github-token`; chờ cấu hình credential contributor `rango-udi`.

- [Chuẩn bị phát hành WatchDog và Java 27 — 1.0.7.1](1.0.7.1_17122026_watchdog-java27-release-preparation.md): chuẩn bị tag và GitHub Release v1.0.7.1, xác minh Documentation CI và Flutter CI trên exact release revision, đồng thời chuyển danh tính phát hành sang rango-udi.

- [Triển khai WatchDog logging cho Backend và nâng cấp Java 27 — 1.0.7.0](1.0.7.0_17122026_backend-watchdog-file-logging-java27.md): bổ sung file response logging JSONL, redaction, rotation/retention, tài liệu vận hành và nâng cấp Backend toolchain; CI exact PR head đang chờ xác nhận.

## Hồ sơ cập nhật gần đây

- [Tái xác minh runtime evidence Flutter trên exact PR HEAD 1.0.6.4](1.0.6.4_16122026_flutter-current-head-runtime-revalidation.md): 6/6 CI, 9/9 checks, 64 Flutter tests và 21 runtime captures trên exact HEAD `15d25ef4`; 12 PNG byte-identical đã được lưu, chín binary còn chờ nhập.

- [Rà soát CI và hoàn tất runtime evidence Flutter trên PR #29 — 1.0.6.3](1.0.6.3_16122026_flutter-current-head-runtime-evidence-review.md): exact source HEAD `10b0428a`, 6/6 CI, 9/9 checks, 64 Flutter tests; 21/21 PNG của source hiện hành và snapshot `3f31a768` đã được lưu, tổng cộng 42 ảnh; hạng mục ảnh hoàn tất, các gate thiết bị thật và independent review còn mở.


- [Rà soát CI và runtime evidence Flutter trên exact PR HEAD 1.0.6.2](1.0.6.2_16122026_flutter-current-head-runtime-evidence-review.md): exact HEAD `53c980af`, 6/6 CI, 9/9 checks, 64 Flutter tests, 21 PNG/5 metadata checksum-verified; 15/21 PNG đã lưu bằng blob reuse, sáu PNG còn thiếu và nghiệm thu thiết bị thật vẫn mở.

- [Rà soát runtime Flutter và CI trên exact PR HEAD 1.0.6.1](1.0.6.1_15122026_flutter-runtime-evidence-review.md): tái xác minh 6/6 CI trên exact PR HEAD `2b718881`, 63 Flutter tests, Web/APK build, HTTP E2E và Multi-Instance Realtime E2E; runtime/source metadata checksum khớp, 21/21 PNG byte-identical với canonical `9867fd18`; 16/21 PNG đã được lưu bằng blob reuse, năm PNG còn thiếu và device-level acceptance vẫn mở.

- [Tích hợp Inbox REST Flutter với phiên xác thực 1.0.6.0](1.0.6.0_14122026_flutter-inbox-rest-integration.md): history pagination có tie-breaker `createdAt/id`; API và Android Native sử dụng composite cursor `after/afterId`; snapshot mới xác minh 6/6 CI trên exact HEAD `118dc028`, 63 Flutter tests, Web/APK build và runtime capture đều passed; 21 PNG/5 metadata đã tải, checksum xác minh, pixel diff với snapshot `2d0418c` chỉ 1–3 pixel trên 9 ảnh; ảnh chưa commit vào repository, login/device-level acceptance và independent approval còn mở.

- [Xây dựng nền tảng xác thực và phiên đăng nhập Flutter 1.0.5.0](1.0.5.0_13122026_flutter-auth-session-foundation.md): thêm đăng nhập local account, secure session storage, refresh-token rotation và AuthGate; revalidation trên PR HEAD f9b54342 xác nhận 6/6 CI, 52 Flutter tests, Web/APK build và 21 runtime captures; Inbox vẫn giữ preview mode.

- [Xác minh lịch sử GitHub và chuẩn hóa quyền ghi CI 1.0.4.3](1.0.4.3_12122026_github-history-and-ci-contributor.md): xác nhận 35 branch heads và 3 tags sạch trong các tệp cấu hình, chấp nhận residual do GitHub quản lý, xác minh 6/6 CI dưới contributor `rango-udi` và loại bỏ bot commit trong Flutter CI.

- [Chuẩn hóa lịch sử Flutter, hướng dẫn Android và quan hệ hồ sơ cập nhật 1.0.4.2](1.0.4.2_12122026_flutter-and-android-guides.md): tiếp tục PR #29 sau khi PR #31 đã làm sạch endpoint cá nhân; chuẩn hóa 22 checklist Flutter, 15 hướng dẫn phát triển và quan hệ update-cha.

- [Loại bỏ endpoint ngrok cá nhân khỏi cấu hình Android 1.0.4.1](1.0.4.1_12122026_ngrok-endpoint-security-remediation.md): bỏ hostname cá nhân khỏi Gradle và Network Security Config, chuyển cấu hình Android sang environment-first; rà soát Ngrok Authtoken và ghi nhận giới hạn xử lý Git history.

- [Hoàn thiện Bounded Context Workspace Backend và ranh giới persistence 1.0.4.0](1.0.4.0_11122026_workspace-backend-bounded-context.md): hợp nhất PR#25, bổ sung repository port/infrastructure adapter, xử lý BOLA/IDOR notification và kiểm chứng Backend, E2E, Documentation CI trên Public repository.

- [Đồng bộ nghiệp vụ chặn/tắt tiếng Android và quy chuẩn nghiệm thu Flutter 1.0.3.0](1.0.3.0_11122026_android-block-mute-and-flutter-ui-acceptance.md): hoàn thiện P1 Android Block/Mute, kiểm thử mute-aware notification, bổ sung desktop target prerequisites và quy chuẩn ảnh nghiệm thu Flutter mobile/desktop; PR#26 đã hợp nhất.

- [Xác nhận phát hành danh mục ngôn ngữ repository 1.0.2.2](1.0.2.3_09122026_repository-language-catalog-release-confirmation.md): PR#23 đã hợp nhất, tag và GitHub Release v1.0.2.2 cùng trỏ đến merge commit; Documentation CI, Flutter CI và Publish GitHub Release đều thành công.


- [Bổ sung hướng dẫn tra cứu ngôn ngữ mã nguồn](1.0.2.2_09122026_repository-language-catalog.md): thêm liên kết GitHub Languages API vào README, tài liệu kỹ thuật và hướng dẫn thành viên mới; chuẩn bị phát hành 1.0.2.2.


- [Xác nhận phát hành Flutter 1.0.2.0](1.0.2.1_09122026_flutter-platform-release-confirmation.md): ghi nhận tag, GitHub Release, merge commit và toàn bộ CI đều thành công; hồ sơ phát hành 1.0.2.0 được giữ nguyên theo snapshot tại thời điểm tạo tag.

- [Khôi phục tính bất biến hồ sơ và hiệu chỉnh phát hành Flutter](1.0.2.0_09122026_version-history-restoration-and-flutter-release-correction.md): sửa sai lệch phiên bản sau mốc Realtime 1.0.1.6, khôi phục 36 hồ sơ bị PR#18 chỉnh sửa, bổ sung đường dẫn tương thích, manifest toàn vẹn và quy trình phát hành v1.0.2.0.

- [Chuẩn hóa tên tài liệu nền tảng và thiết lập phát hành GitHub](1.0.1.1_09122026_documentation-normalization-and-github-release.md): hồ sơ gốc của PR#18, được giữ nguyên như bằng chứng lịch sử; số phiên bản được gán không phản ánh thứ tự sau 1.0.1.6 và được đính chính trong hồ sơ 1.0.2.0.

- [Khôi phục ứng dụng Flutter và chuẩn hóa tài liệu nền tảng](1.0.1.0_09122026_flutter-platform-and-documentation-release.md): hồ sơ gốc của PR#17, được giữ nguyên như bằng chứng lịch sử; Flutter được đưa vào sau hồ sơ Realtime 1.0.1.6 và được phát hành lại đúng phiên bản 1.0.2.0.

- [Bổ sung kiểm chứng Realtime giữa hai tiến trình Backend độc lập](1.0.1.6_09122026_realtime-multi-process-verification.md): tạo kiểm thử hai Backend JVM, tập lệnh điều phối môi trường và job CI xác nhận fan-out cùng subscription cục bộ; Backend, E2E, tài liệu và script CI đều thành công.
- [Ổn định định danh queue và kiểm chứng phục hồi RabbitMQ Realtime](1.0.1.5_09122026_realtime-instance-queue-recovery.md): dùng định danh ổn định cho từng Backend instance, kiểm thử hai application context và lưu giữ DLQ qua RabbitMQ restart.
- [Hoàn thiện kiểm chứng WebSocket handshake và phục hồi kết nối Android](1.0.1.4_09122026_realtime-websocket-handshake-and-android-reconnect.md): xác minh JWT handshake, sửa lỗi tạo request OkHttp, kiểm thử kết nối lại Android và phục hồi outbox khi broker không khả dụng.
- [Kiểm chứng độ tin cậy transactional outbox Realtime](1.0.1.3_09122026_realtime-outbox-reliability.md): kiểm thử rollback, publisher failure, confirmation timeout và backoff 300 giây.
- [Chuẩn hóa kiểm tra envelope sự kiện Realtime](1.0.1.2_09122026_realtime-event-envelope-validation.md): đồng bộ schema và event type giữa Backend, Android; bổ sung kiểm thử listener và RabbitMQ.
- [Hoàn thiện và kiểm chứng công cụ vận hành dead-letter queue Realtime](1.0.1.1_09122026_realtime-dlq-operations-validation.md): hoàn tất API vận hành, kiểm thử RabbitMQ thực tế và ba workflow CI.
- [Công cụ vận hành dead-letter queue cho Realtime](1.0.1.0_09122026_realtime-dlq-operations.md): ghi nhận giai đoạn triển khai chức năng ban đầu; kết quả kiểm chứng được ghi trong hồ sơ 1.0.1.1.
- [Kiểm thử đồng thời cho vòng đời refresh token](1.0.0.9_09122026_refresh-token-concurrency.md): xác nhận hai yêu cầu cùng đổi một token chỉ tạo ra một lần đổi thành công.
- [Hoàn thiện kiểm thử HTTP E2E và vòng đời danh tính](1.0.0.8_09122026_backend-e2e-and-identity-lifecycle.md): xác minh email qua Mailpit, xử lý refresh token dùng một lần, kiểm tra quy tắc chặn và đồng bộ tài liệu API.
- [Giới hạn thử lại và lưu giữ sự kiện Realtime thất bại](1.0.0.7_09122026_realtime-broker-retry-and-dead-letter.md): bổ sung retry hữu hạn, dead-letter queue bền vững và kiểm thử định tuyến DLQ.
- [Giai đoạn khởi tạo kiểm thử HTTP E2E cho Backend](1.0.0.6_08122026_backend-e2e-ci.md): bản ghi phương án ban đầu, đã được thay thế bởi hồ sơ 1.0.0.8.
- [Rà soát tài liệu hướng dẫn và sai lệch kiến trúc](1.0.0.5_08122026_onboarding-and-architecture-docs.md): đồng bộ cấu trúc repository, tài liệu Windows, công nghệ, biến môi trường và hướng dẫn bắt đầu.
- [Sửa lỗi tập lệnh phát triển và vòng đời E2E](1.0.0.4_08122026_dev-scripts-e2e-lifecycle.md): đồng bộ Bash/PowerShell, bảo vệ Docker volume, sửa quản lý PID và bổ sung CI kiểm tra script.
- [Chuẩn hóa quy trình quản lý và kiểm soát tài liệu](1.0.0.1_08122026_documentation-governance-lifecycle.md): chuẩn hóa hồ sơ 1.0.0.3, bổ sung quy trình vòng đời, checklist và Documentation CI.
- [Sửa lỗi vòng đời Realtime và chuẩn hóa JavaDoc Android](1.0.0.3_08122026_android-realtime-lifecycle-and-javadoc.md): tách định danh subscription, thêm regression test và hoàn thiện JavaDoc ChatViewModel.
- [Transactional outbox và RabbitMQ fan-out](1.0.0.2_08122026_realtime-transactional-outbox.md): ghi nhận triển khai và kiểm chứng phân phối sự kiện thời gian thực.
- [Tăng cường bảo mật Backend](1.0.0.1_08122026_backend-security-hardening.md): thu hẹp Actuator, kiểm tra principal WebSocket và ẩn stack trace.

- [1.0.6.1_15122026_flutter-runtime-evidence-review.md](1.0.6.1_15122026_flutter-runtime-evidence-review.md) — exact PR HEAD `6d3de003`, 6/6 CI success, 64 Flutter tests, AuthController sign-in/sign-out race regression fixed; runtime evidence 21/21 verified, 16/21 PNG blob-reused, five PNGs remain pending Git import.
