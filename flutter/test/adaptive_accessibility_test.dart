import 'package:flutter/services.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:material_ui/material_ui.dart';
import 'package:symmetrical_giggle/app/app_section.dart';
import 'package:symmetrical_giggle/app/rango_app.dart';
import 'package:symmetrical_giggle/core/design/avatar_tone.dart';
import 'package:symmetrical_giggle/core/theme/app_theme.dart';
import 'package:symmetrical_giggle/features/inbox/application/inbox_controller.dart';
import 'package:symmetrical_giggle/features/inbox/domain/conversation.dart';
import 'package:symmetrical_giggle/features/inbox/domain/inbox_repository.dart';
import 'package:symmetrical_giggle/features/inbox/presentation/conversation_view.dart';
import 'package:symmetrical_giggle/features/inbox/presentation/inbox_page.dart';
import 'package:symmetrical_giggle/features/workspaces/presentation/workspaces_page.dart';

void setViewport(WidgetTester tester, Size size) {
  tester.view.physicalSize = size;
  tester.view.devicePixelRatio = 1;
  addTearDown(tester.view.resetPhysicalSize);
  addTearDown(tester.view.resetDevicePixelRatio);
}

Future<void> openMobileConversation(WidgetTester tester) async {
  await tester.pumpWidget(const RangoApp());
  await tester.pumpAndSettle();
  await tester.tap(find.text('Mai Anh').first);
  await tester.pumpAndSettle();
  expect(find.byType(ConversationPage), findsOneWidget);
}

class _FailingInboxRepository implements InboxRepository {
  @override
  Future<ConversationPageData> loadConversations({
    int page = 0,
    int size = 20,
  }) async => ConversationPageData(
    items: const [
      Conversation(
        id: 'conversation',
        name: 'Mai Anh',
        initials: 'MA',
        preview: 'Tin nhắn xem trước',
        updatedAt: '09:42',
        subtitle: 'Đang hoạt động',
        avatarTone: AvatarTone.rose,
      ),
    ],
    page: page,
    size: size,
    totalElements: 1,
  );

  @override
  Future<MessagePage> loadMessages(
    String conversationId, {
    int page = 0,
    int size = 50,
  }) async => MessagePage(
    items: const [],
    page: page,
    size: size,
    totalElements: 0,
  );

  @override
  Future<ChatMessage> sendMessage({
    required String conversationId,
    required String text,
    required String clientMessageId,
  }) async {
    throw StateError('Preview send failure');
  }

  @override
  void dispose() {}
}

void main() {
  testWidgets('preserves the conversation draft across viewport changes', (
    tester,
  ) async {
    setViewport(tester, const Size(1440, 960));
    await tester.pumpWidget(const RangoApp());
    await tester.pumpAndSettle();
    await tester.enterText(find.byType(TextField).last, 'Bản nháp');
    tester.view.physicalSize = const Size(390, 844);
    await tester.pumpAndSettle();

    expect(find.byType(NavigationBar), findsOneWidget);
    await tester.tap(find.text('Mai Anh').first);
    await tester.pumpAndSettle();
    expect(find.text('Bản nháp'), findsOneWidget);
    expect(tester.takeException(), isNull);

    tester.view.physicalSize = const Size(844, 390);
    await tester.pumpAndSettle();
    expect(find.text('Bản nháp'), findsOneWidget);
    expect(find.byTooltip('Gửi tin nhắn').hitTestable(), findsOneWidget);
    expect(tester.takeException(), isNull);
  });

  testWidgets('keeps the composer reachable with the keyboard inset', (
    tester,
  ) async {
    setViewport(tester, const Size(390, 844));
    addTearDown(tester.view.resetViewInsets);
    await openMobileConversation(tester);
    final composer = find.byType(TextField);
    await tester.enterText(composer, 'Tin nhắn bàn phím');
    tester.view.viewInsets = const FakeViewPadding(bottom: 300);
    await tester.pumpAndSettle();

    final send = find.byTooltip('Gửi tin nhắn');
    expect(send.hitTestable(), findsOneWidget);
    expect(tester.getRect(send).bottom, lessThanOrEqualTo(544));
    expect(tester.getSize(send).height, greaterThanOrEqualTo(48));
    expect(tester.getSize(send).width, greaterThanOrEqualTo(48));
    expect(
      tester.widget<EditableText>(find.byType(EditableText)).focusNode.hasFocus,
      isTrue,
    );
    await tester.testTextInput.receiveAction(TextInputAction.send);
    await tester.pumpAndSettle();

    expect(find.text('Tin nhắn bàn phím'), findsOneWidget);
    expect(tester.widget<TextField>(composer).controller!.text, isEmpty);
    expect(tester.takeException(), isNull);
  });

  testWidgets('exposes a named send action in the semantics tree', (
    tester,
  ) async {
    setViewport(tester, const Size(390, 844));
    final semantics = tester.ensureSemantics();
    try {
      await openMobileConversation(tester);

      expect(find.bySemanticsLabel('Gửi tin nhắn'), findsOneWidget);
      expect(find.byTooltip('Quay lại danh sách'), findsOneWidget);
    } finally {
      semantics.dispose();
    }
  });

  testWidgets('keeps compact messaging usable at larger text scale', (
    tester,
  ) async {
    setViewport(tester, const Size(390, 844));
    tester.platformDispatcher.textScaleFactorTestValue = 1.5;
    addTearDown(tester.platformDispatcher.clearTextScaleFactorTestValue);
    await tester.pumpWidget(const RangoApp());
    await tester.pumpAndSettle();
    expect(find.byType(NavigationBar), findsOneWidget);
    expect(tester.getSize(find.byType(NavigationBar)).height, greaterThan(80));
    expect(tester.takeException(), isNull);

    await tester.tap(find.text('Mai Anh').first);
    await tester.pumpAndSettle();
    expect(find.byType(ConversationPage), findsOneWidget);
    expect(find.byTooltip('Gửi tin nhắn').hitTestable(), findsOneWidget);
    expect(find.text('Dữ liệu xem trước'), findsOneWidget);
    final layoutException = tester.takeException();
    expect(
      layoutException,
      isNull,
      reason: layoutException is FlutterError
          ? layoutException.toStringDeep()
          : '$layoutException',
    );
  });
  testWidgets('supports keyboard traversal between desktop sections', (
    tester,
  ) async {
    setViewport(tester, const Size(1440, 960));
    await tester.pumpWidget(const RangoApp());
    await tester.pumpAndSettle();

    await tester.sendKeyEvent(LogicalKeyboardKey.tab);
    await tester.sendKeyEvent(LogicalKeyboardKey.tab);
    await tester.sendKeyEvent(LogicalKeyboardKey.enter);
    await tester.pumpAndSettle();

    expect(find.text('Không gian cộng tác của bạn'), findsOneWidget);
    expect(tester.takeException(), isNull);
  });

  testWidgets('keeps workspace and people usable at 200 percent text scale', (
    tester,
  ) async {
    setViewport(tester, const Size(360, 800));
    tester.platformDispatcher.textScaleFactorTestValue = 2;
    addTearDown(tester.platformDispatcher.clearTextScaleFactorTestValue);
    final semantics = tester.ensureSemantics();

    try {
      await tester.pumpWidget(
        const RangoApp(initialSection: AppSection.workspaces),
      );
      await tester.pumpAndSettle();

      await tester.tap(find.text('Sản phẩm').first);
      await tester.pumpAndSettle();
      expect(find.byType(WorkspaceDetailPage), findsOneWidget);

      final tasksTab = find.widgetWithText(Tab, 'Công việc');
      await tester.ensureVisible(tasksTab);
      await tester.pumpAndSettle();
      await tester.tap(tasksTab);
      await tester.pumpAndSettle();

      expect(find.text('Danh sách công việc'), findsOneWidget);
      final taskList = find.byType(ListView).last;
      await tester.drag(taskList, const Offset(0, -400));
      await tester.pumpAndSettle();

      final checkboxes = find.byType(Checkbox);
      expect(checkboxes, findsWidgets);
      expect(tester.getSize(checkboxes.first).height, greaterThanOrEqualTo(48));
      expect(
        find.bySemanticsLabel(RegExp(r'Hoàn thiện\s+luồng tạo Workspace')),
        findsOneWidget,
      );
      expect(tester.takeException(), isNull);

      await tester.pageBack();
      await tester.pumpAndSettle();
      await tester.tap(find.text('Mọi người').hitTestable().first);
      await tester.pumpAndSettle();

      expect(find.text('Những người bạn có thể kết nối'), findsOneWidget);
      final peopleLayoutException = tester.takeException();
      expect(
        peopleLayoutException,
        isNull,
        reason: peopleLayoutException is FlutterError
            ? peopleLayoutException.toStringDeep()
            : '$peopleLayoutException',
      );
    } finally {
      semantics.dispose();
    }
  });

  testWidgets('keeps conversation icon actions at least 48 logical pixels', (
    tester,
  ) async {
    setViewport(tester, const Size(390, 844));
    final controller = InboxController(repository: _FailingInboxRepository());
    addTearDown(controller.dispose);
    await controller.load();
    expect(await controller.sendMessage('Tin nhắn cần báo lỗi'), isFalse);

    await tester.pumpWidget(
      MaterialApp(
        theme: AppTheme.light,
        home: Scaffold(
          body: ConversationView(controller: controller, showBackButton: true),
        ),
      ),
    );
    await tester.pumpAndSettle();

    expect(find.byTooltip('Đóng thông báo'), findsOneWidget);
    final iconButtons = find.byType(IconButton);
    expect(iconButtons, findsNWidgets(2));

    for (final element in iconButtons.evaluate()) {
      final button = find.byWidget(element.widget);
      final size = tester.getSize(button);
      expect(size.width, greaterThanOrEqualTo(48));
      expect(size.height, greaterThanOrEqualTo(48));
    }
    expect(tester.takeException(), isNull);
  });

  testWidgets('keeps feature navigation usable across tablet window sizes', (
    tester,
  ) async {
    setViewport(tester, const Size(768, 1024));
    await tester.pumpWidget(const RangoApp());
    await tester.pumpAndSettle();

    for (final size in [
      const Size(768, 1024),
      const Size(1024, 768),
      const Size(480, 700),
      const Size(844, 390),
      const Size(1440, 960),
    ]) {
      tester.view.physicalSize = size;
      await tester.pumpAndSettle();

      final compact = size.width < 600;
      expect(
        find.byType(NavigationBar),
        compact ? findsOneWidget : findsNothing,
      );
      expect(
        find.byType(NavigationRail),
        compact ? findsNothing : findsOneWidget,
      );
      final navigation = find.byType(compact ? NavigationBar : NavigationRail);

      for (final (icon, heading) in [
        (Icons.workspaces_outline, 'Không gian cộng tác của bạn'),
        (Icons.people_outline, 'Những người bạn có thể kết nối'),
        (Icons.chat_bubble_outline, 'Tin nhắn'),
      ]) {
        final destination = find.descendant(
          of: navigation,
          matching: find.byIcon(icon),
        );
        await tester.tap(destination);
        await tester.pumpAndSettle();
        expect(find.text(heading), findsWidgets);
        expect(tester.takeException(), isNull, reason: '$heading at $size');
      }
    }
  });

  testWidgets('inactive feature cannot regain focus or lose its search', (
    tester,
  ) async {
    setViewport(tester, const Size(1440, 960));
    await tester.pumpWidget(const RangoApp(initialSection: AppSection.people));
    await tester.pumpAndSettle();

    final search = find.byType(EditableText);
    await tester.enterText(search, 'Mai');
    final focus = tester.widget<EditableText>(search).focusNode;
    expect(focus.hasFocus, isTrue);

    await tester.tap(find.byIcon(Icons.chat_bubble_outline));
    await tester.pumpAndSettle();
    expect(focus.hasFocus, isFalse);

    focus.requestFocus();
    await tester.pumpAndSettle();
    expect(focus.hasFocus, isFalse);

    await tester.tap(find.byIcon(Icons.people_outline));
    await tester.pumpAndSettle();
    expect(tester.widget<EditableText>(search).controller.text, 'Mai');
    focus.requestFocus();
    await tester.pumpAndSettle();
    expect(focus.hasFocus, isTrue);
    expect(tester.takeException(), isNull);
  });

  testWidgets('removes navigation transitions when animations are disabled', (
    tester,
  ) async {
    setViewport(tester, const Size(390, 844));
    tester.platformDispatcher.accessibilityFeaturesTestValue =
        const FakeAccessibilityFeatures(disableAnimations: true);
    addTearDown(tester.platformDispatcher.clearAccessibilityFeaturesTestValue);

    await tester.pumpWidget(const RangoApp());
    await tester.pumpAndSettle();
    final navigation = tester.widget<NavigationBar>(find.byType(NavigationBar));
    expect(navigation.animationDuration, Duration.zero);

    await tester.tap(find.text('Mai Anh').first);
    await tester.pumpAndSettle();
    final conversation = find.byType(ConversationPage);
    final conversationRoute = ModalRoute.of(tester.element(conversation))!;
    expect(conversationRoute.transitionDuration, Duration.zero);
    expect(conversationRoute.reverseTransitionDuration, Duration.zero);
    expect(find.byTooltip('Gửi tin nhắn').hitTestable(), findsOneWidget);

    await tester.tap(find.byTooltip('Quay lại danh sách'));
    await tester.pumpAndSettle();
    await tester.tap(find.byIcon(Icons.workspaces_outline));
    await tester.pumpAndSettle();
    await tester.tap(find.text('Sản phẩm').first);
    await tester.pumpAndSettle();

    final workspace = find.byType(WorkspaceDetailPage);
    final workspaceRoute = ModalRoute.of(tester.element(workspace))!;
    expect(workspaceRoute.transitionDuration, Duration.zero);
    expect(workspaceRoute.reverseTransitionDuration, Duration.zero);
    final tabs = tester.widget<DefaultTabController>(
      find.descendant(
        of: workspace,
        matching: find.byType(DefaultTabController),
      ),
    );
    expect(tabs.animationDuration, Duration.zero);
    await tester.tap(find.widgetWithText(Tab, 'Công việc'));
    await tester.pumpAndSettle();
    expect(find.text('Danh sách công việc'), findsOneWidget);
    expect(tester.takeException(), isNull);
  });
}
