# <Tiêu đề hồ sơ>

**Phiên bản:** <big-update>.<major-update>.<feature-module-update>.<small-update>  
**Thời điểm cập nhật:** hh:mm:ss dd:mm:yyyy (UTC+07:00)  
**Loại hồ sơ:** <plan | checklist | note | update | error | report | release>  
**Trạng thái:** <proposed | in-progress | completed | blocked | superseded>

Sau khi hồ sơ được hợp nhất vào `main`, không sửa nội dung hoặc tên file. Mọi diễn biến mới và đính chính phải được ghi bằng hồ sơ mới có liên kết đến hồ sơ trước đó.

## Hồ sơ cập nhật cha

Với loại hồ sơ khác update, liên kết đúng một hồ sơ update cha. Phiên bản trong tên file và trường Phiên bản phải trùng phiên bản của hồ sơ cha. Với loại update, ghi “Không áp dụng — đây là hồ sơ cập nhật gốc”.

## Mục tiêu cập nhật

Nêu mục tiêu cụ thể của hồ sơ và kết quả cần đạt trong phạm vi ghi nhận.

## Nguyên nhân và lý do

Trình bày yêu cầu, sự kiện, phát hiện hoặc điều kiện dẫn đến công việc. Nêu căn cứ đã xác minh khi có.

## Mô tả nội dung

Ghi lại nội dung đã thực hiện hoặc được quan sát. Phân biệt rõ việc đã làm, kết quả kiểm tra, nhận định và công việc dự kiến. Với kế hoạch, mô tả phương án dự kiến; với checklist, ghi kết quả từng mục; với lỗi, ghi dấu hiệu và điều kiện tái hiện; với báo cáo, ghi phương pháp và kết quả đánh giá.

## Phạm vi thực hiện

Nêu repository, module, file, nền tảng, môi trường, revision và thời gian thuộc phạm vi. Nêu rõ phần nằm ngoài phạm vi hoặc chưa được kiểm tra.

## Chẩn đoán và đánh giá

Trình bày nguyên nhân đã xác minh, dấu hiệu, tác động, rủi ro và giới hạn. Nếu dữ liệu chưa đủ để kết luận, ghi rõ nội dung đang chờ xác minh.

## Kết quả

Ghi trạng thái thực tế theo đúng phạm vi. Chỉ ghi hoàn thành khi tiêu chí trong phạm vi đã đạt. Nêu rõ phần đã đạt, phần chưa đạt và điều kiện nghiệm thu còn lại.

## Bằng chứng kiểm chứng

Liên kết commit, Pull Request, workflow run, log, lệnh và kết quả thực thi, kiểm thử hoặc tài liệu nguồn. Mỗi kết luận quan trọng cần có bằng chứng tương ứng. Nếu chưa kiểm chứng, ghi rõ “Chưa kiểm chứng” và lý do.

## Vấn đề còn tồn tại và bước tiếp theo

Liệt kê công việc còn lại, phụ thuộc, người hoặc thành phần cần phối hợp nếu đã xác định, cùng điều kiện để tiếp tục. Nếu phạm vi đã hoàn tất và không còn việc tiếp theo, ghi “Không có”.

## Hồ sơ thành phần

Chỉ áp dụng cho hồ sơ loại update. Liệt kê mọi checklist, plan, note, error, report hoặc release thuộc cùng đợt bằng liên kết trực tiếp. Nếu không có hồ sơ thành phần, ghi “Không có”. Với các loại hồ sơ khác, ghi “Không áp dụng”.

## Tài liệu nền tảng liên quan

Liên kết đến tài liệu kiến trúc, API, nghiệp vụ, cài đặt, cấu hình, kiểm thử, vận hành hoặc quy chuẩn đã được cập nhật hay được dùng làm căn cứ. Nếu không có, ghi “Không áp dụng”.
