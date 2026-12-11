import 'package:flutter_test/flutter_test.dart';
import 'package:material_ui/material_ui.dart';
import 'package:symmetrical_giggle/app/rango_app.dart';
import 'package:symmetrical_giggle/features/inbox/presentation/inbox_page.dart';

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
}
