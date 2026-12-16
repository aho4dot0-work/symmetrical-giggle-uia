# Thiết kế kỹ thuật ứng dụng Flutter

**Nền tảng:** Flutter  
**Ngôn ngữ mã nguồn:** Dart  
**Ứng dụng:** flutter/

## Vai trò

Flutter cung cấp một ứng dụng độc lập, phát triển song song với Android Native tại android/. Cả hai ứng dụng giao tiếp với Backend Spring Boot qua các hợp đồng REST và WebSocket được duy trì ở cấp hệ thống. Hai client chia sẻ nghiệp vụ và hợp đồng dữ liệu, nhưng có thể tổ chức giao diện và tương tác khác nhau theo đặc tính nền tảng.

## Ranh giới nền tảng

Mã nguồn Flutter, dependency, cấu hình build, kiểm thử và tài nguyên giao diện được quản lý trong flutter/. Android Native tiếp tục được quản lý trong android/ theo Gradle và Java. Không đặt mã nguồn Flutter bên trong Android project hoặc dùng Flutter để thay thế ứng dụng Android hiện có.

## Cấu trúc mã nguồn

- lib/: điểm khởi chạy và mã ứng dụng Dart.
- test/: kiểm thử unit và widget.
- integration_test/: kiểm thử hành trình tích hợp.
- web/: scaffold Flutter Web cho desktop browser.
- pubspec.yaml: metadata ứng dụng và dependency.
- analysis_options.yaml: quy tắc phân tích Dart.

Tổ chức mã theo feature và phân lớp presentation, application, domain, data khi phạm vi chức năng cần các ranh giới đó. Chỉ bổ sung tầng hoặc package khi có nhu cầu được xác nhận trong mã nguồn. Chi tiết nằm trong [Nguyên tắc chất lượng mã nguồn Flutter](FLUTTER_CODE_QUALITY.md).

## Design system

Material UI được sử dụng qua package standalone material_ui, không dùng package:flutter/material.dart. Flutter 3.50 đã deprecate Material library nằm trong framework; package material_ui được phát hành độc lập để có chu kỳ cập nhật và phiên bản riêng. Khi cập nhật Flutter SDK hoặc material_ui, cần kiểm tra changelog và chạy toàn bộ quality gates.

Nguồn kỹ thuật: [Hướng dẫn migration Material UI](https://docs.flutter.dev/release/breaking-changes/material-ui-and-cupertino-ui) và [material_ui trên pub.dev](https://pub.dev/packages/material_ui).

## Thiết kế giao diện

Trước khi triển khai màn hình, khảo sát nghiệp vụ, hợp đồng API, hệ thống giao diện hiện có và các sản phẩm tham khảo cùng bài toán. Mỗi màn hình cần có bản định hướng sản phẩm, tính cách, thế giới thị giác, nội dung trọng tâm và chi tiết nhận diện. Không sao chép bố cục Android Native hoặc một mẫu giao diện chung.

Mọi giao diện phải tuân theo [Nguyên tắc thiết kế giao diện Flutter](FLUTTER_INTERFACE_DESIGN_PRINCIPLES.md). Nguyên tắc này quy định nhịp khoảng cách, màu sắc, icon, copy, typography, responsive layout, chi tiết thành phần, hình ảnh, motion và các dấu hiệu giao diện cần loại bỏ. Các token dùng chung được quản lý tập trung trong lib/core/theme/.

## Cấu hình môi trường

Địa chỉ Backend phải được cung cấp theo cấu hình build hoặc cấu hình môi trường phát triển. `CHATAPP_API_BASE_URL` phải là URL tuyệt đối HTTP hoặc HTTPS có host hợp lệ; không chứa query string hoặc fragment vì client tự tạo các đường dẫn API. Bí mật, token và khóa dịch vụ được lưu ngoài Git. Không ghi giá trị xác thực vào mã nguồn, tài liệu ví dụ hoặc tệp cấu hình được commit.

## Desktop target

Ứng dụng Flutter cần có desktop target có thể chạy thực tế. Target được lựa chọn cho repository là Flutter Web trong trình duyệt desktop, trừ khi có quyết định kỹ thuật mới thay thế. Thư mục web/ cần được giữ trong Git cùng cấu hình build.

Từ thư mục flutter/, chạy flutter run -d chrome để phát triển trên trình duyệt hoặc flutter build web --release để kiểm tra bản build. Xác nhận target xuất hiện trong flutter devices trước khi nghiệm thu. CI cần chạy web build trên runner Linux công khai.

## Build và kiểm thử

Chạy từ thư mục flutter/:

    flutter pub get
    dart format --output=none --set-exit-if-changed .
    flutter analyze
    flutter test
    flutter build apk
    flutter build web --release

GitHub Actions kiểm tra dependency resolution, định dạng, phân tích Dart, kiểm thử Flutter và build Web khi có thay đổi trong flutter/** hoặc workflow Flutter CI. Kiểm thử trên thiết bị, tích hợp Backend, ký ứng dụng và phát hành lên cửa hàng cần được xác nhận trong quy trình tương ứng.

## Thu thập bằng chứng runtime

Flutter CI tạo Android platform runner khi chưa có, kiểm tra build Android APK và build Flutter Web. Runtime acceptance job chạy APK trên Android Emulator và Web build trong Chrome, chụp ảnh cho các màn hình thuộc phạm vi và lưu vào artifact gắn với revision. Android Emulator trên Linux runner cần KVM; workflow phải kiểm tra `/dev/kvm`, cấp quyền truy cập qua udev trước khi khởi chạy và bật hardware acceleration. Nếu runner không cung cấp KVM, job phải dừng sớm với nguyên nhân rõ ràng thay vì chờ emulator không thể khởi động. Build và runtime CI chỉ sử dụng quyền đọc repository; runtime screenshots được tải lên dưới dạng artifact và không được workflow commit hoặc push ngược vào nhánh PR. Người rà soát tải artifact, xác minh source SHA, kiểm tra ảnh, sau đó tạo checklist thành phần của update cha với cùng phiên bản và commit ảnh, checklist cùng manifest bằng tài khoản contributor đã xác thực. Không dùng marker để yêu cầu CI ghi repository, không cấu hình `github-actions[bot]` làm tác giả và không tạo chuỗi phiên bản checklist độc lập. Công cụ trong `scripts/flutter/` chỉ điều khiển emulator và chụp màn hình. Hồ sơ bắt đầu ở trạng thái blocked cho đến khi ảnh được rà soát và các tiêu chí còn thiếu được kiểm chứng. Việc tạo ảnh hoặc vượt qua kiểm thử mã nguồn không thay thế việc rà soát thị giác. Không chỉnh sửa mã nguồn trong CI để vượt qua kiểm tra định dạng; diff từ formatter được dùng để sửa mã trong commit tiếp theo.

## Quy trình phát triển giao diện và nghiệm thu

Mỗi giao diện Flutter được nghiệm thu trên hai kích thước đích: mobile và desktop. Mobile được chạy trên thiết bị thật hoặc Android Emulator. Desktop được chạy từ Flutter Web trong trình duyệt desktop đã được chọn và cấu hình trong repository. Trước khi bắt đầu phát triển giao diện, cần xác định cách khởi chạy và môi trường kiểm chứng tương ứng.

Khi hoàn thành một màn hình hoặc bất kỳ thay đổi giao diện nào thuộc phạm vi nghiệm thu, phải chụp ảnh từ ứng dụng đang chạy thực tế trên cả mobile và desktop. Bằng chứng hợp lệ là ảnh chụp giao diện đã render trong runtime; mockup, bản thiết kế tĩnh, ảnh dựng bằng công cụ đồ họa và ảnh minh họa chỉ phục vụ tham khảo. Nếu một trạng thái là một phần của tiêu chí nghiệm thu, cần chụp thêm trạng thái đó, chẳng hạn tải dữ liệu, danh sách rỗng, dữ liệu thực, lỗi và trạng thái tương tác.

Ảnh nghiệm thu được lưu cùng Hồ sơ diễn tiến; mỗi revision có bộ ảnh bất biến và đường dẫn riêng. Cấu trúc lưu trữ:

    docs/records/checklists/evidence/flutter/<feature>/<screen>/<commit-sha>/
      mobile.png
      desktop.png

Mỗi lần nghiệm thu giao diện phải tạo một Hồ sơ danh sách kiểm tra trong docs/records/checklists/ theo [Mẫu nghiệm thu giao diện Flutter](FLUTTER_UI_ACCEPTANCE_TEMPLATE.md). Hồ sơ đó liên kết trực tiếp đến từng ảnh và ghi commit SHA, thời điểm chụp kèm múi giờ, target runtime, hệ điều hành, thiết bị hoặc emulator, kích thước viewport và trạng thái giao diện được chụp. Chỉ sử dụng dữ liệu kiểm thử; loại trừ token, thông tin xác thực và dữ liệu cá nhân không cần thiết khỏi ảnh.

Một giao diện chỉ được xem là hoàn tất khi ảnh mobile và desktop đã được lưu, cả hai bố cục được kiểm tra không tràn hoặc che khuất nội dung, các trạng thái tương tác thuộc phạm vi đã được kiểm tra, và unit test, widget test hoặc integration test phù hợp đã đạt. Chỉ đánh dấu nghiệm thu giao diện hoàn tất sau khi cả hai target chạy được; mọi điều kiện còn thiếu phải được ghi rõ trong Hồ sơ diễn tiến.


## Xác thực và phiên đăng nhập Flutter

Khi `CHATAPP_API_BASE_URL` không được thiết lập, ứng dụng khởi chạy ở preview mode và không thực hiện yêu cầu xác thực. Khi biến này có giá trị là một HTTP(S) base URL, `AuthGate` khởi tạo luồng xác thực local account trước khi mở app shell. API URL là cấu hình môi trường; không lưu endpoint riêng của contributor hoặc token trong Git. Môi trường public phải dùng HTTPS.

Lát cắt hiện tại hỗ trợ đăng nhập bằng email/username và mật khẩu qua `POST /api/v1/auth/login`, khôi phục phiên qua `POST /api/v1/auth/refresh`, và thu hồi phiên hiện tại qua `DELETE /api/v1/auth/sessions/{id}`. Access token và refresh token được lưu cùng một bản ghi bằng `flutter_secure_storage`. Backend xoay vòng refresh token theo cơ chế single-use; client chỉ ghi token mới sau phản hồi refresh thành công. Khi lỗi mạng xảy ra trong lúc khôi phục, client giữ bản ghi phiên để người dùng có thể thử lại; phản hồi 400/401 làm sạch phiên không còn hợp lệ.

Android Auto Backup bị tắt cho ứng dụng Flutter để tránh khôi phục encrypted preferences bằng khóa Android Keystore không tương ứng. Flutter Web secure storage chỉ được sử dụng trên HTTPS hoặc localhost. Không đưa token vào URL, query parameter, log, analytics hoặc artifact metadata.

Khi đăng nhập thành công, AuthGate truyền RestInboxRepository vào app shell; People và Workspace tiếp tục dùng preview repository. Inbox tải danh sách hội thoại qua `GET /api/v1/communication/conversations?page=0&size=20` và lịch sử qua `GET /api/v1/communication/conversations/{conversationId}/messages?page=0&size=50`. Khi cuộn đến cuối danh sách hội thoại hoặc đầu lịch sử tin nhắn, controller yêu cầu trang tiếp theo. Message page của Backend trả dữ liệu mới nhất trước; repository đảo từng trang về thứ tự thời gian tăng dần trước khi chuyển cho application layer.

Mỗi request Inbox mang Bearer access token. Khi nhận HTTP 401, AuthController chia sẻ một thao tác refresh đang chạy giữa các request đồng thời, lưu cặp token mới sau khi Backend xác nhận rotation và cho phép request gốc thử lại tối đa một lần. Nếu refresh bị từ chối, phiên local được xóa và giao diện quay về đăng nhập; lỗi mạng khi refresh giữ phiên hiện tại để người dùng có thể thử lại.

Gửi tin nhắn dùng `POST /api/v1/communication/conversations/{conversationId}/messages` với `content` và `clientMessageId`. InboxController giữ idempotency key theo hội thoại và nội dung trong vòng đời controller; nếu phản hồi gửi bị mất và người dùng gửi lại cùng bản nháp, request tiếp theo dùng cùng key. Key chưa được lưu bền vững qua lần khởi động lại ứng dụng và chưa có hàng đợi gửi ngoại tuyến. Client không tự retry thao tác ghi khi chưa có hành động gửi lại của người dùng.

Repository tính `hasMore` từ `totalElements`, `page` và `size` để xác định ranh giới trang độc lập với metadata của máy chủ. Backend đã được sửa để dùng cùng điều kiện `(page + 1) * size < totalElements`, tránh báo còn trang khi tổng số phần tử là bội số chính xác của page size. Endpoint tải lịch sử của Backend tự đánh dấu tin nhắn đến là đã đọc. WebSocket chưa được tích hợp; REST là nguồn dữ liệu của lát cắt này. Attachment UI, reaction, edit/delete và cập nhật trạng thái gửi/đọc chi tiết vẫn nằm ngoài phạm vi.
