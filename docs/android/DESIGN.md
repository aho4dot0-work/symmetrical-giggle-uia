# Tài liệu kỹ thuật ứng dụng Android

**Nền tảng:** Android gốc  
**Ngôn ngữ mã nguồn:** Java  
**Minimum SDK:** 24  
**Compile SDK:** 36  
**Hệ thống giao diện:** Material Design 3  
**Cập nhật:** 2026-12-08

## Vai trò của ứng dụng

Android là ứng dụng di động kết nối với Backend để người dùng quản lý tài khoản, tìm kiếm bạn bè, tham gia hội thoại và trao đổi tin nhắn. Ứng dụng sử dụng REST cho các thao tác cần phản hồi trực tiếp và tải dữ liệu lịch sử. Kết nối WebSocket có xác thực được dùng để nhận sự kiện tin nhắn trong hội thoại đang mở.

Tài liệu này tập trung vào cách tổ chức và triển khai kỹ thuật của ứng dụng. Mô tả mục tiêu chức năng, hành trình sử dụng và quy tắc nghiệp vụ được duy trì trong [Tài liệu chức năng và nghiệp vụ](../business/README.md).

## Công nghệ và thành phần

| Phạm vi | Thành phần |
|---|---|
| Giao diện | Material Design 3, XML Layout, Fragment và View |
| Kiến trúc giao diện | MVVM và ViewModel |
| Dependency Injection | Dagger 2 |
| Trạng thái giao diện | LiveData và ViewModel |
| Giao tiếp HTTP | Retrofit 2 và OkHttp |
| Giao tiếp thời gian thực | OkHttp WebSocket |
| Tuần tự hóa dữ liệu | Gson |
| Điều hướng | Jetpack Navigation Component |
| Xác thực Google | Firebase Google Sign-In theo cấu hình môi trường |

Phiên bản thư viện và cấu hình build thực tế được xác định trong các tệp Gradle của thư mục `android/`. Khi tài liệu và cấu hình build khác nhau, cấu hình build cùng kết quả CI là căn cứ xác nhận phiên bản đang dùng.

## Tổ chức kiến trúc

Ứng dụng chia mã nguồn theo tính năng và trách nhiệm. Presentation quản lý Activity, Fragment, Adapter và trạng thái hiển thị. ViewModel tiếp nhận thao tác từ giao diện, điều phối yêu cầu và cung cấp dữ liệu quan sát được. Các lớp repository hoặc service đóng vai trò trung gian giữa ViewModel với nguồn dữ liệu mạng hoặc lưu trữ cục bộ.

Các nhóm package chính gồm xác thực, quan hệ xã hội, hội thoại, tin nhắn, thành phần nền tảng và thành phần dùng chung. Khi bổ sung tính năng, mã nguồn nên được đặt trong nhóm có cùng trách nhiệm để việc kiểm tra và bảo trì thuận lợi.

## Điều hướng và giao diện

Ứng dụng sử dụng Activity làm điểm chứa luồng giao diện cấp cao và Fragment cho các màn hình trong từng nhóm chức năng. Thành phần điều hướng quản lý việc chuyển màn hình và truyền tham số. XML Layout lưu cấu trúc giao diện; drawable, màu sắc, kiểu chữ, kích thước và theme được tổ chức trong thư mục tài nguyên Android.

Các thành phần giao diện dùng lại cần có mục đích rõ ràng và tuân theo Material Design 3. Trạng thái tải dữ liệu, nội dung rỗng, lỗi và thao tác thành công cần được thể hiện nhất quán để người dùng hiểu tình trạng hiện tại.

## Kết nối Backend

Retrofit và OkHttp thực hiện các yêu cầu REST. Địa chỉ API được cấu hình theo môi trường qua biến `CHATAPP_API_BASE_URL` (ưu tiên cao nhất), sau đó mới đến Gradle properties. Mặc định Debug dùng `http://10.0.2.2:8081/` trên Android Emulator. Thiết bị thật có thể dùng HTTPS endpoint do ngrok cấp; hostname không được hard-code trong mã nguồn hoặc Network Security Config.

Các yêu cầu cần mang access token theo cơ chế xác thực mà Backend cung cấp. Việc làm mới token và xử lý phiên hết hạn cần được tập trung để các màn hình dùng chung một quy trình xác thực.

Miền Quan hệ xã hội sử dụng `SocialService` cho REST API và `SocialRepository` làm hợp đồng dữ liệu của ứng dụng. Màn hình hồ sơ tải trạng thái kết bạn, chặn theo hai hướng và tắt tiếng theo tài khoản đang xác thực. Người dùng có thể chặn hoặc gỡ chặn, tắt tiếng theo khoảng thời gian lựa chọn hoặc bỏ tắt tiếng. Trạng thái được tải lại từ API sau thao tác để giao diện phản ánh kết quả đã lưu ở Backend.

## Nhận tin nhắn thời gian thực

Ứng dụng sử dụng OkHttp WebSocket để kết nối đến endpoint `/ws/conversations`. Access token được gửi trong tiêu đề Authorization của yêu cầu nâng cấp kết nối. Khi mở hội thoại, ứng dụng gửi lệnh đăng ký với mã hội thoại; Backend kiểm tra quyền thành viên dựa trên Principal đã xác thực.

Sự kiện nhận được có phiên bản cấu trúc và mã hội thoại. Ứng dụng kiểm tra những trường này trước khi cập nhật trạng thái hiển thị. Khi kết nối gián đoạn, client thử kết nối lại với khoảng chờ tăng dần. Sau khi kết nối thành công, ứng dụng đăng ký lại hội thoại và đối chiếu dữ liệu qua REST. Nếu danh sách hiện tại có tin nhắn đã lưu, Android chọn cursor mới nhất theo thứ tự `createdAt` rồi `id`, sau đó gửi `after` dạng ISO-8601 cùng `afterId` là định danh của tin nhắn đó. Backend trả về các tin nhắn có timestamp lớn hơn, hoặc có cùng timestamp nhưng ID lớn hơn, theo thứ tự tăng dần. Tin nhắn optimistic chưa có ID máy chủ không được dùng làm cursor. Khi chưa có cursor hợp lệ hoặc yêu cầu đồng bộ tăng dần thất bại, Android tải lại trang lịch sử mới nhất qua REST. Các callback chỉ được áp dụng khi hội thoại vẫn là hội thoại đang hoạt động.

Kết nối cần tuân theo vòng đời màn hình và phiên đăng nhập. Khi người dùng rời khỏi hội thoại hoặc phiên xác thực thay đổi, thành phần quản lý kết nối cần hủy đăng ký và giải phóng tài nguyên tương ứng. Các kiểm thử cần xác nhận hành vi kết nối lại, sự kiện trùng lặp và phục hồi dữ liệu khi thiết bị ngoại tuyến.

## Build và kiểm thử

Mở thư mục `android/` bằng Android Studio để đồng bộ Gradle, cấu hình thiết bị và chạy ứng dụng. Bộ kiểm thử JVM nằm trong `app/src/test/`; kiểm thử instrumentation nằm trong `app/src/androidTest/`.

Chạy unit test và tạo debug APK bằng Gradle wrapper:

```bash
./gradlew testDebugUnitTest assembleDebug
```

Chạy kiểm thử instrumentation trên thiết bị hoặc trình giả lập đã kết nối:

```bash
./gradlew connectedAndroidTest
```

GitHub Actions kiểm tra unit test JVM và tạo debug APK theo workflow hiện hành. Kết quả CI được ghi trong Hồ sơ diễn tiến, kèm revision và workflow run tương ứng; tham khảo [Danh mục hồ sơ cập nhật](../records/updates/README.md) khi cần đối chiếu trạng thái theo thời điểm.

## Cấu hình môi trường

Các thông tin như API base URL, Google Web Client ID và khóa dịch vụ bên ngoài được cấu hình theo từng môi trường phát triển. Tệp `local.properties` và thông tin xác thực của dự án Firebase thuộc cấu hình cục bộ. Giá trị thay thế do CI cung cấp chỉ phục vụ build và kiểm thử, không được dùng làm thông tin xác thực cho bản phát hành.

## Hướng dẫn thao tác

Các bước cài Android Studio, cấu hình Firebase, chạy Emulator, kết nối Backend localhost và xuất APK nằm trong [Hướng dẫn Android](../../guide/ANDROID_SETUP.md) và [Danh mục guide](../../guide/README.md).

## Tài liệu liên quan

[Tài liệu chức năng và nghiệp vụ](../business/README.md) mô tả hành vi ứng dụng từ góc nhìn người dùng. [API](../api/README.md) mô tả hợp đồng giao tiếp với Backend. [Hướng dẫn kiểm thử](../development/TESTING.md) trình bày các lệnh kiểm thử cho cả hai nền tảng.
