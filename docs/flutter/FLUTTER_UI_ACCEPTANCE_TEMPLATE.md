# Mẫu nghiệm thu giao diện Flutter

Sao chép mẫu này thành một hồ sơ trong `docs/records/checklists/` cho từng màn hình hoặc thay đổi giao diện thuộc phạm vi nghiệm thu. Giữ nguyên liên kết ảnh và metadata sau khi hồ sơ được hợp nhất.

## Thông tin phạm vi

- **Feature:**
- **Màn hình:**
- **Pull Request:**
- **Commit SHA được nghiệm thu:**
- **Thời điểm chụp:** hh:mm:ss dd:mm:yyyy (UTC+07:00)
- **Trạng thái giao diện:** <initial | loading | empty | populated | error | interaction>

## Môi trường mobile

- **Target:** <Android device | Android Emulator | iOS device | iOS Simulator>
- **Hệ điều hành và phiên bản:**
- **Thiết bị hoặc emulator:**
- **Kích thước viewport:**
- **DPI / device pixel ratio:**
- **Build variant:**

## Môi trường desktop

- **Target:** <Flutter Web | Windows | macOS | Linux>
- **Trình duyệt hoặc desktop runner:**
- **Hệ điều hành và phiên bản:**
- **Kích thước cửa sổ / viewport:**
- **DPI / device pixel ratio:**
- **Build variant:**

## Ảnh nghiệm thu

Lưu ảnh trong thư mục revision tương ứng:

```text
docs/records/checklists/evidence/flutter/<feature>/<screen>/<commit-sha>/
  mobile.png
  desktop.png
```

- **Ảnh mobile:** `evidence/flutter/<feature>/<screen>/<commit-sha>/mobile.png`
- **Ảnh desktop:** `evidence/flutter/<feature>/<screen>/<commit-sha>/desktop.png`

Khi sao chép mẫu vào hồ sơ nghiệm thu thực tế, thay các đường dẫn trên bằng liên kết Markdown đến ảnh đã được commit.

Nếu trạng thái khác là tiêu chí nghiệm thu, thêm một cặp ảnh mobile/desktop cho trạng thái đó và ghi rõ trạng thái trong tên tệp, ví dụ `mobile-loading.png` và `desktop-loading.png`.

## Danh sách kiểm tra

- [ ] Ứng dụng chạy thực tế trên mobile device hoặc emulator.
- [ ] Ứng dụng chạy thực tế trên desktop target đã chọn.
- [ ] Đã chụp ảnh mobile và desktop từ runtime của cùng commit SHA.
- [ ] Ảnh hiển thị toàn bộ vùng giao diện thuộc phạm vi nghiệm thu.
- [ ] Đã kiểm tra responsive layout, overflow, safe area, scroll và khả năng đọc nội dung trên cả hai kích thước.
- [ ] Đã chụp các trạng thái loading, empty, populated, error hoặc interaction khi chúng thuộc tiêu chí nghiệm thu.
- [ ] Ảnh được lưu trong Git và liên kết trực tiếp từ hồ sơ này.
- [ ] Ảnh chỉ sử dụng dữ liệu kiểm thử và không hiển thị thông tin xác thực.
- [ ] Unit test, widget test và integration test phù hợp đã đạt.
- [ ] Kết quả Flutter CI và workflow liên quan đã được kiểm tra.

## Kết quả

- **Trạng thái:** <completed | blocked>
- **Kiểm thử đã chạy:**
- **Workflow run:**
- **Vấn đề còn tồn tại:**
- **Bước tiếp theo:**
