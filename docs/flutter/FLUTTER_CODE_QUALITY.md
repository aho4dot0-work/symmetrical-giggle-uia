# Nguyên tắc chất lượng mã nguồn Flutter

## Mục đích

Tài liệu này quy định tiêu chuẩn tổ chức, viết, kiểm thử và bảo trì mã Dart/Flutter. Mục tiêu là giúp mã nguồn dễ đọc, dễ thay đổi, dễ kiểm chứng và có thể mở rộng theo nhu cầu thực tế của sản phẩm.

Áp dụng cho lib/, test/, integration_test/, cấu hình build, dependency và các công cụ hỗ trợ Flutter. Các nguyên tắc giao diện và trải nghiệm người dùng được trình bày trong [Nguyên tắc thiết kế giao diện Flutter](FLUTTER_INTERFACE_DESIGN_PRINCIPLES.md).

## Nguyên tắc nền tảng

### Ưu tiên khả năng đọc

Mã nguồn được viết để người phát triển tiếp theo có thể hiểu mục đích và giới hạn của nó. Tên class, method, biến và file cần diễn đạt vai trò nghiệp vụ hoặc kỹ thuật cụ thể. Tránh viết tắt khó hiểu, tên chung chung như data, manager, helper, common hoặc utils khi có thể mô tả trách nhiệm rõ hơn.

Một hàm cần có tên thể hiện hành động, đầu vào và kết quả. Một biến cần mô tả giá trị được lưu giữ. Boolean nên dùng tiền tố mang ý nghĩa như is, has, can, should hoặc was. Tránh phủ định kép và tên khiến người đọc phải mở phần thân mới hiểu mục đích.

Mỗi biểu thức cần có độ phức tạp phù hợp với phạm vi. Điều kiện dài nên được đặt tên thành predicate hoặc tách thành nhánh có ý nghĩa. Hạn chế lồng nhiều tầng if, for, try và callback; dùng early return khi giúp luồng xử lý rõ hơn.

### Mỗi thành phần có một trách nhiệm chính

Một class, widget, controller, repository hoặc service cần có một lý do thay đổi chính. Nếu một widget vừa dựng giao diện, gọi HTTP, phân tích JSON, kiểm tra permission và điều phối nghiệp vụ, cần tách trách nhiệm về đúng lớp.

Hàm và widget nên ngắn vừa đủ để người đọc nắm được một mục đích. Không đặt giới hạn số dòng cứng nhắc; tách khi một đoạn mã có tên gọi, quy tắc hoặc hành vi độc lập. Không tách những đoạn nhỏ một cách máy móc khiến luồng xử lý bị phân mảnh.

### Tránh lặp nhưng không tạo trừu tượng sớm

Đưa logic dùng chung vào một thành phần khi có ít nhất hai hoặc nhiều nơi thực sự cần cùng một hành vi và cùng một quy tắc. Không tạo framework, base class, factory hoặc generic helper chỉ để tránh một vài dòng lặp đơn giản.

Khi hai đoạn mã trông giống nhau nhưng có ý nghĩa nghiệp vụ khác nhau, giữ chúng độc lập cho đến khi có căn cứ xác định cùng một quy tắc. Trừu tượng hóa cần giảm chi phí thay đổi, không làm người đọc phải đi qua nhiều lớp gián tiếp.

### Giảm phụ thuộc và giữ ranh giới

Các module cần phụ thuộc vào hợp đồng ổn định, không phụ thuộc trực tiếp vào chi tiết triển khai của module khác. Hướng phụ thuộc đi từ lớp ngoài vào hợp đồng của lớp trong. Domain không phụ thuộc Flutter, HTTP, JSON hoặc package lưu trữ.

Không truy cập trực tiếp BuildContext, widget state hoặc controller giao diện từ domain. Không đặt quy tắc nghiệp vụ trong build(), callback UI hoặc model JSON. Không cho repository phụ thuộc vào widget.

## Hợp đồng hành vi và cách tổ chức hàm

Tách truy vấn đọc dữ liệu khỏi lệnh thay đổi trạng thái khi có thể. Hàm thực hiện lệnh cần thể hiện kết quả thành công hoặc thất bại bằng kiểu trả về rõ ràng. Hạn chế tham số boolean làm thay đổi toàn bộ ý nghĩa của một hàm; ưu tiên các thao tác có tên cụ thể. Giữ cùng mức trừu tượng trong một hàm và ưu tiên luồng đọc từ mục tiêu đến chi tiết.

Chú thích giải thích lý do, ràng buộc hoặc quyết định khó nhận biết từ mã. Không dùng chú thích để bù cho tên thiếu rõ ràng, lưu mã đã bỏ hoặc lặp lại câu lệnh. Khi sửa lỗi, viết kiểm thử tái hiện hành vi sai, sửa nguyên nhân và tái cấu trúc trong phạm vi kiểm thử bảo vệ. Kiểm thử cần nhanh, độc lập, lặp lại được, có kết quả xác định và được viết cùng thay đổi.

Mỗi yêu cầu bất đồng bộ cần giữ định danh tài nguyên và thế hệ yêu cầu. Kết quả tải hội thoại cũ không được ghi vào hội thoại mới, kể cả khi người dùng chuyển qua lại nhanh. Kết quả gửi chỉ cập nhật hội thoại đích; bản nháp không bị xóa nếu người dùng đã chuyển hội thoại hoặc nhập nội dung mới. Sau khi dispose, bỏ qua kết quả và không phát thông báo trạng thái. Kiểm thử hồi quy cần chủ động đảo thứ tự hoàn tất của các Future.

## SOLID trong ứng dụng Flutter

| Nguyên tắc | Cách áp dụng |
|---|---|
| Single Responsibility | Widget trình bày một vùng giao diện; controller điều phối một luồng trạng thái; repository chịu trách nhiệm truy xuất dữ liệu theo một miền |
| Open/Closed | Mở rộng bằng hợp đồng, composition và widget con; tránh sửa nhiều nhánh điều kiện khi thêm một biến thể |
| Liskov Substitution | Triển khai interface phải giữ đúng hành vi, tiền điều kiện và kết quả đã cam kết; không dùng subclass để thay đổi ý nghĩa hợp đồng |
| Interface Segregation | Chia hợp đồng theo nhu cầu thực tế; không bắt một lớp triển khai các phương thức không liên quan |
| Dependency Inversion | Application phụ thuộc vào interface; data layer cung cấp adapter; dependency được truyền qua constructor hoặc composition root |

Không cần tạo interface cho mọi class. Chỉ tạo abstraction tại ranh giới có khả năng thay đổi, cần kiểm thử độc lập hoặc có nhiều implementation thực tế.

## Cấu trúc phân lớp

Tổ chức theo feature và phân lớp bên trong feature. Cấu trúc cần phản ánh trách nhiệm thực tế, không tạo thư mục rỗng để tuân theo sơ đồ.

- app/: composition root, router và khởi tạo dependency.
- core/: cấu hình, lỗi dùng chung, network, theme và widget thực sự dùng chung.
- features/<feature>/domain/: entity, value object và repository contract.
- features/<feature>/application/: use case, controller và điều phối trạng thái.
- features/<feature>/data/: DTO, datasource và repository implementation.
- features/<feature>/presentation/: page và widget của feature.

### Presentation

Presentation chứa page, widget và thành phần điều khiển nhập liệu. Widget nhận dữ liệu qua constructor hoặc state interface, phát hành sự kiện người dùng và trình bày trạng thái. Widget không tự tạo HTTP request, đọc token, giải mã response hoặc thực thi quy tắc nghiệp vụ.

build() cần thuần về mặt trình bày: cùng state đầu vào phải tạo cùng cấu trúc UI. Không gọi API, ghi dữ liệu, tạo timer hoặc thay đổi trạng thái nghiệp vụ trong build().

### Application

Application điều phối use case, quản lý trạng thái màn hình và gọi các hợp đồng domain. Controller hoặc state notifier cần giữ một phạm vi trạng thái rõ ràng. Không tạo một controller toàn cục chứa trạng thái của mọi feature.

### Domain

Domain chứa entity, value object, quy tắc nghiệp vụ ở phía client khi cần và hợp đồng repository. Domain không phụ thuộc package:flutter, widget, BuildContext, HTTP client hoặc JSON serialization.

Không sao chép quy tắc bảo mật và permission của Backend thành cơ chế có thẩm quyền ở client. Client có thể dùng thông tin permission để điều chỉnh trải nghiệm; Backend vẫn phải xác thực mọi thao tác.

### Data

Data chứa DTO, datasource và repository implementation. Việc ánh xạ JSON sang model và model sang entity nằm trong data layer. Không để DTO của API trở thành kiểu dữ liệu xuyên suốt presentation và domain nếu hai mô hình có mục đích khác nhau.

## Design system dependencies

Ứng dụng dùng Material UI qua package standalone material_ui. Không thêm import package:flutter/material.dart vào mã nguồn mới; Flutter 3.50 đã deprecate thư viện Material nằm trong framework. Khi nâng phiên bản material_ui, kiểm tra changelog, API thay đổi, dependency graph, license và chạy đầy đủ phân tích, kiểm thử, build Web cùng nghiệm thu runtime.

Các kiểu giao diện như Color, ThemeData và Widget không được đưa vào domain. Token và cách ánh xạ màu nằm trong presentation/design system; domain chỉ lưu dữ liệu trung lập với nền tảng.

## Widget và composition

- Ưu tiên widget nhỏ, bất biến và có constructor rõ ràng.
- Đưa các widget con có ý nghĩa vào class riêng thay vì tạo một build() dài chứa nhiều tầng widget không có tên.
- Dùng const khi có thể để biểu thị phần giao diện không thay đổi.
- Truyền dữ liệu và callback tường minh qua constructor. Tránh biến toàn cục có thể thay đổi hoặc truy cập singleton ẩn.
- Dùng Key ổn định cho phần tử có danh tính khi danh sách thay đổi thứ tự hoặc state cần giữ qua rebuild.
- Không tạo một widget wrapper chỉ chuyển tiếp mọi thuộc tính mà không bổ sung ý nghĩa hoặc hành vi.
- Không gom mọi widget vào một file common.dart, helpers.dart hoặc widgets.dart; đặt file theo feature và trách nhiệm.
- Không dùng dynamic nếu kiểu tĩnh hoặc sealed model có thể biểu đạt dữ liệu.

## Quản lý trạng thái

Chọn công cụ quản lý trạng thái theo độ phức tạp của feature và khả năng kiểm thử. setState phù hợp với trạng thái cục bộ của một widget. ValueNotifier, ChangeNotifier hoặc giải pháp state management đã được chọn có thể dùng khi trạng thái cần chia sẻ qua nhiều widget hoặc có vòng đời rõ ràng.

Không đưa toàn bộ ứng dụng vào một notifier duy nhất. Không lưu trạng thái có thể tính trực tiếp từ state khác nếu việc tính lại đơn giản và không gây chi phí đáng kể. Trạng thái loading, data, empty và error cần biểu diễn tường minh; không dùng nhiều boolean độc lập tạo ra tổ hợp trạng thái mâu thuẫn.

Controller cần có API thao tác rõ ràng, không phơi bày collection có thể sửa trực tiếp. Dispose controller, stream subscription, text controller và animation controller theo đúng vòng đời. Không giữ BuildContext trong controller.

## API, dữ liệu và lỗi

- Địa chỉ Backend, timeout và cấu hình môi trường đi qua một nơi tập trung. Không hardcode host production trong feature.
- Access token và refresh token được lưu bằng giải pháp lưu trữ an toàn phù hợp nền tảng. Không ghi token, mật khẩu, nội dung riêng tư hoặc thông tin định danh nhạy cảm vào log.
- HTTP client và datasource phải có timeout, xử lý lỗi mạng, mã HTTP, response sai định dạng và hủy request khi vòng đời yêu cầu.
- DTO cần phản ánh hợp đồng API; trường bắt buộc và trường nullable phải được phân biệt.
- Repository trả về kiểu kết quả có ý nghĩa hoặc lỗi miền đã chuẩn hóa. Không để widget phân tích chuỗi exception hoặc mã HTTP.
- Phân biệt lỗi xác thực, permission, tài nguyên không tồn tại, xung đột nghiệp vụ, lỗi mạng và lỗi máy chủ.
- Không retry thao tác ghi một cách mù quáng. Chỉ retry khi thao tác có tính idempotent hoặc có cơ chế chống tạo trùng phù hợp.
- Khi mất kết nối, dữ liệu cũ phải được nhận diện là dữ liệu chưa đồng bộ. Không hiển thị trạng thái gửi thành công trước khi Backend xác nhận.
- Không tự suy ra permission, membership, trạng thái block/mute hoặc trạng thái message từ dữ liệu thiếu. Dùng hợp đồng Backend và thể hiện trạng thái chưa xác định khi cần.

## Bất đồng bộ và vòng đời

- Dùng async/await với luồng lỗi có thể đọc được.
- Xử lý lỗi tại ranh giới phù hợp; không nuốt exception hoặc chỉ in ra console.
- Kiểm tra mounted trước khi sử dụng BuildContext sau một lần await trong State.
- Hủy stream, subscription, timer, request và controller khi không còn cần thiết.
- Nếu cố ý không chờ Future, phải thể hiện rõ ý định và đảm bảo lỗi được xử lý.
- Không cập nhật state sau khi controller đã dispose.
- Không tạo side effect trong getter, constructor widget hoặc build().

## Hiệu năng

- Dùng ListView.builder, sliver hoặc pagination cho danh sách có thể dài.
- Giữ widget subtree ổn định; dùng const và chia nhỏ vùng rebuild khi có lợi.
- Tránh tính toán nặng, parse dữ liệu lớn hoặc đọc file trong build().
- Không tạo animation controller, stream hoặc object tốn kém ở mỗi lần rebuild.
- Ảnh cần giới hạn kích thước hiển thị, cache hợp lý và xử lý loading/error.
- Chỉ tối ưu dựa trên dấu hiệu đo được hoặc chi phí có thể xác định; không làm mã khó đọc chỉ vì tối ưu giả định.

## Kiểm thử

Mỗi feature cần có kiểm thử tương ứng với trách nhiệm của các lớp:

- Unit test cho entity, use case, controller và logic chuyển trạng thái.
- Repository test cho ánh xạ dữ liệu, phân trang, lỗi và điều kiện retry.
- Widget test cho nội dung, trạng thái, điều hướng, kích thước màn hình, thao tác bàn phím và accessibility cơ bản.
- Integration test cho luồng nhiều màn hình, xác thực, giao tiếp Backend và các hành trình quan trọng.
- Regression test cho lỗi đã được sửa.

Test phải xác nhận hành vi quan sát được, không phụ thuộc chi tiết triển khai không liên quan. Dữ liệu test cần ổn định, có tên dễ hiểu và không dùng tài khoản hoặc dữ liệu cá nhân thật.

Không thay kiểm thử runtime bằng ảnh mockup. Golden test hữu ích cho phát hiện thay đổi pixel, nhưng không thay thế nghiệm thu ứng dụng đang chạy trên mobile và desktop.

## Quy tắc Dart và static analysis

- Tuân theo dart format và flutter_lints.
- Không để warning hoặc error trong flutter analyze.
- Khai báo kiểu trả về rõ ràng cho API công khai và hàm có logic đáng kể.
- Ưu tiên final, const, immutable model và named parameter cho constructor có nhiều tham số.
- Không dùng print() trong mã ứng dụng. Dùng logging abstraction có kiểm soát và loại trừ bí mật.
- Không để TODO không có ngữ cảnh. TODO cần nêu lý do, phạm vi và điều kiện xử lý.
- Không tắt lint ở cấp file hoặc dòng nếu chưa có lý do cụ thể và chú thích giải thích.
- Dependency mới phải có mục đích, được kiểm tra mức độ duy trì, giấy phép, kích thước và tác động lên nền tảng.
- Không thêm package chỉ để thay thế một vài dòng code đơn giản nếu chi phí phụ thuộc lớn hơn lợi ích.

## Chống overengineering

Chọn giải pháp nhỏ nhất đáp ứng yêu cầu hiện tại mà vẫn giữ được ranh giới và khả năng mở rộng hợp lý. Không tạo nhiều lớp chuyển tiếp, interface trùng lặp, base widget, global event bus hoặc dependency injection container phức tạp nếu ứng dụng chưa cần.

Ngược lại, không gom toàn bộ feature vào một file, không để UI gọi API trực tiếp và không sao chép logic nghiệp vụ giữa các màn hình để tiết kiệm cấu trúc ban đầu. Mọi abstraction cần giải quyết một vấn đề cụ thể và có thể được giải thích bằng một câu.

## Điều kiện hoàn tất một thay đổi

Một thay đổi mã nguồn Flutter chỉ hoàn tất khi:

1. Tên và cấu trúc phản ánh đúng trách nhiệm.
2. Không làm rò rỉ logic nghiệp vụ vào widget hoặc phụ thuộc xuyên lớp.
3. Trạng thái loading, empty, success và error được xử lý theo phạm vi chức năng.
4. Không có lỗi hoặc warning từ flutter analyze.
5. Unit test và widget test phù hợp đã chạy đạt.
6. Integration test được bổ sung khi thay đổi hành trình hoặc tích hợp.
7. Giao diện được kiểm tra trên mobile và desktop theo [quy trình nghiệm thu](FLUTTER_DESIGN.md).
8. Ảnh runtime, checklist và commit SHA được lưu theo đúng quy định.
9. Dependency, tài liệu và cấu hình CI được cập nhật khi phạm vi thay đổi yêu cầu.
10. Những phần chưa kiểm chứng được ghi rõ; không dùng trạng thái hoàn thành cho phần còn thiếu.
