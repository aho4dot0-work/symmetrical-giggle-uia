import 'package:flutter/semantics.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:material_ui/material_ui.dart';
import 'package:symmetrical_giggle/app/app_section.dart';
import 'package:symmetrical_giggle/app/rango_app.dart';

void setViewport(WidgetTester tester, Size size) {
  tester.view.physicalSize = size;
  tester.view.devicePixelRatio = 1;
  addTearDown(tester.view.resetPhysicalSize);
  addTearDown(tester.view.resetDevicePixelRatio);
}

Future<void> openMaiAnhProfile(WidgetTester tester) async {
  await tester.pumpWidget(const RangoApp(initialSection: AppSection.people));
  await tester.pumpAndSettle();
  await tester.tap(find.text('Mai Anh').first);
  await tester.pumpAndSettle();
}

void main() {
  testWidgets(
    'desktop profile confirms and reverses block and mute preview actions',
    (tester) async {
      setViewport(tester, const Size(1440, 960));
      await openMaiAnhProfile(tester);

      expect(find.byType(Dialog), findsOneWidget);
      expect(find.text('Dữ liệu xem trước'), findsWidgets);
      expect(
        find.text(
          'Các thao tác bên dưới chỉ thay đổi bản xem trước trong phiên này. '
          'Chưa có yêu cầu nào được gửi đến Backend.',
        ),
        findsOneWidget,
      );

      final blockButton = find.widgetWithText(OutlinedButton, 'Chặn');
      final muteButton = find.widgetWithText(OutlinedButton, 'Tắt tiếng');
      expect(blockButton, findsOneWidget);
      expect(muteButton, findsOneWidget);

      for (final button in [blockButton, muteButton]) {
        final size = tester.getSize(button);
        expect(size.width, greaterThanOrEqualTo(48));
        expect(size.height, greaterThanOrEqualTo(48));
      }

      await tester.tap(blockButton);
      await tester.pumpAndSettle();
      expect(find.text('Chặn người này?'), findsOneWidget);
      await tester.tap(find.text('Hủy'));
      await tester.pumpAndSettle();
      expect(find.widgetWithText(OutlinedButton, 'Chặn'), findsOneWidget);
      expect(find.text('Đã chặn (bản xem trước)'), findsNothing);

      await tester.tap(find.widgetWithText(OutlinedButton, 'Chặn'));
      await tester.pumpAndSettle();
      await tester.tap(find.text('Xác nhận chặn'));
      await tester.pumpAndSettle();
      expect(find.text('Đã chặn (bản xem trước)'), findsOneWidget);

      await tester.tap(find.widgetWithText(OutlinedButton, 'Bỏ chặn'));
      await tester.pumpAndSettle();
      expect(find.text('Bỏ chặn người này?'), findsOneWidget);
      await tester.tap(find.text('Xác nhận bỏ chặn'));
      await tester.pumpAndSettle();
      expect(find.widgetWithText(OutlinedButton, 'Chặn'), findsOneWidget);
      expect(find.text('Đã chặn (bản xem trước)'), findsNothing);

      await tester.tap(find.widgetWithText(OutlinedButton, 'Tắt tiếng'));
      await tester.pumpAndSettle();
      expect(find.text('Chọn thời hạn tắt tiếng'), findsOneWidget);
      await tester.tap(find.text('Hủy'));
      await tester.pumpAndSettle();
      expect(find.widgetWithText(OutlinedButton, 'Tắt tiếng'), findsOneWidget);

      await tester.tap(find.widgetWithText(OutlinedButton, 'Tắt tiếng'));
      await tester.pumpAndSettle();
      await tester.tap(find.text('1 giờ'));
      await tester.pumpAndSettle();
      expect(find.text('Đã tắt tiếng: 1 giờ (bản xem trước)'), findsOneWidget);

      await tester.tap(find.widgetWithText(OutlinedButton, 'Bỏ tắt tiếng'));
      await tester.pumpAndSettle();
      expect(find.text('Bỏ tắt tiếng?'), findsOneWidget);
      await tester.tap(find.text('Hủy'));
      await tester.pumpAndSettle();
      expect(
        find.widgetWithText(OutlinedButton, 'Bỏ tắt tiếng'),
        findsOneWidget,
      );

      await tester.tap(find.widgetWithText(OutlinedButton, 'Bỏ tắt tiếng'));
      await tester.pumpAndSettle();
      await tester.tap(find.text('Xác nhận bỏ tắt tiếng'));
      await tester.pumpAndSettle();
      expect(find.widgetWithText(OutlinedButton, 'Tắt tiếng'), findsOneWidget);
      expect(find.text('Đã tắt tiếng: 1 giờ (bản xem trước)'), findsNothing);
      expect(tester.takeException(), isNull);
    },
  );

  testWidgets('compact profile remains scrollable at 200 percent text scale', (
    tester,
  ) async {
    setViewport(tester, const Size(390, 844));
    tester.platformDispatcher.textScaleFactorTestValue = 2;
    addTearDown(tester.platformDispatcher.clearTextScaleFactorTestValue);

    await openMaiAnhProfile(tester);

    expect(find.byType(BottomSheet), findsOneWidget);
    expect(find.text('Dữ liệu xem trước'), findsWidgets);
    expect(find.text('Chặn'), findsOneWidget);
    expect(find.text('Tắt tiếng'), findsOneWidget);

    final closeProfile = find.text('Đóng hồ sơ');
    await tester.ensureVisible(closeProfile);
    await tester.pumpAndSettle();
    expect(closeProfile.hitTestable(), findsOneWidget);
    await tester.tap(closeProfile);
    await tester.pumpAndSettle();

    expect(find.byType(BottomSheet), findsNothing);
    expect(tester.takeException(), isNull);
  });

  testWidgets(
    'People profile entry exposes a labelled semantic button action',
    (tester) async {
      setViewport(tester, const Size(1440, 960));
      final semantics = tester.ensureSemantics();

      try {
        await tester.pumpWidget(
          const RangoApp(initialSection: AppSection.people),
        );
        await tester.pumpAndSettle();

        final profileEntry = find.bySemanticsLabel(
          RegExp('Mở hồ sơ của Mai Anh'),
        );
        expect(profileEntry, findsOneWidget);
        final data = tester.getSemantics(profileEntry).getSemanticsData();
        expect(data.hasAction(SemanticsAction.tap), isTrue);
        expect(data.flagsCollection.isButton, isTrue);
      } finally {
        semantics.dispose();
      }
    },
  );
}
