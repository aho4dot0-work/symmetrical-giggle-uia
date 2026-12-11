import 'dart:async';

import 'package:flutter_test/flutter_test.dart';
import 'package:symmetrical_giggle/features/inbox/application/inbox_controller.dart';
import 'package:symmetrical_giggle/features/inbox/data/preview_inbox_repository.dart';
import 'package:symmetrical_giggle/features/inbox/domain/conversation.dart';

void main() {
  late InboxController controller;

  setUp(() {
    controller = InboxController(repository: PreviewInboxRepository());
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

  test('ignores history from the previous conversation', () async {
    final repository = DelayedPreviewRepository();
    final inbox = InboxController(repository: repository);
    addTearDown(inbox.dispose);
    await inbox.load();

    final pending = inbox.selectConversation('product');
    await inbox.selectConversation('minh');
    final originalHistory = await repository.originalProductHistory();
    repository.productHistory.complete(originalHistory);
    await pending;

    expect(inbox.selectedConversationId, 'minh');
    expect(inbox.messages.single.author, 'Minh Nguyễn');
  });

  test('isolates delayed sends and drafts', () async {
    final repository = DelayedPreviewRepository();
    final inbox = InboxController(repository: repository);
    addTearDown(inbox.dispose);
    await inbox.load();

    inbox.updateDraft('mai', 'Original conversation');
    final sending = inbox.sendMessage('Original conversation');
    await inbox.selectConversation('minh');
    inbox.updateDraft('minh', 'Another draft');
    repository.sendGate.complete();

    expect(await sending, isTrue);
    expect(inbox.messages.single.author, 'Minh Nguyễn');
    expect(inbox.draftFor('minh'), 'Another draft');
    expect(inbox.draftFor('mai'), isEmpty);
    await inbox.selectConversation('mai');
    expect(inbox.messages.last.text, 'Original conversation');
  });

  test(
    'allows sends in different conversations to proceed independently',
    () async {
      final repository = DelayedPreviewRepository();
      final inbox = InboxController(repository: repository);
      addTearDown(inbox.dispose);
      await inbox.load();

      inbox.updateDraft('mai', 'Message for Mai');
      final firstSend = inbox.sendMessage('Message for Mai');
      expect(inbox.isSending, isTrue);

      await inbox.selectConversation('minh');
      expect(inbox.isSending, isFalse);
      inbox.updateDraft('minh', 'Message for Minh');
      final secondSend = inbox.sendMessage('Message for Minh');
      expect(inbox.isSending, isTrue);

      repository.sendGate.complete();
      expect(await Future.wait([firstSend, secondSend]), everyElement(isTrue));
      expect(inbox.selectedConversationId, 'minh');
      expect(inbox.messages.last.text, 'Message for Minh');
      expect(inbox.draftFor('mai'), isEmpty);
      expect(inbox.draftFor('minh'), isEmpty);
      expect(inbox.isSending, isFalse);
    },
  );

  test('preserves text entered while a send is pending', () async {
    final repository = DelayedPreviewRepository();
    final inbox = InboxController(repository: repository);
    addTearDown(inbox.dispose);
    await inbox.load();

    inbox.updateDraft('mai', 'First message');
    final sending = inbox.sendMessage('First message');
    inbox.updateDraft('mai', 'Next draft');
    repository.sendGate.complete();

    expect(await sending, isTrue);
    expect(inbox.draftFor('mai'), 'Next draft');
  });

  test('ignores a history response after disposal', () async {
    final repository = DelayedPreviewRepository();
    final inbox = InboxController(repository: repository);
    await inbox.load();

    final pending = inbox.selectConversation('product');
    inbox.dispose();
    final originalHistory = await repository.originalProductHistory();
    repository.productHistory.complete(originalHistory);
    await pending;
  });
}

class DelayedPreviewRepository extends PreviewInboxRepository {
  final productHistory = Completer<List<ChatMessage>>();
  final sendGate = Completer<void>();

  Future<List<ChatMessage>> originalProductHistory() =>
      super.loadMessages('product');

  @override
  Future<List<ChatMessage>> loadMessages(String conversationId) {
    if (conversationId == 'product') return productHistory.future;
    return super.loadMessages(conversationId);
  }

  @override
  Future<ChatMessage> sendMessage({
    required String conversationId,
    required String text,
  }) async {
    await sendGate.future;
    return super.sendMessage(conversationId: conversationId, text: text);
  }
}
