# Quy trình quản lý vòng đời tài liệu

Tài liệu là một phần của sản phẩm và được quản lý cùng mã nguồn. Quy trình này mô tả cách xác định nhu cầu, biên soạn, biên tập, kiểm chứng, công bố, sử dụng và bảo trì tài liệu trong repository. Mọi thay đổi cần giữ sự thống nhất giữa tài liệu kỹ thuật, tài liệu chức năng và nghiệp vụ, mã nguồn, cấu hình, kiểm thử và môi trường triển khai.

## Xác định nhu cầu và phạm vi

Trước khi tạo hoặc sửa tài liệu, người thực hiện cần xác định người đọc, mục đích tra cứu, chủ đề, loại tài liệu và căn cứ nội dung. Tài liệu kỹ thuật giải thích cách phần mềm được tổ chức, cấu hình, cài đặt, kiểm thử và vận hành. Tài liệu chức năng và nghiệp vụ giải thích nhu cầu người dùng, vai trò, điều kiện, luồng thao tác và kết quả quan sát được. Kế hoạch, kết quả kiểm tra và diễn biến theo thời điểm được ghi trong Hồ sơ diễn tiến.

Mỗi tài liệu có một chủ đề chính và một nguồn thông tin có thẩm quyền. Mã nguồn, cấu hình build, tệp môi trường mẫu, migration, kiểm thử và workflow là căn cứ cho trạng thái triển khai. Quyết định kiến trúc được chấp thuận là căn cứ cho định hướng thiết kế. Nội dung từ báo cáo cũ cần được đối chiếu lại với revision hiện hành trước khi được dùng để mô tả trạng thái hiện tại.

Trước khi tạo file mới, hãy tìm tài liệu hiện có cùng chủ đề. Nếu nội dung đã có, cập nhật đúng tài liệu đó. Nếu mục đích hoặc đối tượng đọc khác nhau, tạo tài liệu độc lập và liên kết hai chiều khi cần. Tài liệu tổng quan chỉ giới thiệu và dẫn đường đến trang chuyên biệt.

## Biên soạn nội dung

Nội dung diễn giải trong Markdown được viết bằng tiếng Việt, theo văn xuôi rõ ràng và dễ hiểu. Một đoạn phát triển một ý chính bằng nhiều câu có liên kết. Danh sách chỉ dùng cho các tập hợp mục độc lập, trình tự thao tác hoặc nội dung cần tra cứu nhanh. Hạn chế câu phủ định, khẩu ngữ, từ rút gọn ý và cách dùng thuật ngữ khiến người đọc phải tự suy luận.

Tên file, thư mục và định danh kỹ thuật sử dụng tiếng Anh theo quy tắc hiện hành. Tiêu đề cấp một viết bằng tiếng Việt và phản ánh đúng chủ đề. Tài liệu cần có phần mở đầu nêu mục đích, phạm vi và nội dung; các phần tiếp theo được sắp xếp theo trình tự nhận thức hoặc thao tác. Mỗi thuật ngữ chuyên môn cần được giải thích khi xuất hiện lần đầu nếu người đọc có thể chưa biết.

Tài liệu kỹ thuật cần chỉ rõ thành phần, trách nhiệm, dữ liệu vào và ra, điều kiện cấu hình, cách cài đặt hoặc khởi chạy, cách kiểm tra và giới hạn đã biết. Hướng dẫn cài đặt cần nêu hệ điều hành hoặc môi trường áp dụng, công cụ và phiên bản yêu cầu, bước chuẩn bị, lệnh thực hiện, cấu hình cần thiết, kết quả mong đợi và cách xử lý lỗi thường gặp. Mọi lệnh phải được đối chiếu với script, Gradle wrapper, Docker Compose hoặc cấu hình đang có trong repository.

Tài liệu chức năng và nghiệp vụ cần trình bày mục tiêu, vai trò tham gia, điều kiện trước khi thao tác, luồng sử dụng, phản hồi của hệ thống, kết quả và các trường hợp ngoại lệ. Nội dung triển khai như tên class, bảng dữ liệu, endpoint và giao thức được dẫn sang tài liệu kỹ thuật tương ứng.

## Biên tập và rà soát

Biên tập gồm kiểm tra nội dung, ngôn ngữ, cấu trúc, thuật ngữ, phạm vi và tham chiếu. Người biên tập cần đối chiếu từng khẳng định quan trọng với nguồn hiện hành. Cần phân biệt chức năng đã triển khai, thiết kế đã thống nhất, đề xuất, kết quả kiểm chứng và công việc dự kiến. Một thư viện có trong build file chưa đủ chứng minh chức năng đã hoạt động; cần có phần tích hợp và kiểm thử phù hợp.

Khi thay đổi hành vi, cần rà soát đồng thời tài liệu kỹ thuật và tài liệu chức năng, nghiệp vụ. Khi thay đổi API, cấu hình, cài đặt, build hoặc triển khai, cần rà soát hướng dẫn dành cho người phát triển và vận hành. Khi di chuyển hoặc đổi tên file, cập nhật trang danh mục và tất cả liên kết bị ảnh hưởng.

Các cụm từ nhắc đến một tài liệu cụ thể cần có hyperlink trực tiếp. Dùng đường dẫn tương đối trong repository và kiểm tra đích liên kết tồn tại. Tên file, tiêu đề và nội dung phải thống nhất. Tài liệu nền tảng mô tả quy tắc đang có hiệu lực; Hồ sơ diễn tiến ghi lại thay đổi ở một thời điểm.

## Kiểm chứng trước khi công bố

Trước khi hoàn tất, cần kiểm tra chính tả và ngôn ngữ, cấu trúc tiêu đề, liên kết nội bộ, tên file, đường dẫn, đoạn văn, bảng, khối mã, lệnh shell, tham số và ví dụ. Lệnh cài đặt hoặc vận hành cần được chạy trong môi trường tương ứng khi có thể. Nếu môi trường kiểm chứng chưa sẵn sàng, ghi rõ phần chưa chạy và lý do.

Với thay đổi tài liệu thuần túy, thực hiện kiểm tra liên kết và cấu trúc Markdown. Với tài liệu mô tả mã nguồn hoặc cấu hình, đối chiếu trực tiếp file nguồn và chạy các kiểm tra phù hợp. Với hướng dẫn cài đặt, build hoặc triển khai, kiểm tra lệnh trên nền tảng được nêu. Với thay đổi mã nguồn đi kèm, chạy test và workflow CI áp dụng cho đúng revision.

Kết quả chỉ được ghi là thành công khi có bằng chứng. Bằng chứng có thể là commit SHA, Pull Request, workflow run, log, lệnh và kết quả thực thi. Cần ghi rõ phạm vi kiểm chứng để tránh hiểu một lần build thành công là đã nghiệm thu toàn bộ hành trình hoặc môi trường production.

## Quan hệ hồ sơ cập nhật và tài liệu thành phần

Mỗi đợt công việc có tiến độ, thay đổi hoặc kết quả cần truy vết phải có một hồ sơ update làm bản ghi gốc. Trước khi tạo checklist, plan, note, error, report hoặc release, người thực hiện xác định hồ sơ update cha. Tất cả hồ sơ thành phần dùng đúng phiên bản của update cha, có mục liên kết cha và được liệt kê trong mục hồ sơ thành phần của update. Không tạo chuỗi phiên bản riêng cho checklist hoặc báo cáo. Nhiều snapshot kiểm thử trong cùng đợt được phép dùng chung phiên bản và khác nhau bằng ngày cùng document-name.

Các hồ sơ thành phần và update cha phải được đưa vào cùng nhánh và Pull Request. Cập nhật manifest và danh mục trong cùng thay đổi. Validator CI kiểm tra quan hệ hai chiều, sự tồn tại của update cha và tính khớp phiên bản. Quy tắc chi tiết nằm trong [Quan hệ hồ sơ cập nhật và tài liệu thành phần](RECORD_ASSOCIATION_AND_VERSIONING.md).

## Công bố và cập nhật danh mục

Sau khi rà soát, cập nhật trang danh mục của nhóm tài liệu, trang tổng quan liên quan và các liên kết từ tài liệu khác. Thay đổi tài liệu nền tảng được đưa vào cùng Pull Request với thay đổi mã nguồn hoặc cấu hình có liên quan khi nội dung cần đồng bộ.

Hồ sơ diễn tiến được tạo khi công việc có nhiều bước, có kết quả kiểm tra, có thay đổi trạng thái hoặc cần lưu bằng chứng. Hồ sơ phải dùng đúng [mẫu hồ sơ](../../docs/records/RECORD_TEMPLATE.md), tên file và phiên bản theo [quy chuẩn quản lý tài liệu](../../docs/standards/DOCUMENTATION_GOVERNANCE.md). Hồ sơ cũ được giữ để bảo toàn lịch sử; lần cập nhật mới tạo hồ sơ mới trong cùng chuỗi. Sau khi hợp nhất vào `main`, không sửa nội dung, tên file, trạng thái hoặc bằng chứng của hồ sơ. Đính chính được ghi bằng hồ sơ mới. Khi đổi tên tài liệu nền tảng, giữ đường dẫn cũ bằng trang tương thích thay vì sửa liên kết trong hồ sơ lịch sử. Manifest tính toàn vẹn tại `.github/documentation/record-integrity.json` ghi nhận Git blob SHA của từng hồ sơ và được validator kiểm tra trong CI.

## Bảo trì và lưu trữ

Khi phần mềm thay đổi, người thực hiện cần tìm các tài liệu chịu ảnh hưởng bằng cách tra cứu tên thành phần, API, biến cấu hình, lệnh, luồng chức năng và liên kết liên quan. Nội dung đã lỗi thời cần được cập nhật hoặc đánh dấu đã thay thế và dẫn đến nguồn hiện hành. Tài liệu chỉ còn giá trị lịch sử được chuyển vào khu vực lưu trữ theo quy tắc repository, đồng thời giữ định danh và bằng chứng.

Định kỳ rà soát các nhóm tài liệu kỹ thuật, chức năng, cài đặt, môi trường, kiểm thử, vận hành và Hồ sơ diễn tiến. Kết quả rà soát được ghi thành checklist hoặc báo cáo có thời điểm. Những lỗi lặp lại trong quy trình cần dẫn đến cập nhật quy chuẩn hoặc mẫu, thay vì chỉ sửa từng hồ sơ.

## Trách nhiệm và điều kiện hoàn tất

Người biên soạn chịu trách nhiệm về tính chính xác và căn cứ của nội dung. Người rà soát chịu trách nhiệm kiểm tra tính dễ hiểu, phạm vi, tính nhất quán và bằng chứng. Người quản lý thay đổi xác nhận tài liệu đã được cập nhật cùng mã nguồn, cấu hình hoặc quyết định có liên quan.

Một thay đổi tài liệu chỉ được xem là hoàn tất khi nội dung đúng nguồn, tuân thủ ngôn ngữ và mẫu, có cấu trúc phù hợp, liên kết hoạt động, danh mục đã cập nhật và kiểm chứng được ghi nhận. Nếu còn phần chưa thực hiện, hồ sơ phải nêu rõ phạm vi còn lại, phụ thuộc và bước tiếp theo.
