# Real-time Messaging: Decision and Migration Contract

**Status:** Accepted target; implementation pending  
**Scope:** Backend message delivery and Android chat synchronization  
**Current baseline:** See [Current Implementation Baseline](current-state.md)

## 1. Problem

The current Android chat screen synchronizes new messages through a REST polling loop every three seconds. This creates repeated requests even when no message has changed and increases latency by the polling interval.

The backend build already declares the Spring WebSocket starter, but the current source tree does not contain a WebSocket endpoint or event-delivery implementation. The dependency alone is not a working real-time feature.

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

The final handshake mechanism and endpoint path must be recorded in the implementation ADR once the concrete Spring and Android design is selected.

## 4. Event contract requirements

Each event should have a stable envelope with, at minimum:

- Event identifier for deduplication.
- Event type.
- Event creation timestamp.
- Conversation identifier.
- Versioned payload.

A message-created event must contain the message fields required by the Android client or a stable message identifier that allows the client to retrieve the canonical REST representation. Do not expose internal persistence entities directly as wire payloads.

The contract must define ordering expectations, duplicate handling, schema evolution, and behavior for unknown event types before release.

## 5. Transaction and delivery semantics

- Persist the message before publishing its real-time event.
- Do not publish an event for a transaction that later rolls back.
- Prefer an after-commit publication mechanism for the first implementation.
- If reliable delivery across process crashes or multiple backend instances is required, evaluate a transactional outbox and broker-backed fan-out rather than relying solely on an in-memory session registry.
- Treat WebSocket delivery as at-least-once from the client perspective; deduplicate by event/message identifier.

## 6. Android lifecycle and recovery

- Connect only when the authenticated user and chat lifecycle require the channel.
- Subscribe only to the active, authorized conversation(s).
- Unsubscribe and release resources when the chat lifecycle ends.
- Reconnect with bounded exponential backoff and jitter.
- Refresh authentication through the existing token-refresh policy; do not loop indefinitely on unauthorized handshakes.
- After reconnect, reconcile messages through REST using a server cursor or the existing sync contract. A timestamp-only cursor must account for equal timestamps and clock precision.
- Merge events and REST responses idempotently using stable message identifiers and client message identifiers.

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

Until these criteria are met, the three-second polling implementation must not be removed and the feature must remain labelled **implementation pending**.

## 8. Operational considerations

A single-process in-memory connection registry is suitable only for a single backend instance. Horizontal scaling requires a cross-instance event distribution strategy and sticky-session/load-balancer behavior appropriate to the selected WebSocket deployment. Evaluate Redis Pub/Sub, RabbitMQ, or another broker only after defining delivery guarantees and operational requirements.

## 9. Related records

- [ADR-0002: WebSocket for real-time events](decisions/ADR-0002-realtime-messaging.md)
- [Testing Guide](../development/testing.md)
- [Current Implementation Baseline](current-state.md)
