# ADR-0002: Use Authenticated WebSocket Events for Real-time Messaging

**Status:** Accepted; implementation pending  
**Date:** 2026-12-08

## Context

Android currently calls the REST message synchronization endpoint on a three-second polling schedule. This produces recurring network traffic while conversations are idle and delays delivery until the next poll.

The backend build declares the Spring WebSocket starter, but the current source does not contain an endpoint, handshake authentication, subscription authorization, or message event publisher.

## Decision

Use an authenticated WebSocket connection for server-originated real-time events. Keep REST for message commands, initial history, pagination, attachments, and reconciliation after reconnect.

The event contract must be versioned and must not expose persistence entities. A conversation subscription is permitted only after the server verifies the authenticated user's active membership.

## Alternatives considered

- **Continue REST polling:** Rejected as the long-term approach because it generates repeated requests and introduces polling latency.
- **Use Server-Sent Events:** Not selected because the client/server interaction model may later need bidirectional realtime commands; REST remains available for commands.
- **Use a broker as the mobile transport:** Not selected. A broker may be used internally for fan-out, but mobile clients should connect through the authenticated application boundary.

## Consequences

Positive:

- Lower idle request volume.
- Server-originated delivery without waiting for a polling interval.
- REST remains the durable command/query interface and compatibility fallback.

Trade-offs:

- Connection lifecycle, authentication expiry, authorization, reconnect, deduplication, and backpressure must be handled.
- Multi-instance deployment requires cross-instance event distribution.
- Message delivery semantics and event ordering must be specified and tested.

## Implementation requirements

Follow [Real-time Messaging](../realtime-messaging.md). The migration must not be marked complete until the backend and Android implementations pass the required integration and lifecycle tests. Do not remove the existing polling path until a tested replacement and REST reconciliation path are available.

## Verification

At the assessed repository revision, the Android polling loop remains and no backend WebSocket endpoint is present. This ADR records the approved target, not a completed feature.
