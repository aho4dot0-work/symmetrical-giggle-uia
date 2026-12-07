# Architecture Decision Records

Architecture Decision Records (ADRs) capture decisions that affect system boundaries, contracts, dependencies, or long-term operation.

## Status vocabulary

- **Proposed:** Under review; not approved.
- **Accepted:** Decision approved; implementation may still be pending.
- **Deprecated:** No longer recommended for new work.
- **Superseded:** Replaced by a later ADR.

An accepted ADR does not prove implementation. The current implementation status belongs in the architecture baseline and must be supported by source and tests.

## Index

| ID | Decision | Status |
|---|---|---|
| [ADR-0001](ADR-0001-modular-monolith.md) | Keep the backend as a modular monolith | Accepted |
| [ADR-0002](ADR-0002-realtime-messaging.md) | Use authenticated WebSocket events for realtime delivery | Accepted; implementation pending |

## ADR template

New ADRs should include:

1. Title and status.
2. Context and problem statement.
3. Decision.
4. Alternatives considered.
5. Consequences and trade-offs.
6. Implementation and verification requirements.
7. Related decisions.

Use the next sequential identifier. Do not delete or silently rewrite an accepted ADR; create a superseding ADR when a decision changes.
