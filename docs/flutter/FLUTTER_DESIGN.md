# Thiết kế kỹ thuật ứng dụng Flutter

**Nền tảng:** Flutter  
**Ngôn ngữ mã nguồn:** Dart  
**Ứng dụng:** `flutter/`

## Vai trò

Flutter cung cấp một ứng dụng di động độc lập, phát triển song song với Android Native tại `android/`. Cả hai ứng dụng giao tiếp với Backend Spring Boot qua các hợp đồng REST và WebSocket được duy trì ở cấp hệ thống.

## Ranh giới nền tảng

Mã nguồn Flutter, dependency, cấu hình build, kiểm thử và tài nguyên giao diện được quản lý trong `flutter/`. Android Native tiếp tục được quản lý trong `android/` theo Gradle và Java. Không đặt mã nguồn Flutter bên trong Android project hoặc dùng Flutter để thay thế ứng dụng Android hiện có.

## Cấu trúc mã nguồn

- `lib/`: điểm khởi chạy và mã ứng dụng Dart.
- `test/`: kiểm thử widget và logic Dart.
- `pubspec.yaml`: metadata ứng dụng và dependency.
- `analysis_options.yaml`: quy tắc phân tích Dart.

Khi chức năng phát triển, tổ chức mã theo feature và phân lớp presentation, application, domain, data. Chỉ bổ sung tầng hoặc package khi có nhu cầu được xác nhận trong mã nguồn.

## Cấu hình môi trường

Địa chỉ Backend phải được cung cấp theo cấu hình build hoặc cấu hình môi trường phát triển. Bí mật, token và khóa dịch vụ được lưu ngoài Git. Không ghi giá trị xác thực vào mã nguồn, tài liệu ví dụ hoặc tệp cấu hình được commit.

## Build và kiểm thử

Chạy từ thư mục `flutter/`:

```bash
flutter pub get
flutter analyze
flutter test
flutter build apk
```

GitHub Actions kiểm tra dependency resolution, phân tích Dart và kiểm thử Flutter khi có thay đổi trong `flutter/**` hoặc workflow Flutter CI. Kiểm thử trên thiết bị, tích hợp Backend, ký ứng dụng và phát hành lên cửa hàng cần được xác nhận trong quy trình tương ứng.


## Nền tảng chạy giao diện

Ứng dụng Flutter là client độc lập, được phát triển song song với Android Native. Giao diện phải thích ứng với bố cục mobile và desktop. Trước khi triển khai màn hình sản phẩm đầu tiên, repository cần có ít nhất một desktop target có thể chạy thực tế. Target có thể là Flutter Web trong trình duyệt desktop hoặc runner native cho Windows, macOS hay Linux. Lựa chọn target phải được ghi nhận trong thay đổi nền tảng và được duy trì nhất quán trong quy trình nghiệm thu.

Tạo platform scaffold bằng Flutter SDK từ thư mục `flutter/` với `flutter create --platforms=<target> .`, trong đó `<target>` là `web`, `windows`, `macos` hoặc `linux`. Chỉ tạo runner phù hợp với hệ điều hành và môi trường build được hỗ trợ. Các tệp platform scaffold cần được commit cùng cấu hình build và kiểm thử tương ứng. Xác nhận target xuất hiện trong `flutter devices` và có thể khởi chạy bằng `flutter run -d <device-id>` trước khi bắt đầu nghiệm thu giao diện.

## Quy trình phát triển giao diện và nghiệm thu

Mỗi giao diện Flutter được nghiệm thu trên hai kích thước đích: mobile và desktop. Mobile được chạy trên thiết bị thật hoặc Android Emulator. Desktop được chạy từ ứng dụng Flutter trên desktop target đã được chọn và cấu hình trong repository: runner native được hỗ trợ hoặc Flutter Web trong trình duyệt desktop. Trước khi bắt đầu phát triển giao diện, cần xác định target desktop, cách khởi chạy và môi trường kiểm chứng tương ứng.

Khi hoàn thành một màn hình hoặc bất kỳ thay đổi giao diện nào thuộc phạm vi nghiệm thu, phải chụp ảnh từ ứng dụng đang chạy thực tế trên cả mobile và desktop. Bằng chứng hợp lệ là ảnh chụp giao diện đã render trong runtime; mockup, bản thiết kế tĩnh, ảnh dựng bằng công cụ đồ họa và ảnh minh họa chỉ phục vụ tham khảo. Nếu một trạng thái là một phần của tiêu chí nghiệm thu, cần chụp thêm trạng thái đó, chẳng hạn tải dữ liệu, danh sách rỗng, dữ liệu thực, lỗi và trạng thái tương tác.

Ảnh nghiệm thu được lưu cùng Hồ sơ diễn tiến; mỗi revision có bộ ảnh bất biến và đường dẫn riêng. Cấu trúc lưu trữ:

```text
docs/records/checklists/evidence/flutter/<feature>/<screen>/<commit-sha>/
  mobile.png
  desktop.png
```

Mỗi lần nghiệm thu giao diện phải tạo một Hồ sơ danh sách kiểm tra trong `docs/records/checklists/` theo [Mẫu nghiệm thu giao diện Flutter](FLUTTER_UI_ACCEPTANCE_TEMPLATE.md). Hồ sơ đó liên kết trực tiếp đến từng ảnh và ghi commit SHA, thời điểm chụp kèm múi giờ, target runtime, hệ điều hành, thiết bị hoặc emulator, kích thước viewport và trạng thái giao diện được chụp. Chỉ sử dụng dữ liệu kiểm thử; loại trừ token, thông tin xác thực và dữ liệu cá nhân không cần thiết khỏi ảnh.

Một giao diện chỉ được xem là hoàn tất khi ảnh mobile và desktop đã được lưu, cả hai bố cục được kiểm tra không tràn hoặc che khuất nội dung, các trạng thái tương tác thuộc phạm vi đã được kiểm tra, và unit test, widget test hoặc integration test phù hợp đã đạt. Chỉ đánh dấu nghiệm thu giao diện hoàn tất sau khi cả hai target chạy được; mọi điều kiện còn thiếu phải được ghi rõ trong Hồ sơ diễn tiến.
