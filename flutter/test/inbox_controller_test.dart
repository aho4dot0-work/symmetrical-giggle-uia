import 'package:flutter_test/flutter_test.dart';
import 'package:symmetrical_giggle/features/inbox/application/inbox_controller.dart';
import 'package:symmetrical_giggle/features/inbox/data/preview_inbox_repository.dart';

void main() {
  late InboxController controller;

  setUp(() {
    controller = InboxController(
      repository: PreviewInboxRepository(),
    );
  });

  tearDown(() {
    controller.dispose();
  });

  test('loads conversations and the selected thread', () async {
    await controller.load();

    expect(controller.status, InboxStatus.ready);
    expect(controller.conversations, isNotEmpty);
    expect(controller.selectedConversationId, 'mai');
    expect(controller.messages, isNotEmpty);
  });

  test('appends a locally previewed message', () async {
    await controller.load();
    final initialCount = controller.messages.length;

    await controller.sendMessage('Nội dung kiểm thử');

    expect(controller.messages.length, initialCount + 1);
    expect(controller.messages.last.text, 'Nội dung kiểm thử');
    expect(controller.messages.last.isMine, isTrue);
  });

  test('ignores an empty message', () async {
    await controller.load();
    final initialCount = controller.messages.length;

    await controller.sendMessage('   ');

    expect(controller.messages.length, initialCount);
  });
}
