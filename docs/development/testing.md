# Hướng dẫn kiểm thử

Repository có bộ kiểm thử cho Backend và Android. Mỗi thay đổi cần được kiểm tra ở phạm vi phù hợp với phần mã nguồn bị tác động. Kết quả cần gắn với revision cụ thể để người đọc biết phiên bản nào đã được xác nhận.

## Kiểm thử Backend

Kiểm thử đơn vị và kiểm thử tích hợp theo lát cắt nằm trong `backend/src/test/java/`. Kiểm thử đầu cuối nằm trong `backend/src/e2eTest/java/`, còn tài nguyên kiểm thử nằm trong `backend/src/test/resources/`.

Chạy bộ kiểm thử Backend từ thư mục `backend/`:

```bash
./gradlew test
```

Chạy bộ kiểm thử đầu cuối:

```bash
./gradlew e2eTest
```

Bộ kiểm thử đầu cuối sử dụng Testcontainers và cần Docker hoạt động. Khi tên tác vụ thay đổi, kiểm tra phần khai báo tác vụ trong `backend/build.gradle.kts`.

## Kiểm thử Android

Kiểm thử JVM cục bộ nằm trong `android/app/src/test/`. Kiểm thử chạy trên thiết bị hoặc trình giả lập nằm trong `android/app/src/androidTest/`.

Chạy các tác vụ từ thư mục `android/`:

```bash
./gradlew test
./gradlew connectedAndroidTest
```

Kiểm thử instrumentation cần có thiết bị thật hoặc trình giả lập đã được cấu hình.

GitHub Actions chạy kiểm thử JVM và tạo debug APK khi có thay đổi trong `android/**`:

```bash
./gradlew --no-daemon testDebugUnitTest assembleDebug
```

Môi trường CI sử dụng các giá trị thay thế dành cho API base URL, Google Web Client ID và khóa dịch vụ hình ảnh. Những giá trị này phục vụ quá trình build và kiểm thử, không phải thông tin xác thực dùng cho bản phát hành. Khi phát triển chức năng Firebase hoặc Google Sign-In trên máy cá nhân, lập trình viên cần cấu hình dự án Firebase của riêng mình và cung cấp Web Client ID hợp lệ.

Luồng Android CI hiện kiểm tra unit test JVM và quá trình tạo debug APK. Kiểm thử trên trình giả lập, ký bản phát hành, kiểm tra Play Integrity và xác thực trực tiếp với Firebase cần được thực hiện trong quy trình riêng.

## Kiểm thử chức năng nhắn tin thời gian thực

Các thay đổi liên quan đến WebSocket cần được kiểm tra từ nhiều góc độ. Backend cần xác minh JWT tại handshake, quyền đăng ký hội thoại, việc phát sự kiện sau commit, hành vi khi giao dịch rollback và việc ngừng gửi sự kiện khi thành viên mất quyền. Android cần kiểm tra kết nối theo vòng đời màn hình, kết nối lại, đăng ký lại hội thoại, xử lý sự kiện trùng lặp và đối chiếu lịch sử qua REST.

Bộ kiểm thử cần phân biệt rõ kiểm thử đơn vị với kiểm thử tích hợp. Kiểm thử đơn vị xác nhận logic của từng thành phần; kiểm thử tích hợp xác nhận cách các thành phần phối hợp qua cấu hình và giao tiếp thực tế. Kết quả CI chỉ xác nhận những tác vụ được workflow thực sự chạy.
