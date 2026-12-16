# Hồ sơ danh sách kiểm tra

Mỗi checklist là hồ sơ thành phần của một đợt cập nhật và phải liên kết đến update cha. Phiên bản của checklist luôn kế thừa phiên bản update; không có chuỗi phiên bản checklist độc lập. Một update có thể có nhiều checklist snapshot. Xem [Tài liệu nền tảng và Hồ sơ diễn tiến](../../../maintenance/documentation/STABLE_DOCUMENTS_AND_EVOLUTION_RECORDS.md), [quy chuẩn biên soạn và quản lý tài liệu](../../standards/DOCUMENTATION_GOVERNANCE.md) và [Hồ sơ cập nhật 1.0.4.2](../updates/1.0.4.2_12122026_flutter-and-android-guides.md).

Lưu checklist cho một lần kiểm tra hoặc một phạm vi nghiệm thu cụ thể. Mỗi mục cần có kết quả, người hoặc thành phần thực hiện nếu biết, bằng chứng và thời điểm. Checklist tái sử dụng lâu dài thuộc tài liệu nền tảng; kết quả của từng lần chạy thuộc hồ sơ theo thời gian.

Dùng tên theo quy tắc chung trong [Danh mục hồ sơ](../README.md). Mẫu nội dung nằm tại [Mẫu hồ sơ](../RECORD_TEMPLATE.md).


## WatchDog và Java 27

- [1.0.7.0_17122026_backend-watchdog-file-logging-java27.md](1.0.7.0_17122026_backend-watchdog-file-logging-java27.md) — checklist triển khai WatchDog, redaction, JSONL, rotation/retention, JDK 27 và CI exact PR head.

## Rà soát bảo mật endpoint

- [1.0.4.1_12122026_ngrok-endpoint-security-scan.md](1.0.4.1_12122026_ngrok-endpoint-security-scan.md) — hồ sơ bảo mật đã merge cùng PR #31, tách biệt với checklist nghiệm thu Flutter.

## Bằng chứng giao diện Flutter

- [1.0.6.4_16122026_flutter-current-head-runtime-revalidation.md](1.0.6.4_16122026_flutter-current-head-runtime-revalidation.md) — exact source HEAD `15d25ef4`, 6/6 CI, 9/9 checks, 64 Flutter tests; 21 PNG đã rà soát, 12/21 được lưu bằng blob reuse, chín PNG cần nhập nguyên byte.

- [1.0.6.3_16122026_flutter-current-head-runtime-evidence-review.md](1.0.6.3_16122026_flutter-current-head-runtime-evidence-review.md) — exact source HEAD `10b0428a`, 6/6 CI, 9/9 checks, 64 Flutter tests; 21/21 PNG của source hiện hành và 21/21 PNG của snapshot `3f31a768` đã được lưu, tổng cộng 42 ảnh, hạng mục runtime evidence completed.

Sử dụng [Mẫu nghiệm thu giao diện Flutter](../../flutter/FLUTTER_UI_ACCEPTANCE_TEMPLATE.md) cho từng màn hình hoặc thay đổi bố cục thuộc phạm vi nghiệm thu.

Hồ sơ nghiệm thu giao diện Flutter lưu ảnh runtime mobile và desktop dưới `evidence/flutter/`, theo feature, màn hình và commit SHA. Hồ sơ checklist cần liên kết trực tiếp đến ảnh và ghi môi trường, kích thước viewport, trạng thái giao diện cùng revision được nghiệm thu. Mỗi revision có bộ ảnh bất biến và đường dẫn riêng. CI chỉ tải artifact lên; contributor tải artifact, xác minh source SHA, rà soát ảnh và tự commit ảnh, checklist cùng manifest bằng tài khoản đã xác thực. Checklist phải là hồ sơ thành phần của update cha và kế thừa cùng phiên bản; workflow không được push hoặc tạo commit dưới danh tính bot. Hồ sơ bắt đầu ở trạng thái blocked cho đến khi rà soát trực quan hoàn tất. Quy định chi tiết nằm trong [Thiết kế kỹ thuật ứng dụng Flutter](../../flutter/FLUTTER_DESIGN.md).

- [1.0.4.2_11122026_flutter-initial-ui-acceptance-01.md](1.0.4.2_11122026_flutter-initial-ui-acceptance-01.md) — bằng chứng runtime Flutter mobile và desktop.
- [1.0.4.2_11122026_flutter-initial-ui-acceptance-02.md](1.0.4.2_11122026_flutter-initial-ui-acceptance-02.md) — kết quả rà soát ảnh và điều kiện nghiệm thu còn thiếu.

- [1.0.4.2_11122026_flutter-initial-ui-acceptance-03.md](1.0.4.2_11122026_flutter-initial-ui-acceptance-03.md) — bằng chứng runtime Flutter mobile và desktop.
- [1.0.4.2_11122026_flutter-initial-ui-acceptance-04.md](1.0.4.2_11122026_flutter-initial-ui-acceptance-04.md) — rà soát trực quan và xác minh tính toàn vẹn bộ ảnh runtime.

- [1.0.4.2_11122026_flutter-initial-ui-acceptance-05.md](1.0.4.2_11122026_flutter-initial-ui-acceptance-05.md) — bằng chứng runtime Flutter mobile và desktop.
- [1.0.4.2_11122026_flutter-initial-ui-acceptance-06.md](1.0.4.2_11122026_flutter-initial-ui-acceptance-06.md) — rà soát ảnh, tính toàn vẹn và phép đo tương phản màu.

- [1.0.4.2_11122026_flutter-initial-ui-acceptance-07.md](1.0.4.2_11122026_flutter-initial-ui-acceptance-07.md) — bằng chứng runtime Flutter mobile và desktop.

- [1.0.4.2_11122026_flutter-initial-ui-acceptance-08.md](1.0.4.2_11122026_flutter-initial-ui-acceptance-08.md) — bằng chứng runtime Flutter mobile và desktop.
- [1.0.4.2_11122026_flutter-initial-ui-acceptance-visual-review.md](1.0.4.2_11122026_flutter-initial-ui-acceptance-visual-review.md) — rà soát trực quan và xác minh tính toàn vẹn 19 ảnh runtime; các điều kiện nghiệm thu thiết bị thật còn mở.
- [1.0.4.2_11122026_flutter-ci-and-runtime-revalidation.md](1.0.4.2_11122026_flutter-ci-and-runtime-revalidation.md) — xác minh lại ba workflow CI và đối chiếu 19 ảnh runtime trên PR head dc554901.
- [1.0.4.2_11122026_flutter-final-ci-runtime-revalidation.md](1.0.4.2_11122026_flutter-final-ci-runtime-revalidation.md) — xác minh 3/3 CI, 32 Flutter tests và 19 ảnh runtime trên PR head 691fc66.
- [1.0.4.2_11122026_flutter-final-head-ci-runtime-review.md](1.0.4.2_11122026_flutter-final-head-ci-runtime-review.md) — xác minh 3/3 CI trên final head 2e25eda, rà soát và đối chiếu pixel 19 ảnh runtime.
- [1.0.4.2_11122026_flutter-current-head-ci-runtime-review.md](1.0.4.2_11122026_flutter-current-head-ci-runtime-review.md) — xác minh 3/3 CI, 32 Flutter tests và đối chiếu pixel 19 ảnh runtime trên PR head 9f407b2.
- [1.0.4.2_11122026_flutter-runtime-revalidation-after-record-update.md](1.0.4.2_11122026_flutter-runtime-revalidation-after-record-update.md) — xác minh 3/3 CI, 32 Flutter tests và đối chiếu pixel 19 ảnh runtime trên PR head 2311b31.
- [1.0.4.2_11122026_flutter-final-ci-runtime-evidence-review.md](1.0.4.2_11122026_flutter-final-ci-runtime-evidence-review.md) — xác minh 3/3 CI, 33 Flutter tests và rà soát pixel 19 ảnh runtime trên PR head c46e9f0.
- [1.0.4.2_11122026_flutter-presence-indicator-cleanup-and-runtime-review.md](1.0.4.2_11122026_flutter-presence-indicator-cleanup-and-runtime-review.md) — loại bỏ chỉ báo hiện diện dư thừa, xác minh 34 Flutter tests và rà soát 19 ảnh runtime.

- [1.0.4.2_12122026_flutter-initial-ui-acceptance-09.md](1.0.4.2_12122026_flutter-initial-ui-acceptance-09.md) — bằng chứng runtime Flutter mobile và desktop.

- [1.0.4.2_12122026_flutter-initial-ui-acceptance-10.md](1.0.4.2_12122026_flutter-initial-ui-acceptance-10.md) — bằng chứng runtime Flutter mobile và desktop.

- [1.0.4.2_12122026_flutter-initial-ui-acceptance-11.md](1.0.4.2_12122026_flutter-initial-ui-acceptance-11.md) — bằng chứng runtime Flutter mobile và desktop.


- [1.0.4.2_12122026_flutter-current-head-ci-runtime-review.md](1.0.4.2_12122026_flutter-current-head-ci-runtime-review.md) — xác minh 3/3 CI, 39 Flutter tests và 21 ảnh runtime pixel-identical trên PR head e1dff1d.
- [1.0.4.2_12122026_flutter-people-keyboard-accessibility-and-runtime-review.md](1.0.4.2_12122026_flutter-people-keyboard-accessibility-and-runtime-review.md) — sửa keyboard focus và semantics của People, xác minh 42 Flutter tests, 3/3 CI và 21 ảnh runtime pixel-identical trên PR head b32c1f0.

- [1.0.4.2_12122026_flutter-inbox-workspace-keyboard-accessibility.md](1.0.4.2_12122026_flutter-inbox-workspace-keyboard-accessibility.md) — bổ sung keyboard focus và semantics cho Inbox/Workspace; xác minh 43 Flutter tests, 3/3 CI và 21 ảnh runtime pixel-identical trên PR head a967b4f.

- [1.0.4.2_12122026_android-guide-and-record-governance-review.md](1.0.4.2_12122026_android-guide-and-record-governance-review.md) — kiểm tra guide Android và quy tắc update-cha, phiên bản kế thừa, validator CI.


## GitHub history và CI contributor

- [1.0.4.3_12122026_ngrok-history-and-contributor-ci.md](1.0.4.3_12122026_ngrok-history-and-contributor-ci.md) — xác nhận branch/tag snapshots sạch, chấp nhận residual GitHub-managed và xác minh 6/6 CI chạy dưới contributor `rango-udi`.


## Xác thực và phiên Flutter

- [1.0.5.0_12122026_flutter-auth-session-foundation.md](1.0.5.0_12122026_flutter-auth-session-foundation.md) — checklist thành phần của update 1.0.5.0; kiểm tra hợp đồng Auth REST, secure storage, refresh-token rotation, login UI và các gate CI/runtime còn mở.
- [1.0.5.0_13122026_flutter-auth-ci-and-runtime-revalidation.md](1.0.5.0_13122026_flutter-auth-ci-and-runtime-revalidation.md) — snapshot tái xác minh 6/6 CI trên PR HEAD f9b54342, 52 Flutter tests, Web/APK build, 21 ảnh runtime đã kiểm tra; các gate login/device-level vẫn blocked.


- [1.0.6.0_14122026_flutter-runtime-artifact-acceptance.md](1.0.6.0_14122026_flutter-runtime-artifact-acceptance.md) — exact HEAD `6befa18`, 6/6 CI passed, 63 Flutter tests, Web/APK build và 21 PNG/5 metadata checksum-verified; ảnh chưa commit, login/device-level acceptance và independent approval còn mở.
- [1.0.6.0_14122026_flutter-runtime-artifact-acceptance-2d0418c.md](1.0.6.0_14122026_flutter-runtime-artifact-acceptance-2d0418c.md) — exact HEAD `2d0418c`, 6/6 CI passed, 63 Flutter tests, Web/APK build, 21 PNG/5 metadata checksum-verified; 9 ảnh byte-different so với snapshot `6befa18` đã rà soát; commit ảnh, login/device-level acceptance và independent approval còn mở.
- [1.0.6.0_14122026_flutter-runtime-artifact-acceptance-118dc028.md](1.0.6.0_14122026_flutter-runtime-artifact-acceptance-118dc028.md) — exact HEAD `118dc028`, 6/6 CI passed dưới contributor `rango-udi`, 63 Flutter tests, Web/APK build và 21 PNG/5 metadata checksum-verified; pixel diff chỉ 1–3 pixel trên 9 ảnh; commit ảnh và nghiệm thu thiết bị thật còn mở.

## Tích hợp Inbox REST Flutter

- [1.0.6.0_13122026_flutter-inbox-rest-integration-review.md](1.0.6.0_13122026_flutter-inbox-rest-integration-review.md) — rà soát wiring AuthGate–AppShell–RestInboxRepository, Bearer token, refresh/retry, pagination, idempotency; xác minh 6/6 CI dưới contributor `rango-udi` và rà soát 21 runtime captures; còn chờ commit evidence và nghiệm thu login/device-level.
- [1.0.6.0_13122026_flutter-current-head-ci-runtime-review.md](1.0.6.0_13122026_flutter-current-head-ci-runtime-review.md) — exact HEAD `81deb123`; 6/6 CI passed; 21 PNG source SHA và digest được xác minh, visual review hoàn tất; commit evidence và nghiệm thu thiết bị thật còn mở.
- [1.0.6.0_13122026_flutter-pagination-stable-order-and-current-head-ci.md](1.0.6.0_13122026_flutter-pagination-stable-order-and-current-head-ci.md) — thêm tie-breaker history/sync và regression test; exact HEAD `d5e1212`, 5/6 CI passed, Flutter APK build đang chạy; runtime evidence exact-head và nghiệm thu thiết bị thật còn mở.
- [1.0.6.0_13122026_flutter-composite-sync-cursor-and-current-head-runtime-review.md](1.0.6.0_13122026_flutter-composite-sync-cursor-and-current-head-runtime-review.md) — API sync hỗ trợ `afterId`; 6/6 CI passed trên exact HEAD `94b308d`; 21 PNG runtime đã rà soát, digest APK/Web khớp; commit PNG và nghiệm thu thiết bị thật còn mở.
- [1.0.6.0_13122026_android-composite-cursor-and-runtime-review.md](1.0.6.0_13122026_android-composite-cursor-and-runtime-review.md) — Android Retrofit và ChatViewModel sử dụng composite cursor khi phục hồi Realtime; 6/6 CI passed trên exact HEAD `7b2cb6f`; 21 PNG runtime đã rà soát, lưu vào repository và nghiệm thu thiết bị thật còn mở.
- [1.0.6.0_14122026_flutter-current-head-ci-runtime-review.md](1.0.6.0_14122026_flutter-current-head-ci-runtime-review.md) — tái xác minh 6/6 CI trên exact HEAD `b051080`, 63 Flutter tests, Web/APK build và 21 PNG byte-identical; checksum được ghi nhận, ảnh chưa commit vào repository và nghiệm thu thiết bị thật còn mở.


## Rà soát runtime Flutter exact HEAD 1.0.6.1

- [1.0.6.1_15122026_flutter-exact-head-evidence-archive.md](1.0.6.1_15122026_flutter-exact-head-evidence-archive.md) — xác minh exact PR HEAD `83b5a267`, 6/6 CI, runtime/source metadata checksum và 21/21 PNG byte-identical với canonical source code `9867fd18`; phát hiện workflow evidence status false-negative và yêu cầu xác minh lại sau khi sửa; PNG chưa commit, device-level acceptance còn blocked.

- [1.0.6.1_15122026_flutter-runtime-evidence-da4314b2-archive.md](1.0.6.1_15122026_flutter-runtime-evidence-da4314b2-archive.md) — xác minh exact PR HEAD `da4314b2`, 6/6 CI dưới contributor `rango-udi`, runtime evidence validation success, 21 PNG/5 metadata checksum và pixel comparison; PNG chưa commit, device-level acceptance còn blocked.

- [1.0.6.1_15122026_flutter-runtime-evidence-2b718881-archive.md](1.0.6.1_15122026_flutter-runtime-evidence-2b718881-archive.md) — exact HEAD `2b718881`, 6/6 CI, 63 Flutter tests, 21 PNG/5 metadata checksum-verified và byte-identical với `9867fd18`; 16/21 PNG được lưu bằng blob reuse, năm PNG còn thiếu nên checklist blocked.

- [1.0.6.1_15122026_flutter-auth-signout-concurrency-regression.md](1.0.6.1_15122026_flutter-auth-signout-concurrency-regression.md) — AuthController sign-in/sign-out race regression; 64 Flutter tests and exact-head CI passed.
- [1.0.6.1_15122026_flutter-runtime-evidence-6d3de003-archive.md](1.0.6.1_15122026_flutter-runtime-evidence-6d3de003-archive.md) — exact HEAD `6d3de003`, 6/6 CI, 21 PNG/5 metadata checksum-verified; 16/21 PNG blob-reused, five PNGs remain pending Git import.

- [1.0.6.2_16122026_flutter-current-head-runtime-evidence-review.md](1.0.6.2_16122026_flutter-current-head-runtime-evidence-review.md) — exact HEAD `53c980af38c30894cf43d6f6af27b973dbe1d7dd`, 6/6 CI và 9/9 check runs success dưới contributor `rango-udi`; 64 Flutter tests, 21 PNG/5 metadata checksum-verified; 15/21 PNG được lưu bằng blob reuse, sáu PNG còn thiếu nên checklist blocked.
