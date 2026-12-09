# Quy tắc quản lý Easter egg

**Trạng thái:** Đang áp dụng  
**Phạm vi:** Chuỗi nội dung Easter egg trong repository  
**Tách biệt phiên bản:** Không thuộc chuỗi phát hành sản phẩm

## Mục đích

Easter egg là một lớp nội dung ẩn mang tính khám phá. Nội dung này không đại diện cho chức năng sản phẩm, không phải ví dụ tích hợp và không được dùng làm căn cứ đánh giá mức độ hỗ trợ ngôn ngữ của ứng dụng.

Các tệp nguồn là những mảnh chú thích bất hoạt. Mỗi tệp mang một thông điệp ngắn bằng cú pháp chú thích của ngôn ngữ tương ứng. Không thêm câu lệnh thực thi, điểm vào chương trình, lời gọi thư viện hoặc phụ thuộc.

## Chuỗi phiên bản độc lập

Mã phiên bản có cấu trúc:

`easter.egg.<big>.<major>.<feature>.<small>`

Bản đầu tiên sử dụng `easter.egg.1.0.0.1`. Bốn thành phần số tuân theo ý nghĩa cấp thay đổi riêng:

- `big`: thay đổi lớn đối với cấu trúc hoặc định hướng của Easter egg.
- `major`: thay đổi lớn đối với bộ sưu tập hoặc cơ chế quản lý.
- `feature`: bổ sung một nhóm nội dung hoặc năng lực khám phá.
- `small`: bổ sung một mảnh chú thích, sửa lỗi tài liệu hoặc hiệu chỉnh nhỏ.

Khi tăng một thành phần, các thành phần phía sau được đặt lại về 0. Thành phần cuối có thể vượt quá 9. Phiên bản được tăng theo lịch sử Easter egg, không lấy số hoặc trạng thái từ phiên bản sản phẩm. Một bản cập nhật Easter egg không làm tăng phiên bản Backend, Android Native, Flutter hoặc GitHub Release chính.

Tên hồ sơ sử dụng dạng `EASTER_EGG_<big>_<major>_<feature>_<small>_ddmmyyyy.md`. Trường phiên bản bên trong hồ sơ phải ghi đầy đủ tiền tố `easter.egg.`. Mỗi hồ sơ được đăng ký trong manifest riêng `.github/documentation/easter-egg-integrity.json`.

## Quy tắc nội dung nguồn

1. Mỗi ngôn ngữ được đại diện bằng một tệp có phần mở rộng được GitHub Linguist nhận diện.
2. Nội dung tệp chỉ gồm chú thích; không có mã thực thi.
3. Thông điệp chuẩn là `Hello, this is Easter egg.`; cú pháp chú thích thay đổi theo ngôn ngữ.
4. Không đưa các tệp này vào source set, package, target build, runtime, migration, test discovery hoặc luồng triển khai của sản phẩm.
5. Không thêm mã truy cập mạng, thao tác tệp, tiến trình, thông tin xác thực hoặc phụ thuộc.
6. Tệp đã hợp nhất không được sửa hoặc xóa. Muốn bổ sung ngôn ngữ hoặc thay đổi thông điệp, tạo tệp mới và hồ sơ phiên bản kế tiếp.
7. Không dùng tên ngôn ngữ trong tệp để tuyên bố ứng dụng hỗ trợ ngôn ngữ đó.

## Thống kê GitHub Languages

GitHub Linguist nhận dạng ngôn ngữ dựa trên tên tệp, phần mở rộng, nội dung và các quy tắc phân loại. Phần trăm được tính theo số byte mã được phân loại, không phải số lượng tệp. Các tệp trong bộ sưu tập được đánh dấu `linguist-detectable=true` tại `.gitattributes` để yêu cầu Linguist tính các phần mở rộng này khi ngôn ngữ cho phép.

Thư mục nguồn được đặt sâu trong cây `scripts/` và không được đưa vào trang cấu trúc repository dành cho người dùng. Hồ sơ phiên bản có câu đố gợi ý vị trí; không công bố đường dẫn đầy đủ trong README gốc.

Thống kê trên GitHub được xử lý nền sau khi cập nhật nhánh mặc định. CI thành công không đồng nghĩa biểu đồ Languages đã làm mới ngay. Không cam kết tỷ lệ phần trăm cụ thể; kết quả tùy thuộc tổng dung lượng mã được phân loại của toàn repository và phiên bản Linguist đang chạy trên GitHub.

## Tính bất biến và kiểm chứng

Hồ sơ Easter egg đã hợp nhất là bất biến. Manifest riêng lưu Git blob SHA của hồ sơ và từng tệp nguồn. Validator `scripts/check-easter-egg.py` kiểm tra tên, phiên bản, ngày, cấu trúc hồ sơ, cú pháp chú thích, thông điệp và dấu vân tay. Manifest chỉ được bổ sung mục mới; không thay đổi hoặc xóa mục đã ghi nhận.

Documentation CI chạy validator này khi hồ sơ, nguồn Easter egg, manifest hoặc quy tắc liên quan thay đổi. Không dùng release workflow sản phẩm để phát hành Easter egg. Nếu cần đánh dấu một mốc Git, dùng tiền tố tag `easter.egg.` và giữ tách biệt với tag `vX.Y.Z.W` của sản phẩm.
