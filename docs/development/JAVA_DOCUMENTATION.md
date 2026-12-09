# Tiêu chuẩn JavaDoc

**Trạng thái:** Yêu cầu áp dụng cho mã nguồn Java sản phẩm  
**Ngôn ngữ mô tả trong mã nguồn:** Tiếng Anh  
**Phạm vi:** Backend và Android

## Phạm vi áp dụng

JavaDoc được viết bằng tiếng Anh và cần được bổ sung cho mọi kiểu Java, trường dữ liệu, constructor và phương thức được khai báo trong `backend/src/main/java/` và `android/app/src/main/java/`. Quy định áp dụng cho thành phần public, protected, package-private và private. Thành phần record và hằng enum cũng cần được giải thích.

Các thành viên do Lombok sinh ra trong quá trình biên dịch không phải khai báo trực tiếp trong mã nguồn nên không cần tạo JavaDoc riêng. Với mã kiểm thử, cần mô tả fixture, helper và hợp đồng kiểm thử khi mục đích sử dụng chưa thể hiện rõ qua tên gọi.

## Nội dung cần mô tả

JavaDoc ở cấp kiểu cần giải thích trách nhiệm, điều kiện bất biến, vai trò kiến trúc và những ràng buộc về vòng đời. JavaDoc của trường dữ liệu cần làm rõ ý nghĩa, đơn vị hoặc định dạng, khả năng nhận giá trị null, khả năng thay đổi và quyền sở hữu dữ liệu khi những yếu tố này ảnh hưởng đến cách sử dụng.

Constructor cần giải thích cách khởi tạo và ý nghĩa của từng dependency. Phương thức cần mô tả hành vi, tác động phụ, điều kiện đầu vào, kết quả, ý nghĩa tham số và những ngoại lệ mà bên gọi cần xử lý. Với kiểu generic, mô tả tham số kiểu bằng `@param <T>`. Hằng enum cần giải thích ý nghĩa nghiệp vụ và ảnh hưởng đến dữ liệu lưu trữ hoặc giao tiếp nếu có.

Các thẻ `@param`, `@return`, `@throws`, `@see` và `@since` được dùng khi bổ sung thông tin hữu ích. Nội dung nên giải thích điều mà người gọi hoặc người bảo trì cần biết, thay vì lặp lại nguyên tên phương thức hoặc kiểu dữ liệu.

## Chất lượng nội dung

Mô tả cần làm rõ lý do khai báo tồn tại và cách sử dụng an toàn. Với dữ liệu có đơn vị, định dạng hoặc khả năng rỗng, cần nêu rõ để người đọc hiểu chính xác. Với trạng thái có thể thay đổi, callback hoặc tài nguyên gắn với vòng đời, cần giải thích giả định về luồng thực thi và thời điểm sử dụng.

JavaDoc cần được cập nhật cùng thay đổi hành vi. Những câu chung chung như “Đây là một lớp” hoặc “Lấy tên” chưa đủ để giải thích trách nhiệm. Nội dung sao chép chữ ký phương thức mà không bổ sung ý nghĩa cũng chưa đạt yêu cầu.

## Ví dụ

```java
/**
 * Loads a page of messages visible to an active conversation participant.
 *
 * <p>Results follow the stable ordering of the conversation history.
 * This method reads persisted data and does not create a real-time event subscription.
 *
 * @param conversationId identifier of the conversation to query
 * @param page zero-based page index
 * @param size maximum number of messages in the page
 * @return message page with pagination metadata
 * @throws IllegalArgumentException when the page index or page size is invalid
 */
```

## Điều kiện đánh giá hoàn thành

Mỗi kiểu Java sản phẩm cần có mô tả ở cấp kiểu. Mỗi trường dữ liệu, constructor, phương thức, thành phần record và hằng enum cần được giải thích theo trách nhiệm của nó. Nội dung cần chính xác, có ích và đồng bộ với hành vi hiện tại.

Trước khi báo cáo tỷ lệ hoàn thành, cần dùng công cụ phân tích cú pháp hoặc bộ kiểm tra tài liệu để lập danh sách khai báo ở cấp mã nguồn. Số lượng comment hoặc số phương thức public chưa phản ánh đầy đủ mức độ bao phủ, vì còn có trường private và package-private.

## Hiện trạng

JavaDoc toàn diện cho Backend và Android vẫn là hạng mục đang thực hiện. Việc hoàn thành cần được đo theo từng module và từng loại khai báo, sau đó rà soát chất lượng thủ công đối với các quy tắc nghiệp vụ quan trọng. Sau thay đổi tài liệu, cần chạy build và kiểm thử phù hợp cho cả hai nền tảng; bước nào chưa chạy cần được ghi rõ là chưa kiểm chứng.
