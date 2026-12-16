# Mẫu nghiệm thu giao diện Flutter

Sao chép mẫu này thành một hồ sơ trong docs/records/checklists/ cho từng màn hình hoặc thay đổi giao diện thuộc phạm vi nghiệm thu. Giữ nguyên liên kết ảnh và metadata sau khi hồ sơ được hợp nhất.

## Thông tin phạm vi

- **Feature:**
- **Màn hình:**
- **Pull Request:**
- **Hồ sơ update cha:** liên kết đến hồ sơ tương ứng trong [Danh mục cập nhật](../records/updates/README.md).
- **Phiên bản checklist:** kế thừa phiên bản của update cha; không tạo chuỗi phiên bản độc lập.
- **Commit SHA được nghiệm thu:**
- **Thời điểm chụp:** hh:mm:ss dd:mm:yyyy (UTC+07:00)
- **Trạng thái giao diện:** <initial | loading | empty | populated | error | permission-denied | offline | interaction>
- **Bản định hướng thiết kế:** liên kết hồ sơ khảo sát hoặc mô tả năm dòng trong PR

## Khảo sát và định hướng

- **Nhu cầu người dùng:**
- **Hành động chính:**
- **Quy tắc nghiệp vụ và permission liên quan:**
- **Sản phẩm tham khảo và điều học được:**
- **Điểm khác biệt mobile/desktop:**
- **Dấu hiệu giao diện rập khuôn đã rà soát:**

## Môi trường mobile

- **Target:** <Android device | Android Emulator | iOS device | iOS Simulator>
- **Hệ điều hành và phiên bản:**
- **Thiết bị hoặc emulator:**
- **Kích thước viewport:**
- **DPI / device pixel ratio:**
- **Build variant:**

## Môi trường desktop

- **Target:** Flutter Web
- **Trình duyệt và phiên bản:**
- **Hệ điều hành và phiên bản:**
- **Kích thước cửa sổ / viewport:**
- **DPI / device pixel ratio:**
- **Build variant:**

## Ảnh nghiệm thu

Lưu ảnh trong thư mục revision tương ứng:

    docs/records/checklists/evidence/flutter/<feature>/<screen>/<commit-sha>/
      mobile.png
      desktop.png

- **Ảnh mobile:** evidence/flutter/<feature>/<screen>/<commit-sha>/mobile.png
- **Ảnh desktop:** evidence/flutter/<feature>/<screen>/<commit-sha>/desktop.png

Khi sao chép mẫu vào hồ sơ nghiệm thu thực tế, thay các đường dẫn trên bằng liên kết Markdown đến ảnh đã được commit.

Nếu trạng thái khác là tiêu chí nghiệm thu, thêm một cặp ảnh mobile/desktop cho trạng thái đó và ghi rõ trạng thái trong tên tệp, ví dụ mobile-loading.png và desktop-loading.png.

## Danh sách kiểm tra thiết kế

- [ ] Đã khảo sát nhu cầu, hành trình, quy tắc nghiệp vụ và API liên quan.
- [ ] Đã xác định bản định hướng sản phẩm, tính cách, thế giới thị giác, khoảnh khắc trọng tâm và dấu hiệu nhận diện.
- [ ] Đã rà soát spacing, color, icons, copy, typography, layout, details, visuals và motion theo đúng thứ tự.
- [ ] Không còn gradient hue, glow, blob, emoji icon, badge trang trí hoặc animation không có ý nghĩa.
- [ ] Nội dung, số liệu và trạng thái minh họa được phân biệt với dữ liệu Backend.
- [ ] Màu sắc, tương phản, vùng chạm, text scaling, keyboard focus và semantics đã được kiểm tra.
- [ ] Bố cục mobile và desktop được thiết kế theo tác vụ, không chỉ phóng to hoặc thu nhỏ.

- [ ] Điều khiển có hành vi thực tế hoặc giải thích trạng thái không khả dụng; dữ liệu xem trước được nhận diện trên mọi trang thuộc phạm vi.
- [ ] Đã đối chiếu ảnh trước và sau khi thay đổi màn hình hiện có; đã ghi các vấn đề thị giác theo vị trí và tác động.

## Danh sách kiểm tra runtime và mã nguồn

- [ ] Ứng dụng chạy thực tế trên mobile device hoặc emulator.
- [ ] Ứng dụng chạy thực tế trên Flutter Web desktop target.
- [ ] Đã chụp ảnh mobile và desktop từ runtime của cùng commit SHA.
- [ ] Ảnh hiển thị toàn bộ vùng giao diện thuộc phạm vi nghiệm thu.
- [ ] Đã kiểm tra responsive layout, overflow, safe area, scroll, bàn phím và khả năng đọc nội dung trên cả hai kích thước.
- [ ] Đã chụp các trạng thái loading, empty, populated, error, permission-denied, offline hoặc interaction khi chúng thuộc tiêu chí nghiệm thu.
- [ ] Ảnh được lưu trong Git và liên kết trực tiếp từ hồ sơ này.
- [ ] Ảnh chỉ sử dụng dữ liệu kiểm thử và không hiển thị thông tin xác thực.
- [ ] dart format không phát hiện file cần định dạng.
- [ ] flutter analyze không có lỗi hoặc warning.
- [ ] Unit test, widget test và integration test phù hợp đã đạt.
- [ ] Flutter Web release build và workflow liên quan đã đạt.
- [ ] Đã đối chiếu [nguyên tắc chất lượng mã nguồn Flutter](FLUTTER_CODE_QUALITY.md).
- [ ] Đã kiểm tra kết quả bất đồng bộ đến sai thứ tự, chuyển tài nguyên và dispose khi chức năng có yêu cầu bất đồng bộ.

## Kết quả

- **Trạng thái:** <completed | blocked>
- **Kiểm thử đã chạy:**
- **Workflow run:**
- **Vấn đề còn tồn tại:**
- **Bước tiếp theo:**
