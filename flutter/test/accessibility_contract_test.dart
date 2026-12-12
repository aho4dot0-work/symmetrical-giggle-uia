import 'dart:ui' show CheckedState, Tristate;

import 'package:flutter/services.dart';
import 'package:flutter/semantics.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:material_ui/material_ui.dart';
import 'package:symmetrical_giggle/app/app_section.dart';
import 'package:symmetrical_giggle/app/rango_app.dart';
import 'package:symmetrical_giggle/features/inbox/presentation/conversation_list.dart';

void setViewport(WidgetTester tester, Size size) {
  tester.view.physicalSize = size;
  tester.view.devicePixelRatio = 1;
  addTearDown(tester.view.resetPhysicalSize);
  addTearDown(tester.view.resetDevicePixelRatio);
}

void expectMinimumTouchSize(WidgetTester tester, Finder finder) {
  for (final element in finder.evaluate()) {
    final size = tester.getSize(find.byWidget(element.widget));
    expect(
      size.width,
      greaterThanOrEqualTo(48),
      reason: '${element.widget} width at $size',
    );
    expect(
      size.height,
      greaterThanOrEqualTo(48),
      reason: '${element.widget} height at $size',
    );
  }
}

void main() {
  testWidgets('exposes inbox labels, unread state and selection semantics', (
    tester,
  ) async {
    setViewport(tester, const Size(1440, 960));
    final semantics = tester.ensureSemantics();

    try {
      await tester.pumpWidget(const RangoApp());
      await tester.pumpAndSettle();

      expect(find.bySemanticsLabel(RegExp('Tìm hội thoại')), findsOneWidget);
      expect(
        find.bySemanticsLabel(RegExp('2 tin nhắn chưa đọc')),
        findsOneWidget,
      );
      expect(find.bySemanticsLabel(RegExp('Đang hoạt động')), findsWidgets);

      final selectedConversation = find.byType(ConversationTile).first;
      expect(
        tester
                .getSemantics(selectedConversation)
                .getSemanticsData()
                .flagsCollection
                .isSelected ==
            Tristate.isTrue,
        isTrue,
      );
      expect(
        tester
            .getSemantics(
              find.descendant(
                of: selectedConversation,
                matching: find.byType(InkWell),
              ),
            )
            .getSemanticsData()
            .hasAction(SemanticsAction.tap),
        isTrue,
      );
      expect(find.bySemanticsLabel('MA'), findsNothing);

      await tester.tap(find.text('Mai Anh').first);
      await tester.pumpAndSettle();

      expect(find.bySemanticsLabel(RegExp('Viết tin nhắn')), findsOneWidget);
      expect(find.bySemanticsLabel('Gửi tin nhắn'), findsOneWidget);
      expect(find.byTooltip('Quay lại danh sách'), findsNothing);
    } finally {
      semantics.dispose();
    }
  });

  testWidgets('exposes workspace selection, tabs and task checkbox state', (
    tester,
  ) async {
    setViewport(tester, const Size(1440, 960));
    final semantics = tester.ensureSemantics();

    try {
      await tester.pumpWidget(
        const RangoApp(initialSection: AppSection.workspaces),
      );
      await tester.pumpAndSettle();

      final workspaceTile = find.ancestor(
        of: find.text('Sản phẩm').first,
        matching: find.byType(InkWell),
      );
      expect(workspaceTile, findsOneWidget);
      expect(
        tester
            .getSemantics(workspaceTile)
            .getSemanticsData()
            .hasAction(SemanticsAction.tap),
        isTrue,
      );
      expect(find.bySemanticsLabel(RegExp('Đang hoạt động')), findsWidgets);

      final workspaceSemantics = find.bySemanticsLabel(
        'Sản phẩm, 4 thành viên, 2 việc đang mở, 2 lời mời đang chờ',
      );
      expect(workspaceSemantics, findsOneWidget);
      final workspaceData = tester
          .getSemantics(workspaceSemantics)
          .getSemanticsData();
      expect(workspaceData.flagsCollection.isButton, isTrue);
      expect(workspaceData.flagsCollection.isSelected, Tristate.isTrue);
      expect(workspaceData.hasAction(SemanticsAction.tap), isTrue);

      final tasksTab = find.widgetWithText(Tab, 'Công việc');
      await tester.tap(tasksTab);
      await tester.pumpAndSettle();

      expect(find.text('Danh sách công việc'), findsOneWidget);
      final firstCheckbox = find.byType(Checkbox).first;
      final checkboxSemantics = tester.getSemantics(firstCheckbox);
      expect(
        checkboxSemantics.getSemanticsData().flagsCollection.isChecked,
        isNot(CheckedState.none),
      );
      expect(
        checkboxSemantics.getSemanticsData().hasAction(SemanticsAction.tap),
        isTrue,
      );
      expect(tester.getSize(firstCheckbox).height, greaterThanOrEqualTo(48));
      expect(tester.getSize(firstCheckbox).width, greaterThanOrEqualTo(48));
    } finally {
      semantics.dispose();
    }
  });

  testWidgets('labels People search and retains status as readable text', (
    tester,
  ) async {
    setViewport(tester, const Size(1440, 960));
    final semantics = tester.ensureSemantics();

    try {
      await tester.pumpWidget(
        const RangoApp(initialSection: AppSection.people),
      );
      await tester.pumpAndSettle();

      expect(
        find.bySemanticsLabel(RegExp('Tìm theo tên hoặc vai trò')),
        findsOneWidget,
      );
      expect(find.text('Đang hoạt động'), findsWidgets);
      expect(find.text('Mai Anh'), findsWidgets);
    } finally {
      semantics.dispose();
    }
  });

  testWidgets('keeps feature controls reachable in desktop keyboard order', (
    tester,
  ) async {
    setViewport(tester, const Size(1440, 960));
    await tester.pumpWidget(const RangoApp());
    await tester.pumpAndSettle();

    final inboxSearch = find.descendant(
      of: find.byType(ConversationList),
      matching: find.byType(EditableText),
    );
    await tester.tap(inboxSearch);
    await tester.pumpAndSettle();
    expect(tester.widget<EditableText>(inboxSearch).focusNode.hasFocus, isTrue);

    await tester.sendKeyEvent(LogicalKeyboardKey.tab);
    var focusedContext = FocusManager.instance.primaryFocus?.context;
    expect(focusedContext, isNotNull);
    expect(
      focusedContext!
          .findAncestorWidgetOfExactType<ConversationTile>()
          ?.conversation
          .name,
      'Mai Anh',
    );

    await tester.sendKeyEvent(LogicalKeyboardKey.tab);
    focusedContext = FocusManager.instance.primaryFocus?.context;
    expect(
      focusedContext!
          .findAncestorWidgetOfExactType<ConversationTile>()
          ?.conversation
          .name,
      'Nhóm sản phẩm',
    );
    await tester.sendKeyEvent(LogicalKeyboardKey.enter);
    await tester.pumpAndSettle();
    expect(find.text('Nhóm sản phẩm'), findsWidgets);
    expect(tester.takeException(), isNull);
  });

  testWidgets('keeps workspace entries reachable in keyboard order', (
    tester,
  ) async {
    setViewport(tester, const Size(1440, 960));
    final semantics = tester.ensureSemantics();

    try {
      await tester.pumpWidget(const RangoApp());
      await tester.pumpAndSettle();

      await tester.sendKeyEvent(LogicalKeyboardKey.tab);
      await tester.sendKeyEvent(LogicalKeyboardKey.tab);
      await tester.sendKeyEvent(LogicalKeyboardKey.enter);
      await tester.pumpAndSettle();
      expect(find.text('Không gian cộng tác của bạn'), findsOneWidget);

      final firstWorkspace = find.bySemanticsLabel(
        'Sản phẩm, 4 thành viên, 2 việc đang mở, 2 lời mời đang chờ',
      );
      final secondWorkspace = find.bySemanticsLabel(
        'Engineering, 3 thành viên, 2 việc đang mở',
      );
      expect(firstWorkspace, findsOneWidget);
      expect(secondWorkspace, findsOneWidget);

      await tester.sendKeyEvent(LogicalKeyboardKey.tab);
      await tester.sendKeyEvent(LogicalKeyboardKey.tab);

      final firstWorkspaceTile = find.ancestor(
        of: find.text('Sản phẩm').first,
        matching: find.byType(InkWell),
      );
      final focusedContext = FocusManager.instance.primaryFocus?.context;
      expect(focusedContext, isNotNull);
      expect(
        focusedContext!.findAncestorWidgetOfExactType<InkWell>(),
        same(tester.widget<InkWell>(firstWorkspaceTile)),
      );

      await tester.sendKeyEvent(LogicalKeyboardKey.tab);
      final secondFocusedContext = FocusManager.instance.primaryFocus?.context;
      final secondWorkspaceTile = find.ancestor(
        of: find.text('Engineering').first,
        matching: find.byType(InkWell),
      );
      expect(secondFocusedContext, isNotNull);
      expect(
        secondFocusedContext!.findAncestorWidgetOfExactType<InkWell>(),
        same(tester.widget<InkWell>(secondWorkspaceTile)),
      );

      await tester.sendKeyEvent(LogicalKeyboardKey.enter);
      await tester.pumpAndSettle();
      expect(find.text('Kỹ thuật nền tảng và ứng dụng'), findsOneWidget);
      expect(tester.takeException(), isNull);
    } finally {
      semantics.dispose();
    }
  });

  testWidgets('keeps interactive controls at least 48 logical pixels', (
    tester,
  ) async {
    setViewport(tester, const Size(1440, 960));
    await tester.pumpWidget(
      const RangoApp(initialSection: AppSection.workspaces),
    );
    await tester.pumpAndSettle();

    expectMinimumTouchSize(tester, find.byType(InkWell));
    expectMinimumTouchSize(tester, find.byType(Checkbox));
    expectMinimumTouchSize(tester, find.byType(Tab));
    expect(tester.takeException(), isNull);
  });
}
