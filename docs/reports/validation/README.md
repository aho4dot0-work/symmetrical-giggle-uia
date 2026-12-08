# Danh mục báo cáo kiểm chứng

Thư mục này lưu kết quả kiểm thử, đánh giá chất lượng và xác nhận điều kiện phát hành. Mỗi báo cáo cần nêu thời điểm, revision, phạm vi, môi trường và cách thực hiện để người đọc hiểu chính xác kết quả.

## Các nhóm nội dung

Báo cáo kiểm thử đầu cuối ghi lại kết quả chạy ứng dụng qua các luồng giao tiếp thực tế. Báo cáo chất lượng trình bày phạm vi kiểm thử, lỗi phát hiện và tiến độ xử lý. Báo cáo phát hành ghi lại những điều kiện đã được kiểm tra trước khi tạo bản phát hành. Báo cáo hiệu năng lưu kết quả đo tải, thời gian phản hồi và những thay đổi tối ưu.

## Cấu trúc báo cáo

Một báo cáo cần có ngày thực hiện, revision, phạm vi đánh giá và trạng thái. Phần nội dung trình bày mục tiêu, môi trường, cách kiểm tra, kết quả quan sát được, vấn đề phát hiện, giới hạn và đề xuất xử lý. Khi có kết quả CI, cần dẫn trực tiếp đến workflow run và commit tương ứng.

## Cách hiểu kết quả

“Đạt” nghĩa là các bước trong phạm vi báo cáo đã hoàn thành theo tiêu chí đã nêu. “Đạt có điều kiện” nghĩa là vẫn còn giới hạn hoặc việc cần xử lý được ghi rõ. “Chưa đạt” nghĩa là có bước kiểm tra thất bại hoặc tiêu chí nghiệm thu chưa được đáp ứng.

Một báo cáo chỉ xác nhận những hạng mục đã thực sự chạy. Những bước chưa được thực hiện cần được ghi là chưa kiểm chứng để người đọc phân biệt với kết quả thành công.
