# Quy chuẩn biên soạn và quản lý tài liệu

**Trạng thái:** Đang áp dụng  
**Phạm vi:** Toàn bộ repository  
**Ngôn ngữ tài liệu:** Tiếng Việt  
**Ngôn ngữ thành phần kỹ thuật:** Tiếng Anh

## Mục đích

Bộ nguyên tắc chi tiết được quản lý trong [thư mục bảo trì tài liệu](../../maintenance/documentation/README.md). Trang [tổng hợp nguyên tắc biên soạn và bảo trì tài liệu](../../maintenance/documentation/DOCUMENTATION_PRINCIPLES.md) liên kết đến từng nguyên tắc về phân nhóm nội dung, ngôn ngữ, cấu trúc, Hồ sơ diễn tiến và tham chiếu tài liệu.

Tài liệu là một phần của sản phẩm. Mỗi trang cần giúp người đọc hiểu đúng một chủ đề, tìm được thông tin liên quan và nhận biết đâu là chức năng đang hoạt động, đâu là thiết kế đã được thống nhất hoặc đang được xem xét. Cấu trúc tài liệu cần phân biệt rõ góc nhìn kỹ thuật với góc nhìn chức năng và nghiệp vụ.

## Quy tắc ngôn ngữ theo phạm vi

Nội dung diễn giải bên trong tệp Markdown được biên soạn bằng tiếng Việt. Quy tắc này áp dụng cho tiêu đề, đoạn văn, bảng, chú thích và nội dung hướng dẫn.

Những thành phần nằm ngoài phần diễn giải Markdown sử dụng tiếng Anh. Quy tắc này áp dụng cho tên file, tên thư mục, tên nhánh, tên commit, tên workflow, mã nguồn, chú thích trong mã nguồn, tên class, interface, method, field, biến, package, module, API, endpoint, JSON field, khóa cấu hình, biến môi trường và định danh kỹ thuật khác.

Tên riêng của công nghệ, thư viện, giao thức và sản phẩm được giữ theo cách viết chính thức. Các định danh được trích dẫn trong tài liệu Markdown phải giữ nguyên chính tả tiếng Anh để người đọc có thể tìm thấy chúng trong mã nguồn và cấu hình.

Tên file và thư mục cần dùng tiếng Anh. Tài liệu nền tảng có nội dung bất biến hoặc ổn định về nguyên tắc, kiến trúc, quy chuẩn và hợp đồng sử dụng dạng `SNAKE_UPPER_CASE.md`. Tên file phải phản ánh chủ đề, không mã hóa trạng thái hoặc thời điểm. Các trang danh mục `README.md` và mẫu `RECORD_TEMPLATE.md` giữ tên quy ước; Hồ sơ diễn tiến tiếp tục dùng tên phiên bản, ngày và chủ đề theo quy tắc tương ứng. ADR dùng tiền tố `ADR_` kết hợp số thứ tự và tên chủ đề viết hoa, phân tách bằng dấu gạch dưới. Tên tài liệu theo thời gian dùng chữ thường, các từ được phân tách bằng dấu gạch ngang và phải có phiên bản cùng ngày ghi nhận theo quy tắc ở phần Hồ sơ diễn tiến. Tên file phải phản ánh chính xác một chủ đề và mục đích của nội dung.

## Phân nhóm tài liệu

Ranh giới giữa tài liệu kỹ thuật và tài liệu chức năng, nghiệp vụ được trình bày chi tiết trong [nguyên tắc phân tách hai nhóm tài liệu](../../maintenance/documentation/TECHNICAL_AND_FUNCTIONAL_DOCUMENTS.md).

Tài liệu kỹ thuật được đặt trong `docs/technical/` và các thư mục chuyên môn như `architecture/`, `api/`, `android/`, `development/`, `platform-guides/` và `standards/`. Nhóm này mô tả cấu trúc phần mềm, thành phần, dữ liệu, giao tiếp, cấu hình, bảo mật, build, kiểm thử và vận hành.

Tài liệu chức năng và nghiệp vụ được đặt trong `docs/business/`. Nhóm này mô tả mục tiêu sản phẩm, vai trò người dùng, hành trình sử dụng, chức năng, quy trình, điều kiện nghiệp vụ và kết quả mà người dùng có thể quan sát. Tên lớp, phương thức, bảng dữ liệu và chi tiết giao thức được dẫn sang tài liệu kỹ thuật tương ứng.

Tài liệu nền tảng được lưu trong nhóm thư mục chuyên môn như `docs/architecture/`, `docs/technical/`, `docs/business/` và `docs/standards/`. Mọi nội dung gắn với thời điểm hoặc diễn biến, gồm kế hoạch, checklist, ghi chú, cập nhật, lỗi, báo cáo và phát hành, phải được lưu trong `docs/records/` theo loại hồ sơ. `docs/records/` là nơi lưu lịch sử có phiên bản; không ghi đè hồ sơ cũ khi phát sinh cập nhật mới. Nội dung đã được thay thế nhưng cần giữ giá trị tham khảo có thể được chuyển vào `docs/archive/`, đồng thời phải giữ nguyên định danh phiên bản và ngày của hồ sơ.


## Phân biệt tài liệu nền tảng và Hồ sơ diễn tiến

Tài liệu nền tảng ghi nhận thông tin có giá trị ổn định, không chứa trạng thái tại một thời điểm, dự kiến, kế hoạch, tiến độ, kết quả của một lần chạy hoặc báo cáo diễn biến. Các nội dung như nguyên tắc thiết kế, kiến trúc được chấp thuận, hợp đồng kỹ thuật, quy tắc nghiệp vụ ổn định và tiêu chuẩn dùng chung thuộc nhóm này. Có thể đặt tên bằng `SNAKE_UPPER_CASE.md`, ví dụ `DOCUMENTATION_GOVERNANCE.md` hoặc `API_CONVENTIONS.md`.

Không đưa câu mang tính thời gian hoặc dự kiến vào tài liệu nền tảng. Ví dụ, câu “Thư mục Flutter được dành cho một ứng dụng trong giai đoạn tiếp theo” là thông tin về kế hoạch, không phải thuộc tính bất biến của cấu trúc repository. Cần chuyển nội dung đó thành hồ sơ kế hoạch hoặc cập nhật có ngày tháng. Tài liệu cấu trúc repository chỉ mô tả những thư mục và thành phần đang tồn tại; nếu Flutter chưa có mã nguồn, cần ghi nhận điều đó trong hồ sơ trạng thái có thời điểm.

Hồ sơ diễn tiến gồm plans, checklists, notes, updates, errors, reports, releases và các bản ghi có tính diễn biến tương tự. Mỗi hồ sơ phản ánh một sự kiện, lần cập nhật, lần kiểm tra hoặc phạm vi công việc cụ thể. Hồ sơ không thay thế tài liệu nền tảng và không được dùng để lưu một đặc tả kỹ thuật lâu dài. Nếu phát sinh quyết định hoặc đặc tả ổn định, hãy cập nhật tài liệu nền tảng tương ứng và liên kết hồ sơ làm bằng chứng lịch sử.

## Tính bất biến của Hồ sơ diễn tiến

Khi một Hồ sơ diễn tiến đã được hợp nhất vào `main`, nội dung, tên file, phiên bản, ngày ghi nhận, trạng thái và bằng chứng của hồ sơ trở thành bất biến. Không sửa hồ sơ cũ để cập nhật trạng thái, thay đường dẫn, bổ sung kết quả hoặc điều chỉnh câu chữ. Mọi diễn biến mới, kể cả đính chính, phải được ghi trong một hồ sơ mới có phiên bản tiếp theo và liên kết đến hồ sơ được đính chính.

Khi tài liệu nền tảng được đổi tên hoặc di chuyển, giữ đường dẫn cũ bằng một trang tương thích ngắn dẫn đến tài liệu chính thức. Các trang này không thay thế tài liệu nền tảng và được khai báo trong `.github/documentation/legacy-paths.json`. Không sửa các liên kết đã ghi trong hồ sơ lịch sử chỉ để phản ánh tên file mới.

Tính toàn vẹn của từng hồ sơ được kiểm soát bằng blob SHA trong `.github/documentation/record-integrity.json`. Validator kiểm tra nội dung hiện tại khớp dấu vân tay đã ghi nhận, không cho phép thay đổi hoặc xóa mục đã có trong manifest và chỉ chấp nhận bổ sung hồ sơ mới. Mọi PR thêm hồ sơ phải bổ sung dấu vân tay tương ứng.

Git tag và GitHub Release đã công bố cũng được giữ nguyên. Khi phát hiện sai phiên bản hoặc phạm vi phát hành, tạo bản phát hành ở phiên bản kế tiếp, ghi hồ sơ đính chính và đánh dấu bản cũ đã được thay thế trong danh mục. Không di chuyển tag đã công bố để làm thay đổi lịch sử.

## Quy tắc thư mục hồ sơ

Hồ sơ diễn tiến được lưu riêng trong `docs/records/`, chia theo loại: `plans/`, `checklists/`, `notes/`, `updates/`, `errors/`, `reports/` và `releases/`. Mỗi thư mục có `README.md` mô tả phạm vi, quy tắc ghi nhận và liên kết đến các hồ sơ thuộc loại đó. Không lưu kế hoạch hoặc báo cáo mới trong thư mục tài liệu nền tảng.

## Quy tắc tên hồ sơ và phiên bản

Tên hồ sơ tuân theo cấu trúc:

```text
<big-update>.<major-update>.<feature-module-update>.<small-update>_ddmmyyyy_<document-name>.md
```

Bốn thành phần phiên bản là số nguyên không âm và được phân tách bằng dấu chấm. Thành phần thứ nhất biểu thị thay đổi ở quy mô lớn hoặc mốc tái cấu trúc tổng thể. Thành phần thứ hai biểu thị thay đổi lớn ở cấp hệ thống hoặc phân hệ. Thành phần thứ ba biểu thị cập nhật chức năng hoặc mô-đun. Thành phần thứ tư biểu thị thay đổi nhỏ, sửa lỗi, cập nhật tài liệu hoặc bảo trì. Mỗi thành phần có thể tăng vượt quá 9; việc đạt đến 9 hoặc 10 không tự làm thay đổi cấp phiên bản. Người thực hiện chọn thành phần cần tăng theo bản chất và phạm vi thay đổi, không dựa trên số lượng hồ sơ, số file, số commit hoặc số lần cập nhật. Khi tăng một thành phần, các thành phần phía sau được đặt lại về 0.

Ngày dùng định dạng `ddmmyyyy`, ví dụ `08122026`. Phần `document-name` dùng tiếng Anh, chữ thường và dấu gạch ngang. Phiên bản được cấp tại hồ sơ update cha của mỗi đợt công việc. Checklist, plan, note, error, report và release thuộc đợt đó phải kế thừa cùng phiên bản, liên kết trực tiếp đến update cha và được update liệt kê ngược; không được tự tạo chuỗi phiên bản riêng. Một đợt có thể có nhiều hồ sơ thành phần cùng phiên bản, phân biệt bằng ngày và document-name. Ngày trong tên file phải khớp ngày cập nhật trong nội dung. Quy tắc chi tiết nằm trong [Quan hệ hồ sơ cập nhật và tài liệu thành phần](../../maintenance/documentation/RECORD_ASSOCIATION_AND_VERSIONING.md).

Ví dụ về cập nhật nhỏ: thành phần thứ tư tiếp tục tăng khi đạt đến 9. Ví dụ, `1.0.0.9` được tăng thành `1.0.0.10`. Ví dụ về cập nhật chức năng hoặc mô-đun: tăng thành phần thứ ba và đặt thành phần thứ tư về 0. Ví dụ, `1.0.0.14` được tăng thành `1.0.1.0`.

```text
1.0.0.9_09122026_small-update.md
1.0.0.10_09122026_small-update.md
1.0.0.14_09122026_before-feature-update.md
1.0.1.0_09122026_feature-module-update.md
1.1.0.0_10122026_backend-module-plan.md
2.0.0.0_15122026_repository-restructure-report.md
```

## Quan hệ giữa hồ sơ update và tài liệu thành phần

Mỗi đợt công việc có tiến độ, kết quả hoặc bằng chứng cần truy vết phải có một hồ sơ update làm bản ghi gốc. Checklist hoặc báo cáo đơn lẻ không thay thế được hồ sơ update. Tất cả hồ sơ thành phần phải liên kết đến update cha, dùng đúng phiên bản của cha và được liệt kê trong update. Update và các hồ sơ thành phần được đưa vào cùng Pull Request. Validator CI kiểm tra liên kết hai chiều và phiên bản. Hồ sơ đã hợp nhất trước khi quy tắc có hiệu lực không bị sửa hồi tố; nhánh chưa hợp nhất được chuẩn hóa bằng commit mới giữ nguyên Git ancestors.

## Nội dung bắt buộc của Hồ sơ diễn tiến

Mỗi hồ sơ ghi thời điểm cập nhật theo định dạng 24 giờ `hh:mm:ss dd:mm:yyyy`. Ví dụ: `20:02:25 08:12:2026`. Thời gian phải kèm múi giờ hoặc độ lệch UTC khi có khả năng người đọc ở nhiều múi giờ; repository hiện dùng giờ Việt Nam `UTC+07:00`.

Nội dung cần ghi rõ mục tiêu cập nhật; nguyên nhân hoặc lý do; mô tả những gì đã thay đổi hoặc được quan sát; phạm vi thực hiện và phần không nằm trong phạm vi; chẩn đoán hoặc đánh giá hiện trạng; kết quả; bằng chứng kiểm chứng như revision, CI run, log hoặc liên kết liên quan; vấn đề còn tồn tại và bước tiếp theo nếu có. Trường không áp dụng cần ghi “Không áp dụng” thay vì bỏ qua làm người đọc không rõ có bị thiếu hay không.

Hồ sơ cần phân biệt dữ kiện đã xác minh, nhận định, giả thuyết và công việc dự kiến. Không ghi một kế hoạch như kết quả đã hoàn thành; không ghi CI thành công nếu chưa có workflow run thành công; không suy diễn nguyên nhân lỗi khi chưa có bằng chứng. Với lỗi, ghi điều kiện tái hiện, phạm vi ảnh hưởng, dấu hiệu quan sát được, chẩn đoán và trạng thái xử lý. Với release, ghi phiên bản, revision, phạm vi thay đổi, kiểm chứng và giới hạn đã biết.

Hồ sơ là bản ghi sự kiện và kết quả, không phải tài liệu đặc tả. Không đưa toàn bộ đặc tả API, mô hình dữ liệu, kiến trúc hoặc quy tắc nghiệp vụ vào hồ sơ. Hãy cập nhật tài liệu nền tảng phù hợp rồi liên kết từ hồ sơ để tránh trộn lẫn lịch sử thay đổi với định nghĩa đang có hiệu lực.

## Phạm vi và cấu trúc của từng tài liệu

Mỗi file phản ánh đúng một mục đích và chủ đề. Nội dung có phạm vi độc lập cần được tách thành tài liệu riêng, tên file và tiêu đề phải khớp nội dung, các phần được sắp xếp theo trình tự hợp lý. Tham khảo [nguyên tắc cấu trúc và phạm vi tài liệu](../../maintenance/documentation/DOCUMENT_STRUCTURE_AND_SCOPE.md).

Mỗi tệp Markdown cần có một chủ đề chính, một đối tượng đọc xác định và phạm vi nội dung rõ ràng. Tên tệp, tiêu đề cấp một và nội dung thực tế phải mô tả cùng một chủ đề. Một trang chỉ nên chứa những thông tin cần thiết để giải thích chủ đề đó.

Những nội dung có mục đích riêng cần được tách thành các tệp riêng. Ví dụ, tài liệu kiến trúc mô tả cấu trúc và mối quan hệ giữa thành phần; tài liệu API mô tả hợp đồng giao tiếp; tài liệu kiểm thử mô tả cách chạy và đánh giá kiểm thử; tài liệu nghiệp vụ mô tả hành vi sản phẩm. Một trang tổng quan có thể giới thiệu các nhóm nội dung và dẫn liên kết đến từng trang chuyên biệt, nhưng không thay thế hoặc sao chép toàn bộ các trang đó.

Nội dung trong một tài liệu được sắp xếp theo trình tự giúp người đọc tiếp nhận tự nhiên. Thông thường, phần mở đầu nêu mục đích và phạm vi; phần tiếp theo giải thích khái niệm và thành phần; phần sau trình bày quy trình, điều kiện hoặc cách thực hiện; phần cuối dẫn đến nội dung liên quan. Thứ tự này cần được điều chỉnh theo chủ đề thực tế thay vì áp dụng máy móc.

Một mục cấp hai cần phục vụ trực tiếp cho chủ đề của tài liệu. Nếu một mục phát triển thành một chủ đề độc lập, có phạm vi và nhu cầu tra cứu riêng, hãy tách thành tài liệu chuyên biệt rồi liên kết từ trang hiện tại.

## Căn cứ xác định hiện trạng

Khi mô tả hành vi đang hoạt động, mã nguồn, cấu hình, migration và kiểm thử là căn cứ trực tiếp. Quyết định kiến trúc đã được chấp thuận thể hiện hướng thiết kế và những ràng buộc đã thống nhất. Tài liệu hướng dẫn cần được đối chiếu với các căn cứ này trước khi công bố.

Một thư viện được khai báo trong cấu hình build chỉ cho biết dự án có khai báo thư viện đó. Để xác nhận chức năng đã hoạt động, cần kiểm tra phần tích hợp, cách sử dụng và kiểm thử tương ứng. Một kế hoạch kiểm thử mô tả công việc cần thực hiện; kết quả kiểm chứng chỉ được ghi nhận sau khi có bằng chứng thực thi.

## Cách diễn đạt

Nội dung Markdown sử dụng tiếng Việt với giọng văn gần gũi, rõ ràng và chuyên nghiệp. Cách viết ưu tiên giải thích bằng văn xuôi, tránh khẩu ngữ và lối viết đặc tả rút gọn. Hạn chế phủ định, từ ngữ bao quát thiếu nội dung và cách dùng “mặc định” khi có thể mô tả trực tiếp hành vi. Nguyên tắc chi tiết nằm trong [tài liệu ngôn ngữ và cách diễn đạt](../../maintenance/documentation/LANGUAGE_AND_WRITING.md).

Câu văn cần gần gũi, rõ nghĩa và giải thích đầy đủ bối cảnh. Mỗi đoạn trình bày một ý chính có liên kết với các câu tiếp theo. Một câu độc lập chỉ nên đứng thành đoạn khi đó là tiêu đề phụ, chú thích trạng thái hoặc nội dung cần nhấn mạnh thực sự. Khi một nội dung có thể diễn đạt tự nhiên bằng văn xuôi, ưu tiên đoạn văn thay cho danh sách các câu rời.

Danh sách được dùng cho những mục độc lập cần tra cứu như tên thư mục, tham số, trạng thái, bước thao tác hoặc lựa chọn. Với các ý có quan hệ nguyên nhân, điều kiện và kết quả, hãy trình bày thành đoạn văn hoặc bảng có tiêu đề cột rõ nghĩa.

Hạn chế cách diễn đạt dựa trên phủ định, những từ rút gọn ý nghĩa hoặc từ ngữ khiến người đọc phải tự suy luận. Các từ “riêng”, “tự động”, “mặc định” và những từ tương tự cần được rà soát theo ngữ cảnh. Chỉ sử dụng khi chúng biểu thị thuộc tính kỹ thuật cần thiết; nếu có thể, hãy nêu thành phần thực hiện, điều kiện kích hoạt, giá trị cấu hình hoặc kết quả quan sát được. Không dùng “tự động suy ra” nếu chưa mô tả nguồn dữ liệu, thuật toán và điều kiện suy luận. Thay vì viết một câu ngắn nhưng thiếu bối cảnh, hãy giải thích trực tiếp điều gì xảy ra, trong điều kiện nào và kết quả ra sao. Từ ngữ như “mặc định”, “tương ứng”, “liên quan” hoặc “hỗ trợ” chỉ nên dùng khi nội dung thực sự cần ý nghĩa đó.

Tiêu đề cần mô tả chính xác nội dung của phần. Đoạn văn nên tập trung vào một chủ đề. Bảng phù hợp để so sánh các lựa chọn hoặc mô tả các trường có cấu trúc. Khối mã cần ghi rõ ngôn ngữ và có ví dụ phù hợp với mã nguồn hiện tại.

## Trạng thái triển khai

Dùng các cách gọi thống nhất: “Đã triển khai” khi chức năng có trong mã nguồn và có kiểm thử phù hợp; “Đang triển khai một phần” khi một số thành phần đã hoạt động nhưng hành trình chức năng còn thiếu; “Đã thống nhất thiết kế” khi hướng thực hiện được chấp thuận và đang chờ hoàn thiện; “Đề xuất” khi nội dung còn trong giai đoạn xem xét; “Đã kiểm chứng” khi lệnh hoặc bước kiểm tra đã chạy thành công và có kết quả; “Chưa kiểm chứng” khi chưa có bằng chứng thực thi; “Đã thay thế” khi nội dung mới đã thay cho hướng dẫn cũ; “Lịch sử” khi tài liệu được giữ để tham khảo quá trình phát triển.

Trạng thái cần gắn với revision hoặc thời điểm kiểm tra khi có thể. Kết quả CI phải dẫn đến đúng lần chạy và commit đã được kiểm tra.

## Liên kết và cập nhật

Mọi cụm từ, câu hoặc từ khóa trong nội dung Markdown nhắc đến một tài liệu cụ thể cần có hyperlink đến đúng tài liệu đó. Tên chủ sở hữu trong nội dung dự án phải viết thống nhất là `rango-udi`, giữ chữ thường và dấu nối; không dùng biến thể `Rango Udi`. Khi nhắc đến một nhóm tài liệu, liên kết đến trang danh mục của nhóm; khi nhắc đến một file cụ thể, liên kết trực tiếp đến file. Quy tắc chi tiết được trình bày trong [nguyên tắc liên kết và tham chiếu tài liệu](../../maintenance/documentation/DOCUMENT_LINKS.md).

Dùng đường dẫn tương đối cho tài liệu trong cùng repository. Khi đổi tên hoặc di chuyển tài liệu, cập nhật tất cả liên kết trong trang danh mục và các trang có tham chiếu. Sau khi chỉnh sửa, kiểm tra đường dẫn, tiêu đề, ngôn ngữ và phạm vi nội dung.

Khi một tài liệu phát triển vượt ra ngoài chủ đề ban đầu, cần tách nội dung thành trang mới và cập nhật các liên kết. Tránh tạo nhiều bản mô tả cùng một thông tin ở những vị trí khác nhau. Trang danh mục chỉ nên giữ phần giới thiệu ngắn và đường dẫn đến tài liệu chuyên biệt.

## Quy trình rà soát

Khi rà soát tài liệu, đối chiếu thêm [bộ nguyên tắc bảo trì tài liệu](../../maintenance/documentation/DOCUMENTATION_PRINCIPLES.md) và các nguyên tắc chuyên biệt được liên kết tại đó.

Người cập nhật cần xác định tài liệu thuộc nhóm kỹ thuật hay nghiệp vụ, kiểm tra tên file và đường dẫn theo quy tắc tiếng Anh, đối chiếu nội dung với nguồn tin cậy, biên tập phần diễn giải bằng tiếng Việt dễ hiểu và cập nhật trang danh mục.

Những thay đổi ảnh hưởng đến chức năng cần rà soát cả hai nhóm tài liệu để phần mô tả nghiệp vụ và phần giải thích kỹ thuật luôn thống nhất. Trước khi hoàn tất, cần kiểm tra tên file và thư mục, liên kết nội bộ, tiêu đề, phạm vi từng trang, thứ tự các phần và ngôn ngữ sử dụng trong mã nguồn cùng nội dung Markdown.


## Quy trình thực hiện và kiểm soát chất lượng

Việc tạo mới, biên tập, kiểm chứng, công bố và bảo trì tài liệu được thực hiện theo [Quy trình quản lý vòng đời tài liệu](../../maintenance/documentation/DOCUMENTATION_LIFECYCLE.md). Trước khi công bố, người thực hiện sử dụng [Danh sách kiểm tra chất lượng tài liệu](../../maintenance/documentation/DOCUMENTATION_REVIEW_CHECKLIST.md) để rà soát nội dung, ngôn ngữ, cấu trúc, hướng dẫn cài đặt, liên kết và bằng chứng. Mọi Hồ sơ diễn tiến phải tuân theo [Mẫu hồ sơ](../records/RECORD_TEMPLATE.md).

## Chuỗi phiên bản Easter egg

Easter egg là nội dung khám phá phi chức năng, có chuỗi phiên bản và Hồ sơ diễn tiến tách khỏi phiên bản sản phẩm. Mã phiên bản sử dụng dạng `easter.egg.<big>.<major>.<feature>.<small>`; mốc đầu tiên là `easter.egg.1.0.0.1`. Không dùng chuỗi này cho Backend, Android Native, Flutter hoặc GitHub Release sản phẩm. Quy tắc nội dung, tên hồ sơ, tính bất biến và kiểm chứng được quy định trong [Quy tắc quản lý Easter egg](../../maintenance/easter-egg/EASTER_EGG_GOVERNANCE.md).
