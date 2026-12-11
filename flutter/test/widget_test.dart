import 'package:material_ui/material_ui.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:symmetrical_giggle/app/app_section.dart';
import 'package:symmetrical_giggle/app/rango_app.dart';
import 'package:symmetrical_giggle/features/inbox/presentation/conversation_list.dart';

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
    expect(find.text('Viết tin nhắn'), findsOneWidget);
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

  testWidgets('opens a conversation as a focused mobile screen', (
    tester,
  ) async {
    tester.view.physicalSize = const Size(390, 844);
    tester.view.devicePixelRatio = 1;
    addTearDown(tester.view.resetPhysicalSize);
    addTearDown(tester.view.resetDevicePixelRatio);

    await tester.pumpWidget(const RangoApp());
    await tester.pump(const Duration(seconds: 2));
    await tester.pump();

    debugPrint(
      'mobile conversation tiles: ' +
          find.byType(ConversationTile).evaluate().length.toString() +
          ', loading indicators: ' +
          find.byType(CircularProgressIndicator).evaluate().length.toString(),
    );
    expect(find.byType(ConversationTile), findsNWidgets(4));
    await tester.tap(find.text('Mai Anh').first);
    await tester.pump(const Duration(milliseconds: 400));
    await tester.pump();

    expect(find.byTooltip('Quay lại danh sách'), findsOneWidget);
    expect(find.text('Viết tin nhắn'), findsOneWidget);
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

    await tester.enterText(find.byType(TextField), 'Thảo');
    await tester.pump(const Duration(milliseconds: 400));
    await tester.pump();

    expect(find.text('Thảo Nguyễn'), findsOneWidget);
    expect(find.text('Minh Nguyễn'), findsNothing);
  });
}
