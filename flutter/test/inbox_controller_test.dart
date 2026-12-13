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

  test(
    'prepends older messages while preserving chronological order',
    () async {
      final inbox = InboxController(repository: PagedInboxRepository());
      addTearDown(inbox.dispose);
      await inbox.load();

      expect(inbox.messages.map((message) => message.id), ['newer']);
      expect(inbox.hasMoreMessages, isTrue);

      await inbox.loadOlderMessages();

      expect(inbox.messages.map((message) => message.id), ['older', 'newer']);
      expect(inbox.hasMoreMessages, isFalse);
    },
  );

  test(
    'appends the next conversation page without duplicating existing items',
    () async {
      final inbox = InboxController(repository: PagedInboxRepository());
      addTearDown(inbox.dispose);
      await inbox.load();

      expect(inbox.conversations.map((item) => item.id), ['mai']);
      expect(inbox.hasMoreConversations, isTrue);

      await inbox.loadMoreConversations();

      expect(inbox.conversations.map((item) => item.id), ['mai', 'minh']);
      expect(inbox.hasMoreConversations, isFalse);
    },
  );

  test('appends a locally previewed message', () async {
    await controller.load();
    final initialCount = controller.messages.length;

    await controller.sendMessage('Nội dung kiểm thử');

    expect(controller.messages.length, initialCount + 1);
    expect(controller.messages.last.text, 'Nội dung kiểm thử');
    expect(controller.messages.last.isMine, isTrue);
    expect(controller.conversations.first.preview, 'Nội dung kiểm thử');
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

  test('reuses the idempotency key after an ambiguous send failure', () async {
    final repository = RetryablePreviewRepository();
    final inbox = InboxController(repository: repository);
    addTearDown(inbox.dispose);
    await inbox.load();

    inbox.updateDraft('mai', 'Retry this message');
    expect(await inbox.sendMessage('Retry this message'), isFalse);
    expect(inbox.draftFor('mai'), 'Retry this message');
    expect(await inbox.sendMessage('Retry this message'), isTrue);

    expect(repository.clientMessageIds, hasLength(2));
    expect(repository.clientMessageIds.first, repository.clientMessageIds.last);
  });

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

  Future<List<ChatMessage>> originalProductHistory() async =>
      (await super.loadMessages('product')).items;

  @override
  Future<MessagePage> loadMessages(
    String conversationId, {
    int page = 0,
    int size = 50,
  }) {
    if (conversationId == 'product' && page == 0) {
      return productHistory.future.then(
        (items) => MessagePage(
          items: items,
          page: page,
          size: size,
          totalElements: items.length,
        ),
      );
    }
    return super.loadMessages(conversationId, page: page, size: size);
  }

  @override
  Future<ChatMessage> sendMessage({
    required String conversationId,
    required String text,
    required String clientMessageId,
  }) async {
    await sendGate.future;
    return super.sendMessage(
      conversationId: conversationId,
      text: text,
      clientMessageId: clientMessageId,
    );
  }
}

class RetryablePreviewRepository extends PreviewInboxRepository {
  final List<String> clientMessageIds = [];
  bool _failFirstSend = true;

  @override
  Future<ChatMessage> sendMessage({
    required String conversationId,
    required String text,
    required String clientMessageId,
  }) async {
    clientMessageIds.add(clientMessageId);
    if (_failFirstSend) {
      _failFirstSend = false;
      throw StateError('Simulated response loss');
    }
    return super.sendMessage(
      conversationId: conversationId,
      text: text,
      clientMessageId: clientMessageId,
    );
  }
}

class PagedInboxRepository extends PreviewInboxRepository {
  @override
  Future<ConversationPage> loadConversations({
    int page = 0,
    int size = 20,
  }) async {
    final all = await super.loadConversations(size: 20);
    final items = page == 0 ? [all.items.first] : [all.items.last];
    return ConversationPage(
      items: items,
      page: page,
      size: 1,
      totalElements: 2,
    );
  }

  @override
  Future<MessagePage> loadMessages(
    String conversationId, {
    int page = 0,
    int size = 50,
  }) async {
    final message = ChatMessage(
      id: page == 0 ? 'newer' : 'older',
      author: 'Mai Anh',
      initials: 'MA',
      text: page == 0 ? 'Tin mới hơn' : 'Tin cũ hơn',
      createdAt: page == 0 ? '10:00' : '09:00',
      isMine: false,
    );
    return MessagePage(items: [message], page: page, size: 1, totalElements: 2);
  }
}
