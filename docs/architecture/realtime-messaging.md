# Real-time Messaging: Decision and Migration Contract

**Status:** Backend and Android WebSocket implementation integrated; end-to-end verification and production-hardening pending  
**Scope:** Backend message delivery and Android chat synchronization  
**Current baseline:** See [Current Implementation Baseline](current-state.md)

## 1. Problem

The current Android chat screen synchronizes new messages through a REST polling loop every three seconds. This creates repeated requests even when no message has changed and increases latency by the polling interval.

The backend registers an authenticated raw WebSocket endpoint at `/ws/conversations`, authorizes conversation subscriptions against the authenticated JWT subject, and fans out versioned message lifecycle events after transaction commit. Android now uses an authenticated OkHttp WebSocket client from the chat screen lifecycle, parses version-one message events, and reconciles the latest 50 messages through REST after each successful connection. The three-second message polling loop has been removed.

## 2. Decision

Use an authenticated WebSocket channel for server-to-client real-time events. Keep REST as the request/response interface for operations that require a durable response and for history reconciliation.

| Concern | Transport |
|---|---|
| Initial conversation metadata | REST |
| Initial message history and pagination | REST |
| Send, edit, delete and react to messages | REST |
| Upload attachments and wallpapers | REST |
| New message notification/event | WebSocket |
| Realtime delivery/read/presence events | WebSocket when those event contracts are implemented |
| Recovery after reconnect | REST history/sync endpoint |

This separates durable commands and query pagination from low-latency event delivery.

## 3. Security requirements

1. Authenticate the WebSocket handshake using the same identity and token validation policy as the REST API.
2. Reject missing, malformed, expired, or otherwise invalid access tokens.
3. Authorize every conversation subscription against the authenticated user's active membership. A client-supplied conversation identifier is not proof of access.
4. Do not expose arbitrary topic destinations that allow a client to subscribe to another user's messages.
5. Re-check membership or invalidate subscriptions when a participant is removed, blocked, deleted, or otherwise loses access.
6. Never log access tokens or full authentication headers.

The handshake uses the existing stateless Spring Security OAuth2 resource-server filter chain. Clients provide `Authorization: Bearer <access-token>` on the HTTP upgrade request. The authenticated request principal is carried into the WebSocket session. The endpoint path is `/ws/conversations`; browser origins use the configured `app.cors.allowed-origins` allow-list, while native clients may omit the Origin header.

## 4. Event contract requirements

The implemented version-one envelope has the following stable fields:

- Event identifier for deduplication.
- Event type.
- Event creation timestamp.
- Conversation identifier.
- Versioned payload.

A message-created event must contain the message fields required by the Android client or a stable message identifier that allows the client to retrieve the canonical REST representation. Do not expose internal persistence entities directly as wire payloads.

The client contract must still define ordering expectations, duplicate handling, schema evolution, and behavior for unknown event types before release. The initial backend command protocol accepts JSON `SUBSCRIBE` and `UNSUBSCRIBE` commands with a `conversationId`; malformed and unauthorized subscriptions receive a generic error response that does not reveal whether the conversation exists.

## 5. Transaction and delivery semantics

- Persist the message before publishing its real-time event.
- Do not publish an event for a transaction that later rolls back.
- The first implementation uses Spring application events and `@TransactionalEventListener(AFTER_COMMIT)`; message create/edit/delete event candidates are therefore discarded on transaction rollback.
- If reliable delivery across process crashes or multiple backend instances is required, evaluate a transactional outbox and broker-backed fan-out rather than relying solely on an in-memory session registry.
- Treat WebSocket delivery as at-least-once from the client perspective; deduplicate by event/message identifier.

## 6. Android lifecycle and recovery

- Connect only when the authenticated user and chat lifecycle require the channel.
- Subscribe only to the active, authorized conversation(s).
- Unsubscribe and release resources when the chat lifecycle ends.
- Reconnect with bounded exponential backoff. Jitter and Android lifecycle instrumentation tests remain to be added.
- Refresh the access token through the existing repository when a WebSocket handshake returns HTTP 401; reconnect attempts use the latest token stored in preferences.
- After reconnect, reload the latest 50-message REST page and merge by message ID and client message ID. This is a bounded recovery strategy, not a durable server cursor; older-history reconciliation and timestamp cursor precision remain open.
- Validate event schema version and conversation scope, then merge events and REST responses idempotently using stable message identifiers and client message identifiers.

## 7. Required verification

The migration is not complete until all of the following are implemented and pass:

1. Valid JWT handshake succeeds; missing, malformed, and expired tokens are rejected.
2. A non-member cannot subscribe to a conversation.
3. A removed member stops receiving future events.
4. Message-created events are emitted only after successful commit.
5. A rolled-back message produces no event.
6. Authorized online participants receive the event; unauthorized sessions do not.
7. Duplicate events do not duplicate messages in the Android UI.
8. Reconnection recovers messages missed while offline.
9. Socket reconnect and cleanup follow Android lifecycle transitions without leaking listeners or threads.
10. REST history, pagination, send, edit, delete, and attachment workflows remain compatible.

Backend unit coverage exercises authorized subscription, unauthorized subscription rejection, unsubscribe behavior, and event fan-out. Those backend changes passed [Backend CI Run 48035794022](https://github.com/rango-udi/symmetrical-giggle/actions/runs/48035794022) for commit `e52f767`. Android unit tests cover valid event mapping, unsupported schema versions, mismatched conversation IDs, and ISO timestamp normalization for zero-, milli-, micro-, and nanosecond precision. Android unit tests and debug APK assembly passed in [Android CI Run 48039848269](https://github.com/rango-udi/symmetrical-giggle/actions/runs/48039848269) for commit `59c90aa`. Remaining release gates are JWT handshake integration tests, explicit rollback/no-event integration coverage, removed-member delivery integration coverage, Android socket lifecycle/reconnect instrumentation tests, recovery beyond the latest 50 messages, multi-instance delivery design, and event ordering/delivery guarantees. The polling loop is removed, but the feature is not yet considered production-complete.

## 8. Operational considerations

The current backend handler uses an in-memory conversation-to-session registry and is suitable only for a single backend instance. It revalidates active membership before each event delivery and removes/closes sessions whose access has been revoked. Horizontal scaling requires a cross-instance event distribution strategy and sticky-session/load-balancer behavior appropriate to the selected WebSocket deployment. Evaluate Redis Pub/Sub, RabbitMQ, or another broker only after defining delivery guarantees and operational requirements.

## 9. Related records

- [ADR-0002: WebSocket for real-time events](decisions/ADR-0002-realtime-messaging.md)
- [Testing Guide](../development/testing.md)
- [Current Implementation Baseline](current-state.md)
