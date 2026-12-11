import 'package:material_ui/material_ui.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:symmetrical_giggle/app/app_section.dart';
import 'package:symmetrical_giggle/app/rango_app.dart';
import 'package:symmetrical_giggle/core/theme/app_colors.dart';
import 'package:symmetrical_giggle/features/inbox/presentation/conversation_list.dart';
import 'package:symmetrical_giggle/features/inbox/presentation/conversation_view.dart';
import 'package:symmetrical_giggle/features/inbox/presentation/inbox_page.dart';
import 'package:symmetrical_giggle/features/workspaces/presentation/workspaces_page.dart';
import 'package:symmetrical_giggle/features/people/presentation/person_profile_panel.dart';

void main() {
  testWidgets('renders the desktop messaging workspace', (tester) async {
    tester.view.physicalSize = const Size(1440, 960);
    tester.view.devicePixelRatio = 1;
    addTearDown(tester.view.resetPhysicalSize);
    addTearDown(tester.view.resetDevicePixelRatio);

    await tester.pumpWidget(const RangoApp());
    await tester.pump(const Duration(milliseconds: 400));
    await tester.pump();

    expect(find.text('Tin nhắn'), findsWidgets);
    expect(find.text('Mai Anh'), findsWidgets);
    expect(find.text('Nhập nội dung tin nhắn'), findsOneWidget);
    expect(find.byType(NavigationRail), findsOneWidget);
  });

  testWidgets('uses focused navigation on compact screens', (tester) async {
    tester.view.physicalSize = const Size(390, 844);
    tester.view.devicePixelRatio = 1;
    addTearDown(tester.view.resetPhysicalSize);
    addTearDown(tester.view.resetDevicePixelRatio);

    await tester.pumpWidget(const RangoApp());
    await tester.pump(const Duration(milliseconds: 400));
    await tester.pump();

    expect(find.byType(NavigationBar), findsOneWidget);
    expect(find.byType(NavigationRail), findsNothing);
    expect(find.text('Tin nhắn'), findsWidgets);
  });

  testWidgets('opens a focused mobile conversation', (tester) async {
    tester.view.physicalSize = const Size(390, 844);
    tester.view.devicePixelRatio = 1;
    addTearDown(tester.view.resetPhysicalSize);
    addTearDown(tester.view.resetDevicePixelRatio);

    await tester.pumpWidget(const RangoApp());
    await tester.pump(const Duration(seconds: 2));
    await tester.pump();

    expect(find.byType(ConversationTile), findsNWidgets(4));
    await tester.tap(find.text('Mai Anh').first);
    await tester.pump(const Duration(milliseconds: 400));
    await tester.pump();

    expect(find.byTooltip('Quay lại danh sách'), findsOneWidget);
    expect(find.text('Nhập nội dung tin nhắn'), findsOneWidget);
    expect(
      find.descendant(
        of: find.byType(ConversationPage),
        matching: find.text('Dữ liệu xem trước'),
      ),
      findsOneWidget,
    );
  });

  testWidgets('shows conversation presence only on the avatar', (tester) async {
    tester.view.physicalSize = const Size(390, 844);
    tester.view.devicePixelRatio = 1;
    addTearDown(tester.view.resetPhysicalSize);
    addTearDown(tester.view.resetDevicePixelRatio);

    await tester.pumpWidget(const RangoApp());
    await tester.pump(const Duration(seconds: 2));
    await tester.pump();

    await tester.tap(find.text('Mai Anh').first);
    await tester.pump(const Duration(milliseconds: 400));
    await tester.pump();

    final conversationView = find.byType(ConversationView);
    expect(conversationView, findsOneWidget);
    expect(
      find.descendant(
        of: conversationView,
        matching: find.byIcon(Icons.circle),
      ),
      findsNothing,
    );
    expect(
      find.descendant(
        of: conversationView,
        matching: find.text('Đang hoạt động'),
      ),
      findsOneWidget,
    );
  });

  testWidgets('sends a message in preview mode', (tester) async {
    tester.view.physicalSize = const Size(1440, 960);
    tester.view.devicePixelRatio = 1;
    addTearDown(tester.view.resetPhysicalSize);
    addTearDown(tester.view.resetDevicePixelRatio);

    await tester.pumpWidget(const RangoApp());
    await tester.pump(const Duration(milliseconds: 400));
    await tester.pump();

    await tester.enterText(find.byType(TextField).last, 'Tin nhắn kiểm thử');
    await tester.tap(find.byIcon(Icons.arrow_upward));
    await tester.pump(const Duration(milliseconds: 400));
    await tester.pump();

    expect(find.text('Tin nhắn kiểm thử'), findsOneWidget);
  });

  testWidgets('switches to the workspace feature', (tester) async {
    tester.view.physicalSize = const Size(1440, 960);
    tester.view.devicePixelRatio = 1;
    addTearDown(tester.view.resetPhysicalSize);
    addTearDown(tester.view.resetDevicePixelRatio);

    await tester.pumpWidget(const RangoApp());
    await tester.pump(const Duration(milliseconds: 400));
    await tester.pump();

    await tester.tap(find.byIcon(Icons.workspaces_outline));
    await tester.pump(const Duration(milliseconds: 400));
    await tester.pump();

    expect(find.text('Không gian cộng tác của bạn'), findsOneWidget);
    expect(find.text('Engineering'), findsOneWidget);
  });

  testWidgets('switches workspace detail tabs', (tester) async {
    tester.view.physicalSize = const Size(390, 844);
    tester.view.devicePixelRatio = 1;
    addTearDown(tester.view.resetPhysicalSize);
    addTearDown(tester.view.resetDevicePixelRatio);

    await tester.pumpWidget(const RangoApp());
    await tester.pump(const Duration(milliseconds: 400));
    await tester.pump();

    await tester.tap(find.byIcon(Icons.workspaces_outline));
    await tester.pump(const Duration(milliseconds: 400));
    await tester.pump();

    await tester.tap(find.text('Sản phẩm').first);
    await tester.pump(const Duration(milliseconds: 400));
    await tester.pump();

    await tester.pumpAndSettle();
    final detail = find.byType(WorkspaceDetailPage);
    expect(detail, findsOneWidget);
    final description = find.descendant(
      of: detail,
      matching: find.text('Thiết kế, nghiên cứu và phát triển sản phẩm'),
    );
    final previewNotice = find.descendant(
      of: detail,
      matching: find.text('Dữ liệu xem trước'),
    );
    expect(description, findsOneWidget);
    expect(previewNotice, findsOneWidget);
    expect(
      tester.getRect(previewNotice).top,
      greaterThanOrEqualTo(tester.getRect(description).bottom),
    );
    Finder tab(String label) =>
        find.descendant(of: detail, matching: find.widgetWithText(Tab, label));
    Finder content(String label) =>
        find.descendant(of: detail, matching: find.text(label));

    expect(tab('Tổng quan'), findsOneWidget);
    await tester.ensureVisible(tab('Công việc'));
    await tester.tap(tab('Công việc'));
    await tester.pumpAndSettle();

    expect(content('Danh sách công việc'), findsOneWidget);
    final checkbox = find
        .descendant(of: detail, matching: find.byType(Checkbox))
        .first;
    await tester.ensureVisible(checkbox);
    await tester.pumpAndSettle();
    expect(checkbox.hitTestable(), findsOneWidget);
    await tester.tap(checkbox);
    await tester.pumpAndSettle();
    expect(tester.widget<Checkbox>(checkbox).value, isTrue);

    await tester.ensureVisible(tab('Thành viên'));
    await tester.tap(tab('Thành viên'));
    await tester.pumpAndSettle();

    await tester.ensureVisible(content('Mai Anh'));
    await tester.pumpAndSettle();
    expect(content('Mai Anh').hitTestable(), findsOneWidget);
  });

  testWidgets('opens the requested preview section', (tester) async {
    tester.view.physicalSize = const Size(1440, 960);
    tester.view.devicePixelRatio = 1;
    addTearDown(tester.view.resetPhysicalSize);
    addTearDown(tester.view.resetDevicePixelRatio);

    await tester.pumpWidget(
      const RangoApp(initialSection: AppSection.workspaces),
    );
    await tester.pump(const Duration(milliseconds: 400));
    await tester.pump();

    expect(find.text('Không gian cộng tác của bạn'), findsOneWidget);
  });

  testWidgets('filters the people directory', (tester) async {
    tester.view.physicalSize = const Size(1440, 960);
    tester.view.devicePixelRatio = 1;
    addTearDown(tester.view.resetPhysicalSize);
    addTearDown(tester.view.resetDevicePixelRatio);

    await tester.pumpWidget(const RangoApp());
    await tester.pump(const Duration(milliseconds: 400));
    await tester.pump();

    await tester.tap(find.byIcon(Icons.people_outline));
    await tester.pump(const Duration(milliseconds: 400));
    await tester.pump();

    final peopleList = find.byType(ListView);
    expect(peopleList, findsOneWidget);
    expect(tester.getSize(peopleList).width, lessThanOrEqualTo(760));

    await tester.enterText(find.byType(TextField), 'Thảo');
    await tester.pump(const Duration(milliseconds: 400));
    await tester.pump();

    expect(find.text('Thảo Nguyễn'), findsOneWidget);
    expect(find.text('Minh Nguyễn'), findsNothing);
  });

  testWidgets('opens a mobile preview profile with local moderation actions', (
    tester,
  ) async {
    tester.view.physicalSize = const Size(390, 844);
    tester.view.devicePixelRatio = 1;
    addTearDown(tester.view.resetPhysicalSize);
    addTearDown(tester.view.resetDevicePixelRatio);
    await tester.pumpWidget(const RangoApp(initialSection: AppSection.people));
    await tester.pumpAndSettle();

    final profileAction = find.byWidgetPredicate(
      (widget) =>
          widget is Semantics &&
          widget.properties.label ==
              'Mở hồ sơ của Mai Anh, Product designer, 8 bạn chung, Đang hoạt động',
    );
    expect(profileAction, findsOneWidget);
    await tester.tap(profileAction);
    await tester.pumpAndSettle();

    expect(find.byType(PersonProfilePanel), findsOneWidget);
    expect(
      find.text(
        'Các thao tác bên dưới chỉ thay đổi bản xem trước trong phiên này. '
        'Chưa có yêu cầu nào được gửi đến Backend.',
      ),
      findsOneWidget,
    );

    await tester.tap(find.widgetWithText(OutlinedButton, 'Tắt tiếng'));
    await tester.pumpAndSettle();
    await tester.tap(find.text('8 giờ'));
    await tester.pumpAndSettle();

    expect(find.text('Đã tắt tiếng: 8 giờ (bản xem trước)'), findsOneWidget);

    await tester.tap(find.widgetWithText(OutlinedButton, 'Chặn'));
    await tester.pumpAndSettle();
    await tester.tap(find.text('Xác nhận chặn'));
    await tester.pumpAndSettle();

    expect(find.text('Đã chặn (bản xem trước)'), findsOneWidget);
  });

  testWidgets('opens a desktop preview profile from the preview route', (
    tester,
  ) async {
    tester.view.physicalSize = const Size(1440, 960);
    tester.view.devicePixelRatio = 1;
    addTearDown(tester.view.resetPhysicalSize);
    addTearDown(tester.view.resetDevicePixelRatio);

    await tester.pumpWidget(
      const RangoApp(initialSection: AppSection.people, initialPersonId: 'mai'),
    );
    await tester.pumpAndSettle();

    expect(find.byType(Dialog), findsOneWidget);
    final dialog = tester.widget<Dialog>(find.byType(Dialog));
    expect(dialog.backgroundColor, AppColors.surface);
    expect(dialog.surfaceTintColor, Colors.transparent);
    expect(find.byType(PersonProfilePanel), findsOneWidget);
    expect(find.text('Quan hệ xã hội'), findsOneWidget);
    expect(find.text('Đóng hồ sơ'), findsOneWidget);
  });
}
