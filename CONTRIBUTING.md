# Hướng dẫn đóng góp

Cảm ơn bạn đã quan tâm và đóng góp cho dự án. Repository được rango-udi (`@rango-udi`) quản lý. Các đề xuất thay đổi được tiếp nhận và rà soát theo nguyên tắc trong tài liệu này.

## Quyền quản lý và quyền tác giả

rango-udi quản lý repository trên GitHub và chịu trách nhiệm định hướng kiến trúc, lộ trình, bản phát hành và việc chấp nhận thay đổi. Quyền tác giả của rango-udi áp dụng đối với những nội dung gốc do rango-udi tạo ra hoặc sở hữu hợp pháp, theo thông tin trong tệp `COPYRIGHT`.

Quyền quản lý repository và quyền truy cập GitHub là hai vấn đề khác với quyền tác giả. Người đóng góp tiếp tục giữ những quyền hợp pháp đối với phần đóng góp của mình, trừ khi có văn bản chuyển giao quyền độc lập. Những đóng góp được chấp nhận sẽ được phân phối theo giấy phép GNU GPL phiên bản 3 và các điều khoản của bên thứ ba có liên quan. Chi tiết được trình bày trong `LICENSE` và `COPYRIGHT`.

## Hình thức đóng góp

Người tham gia có thể báo lỗi, đề xuất cải tiến, gửi pull request, bổ sung kiểm thử, cải thiện tài liệu hoặc tái cấu trúc mã nguồn. Mỗi thay đổi cần có mục đích rõ ràng và được rà soát trước khi đưa vào nhánh chính.

## Quyền quyết định kiến trúc

rango-udi chịu trách nhiệm quyết định cuối cùng đối với kiến trúc hệ thống, mô hình nghiệp vụ, thiết kế API, cấu trúc cơ sở dữ liệu, công nghệ, tiêu chuẩn mã nguồn, lộ trình và kế hoạch phát hành. Các đề xuất cần giải thích tác động của chúng đến tính nhất quán kiến trúc và khả năng bảo trì.

## Quy trình gửi thay đổi

Trước khi gửi pull request, người đóng góp cần chạy build và các kiểm thử phù hợp, tuân theo quy ước hiện hành, giữ phạm vi thay đổi tập trung và cập nhật tài liệu chịu ảnh hưởng. Mô tả pull request cần giải thích vấn đề, cách xử lý, kết quả kiểm thử và những điểm cần người rà soát chú ý.

Những thay đổi ảnh hưởng đến kiến trúc, làm tăng độ phức tạp hoặc giảm khả năng bảo trì có thể được yêu cầu chỉnh sửa trước khi chấp nhận. Việc gửi đóng góp là bước đề xuất để dự án xem xét, chưa đồng nghĩa với việc nội dung sẽ được đưa vào nhánh chính.

## Nhánh và commit

Tên nhánh nên thể hiện loại công việc và phạm vi thay đổi, chẳng hạn `feature/google-auth`, `bugfix/token-refresh`, `refactor/messaging` hoặc `docs/api-documentation`.

Commit sử dụng quy ước Conventional Commits. Ví dụ: `feat(auth): add google sign in support`, `fix(messaging): resolve duplicate message creation`, `refactor(conversation): simplify member validation` và `docs(api): update authentication endpoints`.

## Tiêu chuẩn kỹ thuật

Backend sử dụng Java 27, Gradle wrapper 9.8.2 và Spring Boot. Mọi thay đổi về logging response cần duy trì redaction dữ liệu xác thực, giới hạn tài nguyên và kiểm thử vòng đời file theo [đặc tả WatchDog](docs/technical/WATCHDOG_LOGGING.md). Kiến trúc được tổ chức theo miền nghiệp vụ và các lớp trách nhiệm. Quy tắc nghiệp vụ thuộc miền nghiệp vụ; lớp ứng dụng điều phối ca sử dụng; lớp hạ tầng triển khai lưu trữ và tích hợp. Android cần giữ rõ trách nhiệm giữa giao diện, xử lý nghiệp vụ và giao tiếp dữ liệu.

## Quyền sở hữu trí tuệ

Người gửi đóng góp cần có quyền hợp pháp để cung cấp mã nguồn, tài liệu, thiết kế hoặc nội dung liên quan. Nội dung đóng góp cần tôn trọng quyền của bên thứ ba. Việc chuyển giao quyền tác giả được thực hiện bằng văn bản độc lập khi các bên có thỏa thuận. Việc đóng góp vào repository tự nó không tạo ra một văn bản chuyển giao quyền.

## Rà soát mã nguồn

rango-udi có thể yêu cầu điều chỉnh, từ chối, tổ chức lại hoặc thay thế phương án triển khai để duy trì định hướng kỹ thuật của dự án. Những thay đổi được chấp nhận cần đáp ứng tiêu chuẩn về kiến trúc, bảo mật, khả năng kiểm thử và tài liệu.

## Báo cáo vấn đề bảo mật

Các vấn đề bảo mật cần được báo cáo độc lập cho người quản lý dự án để có thể đánh giá và xử lý phù hợp. Người phát hiện nên cung cấp mô tả, phạm vi ảnh hưởng và cách tái hiện trong môi trường an toàn.

## Ghi nhận đóng góp

Những đóng góp có ý nghĩa có thể được ghi nhận trong tài liệu dự án, ghi chú phát hành hoặc danh sách người đóng góp theo quyết định của rango-udi.
