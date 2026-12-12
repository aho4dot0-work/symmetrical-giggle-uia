# Quan hệ hồ sơ cập nhật và tài liệu thành phần

Tài liệu này quy định quan hệ bắt buộc giữa hồ sơ cập nhật (updates) và những hồ sơ hoặc bằng chứng được tạo trong cùng một đợt công việc. Mục tiêu là giữ một điểm truy vết trung tâm cho phạm vi, phiên bản, thay đổi, kết quả và bằng chứng của từng đợt.

## Hồ sơ cập nhật là bản ghi gốc của mỗi đợt

Mỗi đợt triển khai, sửa lỗi, cải tiến, bảo trì hoặc chuẩn hóa có trạng thái, phạm vi hay kết quả cần theo dõi phải có một hồ sơ loại update trong docs/records/updates/. Hồ sơ này là bản ghi gốc của đợt công việc, có trách nhiệm ghi nhận mục tiêu, lý do, phạm vi, revision nguồn, các thay đổi, kết quả, CI, giới hạn và bước tiếp theo.

Không dùng checklist, báo cáo, ghi chú, kế hoạch hoặc ảnh nghiệm thu làm bản ghi thay thế cho update. Nếu một đợt công việc chỉ cần checklist để lưu kết quả kiểm tra, vẫn phải tạo hồ sơ update ngắn gọn để làm điểm truy vết trung tâm và liên kết checklist đó.

Một đợt công việc có thể có nhiều checklist, báo cáo, ghi chú hoặc hồ sơ thành phần. Các hồ sơ này là con của cùng một hồ sơ cập nhật, không phải các đợt cập nhật độc lập. Nếu phạm vi thực sự gồm nhiều đợt công việc độc lập, mỗi đợt phải có hồ sơ update riêng và nêu rõ ranh giới phạm vi.

## Kế thừa phiên bản từ hồ sơ cập nhật

Phiên bản được cấp tại hồ sơ update theo chuỗi cập nhật và quy tắc phiên bản của repository. Mọi hồ sơ thành phần được tạo cho cùng đợt phải dùng chính xác phiên bản của hồ sơ update cha. Checklist, report, plan, note, error và release không được tự tăng hoặc tạo chuỗi phiên bản riêng.

Nhiều hồ sơ thành phần có thể dùng chung một phiên bản. Phần ngày trong tên file phản ánh thời điểm ghi nhận thực tế; phần document-name phải đủ khác biệt để mỗi file có đường dẫn duy nhất. Ví dụ, một đợt cập nhật 1.0.4.1 có thể có nhiều checklist 1.0.4.1_ddmmyyyy_distinct-name.md. Các lần kiểm tra tiếp theo trong cùng đợt vẫn dùng phiên bản cha đó, không tăng small-update chỉ vì có thêm một checklist.

Chỉ một đợt cập nhật mới mới được cấp phiên bản mới. Trước khi cấp, phải đọc main, xác định hồ sơ update mới nhất trong chuỗi phạm vi liên quan và đối chiếu lịch sử Git. Không lấy số phiên bản từ checklist gần nhất, tên nhánh, số PR, số commit hoặc trạng thái cục bộ.

## Liên kết hai chiều bắt buộc

Mỗi hồ sơ thành phần phải có mục “Hồ sơ cập nhật cha” với đúng một liên kết trực tiếp đến hồ sơ update quản lý nó. Phiên bản trong tên file và trường Phiên bản của hồ sơ thành phần phải trùng với phiên bản của hồ sơ cha.

Hồ sơ update phải có mục “Hồ sơ thành phần”, liệt kê các checklist, báo cáo, kế hoạch, ghi chú, lỗi hoặc release thuộc đợt. Mỗi mục liên kết trực tiếp đến file tương ứng. Quan hệ phải được kiểm tra theo cả hai chiều: hồ sơ con dẫn về cha và hồ sơ cha dẫn đến con.

Nếu không có hồ sơ thành phần, ghi rõ “Không có”; không tạo checklist rỗng chỉ để đáp ứng cấu trúc. Tài liệu nền tảng như kiến trúc, hướng dẫn, API hoặc quy chuẩn không phải hồ sơ thành phần có phiên bản, nhưng phải được liệt kê trong “Tài liệu nền tảng liên quan” của update khi được thêm, sửa hoặc dùng làm căn cứ.

## Quy trình tạo và cập nhật

1. Đọc main, kiểm tra lịch sử Git, danh mục updates và quy tắc phiên bản hiện hành.
2. Xác định một phạm vi cập nhật có ranh giới rõ ràng và tạo hoặc chuẩn bị đúng một hồ sơ update làm bản ghi gốc.
3. Ghi mọi checklist, báo cáo hoặc tài liệu thành phần với cùng phiên bản cha; thêm liên kết cha trong từng hồ sơ.
4. Cập nhật danh mục loại hồ sơ, danh mục updates và danh mục tài liệu nền tảng bị ảnh hưởng.
5. Trong hồ sơ update, liệt kê đầy đủ các hồ sơ thành phần và các tài liệu nền tảng được thay đổi.
6. Đăng ký Git blob SHA của từng hồ sơ diễn tiến trong record-integrity.json; giữ nguyên mọi mục đã tồn tại trên main.
7. Chạy validator và CI trên đúng revision của PR. Không ghi kết quả kiểm tra từ một revision vào hồ sơ như thể nó được chạy trên revision khác.
8. Sau khi PR thay đổi head, kiểm tra lại liên kết, manifest và CI trên head mới nhất trước khi đề nghị review hoặc merge.

Các hồ sơ thành phần và hồ sơ update thuộc cùng đợt phải được đưa vào cùng nhánh và cùng Pull Request. Không tạo PR chỉ chứa checklist trong khi thiếu hồ sơ update cha. Không để hồ sơ cập nhật nằm ở PR khác khiến liên kết cha-con chỉ tồn tại sau khi hợp nhất theo một thứ tự không xác định.

## Nhiều lần kiểm tra trong cùng một đợt

Mỗi lần chạy kiểm thử hoặc rà soát có thể tạo một checklist mới nếu cần giữ snapshot độc lập. Checklist mới kế thừa phiên bản của update cha, giữ thời điểm và revision được kiểm tra, đồng thời liên kết đến checklist trước khi cần thể hiện diễn tiến. Hồ sơ update cha là nơi tổng hợp tình trạng mới nhất và liên kết đến toàn bộ snapshot.

Không sửa checklist đã hợp nhất vào main. Nếu phát hiện sai lệch, tạo checklist hoặc hồ sơ update mới cùng quy tắc kế thừa phiên bản cho đợt đang tiếp diễn; nếu cần mở một đợt sửa sai độc lập, tạo update mới với phiên bản tiếp theo và liên kết đến hồ sơ trước.

## Chuẩn hóa lịch sử đã tồn tại

Hồ sơ đã hợp nhất vào main là bất biến. Không đổi tên, sửa phiên bản, sửa nội dung hoặc tính lại manifest để ép lịch sử cũ khớp quy tắc mới. Hồ sơ lịch sử không có liên kết cha được xem là hồ sơ trước thời điểm áp dụng quy tắc này; khi cần giải thích, tạo một hồ sơ update chuẩn hóa mới, nêu rõ commit, PR, thời điểm và quan hệ lịch sử đã xác minh.

Với hồ sơ chỉ tồn tại trên nhánh chưa hợp nhất, có thể chuẩn hóa tên, phiên bản và liên kết tại tip của nhánh bằng commit mới. Không reset, rebase, force-push hoặc xóa commit cũ để viết lại lịch sử. Commit chuẩn hóa phải giữ commit trước làm ancestor, giữ nguyên ảnh và artifact bằng chứng, ghi rõ ánh xạ tên cũ sang tên mới và đăng ký blob SHA mới trong manifest. Git history tiếp tục là căn cứ để truy vết các đường dẫn và nội dung trước chuẩn hóa.

Không tạo bản ghi lịch sử giả để lấp khoảng trống. Khi không đủ bằng chứng để xác định một hồ sơ con thuộc đợt nào, ghi rõ chưa xác định và để người quản lý repository quyết định; không tự gán phiên bản hoặc quan hệ không có căn cứ.

## Kiểm soát tự động

scripts/check-documentation.py kiểm tra hồ sơ thành phần mới được thêm trong Pull Request: có đúng một liên kết cha, hồ sơ cha tồn tại trong updates, phiên bản khớp, và hồ sơ cha liệt kê ngược hồ sơ thành phần. Hồ sơ đã có trên main được giữ theo chính sách bất biến và không bị buộc sửa hồi tố.

Mọi sai lệch do quy trình gây ra cần được xử lý ở cả ba lớp: chuẩn nguyên tắc, mẫu hồ sơ và validator CI. Chỉ sửa một checklist riêng lẻ không được xem là đã khắc phục quy trình.
