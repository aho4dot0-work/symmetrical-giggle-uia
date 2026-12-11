# Nguyên tắc thiết kế giao diện Flutter

## Mục đích và phạm vi

Tài liệu này quy định cách khảo sát, định hướng, thiết kế, triển khai và đánh giá giao diện của ứng dụng Flutter trong repository. Nguyên tắc áp dụng cho mobile, tablet, desktop và Flutter Web; bao gồm màn hình, điều hướng, thành phần dùng chung, trạng thái dữ liệu, tương tác, hình ảnh, chuyển động và bằng chứng nghiệm thu.

Flutter là một ứng dụng độc lập song song với Android Native. Hai ứng dụng dùng chung nghiệp vụ và hợp đồng Backend, nhưng không phải dùng chung bố cục, hệ thống thành phần hoặc cách tương tác. Thiết kế Flutter phải xuất phát từ nhu cầu người dùng, mật độ thông tin, không gian hiển thị và đặc tính của từng thiết bị.

Tài liệu này được áp dụng cùng [Thiết kế kỹ thuật ứng dụng Flutter](FLUTTER_DESIGN.md), [Nguyên tắc chất lượng mã nguồn Flutter](FLUTTER_CODE_QUALITY.md) và [Mẫu nghiệm thu giao diện Flutter](FLUTTER_UI_ACCEPTANCE_TEMPLATE.md).

## Định hướng sản phẩm

Giao diện cần thể hiện đúng bản chất của một sản phẩm giao tiếp và cộng tác: trao đổi cá nhân, hội thoại nhóm, Workspace, thành viên, phân quyền và tổ chức công việc. Cảm giác thị giác hướng đến sự điềm tĩnh, chính xác và gần gũi. Thế giới hình ảnh lấy cảm hứng từ mực, giấy và không gian làm việc; các điểm nhấn màu sắc được dành cho nội dung có ý nghĩa như trạng thái tin nhắn, tiến độ công việc, thành viên đang hoạt động và nội dung được chọn.

Mỗi màn hình cần có một ý tưởng thị giác có thể diễn đạt bằng một câu. Ví dụ, màn hình hội thoại tập trung vào luồng trao đổi và mối quan hệ giữa người gửi với nội dung; màn hình Workspace thể hiện cấu trúc thành viên, quyền hạn và công việc; màn hình task nhấn mạnh người phụ trách, thời hạn và trạng thái thực hiện. Một chi tiết nhận diện có thể được duy trì xuyên suốt là đường liên kết giữa các nội dung hội thoại hoặc dấu trạng thái nhỏ, nhưng không được thêm nhiều chi tiết trang trí cạnh tranh nhau.

Định hướng này là điểm khởi đầu, không phải một bộ màu hoặc bố cục áp dụng máy móc cho mọi màn hình. Mỗi bounded context có thể có cách tổ chức nội dung khác nhau, miễn là vẫn duy trì ngôn ngữ thị giác và quy tắc tương tác nhất quán.

## Khảo sát trước khi thiết kế

Trước khi triển khai một màn hình hoặc một nhóm màn hình mới, người thực hiện phải khảo sát các nguồn sau:

1. Nhu cầu người dùng, hành trình sử dụng và mục tiêu của màn hình trong [tài liệu chức năng và nghiệp vụ](../business/README.md).
2. Quy tắc nghiệp vụ, vai trò, permission, trạng thái dữ liệu và điều kiện lỗi của chức năng.
3. API, DTO, sự kiện thời gian thực và nguồn dữ liệu được mô tả trong [tài liệu API](../api/README.md) cùng mã nguồn Backend.
4. Hệ thống giao diện Flutter hiện có: theme, token, widget, navigation, state management và các màn hình cùng miền.
5. Các ứng dụng tham khảo có cùng bài toán sử dụng. Phân tích cách tổ chức thông tin, luồng thao tác, trạng thái và khả năng thích ứng; không sao chép nguyên mẫu, màu sắc hoặc bố cục của sản phẩm khác.
6. Hạn chế thực tế của mobile, tablet, desktop, bàn phím, chuột, cảm ứng, screen reader và kích thước chữ.

Kết quả khảo sát cần ghi rõ vấn đề người dùng cần giải quyết, thông tin quan trọng nhất, thao tác chính, trạng thái cần thể hiện, điểm khác biệt giữa mobile và desktop, cùng các quyết định thị giác. Không bắt đầu bằng việc chọn gradient, hiệu ứng, thư viện widget hoặc sao chép một dashboard có sẵn.

### Bản định hướng năm dòng

Trước khi tạo màn hình, xác định ngắn gọn:

- **Sản phẩm:** màn hình phục vụ ai và giải quyết công việc nào.
- **Tính cách:** hai hoặc ba đặc điểm có thể quan sát trong cách trình bày.
- **Thế giới thị giác:** vật liệu, môi trường hoặc ngữ cảnh tự nhiên của nghiệp vụ.
- **Khoảnh khắc trọng tâm:** một hoặc hai vùng nội dung được phép có chi tiết và màu sắc nổi bật.
- **Dấu hiệu nhận diện:** một chi tiết nhỏ có ý nghĩa và có thể sử dụng nhất quán.

Nếu một màn hình hiện tại đã đáp ứng tốt mục tiêu, không thay đổi chỉ để tạo cảm giác mới. Chỉ sửa những điểm có vấn đề hoặc có căn cứ cải thiện.

## Quy trình thiết kế theo từng lượt rà soát

Các lượt dưới đây được thực hiện theo đúng thứ tự. Hoàn tất một lượt trên toàn bộ màn hình trước khi chuyển sang lượt tiếp theo. Thứ tự này giúp xử lý nhịp bố cục trước, sau đó mới quyết định màu sắc, chữ, nội dung và chi tiết trang trí.

### 1. Khoảng cách và nhịp bố cục

- Dùng lưới cơ sở 4 logical pixels. Ưu tiên các bước 4, 8, 12, 16, 20, 24, 32, 40, 48 và 64.
- Cùng một loại thành phần phải có cùng chiều cao, padding và khoảng cách. Các hàng trong danh sách cần có nhịp đều.
- Khoảng cách bên trong một nhóm nhỏ hơn khoảng cách giữa hai nhóm. Tiêu đề cần gần nội dung mà nó mô tả hơn là phần trước đó.
- Các cột icon, nhãn, số liệu và nút phải thẳng hàng. Không dùng margin hoặc transform tùy tiện để chữa lỗi căn chỉnh.
- Khu vực điều hướng có mật độ thông tin cao hơn phần nội dung. Cần kiểm tra kỹ khoảng cách, chiều cao hàng và khả năng đọc của sidebar.
- Mọi giá trị ngoại lệ phải có lý do từ nội dung, kích thước chạm hoặc yêu cầu nền tảng; không tạo các giá trị rời rạc chỉ để làm vừa mắt một ảnh chụp.

### 2. Màu sắc và tương phản

- Dùng một dải màu trung tính nhất quán cho nền trang, bề mặt, đường viền và chữ. Với ứng dụng giao tiếp được phát triển theo định hướng hiện tại, có thể dùng trung tính hơi ấm nhưng không để toàn bộ bề mặt mang màu cam, nâu hoặc đỏ.
- Mỗi màn hình chỉ có một màu nhấn chính trong phần giao diện điều khiển. Màu nhấn biểu thị hành động chính, vùng được chọn hoặc một dữ kiện quan trọng; không dùng để tô mọi card, icon và nhãn.
- Chỉ dùng màu ngữ nghĩa khi có ý nghĩa xác định như thành công, cảnh báo, lỗi hoặc trạng thái hoạt động. Màu ngữ nghĩa cần đủ dịu để không cạnh tranh với nội dung.
- Duy trì ba vai trò chữ: chính, phụ và giảm nhấn. Không tạo nhiều sắc độ gần giống nhau cho cùng một vai trò.
- Văn bản thông thường cần đạt tỷ lệ tương phản tối thiểu 4.5:1; chữ lớn và thành phần đồ họa có tiêu chí riêng theo WCAG. Không dùng màu giảm nhấn cho nội dung quan trọng.
- Đường viền là hairline trung tính. Độ sâu chủ yếu đến từ chênh lệch bề mặt, phân cấp và khoảng trắng; bóng đổ chỉ dùng khi một thành phần thực sự nổi khỏi mặt phẳng.
- Không dùng gradient chuyển hue, gradient chữ, glow màu, radial wash, blob mờ, viền neon hoặc glass effect để tạo cảm giác hiện đại. Gradient trung tính rất nhẹ chỉ được dùng khi có lý do phân cấp bề mặt rõ ràng.

### 3. Icon và ký hiệu

- Dùng một bộ icon vector thống nhất trong toàn ứng dụng. Ưu tiên thư viện icon đã được chọn ở cấp dự án; nếu chưa có, chọn một bộ line icon và ghi nhận dependency trước khi sử dụng.
- Icon thường dùng cùng kích thước và độ dày nét. Kích thước 16–20 logical pixels phù hợp với phần lớn điều khiển; kích thước khác cần gắn với vai trò rõ ràng.
- Icon dùng màu của vai trò chữ tương ứng, không tự có màu trang trí.
- Các hàng có icon cần dùng cùng vùng chứa icon và khoảng cách đến nhãn để chữ luôn thẳng cột.
- Không dùng emoji thay icon điều hướng, trạng thái, hành động hoặc nhãn chức năng. Emoji chỉ được xuất hiện khi là nội dung người dùng gửi hoặc dữ liệu sản phẩm hỗ trợ.
- Bỏ icon nếu nó không giúp nhận biết hoặc thao tác. Không thêm icon vào mọi tiêu đề, card hay badge chỉ để lấp khoảng trống.

### 4. Nội dung giao diện

- Tiêu đề nêu đúng ngữ cảnh hoặc công việc người dùng đang thực hiện. Tránh lời chào chung chung hoặc tiêu đề có thể dùng cho mọi ứng dụng.
- Nhãn ngắn, trực tiếp và thống nhất. Placeholder chỉ mô tả dữ liệu cần nhập, không dùng câu quảng cáo.
- Dùng câu chữ bình tĩnh, cụ thể. Không dùng dấu chấm than, từ ngữ phóng đại, lời hứa không kiểm chứng hoặc nhãn tạo cảm giác khẩn cấp giả.
- Nhãn, tiêu đề, nút và caption không cần dấu chấm kết câu. Đoạn mô tả nhiều câu vẫn dùng dấu câu tiếng Việt bình thường.
- Số liệu minh họa phải hợp lý, nhất quán về đơn vị và định dạng. Không dùng số giả mang tính placeholder như 123456 hoặc nội dung giả vờ là kết quả Backend.
- Dữ liệu xem trước phải được nhận diện rõ là dữ liệu minh họa. Không hiển thị dữ liệu giả như hoạt động thật, trạng thái online thật hoặc kết quả đồng bộ đã xác nhận.
- Thông báo lỗi cần nêu điều gì đã xảy ra và bước tiếp theo người dùng có thể thực hiện. Không đổ lỗi cho người dùng.

### 5. Typography

- Chọn một họ chữ giao diện và duy trì nhất quán. Chỉ thêm họ chữ thứ hai khi có mục đích rõ ràng, chẳng hạn chữ mono cho mã, thời gian hoặc số liệu.
- Dùng một thang kích thước có giới hạn và hai trọng lượng chính 400, 500; 600 dành cho trường hợp nhấn mạnh thực sự. Phân cấp ưu tiên kích thước, khoảng cách và màu sắc thay vì tăng độ đậm liên tục.
- Dùng sentence case cho tiêu đề, nhãn và điều hướng. Tránh nhãn IN HOA kèm letter spacing rộng.
- Không dùng negative letter spacing cho chữ nhỏ. Nội dung nhỏ cần tăng khả năng đọc bằng kích thước, line-height hoặc độ tương phản.
- Số liệu có độ dài khác nhau cần căn chỉnh ổn định và thống nhất định dạng. Dùng tabular figures khi font hỗ trợ.
- Không dùng italic chỉ để nhấn mạnh. Dùng màu hoặc weight phù hợp.
- Tôn trọng text scaling của hệ điều hành. Không cố định chiều cao khiến nội dung bị cắt khi người dùng tăng cỡ chữ.

### 6. Bố cục và thích ứng thiết bị

Bố cục cần thay đổi theo lượng không gian thực tế, không chỉ phóng to hoặc thu nhỏ cùng một màn hình. Dùng LayoutBuilder, MediaQuery.sizeOf và các breakpoint được tập trung tại design system. Không rải các con số breakpoint khác nhau trong nhiều widget.

Các ngưỡng khởi đầu được khuyến nghị:

| Nhóm | Chiều rộng logical | Cách tổ chức |
|---|---:|---|
| Compact | dưới 600 | Một luồng nội dung chính, điều hướng dưới hoặc trang đẩy tiếp |
| Medium | 600–1023 | Navigation rail hoặc drawer; có thể hiển thị hai vùng nội dung nếu đủ chỗ |
| Expanded | từ 1024 | Điều hướng cấp ứng dụng và bố cục nhiều pane |
| Wide | từ 1440 | Có thể hiển thị panel thông tin bổ sung, giữ giới hạn chiều rộng nội dung |

Các ngưỡng là điểm bắt đầu. Mỗi màn hình phải được kiểm tra bằng kích thước và độ dài nội dung thực tế; có thể điều chỉnh khi có lý do được ghi nhận.

Đối với hội thoại, desktop có thể hiển thị danh sách, nội dung hội thoại và panel thông tin song song. Mobile ưu tiên một nhiệm vụ tại một thời điểm: danh sách chuyển sang màn hình hội thoại khi người dùng chọn. Đối với Workspace, desktop có thể giữ danh sách Workspace cạnh nội dung chi tiết; mobile dùng điều hướng cấp trang. Các thao tác quan trọng không được biến mất chỉ vì màn hình hẹp.

Không cố định chiều rộng nội dung khiến desktop có khoảng trắng lớn hoặc mobile bị tràn. Dùng Expanded, Flexible, ConstrainedBox, Wrap và scroll có chủ đích. Kiểm tra safe area, bàn phím ảo, landscape, cửa sổ thay đổi kích thước và split-screen.

### 7. Chi tiết thành phần và trạng thái tương tác

- Radius được chọn theo cấp thành phần: điều khiển nhỏ, hàng danh sách, card và panel. Không biến mọi thứ thành pill.
- Padding bên trong phải phù hợp với radius; thành phần lồng nhau cần giữ khoảng đệm và bán kính hợp lý.
- Badge chỉ dùng khi có một trạng thái cần nhận biết nhanh. Số đếm thông thường nên là văn bản phụ, không phải pill nhiều màu.
- Card chỉ dùng khi có một nhóm nội dung độc lập hoặc một vùng tương tác có ý nghĩa. Không bọc mọi đoạn văn hoặc hàng danh sách trong card.
- Trạng thái hover, focus, pressed, selected, disabled và loading phải có biểu hiện nhất quán. Hover không được là cách duy nhất để phát hiện một hành động.
- Kích thước vùng chạm cần đạt tối thiểu 48×48 logical pixels cho thao tác cảm ứng quan trọng. Khoảng cách giữa các điều khiển phải hạn chế thao tác nhầm.
- Hỗ trợ bàn phím, focus order, tooltip cho icon-only controls, semantic label và screen reader. Không truyền đạt trạng thái chỉ bằng màu sắc.
- Danh sách, bộ lọc, tab, menu, dialog và form phải thể hiện trạng thái rỗng, lỗi, đang tải và dữ liệu đầy đủ khi các trạng thái đó có trong nghiệp vụ.

### 8. Hình ảnh và nội dung trực quan

- Chỉ thêm hình ảnh khi hình ảnh truyền đạt thông tin, nhận diện sản phẩm hoặc giúp người dùng hiểu nội dung. Settings, danh sách và công cụ quản trị thường không cần hình trang trí.
- Ưu tiên hình ảnh sản phẩm, dữ liệu thật đã được phép sử dụng, avatar, tệp đính kèm hoặc đối tượng thuộc thế giới nghiệp vụ.
- Không dùng hình stock chung chung, robot, bộ não phát sáng, khối 3D, quả cầu gradient, nebula hoặc collage chỉ để lấp chỗ trống.
- Không đặt chữ, logo hoặc nút giả bên trong ảnh khi các nội dung đó có thể render bằng widget thực.
- Hình ảnh cần có kích thước, crop, loading placeholder, error fallback và semantic description phù hợp.
- Một màn hình có thể không cần hình ảnh nào. Không tạo visual chỉ để hoàn thành một khuôn mẫu thiết kế.

### 9. Chuyển động

- Chuyển động phải giải thích kết quả thao tác, hướng sự chú ý hoặc giúp người dùng nhận biết thay đổi trạng thái.
- Dùng một đường cong easing và một nhóm thời lượng nhất quán. Hover, pressed và toggle thường ngắn; sheet hoặc chuyển trang có thể dài hơn.
- Ưu tiên animate opacity và transform. Tránh animation liên tục không phục vụ trạng thái thật.
- Không dùng pulse, ping, breathing glow, parallax, bouncy overshoot hoặc nhiều hiệu ứng xuất hiện đồng thời để trang trí.
- Tôn trọng thiết lập giảm chuyển động của nền tảng. Nội dung và trạng thái phải rõ ràng ngay cả khi animation bị tắt.

## Quy tắc riêng cho sản phẩm giao tiếp và Workspace

### Hội thoại

Nội dung tin nhắn là trọng tâm; thanh điều hướng, danh sách và công cụ cần giữ yên tĩnh. Phân biệt tin gửi và tin nhận bằng vị trí, tên người gửi và nền trung tính, không chỉ bằng màu. Thời gian, trạng thái đã gửi/đã nhận/đã đọc và thông tin hiện diện cần xuất hiện đúng mức quan trọng.

Composer phải luôn tiếp cận được khi bàn phím mở, hỗ trợ nội dung dài, gửi bằng bàn phím và trạng thái gửi lỗi. Attachment, reply, reaction, edit, delete, mute và block cần tuân thủ permission và quy tắc nghiệp vụ. Không hiển thị nút thao tác như thể người dùng có quyền khi Backend chưa cấp quyền.

### Workspace

Workspace cần thể hiện rõ danh tính không gian, membership, role và quyền thao tác. Tách điều hướng cấp Workspace khỏi điều hướng cấp ứng dụng. Những thao tác quản trị như approve, kick, ban, gán role và thay đổi permission phải có xác nhận phù hợp và mô tả hậu quả.

Task cần làm rõ tiêu đề, người/role nhận việc, trạng thái, ưu tiên, thời gian bắt đầu, hạn hoàn thành, checklist và quan hệ phụ thuộc. Poll cần làm rõ số lựa chọn, trạng thái biểu quyết và thời điểm đóng. Reminder cần thể hiện người nhận, thời điểm và trạng thái gửi. Mention cần phân biệt user, role và toàn Workspace, đồng thời phản ánh permission thực tế.

### Quyền và trạng thái không khả dụng

Ẩn thao tác không có quyền chỉ khi việc ẩn không làm người dùng mất khả năng hiểu lý do. Với thao tác bị giới hạn, có thể hiển thị trạng thái disabled kèm giải thích nếu phù hợp. Backend luôn là nơi xác thực permission; trạng thái giao diện chỉ hỗ trợ trải nghiệm, không thay thế kiểm tra quyền phía máy chủ.

## Dấu hiệu giao diện cần loại bỏ

Trước khi nghiệm thu, rà soát toàn màn hình và sửa các dấu hiệu sau:

| Dấu hiệu | Hướng xử lý |
|---|---|
| Gradient tím-xanh, gradient chữ, glow hoặc nền blob | Thay bằng dải trung tính và một màu nhấn có ý nghĩa |
| Mọi bề mặt đều có màu hoặc viền nổi | Giữ chrome trung tính, chỉ làm nổi nội dung trọng tâm |
| Emoji dùng làm icon chức năng | Thay bằng icon vector cùng một bộ |
| Nhãn IN HOA, letter spacing rộng, heading quá đậm | Dùng sentence case và thang chữ giới hạn |
| Mỗi hàng/card có kích thước và khoảng cách khác nhau | Chuẩn hóa theo token và nhóm nội dung |
| Pill, badge, shadow và card xuất hiện dày đặc | Chỉ giữ thành phần có mục đích tương tác hoặc phân nhóm |
| Số liệu giả, placeholder sơ sài, copy quảng cáo | Dùng nội dung kiểm thử hợp lý và câu chữ cụ thể |
| Animation liên tục hoặc hiệu ứng không phản ánh trạng thái | Chỉ giữ chuyển động giải thích thao tác |
| Ảnh minh họa chung chung hoặc hình dựng thay UI thật | Dùng nội dung sản phẩm hoặc bỏ hình ảnh |
| Bố cục desktop chỉ là mobile phóng lớn | Tổ chức lại thành pane và cột theo tác vụ |
| Bố cục mobile là desktop thu nhỏ | Giữ một luồng đọc, điều hướng theo tầng và vùng chạm đủ lớn |
| Màn hình sạch nhưng không thể nhận diện sản phẩm | Bổ sung ngôn ngữ và chi tiết xuất phát từ nghiệp vụ thực tế |

## Design system và token

Mọi giá trị dùng chung cần được định nghĩa tập trung trong thư mục lib/core/theme/ hoặc thư mục design system được ghi nhận. Các token tối thiểu gồm:

- Color: page, surface, raised surface, selected surface, primary/secondary/muted text, border, accent và semantic colors.
- Spacing: lưới 4 logical pixels cùng các bậc được sử dụng thường xuyên.
- Typography: font family, scale, line height và weights.
- Radius: control, list row, card và panel.
- Dimensions: breakpoint, navigation rail, sidebar, composer và vùng nội dung.
- Motion: duration và curve dùng chung.

Không hardcode cùng một giá trị ở nhiều widget khi giá trị đó thể hiện một quy ước thiết kế. Giá trị đặc thù của nội dung có thể nằm tại widget nếu không phải token dùng chung.

Theme phải hỗ trợ light/dark khi sản phẩm đã triển khai hai chế độ. Khi chưa có đủ phạm vi để nghiệm thu dark theme, không tạo một bảng màu tối chưa được kiểm chứng chỉ để tuyên bố có hỗ trợ.

## Kiểm tra trước nghiệm thu

Mỗi màn hình cần được rà soát theo các câu hỏi sau:

- Người dùng có nhận biết được mục đích màn hình trong vài giây đầu không?
- Hành động chính có nổi bật mà không cần nhiều màu sắc hoặc badge không?
- Thông tin được nhóm theo quan hệ nghiệp vụ hay chỉ theo các card trang trí?
- Bố cục có phù hợp với mobile và desktop thay vì chỉ thay đổi kích thước không?
- Tất cả trạng thái quan trọng có được thể hiện và có nội dung hướng dẫn phù hợp không?
- Chữ, icon, vùng chạm, keyboard navigation và screen reader có thể sử dụng được không?
- Màu sắc, khoảng cách, radius, typography và motion có tuân theo token không?
- Dữ liệu minh họa có được phân biệt với dữ liệu Backend không?
- Giao diện có chi tiết nhận diện xuất phát từ sản phẩm thay vì khuôn mẫu chung không?
- Có bằng chứng runtime mobile và desktop cho đúng commit SHA không?

Nếu câu trả lời cho một tiêu chí quan trọng là chưa, ghi rõ vấn đề và trạng thái blocked trong checklist; không đánh dấu màn hình hoàn tất.

## Rà soát thay đổi trước khi hợp nhất

Đối chiếu ảnh runtime trước và sau thay đổi ở cùng viewport khi sửa màn hình hiện có. Người rà soát ghi rõ vị trí, biểu hiện, tác động đến tác vụ và cách xử lý của từng vấn đề. Sau khi loại bỏ các dấu hiệu rập khuôn, kiểm tra lại liệu giao diện còn thể hiện đặc trưng của sản phẩm giao tiếp hay có thể thay tên thành một sản phẩm bất kỳ mà vẫn phù hợp.

Mọi điều khiển nhìn như có thể thao tác phải có hành vi thực tế hoặc trạng thái không khả dụng được giải thích. Không đưa số lượng tệp, trạng thái hiện diện, thông báo hoặc kết quả gửi chưa có nguồn dữ liệu vào giao diện như dữ kiện đã xác nhận. Khi dùng dữ liệu xem trước, nhãn nhận diện phải xuất hiện cả ở màn hình được mở qua điều hướng cấp trang.

## Tham khảo và ghi nhận nguồn

Quy trình rà soát thị giác trong tài liệu này có tham khảo phương pháp và bộ tiêu chí của [unslop](https://github.com/heydamir/unslop), bao gồm các dấu hiệu giao diện sinh tự động thường gặp, thứ tự rà soát spacing, color, icons, copy, type, layout, details, visuals và motion, cùng cách đánh giá màn hình sau khi render. Nội dung trong repository được biên soạn lại để phù hợp Flutter, Dart, sản phẩm giao tiếp và yêu cầu nghiệm thu của dự án.

Nguồn tham khảo: [unslop repository](https://github.com/heydamir/unslop), [SKILL.md](https://github.com/heydamir/unslop/blob/main/skills/unslop/SKILL.md), [signs.md](https://github.com/heydamir/unslop/blob/main/skills/unslop/references/signs.md), [visuals.md](https://github.com/heydamir/unslop/blob/main/skills/unslop/references/visuals.md) và [tokens.md](https://github.com/heydamir/unslop/blob/main/skills/unslop/references/tokens.md). Tác giả nguồn unslop là Damir Sokolovsky ([@heydamir](https://github.com/heydamir)); tài liệu nguồn được công bố theo giấy phép [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/); phần tham khảo và ghi nhận nguồn được giữ để tôn trọng điều kiện ghi công của nguồn.
