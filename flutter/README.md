# Ứng dụng Flutter

Ứng dụng Flutter là client độc lập tại project root, phát triển song song với Android Native trong android/. Hai ứng dụng sử dụng chung Backend và hợp đồng API, đồng thời duy trì hệ thống giao diện, điều hướng, mã nguồn và vòng đời phát hành theo nền tảng.

## Yêu cầu môi trường

Cài đặt Flutter SDK trên stable channel và cấu hình Android SDK để chạy trên Android Emulator hoặc thiết bị Android. Chrome hoặc trình duyệt Chromium được hỗ trợ để chạy Flutter Web trên desktop. Xác nhận môi trường bằng:

    flutter doctor
    flutter devices

## Khởi chạy

Chạy các lệnh từ thư mục flutter/:

    flutter pub get
    flutter run

Chạy giao diện desktop bằng Flutter Web:

    flutter run -d chrome

## Kiểm tra chất lượng

    dart format --output=none --set-exit-if-changed .
    flutter analyze
    flutter test
    flutter build web --release
    flutter build apk

## Nguyên tắc phát triển

Đọc [Thiết kế kỹ thuật Flutter](../docs/flutter/FLUTTER_DESIGN.md), [Nguyên tắc thiết kế giao diện Flutter](../docs/flutter/FLUTTER_INTERFACE_DESIGN_PRINCIPLES.md) và [Nguyên tắc chất lượng mã nguồn Flutter](../docs/flutter/FLUTTER_CODE_QUALITY.md) trước khi thêm feature hoặc màn hình mới.

Giao diện phải được khảo sát và định hướng trước khi code. Mỗi thay đổi cần giữ nhịp thiết kế, hệ thống token, responsive layout và các trạng thái nghiệp vụ. Mã nguồn phải giữ ranh giới feature, phân lớp, dependency và khả năng kiểm thử theo quy định.

## Nghiệm thu giao diện

Mỗi màn hình hoàn thành cần có ảnh chụp runtime trên mobile và desktop. Lưu ảnh theo quy tắc tại [Thiết kế kỹ thuật ứng dụng Flutter](../docs/flutter/FLUTTER_DESIGN.md), liên kết ảnh trong Hồ sơ diễn tiến và ghi nhận commit SHA cùng môi trường chụp.

## Tích hợp Backend

Địa chỉ Backend được cung cấp qua `--dart-define=CHATAPP_API_BASE_URL=<base-url>`; không lưu endpoint cá nhân, token, mật khẩu hoặc khóa dịch vụ trong Git. Khi biến này rỗng, app mở preview mode. Khi có base URL, app yêu cầu đăng nhập local account và lưu session bằng secure storage. Hợp đồng API và quy tắc nghiệp vụ được dùng chung với Backend, không sao chép logic nghiệp vụ máy chủ vào ứng dụng.

Sau khi đăng nhập, Inbox/People/Workspace vẫn dùng repository dữ liệu xem trước cho đến khi các REST/WebSocket adapter được triển khai và nghiệm thu riêng. Đăng nhập không được hiểu là dữ liệu nghiệp vụ đã đồng bộ. Dữ liệu này không kết nối Backend; trạng thái gửi tin nhắn, membership, permission và đồng bộ chỉ được thể hiện là dữ liệu thật sau khi có phản hồi hoặc sự kiện hợp lệ từ Backend.
