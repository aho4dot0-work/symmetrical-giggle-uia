# Danh sách kiểm tra chất lượng tài liệu

Danh sách này được dùng khi tạo mới, biên tập hoặc bảo trì tài liệu. Với một đợt rà soát có thời điểm, hãy sao chép các mục phù hợp vào hồ sơ checklist trong [Hồ sơ diễn tiến](../../docs/records/checklists/README.md), ghi kết quả, revision, người thực hiện và bằng chứng. Giữ nguyên các mục chưa áp dụng và ghi rõ lý do.

## Mục đích và phân loại

- [ ] Xác định người đọc, mục đích và phạm vi của tài liệu.
- [ ] Kiểm tra tài liệu hiện có để tránh tạo nội dung trùng lặp.
- [ ] Phân loại đúng tài liệu kỹ thuật, tài liệu chức năng và nghiệp vụ, tài liệu nền tảng hoặc Hồ sơ diễn tiến.
- [ ] Xác định nguồn căn cứ: mã nguồn, cấu hình, migration, kiểm thử, quyết định đã duyệt hoặc quy trình nghiệp vụ.
- [ ] Tách chủ đề độc lập thành tài liệu tương ứng và liên kết giữa các trang có liên quan.

## Ngôn ngữ và biên soạn

- [ ] Nội dung diễn giải Markdown được viết bằng tiếng Việt.
- [ ] Tên file, thư mục và định danh kỹ thuật được giữ bằng tiếng Anh theo quy ước.
- [ ] Tài liệu nền tảng dùng `SNAKE_UPPER_CASE.md`; `README.md`, `RECORD_TEMPLATE.md` và Hồ sơ diễn tiến tuân theo quy tắc tên tương ứng.
- [ ] Tiêu đề cấp một phản ánh đúng tên và nội dung tài liệu.
- [ ] Văn xuôi giải thích đầy đủ chủ thể, hành động, điều kiện và kết quả.
- [ ] Mỗi đoạn phát triển một ý; các câu cùng mạch giải thích được đặt trong cùng đoạn.
- [ ] Danh sách chỉ dùng cho các mục độc lập, trình tự thao tác hoặc nội dung cần tra cứu.
- [ ] Thuật ngữ được dùng nhất quán và giải thích khi cần.
- [ ] Cách diễn đạt gần gũi, rõ ràng; hạn chế khẩu ngữ, phủ định và từ rút gọn ý.

## Cấu trúc và phạm vi

- [ ] Tài liệu có phần mở đầu nêu mục đích và phạm vi.
- [ ] Các tiêu đề được sắp xếp theo trình tự hợp lý và có cấp bậc nhất quán.
- [ ] Nội dung tập trung vào một chủ đề và một góc nhìn chính.
- [ ] Bảng, hình, ví dụ và khối mã có mục đích rõ ràng.
- [ ] Nội dung kỹ thuật và nội dung nghiệp vụ được phân tách, có liên kết khi cần.
- [ ] Tài liệu nền tảng chỉ mô tả quy tắc hoặc trạng thái có giá trị ổn định.
- [ ] Nội dung theo thời điểm được ghi thành Hồ sơ diễn tiến đúng loại.

## Độ chính xác và hướng dẫn cài đặt

- [ ] Các khẳng định về hành vi được đối chiếu với mã nguồn và kiểm thử.
- [ ] Phiên bản công cụ, hệ điều hành, SDK, runtime và dependency khớp cấu hình hiện hành.
- [ ] Lệnh cài đặt, build, chạy, kiểm thử và dừng dịch vụ khớp với script hoặc cấu hình thực tế.
- [ ] Biến môi trường, tệp cấu hình, cổng và địa chỉ dịch vụ khớp tệp mẫu và cấu hình triển khai.
- [ ] Có mô tả điều kiện chuẩn bị, bước thực hiện và kết quả mong đợi.
- [ ] Cảnh báo thao tác có thể xóa dữ liệu, thay đổi môi trường hoặc ảnh hưởng dịch vụ được nêu rõ.
- [ ] Bí mật, token, mật khẩu và dữ liệu riêng tư không xuất hiện trong ví dụ.
- [ ] Giới hạn, điều kiện phụ thuộc và phần chưa được kiểm chứng được ghi rõ.

## Liên kết và tham chiếu

- [ ] Mỗi lần nhắc đến tài liệu cụ thể có hyperlink trực tiếp.
- [ ] Đường dẫn tương đối được tính từ đúng vị trí file.
- [ ] Tất cả đích liên kết nội bộ tồn tại.
- [ ] Trang danh mục và liên kết ngược đã được cập nhật khi thêm, đổi tên hoặc di chuyển file.
- [ ] Liên kết ngoài trỏ đến nguồn phù hợp và còn truy cập được.

## Kiểm chứng và công bố

- [ ] Kiểm tra chính tả, cấu trúc Markdown, tiêu đề, bảng và khối mã.
- [ ] Chạy kiểm tra liên kết và các kiểm tra tài liệu có trong repository.
- [ ] Chạy lệnh hướng dẫn trong môi trường phù hợp khi tài liệu mô tả cài đặt hoặc vận hành.
- [ ] Chạy build, test hoặc CI tương ứng khi thay đổi tài liệu đi cùng mã nguồn.
- [ ] Ghi revision và workflow run chính xác; phân biệt kết quả thành công với tác vụ đang chạy hoặc bị hủy.
- [ ] Cập nhật trang danh mục và tài liệu tổng hợp liên quan.
- [ ] Tạo hồ sơ diễn tiến theo [mẫu hồ sơ](../../docs/records/RECORD_TEMPLATE.md) khi công việc cần lưu tiến độ hoặc bằng chứng.
- [ ] Chỉ ghi hoàn thành cho phạm vi đã đạt đủ tiêu chí và có bằng chứng.

- [ ] Hồ sơ đã hợp nhất được giữ nguyên nội dung, tên file, phiên bản, thời điểm, trạng thái và bằng chứng.
- [ ] Đính chính hoặc diễn biến mới được ghi thành hồ sơ mới và liên kết đến hồ sơ trước đó.
- [ ] Đường dẫn tài liệu nền tảng đã đổi tên được giữ bằng trang tương thích; hồ sơ lịch sử không bị sửa liên kết.
- [ ] Manifest tính toàn vẹn chỉ bổ sung dấu vân tay cho hồ sơ mới, không thay đổi hoặc xóa mục đã có.
- [ ] Tag và GitHub Release đã công bố được giữ nguyên; bản phát hành sửa sai sử dụng phiên bản kế tiếp.

## Quan hệ update và hồ sơ thành phần

- [ ] Mỗi đợt công việc có đúng một hồ sơ update làm bản ghi gốc; không dùng checklist hoặc report thay cho update.
- [ ] Mọi checklist, plan, note, error, report và release mới đều liên kết trực tiếp đến update cha.
- [ ] Phiên bản trong tên file và nội dung của hồ sơ thành phần khớp chính xác phiên bản update cha; không có chuỗi checklist độc lập.
- [ ] Hồ sơ update liệt kê ngược toàn bộ hồ sơ thành phần; liên kết cha-con hoạt động theo cả hai chiều.
- [ ] Update và tất cả hồ sơ thành phần được đưa vào cùng nhánh và Pull Request.
- [ ] Mọi tài liệu nền tảng bị thay đổi được cập nhật cùng đợt và liên kết trong update.
- [ ] Revision, CI run, artifact và kết quả được gắn với đúng source SHA; không sao chép kết quả từ revision khác.
- [ ] Manifest ghi blob SHA mới, giữ nguyên toàn bộ mục lịch sử đã có.
- [ ] Nếu chuẩn hóa nhánh chưa hợp nhất, commit mới giữ nguyên ancestor; không reset, rebase hoặc force-push.

## Ghi nhận kết quả

Khi dùng danh sách này trong một đợt rà soát, ghi trạng thái từng mục là đạt, chưa đạt, không áp dụng hoặc chưa kiểm chứng. Với mục chưa đạt, nêu file và vị trí liên quan, nguyên nhân, hướng xử lý và hồ sơ theo dõi. Với mục chưa kiểm chứng, ghi môi trường hoặc điều kiện còn thiếu.
