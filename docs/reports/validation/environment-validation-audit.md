# Báo cáo rà soát cấu hình môi trường

**Ngày đánh giá:** 2026-06-16  
**Tính chất:** Hồ sơ kiểm chứng lịch sử

## Phạm vi đánh giá

Đợt rà soát kiểm tra tệp môi trường, Docker Compose, cấu hình Spring Boot, mã nguồn đọc biến môi trường, tập lệnh phát triển và tài liệu liên quan. Báo cáo gốc còn đề cập cấu hình Web từng tồn tại trong repository; phần này phản ánh cấu trúc trước khi loại bỏ Web Frontend.

## Kết quả ghi nhận

Báo cáo ban đầu đánh giá cách quản lý tệp môi trường và quy tắc Git ignore, đồng thời ghi nhận một số biến được sử dụng trong mã nguồn nhưng chưa có mô tả tập trung. Các nhóm cần quan tâm gồm cấu hình Firebase, JWT secret, thuộc tính xử lý lỗi API và những biến được truyền qua tập lệnh.

## Hướng đối chiếu hiện tại

Khi thay đổi cấu hình, cần kiểm tra `backend/.env.template`, `backend/docker-compose.yml`, `backend/src/main/resources/application.yaml` và các lớp cấu hình Backend. Tài liệu biến môi trường được duy trì tại [Tra cứu biến môi trường](../../development/environment-variables.md).

Những con số và kết luận trong báo cáo thuộc thời điểm 2026-06-16. Cần thực hiện một lượt rà soát mới trên revision hiện tại trước khi sử dụng làm căn cứ cho phát hành.
