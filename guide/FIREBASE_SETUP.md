# Thiết lập Google Firebase cho Android và Backend

Ứng dụng Android dùng Firebase Authentication cùng Google Sign-In để nhận Firebase ID token. Android gửi token đến Backend; Firebase Admin SDK ở Backend xác minh token trước khi xử lý đăng nhập.

## Cấu hình repository

| Thành phần | Giá trị |
|---|---|
| Android application ID | com.app.chatapp |
| Firebase BoM | 34.14.1 |
| Google Services Gradle plugin | 4.4.4 |
| Web Client ID property | google.web_client_id |
| Backend service account path | FIREBASE_SERVICE_ACCOUNT_JSON |

Dependency Firebase đã được khai báo trong android/app/build.gradle.kts.

## Tạo project và đăng ký Android app

Trong [Firebase Console](https://console.firebase.google.com/), tạo hoặc chọn project phát triển. Thêm Android app với package name com.app.chatapp. Package phải khớp applicationId trong android/app/build.gradle.kts.

## Đăng ký SHA-1

Từ thư mục android/, chạy:

~~~bash
./gradlew signingReport
~~~

Thêm SHA-1 của debug variant vào Firebase Project settings > Android app > SHA certificate fingerprints. Khi phát hành, thêm SHA-1 của release keystore. Hai signing key thường có fingerprint khác nhau.

## Bật Google Sign-In và tải cấu hình

Trong Firebase Console, mở Authentication > Sign-in method, bật Google provider và chọn support email. Sau đó tải mới google-services.json và đặt tại android/app/google-services.json. Tên tệp phải chính xác. Tệp được Git ignore. Google Services Gradle plugin chỉ được áp dụng khi tệp này tồn tại.

## Cấu hình Web Client ID

Ứng dụng gọi requestIdToken(webClientId), do đó cần OAuth 2.0 Web application client ID, không phải Android client ID. Mở android/local.properties, giữ sdk.dir và thêm:

~~~properties
google.web_client_id=YOUR_WEB_APPLICATION_CLIENT_ID
~~~

Có thể truyền bằng -Pgoogle.web_client_id=... hoặc GOOGLE_WEB_CLIENT_ID. Build script ném GradleException khi thiếu giá trị này. Sau khi bật Google provider, tải lại google-services.json để có OAuth client information mới.

## Cấu hình Firebase Admin cho Backend

Trong Firebase Console, mở Project settings > Service accounts và tạo private key JSON. Lưu tệp ngoài repository trong thư mục được bảo vệ. Không nhầm service account JSON với google-services.json của Android; service account chứa private key và không được commit, gửi cho client hoặc ghi vào log.

Thêm đường dẫn tuyệt đối vào backend/.env:

~~~dotenv
FIREBASE_SERVICE_ACCOUNT_JSON=/absolute/path/to/firebase-service-account.json
~~~

Trên Windows có thể dùng C:/Users/your-user/.config/vdspace/firebase-service-account.json. scripts/start-dev.sh và scripts/start-dev.ps1 đọc biến từ backend/.env trước khi khởi chạy Backend. Khởi động lại Backend sau khi thay đổi.

FirebaseConfig đọc FIREBASE_SERVICE_ACCOUNT_JSON trước, sau đó mới tìm các đường dẫn fallback. Nếu không tìm thấy credentials, Backend có thể khởi động nhưng xác minh Firebase ID token sẽ không hoạt động.

## Luồng xác thực

1. Android khởi chạy Google Sign-In bằng Web Client ID.
2. Android dùng Google credential để đăng nhập Firebase Authentication.
3. Firebase trả Firebase ID token.
4. Ứng dụng gửi token đến POST /api/v1/auth/google.
5. Backend dùng Firebase Admin SDK xác minh token.

Luồng này được triển khai trong LoginFragment, RegisterFragment, FirebaseTokenVerifier và AuthController.

## Kiểm tra và xử lý lỗi

Xác minh package name, SHA-1 của signing key, Google provider, google-services.json, google.web_client_id và FIREBASE_SERVICE_ACCOUNT_JSON. Nếu build báo thiếu Web Client ID, kiểm tra local.properties hoặc biến môi trường. Nếu Firebase không có default app, kiểm tra google-services.json trong android/app/. Nếu Backend từ chối token, kiểm tra service account path, quyền đọc tệp và log FirebaseConfig.

Tài liệu chính thức: [Firebase Android setup](https://firebase.google.com/docs/android/setup), [Google Services plugin](https://firebase.google.com/docs/android/google-services-plugin-and-file), [Google Sign-In](https://firebase.google.com/docs/auth/android/google-signin), [Firebase Admin SDK](https://firebase.google.com/docs/admin/setup).