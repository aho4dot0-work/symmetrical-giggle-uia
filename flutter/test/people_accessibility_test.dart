import 'package:flutter/services.dart';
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

void expectMinimumTouchSize(WidgetTester tester, Finder finder) {
  for (final element in finder.evaluate()) {
    final size = tester.getSize(find.byWidget(element.widget));
    expect(size.width, greaterThanOrEqualTo(48));
    expect(size.height, greaterThanOrEqualTo(48));
  }
}

String focusedWidgetDescription() {
  final context = FocusManager.instance.primaryFocus?.context;
  if (context == null) {
    return 'No primary focus context.';
  }
  final ancestors = <String>[];
  context.visitAncestorElements((element) {
    ancestors.add(element.widget.runtimeType.toString());
    return true;
  });
  return 'Focused widget: ${context.widget.runtimeType}; ancestors: ${ancestors.join(' > ')}';
}

void main() {
  testWidgets(
    'People directory opens a profile through desktop keyboard traversal',
    (tester) async {
      setViewport(tester, const Size(1440, 960));
      await tester.pumpWidget(
        const RangoApp(initialSection: AppSection.people),
      );
      await tester.pumpAndSettle();

      final search = find.byType(EditableText);
      await tester.tap(search);
      await tester.pumpAndSettle();
      final searchFocus = tester.widget<EditableText>(search).focusNode;
      expect(searchFocus.hasFocus, isTrue);

      await tester.sendKeyEvent(LogicalKeyboardKey.tab);
      await tester.pumpAndSettle();

      expect(
        searchFocus.hasFocus,
        isFalse,
        reason: 'Tab should move focus away from the People search field.',
      );
      final focusDescription = focusedWidgetDescription();
      await tester.sendKeyEvent(LogicalKeyboardKey.enter);
      await tester.pumpAndSettle();

      expect(
        find.byType(Dialog),
        findsOneWidget,
        reason: focusDescription,
      );
      expect(find.text('Mai Anh'), findsWidgets);
      expect(tester.takeException(), isNull);
    },
  );

  testWidgets(
    'People Profile actions expose button semantics and minimum target sizes',
    (tester) async {
      setViewport(tester, const Size(1440, 960));
      final semantics = tester.ensureSemantics();

      try {
        await tester.pumpWidget(
          const RangoApp(initialSection: AppSection.people),
        );
        await tester.pumpAndSettle();
        await tester.tap(find.text('Mai Anh').first);
        await tester.pumpAndSettle();

        final blockButton = find.widgetWithText(OutlinedButton, 'Chặn');
        final muteButton = find.widgetWithText(OutlinedButton, 'Tắt tiếng');
        expect(blockButton, findsOneWidget);
        expect(muteButton, findsOneWidget);

        expectMinimumTouchSize(tester, blockButton);
        expectMinimumTouchSize(tester, muteButton);

        for (final button in [blockButton, muteButton]) {
          final data = tester.getSemantics(button).getSemanticsData();
          expect(data.flagsCollection.isButton, isTrue);
          expect(data.hasAction(SemanticsAction.tap), isTrue);
        }

        expect(find.text('Dữ liệu xem trước'), findsWidgets);
        expect(tester.takeException(), isNull);
      } finally {
        semantics.dispose();
      }
    },
  );

  testWidgets(
    'compact People Profile actions remain reachable at 200 percent text scale',
    (tester) async {
      setViewport(tester, const Size(390, 844));
      tester.platformDispatcher.textScaleFactorTestValue = 2;
      addTearDown(tester.platformDispatcher.clearTextScaleFactorTestValue);

      await tester.pumpWidget(
        const RangoApp(initialSection: AppSection.people),
      );
      await tester.pumpAndSettle();
      await tester.tap(find.text('Mai Anh').first);
      await tester.pumpAndSettle();

      expect(find.byType(BottomSheet), findsOneWidget);
      final blockButton = find.widgetWithText(OutlinedButton, 'Chặn');
      final muteButton = find.widgetWithText(OutlinedButton, 'Tắt tiếng');
      expectMinimumTouchSize(tester, blockButton);
      expectMinimumTouchSize(tester, muteButton);

      final closeProfile = find.text('Đóng hồ sơ');
      await tester.ensureVisible(closeProfile);
      await tester.pumpAndSettle();
      expect(closeProfile.hitTestable(), findsOneWidget);
      await tester.tap(closeProfile);
      await tester.pumpAndSettle();

      expect(find.byType(BottomSheet), findsNothing);
      expect(tester.takeException(), isNull);
    },
  );
}
