import 'package:flutter_test/flutter_test.dart';
import 'package:symmetrical_giggle/main.dart';

void main() {
  testWidgets('renders the application title', (tester) async {
    await tester.pumpWidget(const SymmetricalGiggleApp());

    expect(find.text('Symmetrical Giggle'), findsOneWidget);
  });
}
