# Hướng dẫn đồng bộ repository

Repository chính thức của dự án là [rango-udi/symmetrical-giggle](https://github.com/rango-udi/symmetrical-giggle). Tài khoản GitHub `rango-udi` quản lý repository. Việc đồng bộ mã nguồn cần sử dụng kết nối GitHub đã được cấp quyền hoặc Git client cục bộ có quyền ghi.

Với bản sao repository trên máy cá nhân, kiểm tra địa chỉ remote trước khi đẩy thay đổi:

```bash
git remote set-url origin https://github.com/rango-udi/symmetrical-giggle.git
git fetch origin
git status
git push origin main
```

Trước khi push, cần xem trạng thái working tree, kiểm tra các thay đổi sẽ được gửi và chạy build cùng kiểm thử phù hợp. Sau khi push, theo dõi GitHub Actions để xác nhận workflow của revision mới nhất.

Nhánh dùng chung cần giữ lịch sử commit ổn định. Việc force-push hoặc viết lại lịch sử chỉ được thực hiện khi chủ repository yêu cầu rõ ràng. Tệp `.env`, thông tin xác thực, dữ liệu tải lên trong lúc chạy, kết quả build, khóa ký và các bí mật khác cần được giữ ngoài commit.
