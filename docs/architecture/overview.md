# Architecture Overview

**Architecture style:** Modular monolith  
**Current implementation facts:** [Current Implementation Baseline](current-state.md)  
**Approved decisions:** [Architecture Decision Records](decisions/)

This document describes the repository's current backend and Android organization. Target capabilities are explicitly labelled and must not be interpreted as implemented features.

## 1. System shape

The repository contains one Spring Boot backend and a native Android application. A Flutter client is reserved as a separate top-level application. The former Web frontend is out of scope and is not present.

The backend is deployed as one application. Its source is organized by business capability and layer rather than by independently deployed microservices.

### Current communication paths

| Flow | Current mechanism |
|---|---|
| Android to backend commands and queries | Authenticated REST API |
| Message history and pagination | REST API |
| New-message synchronization | REST sync endpoint called by Android polling |
| Server-pushed message events | Target WebSocket design; not implemented |
| Local infrastructure | Docker Compose |

The WebSocket dependency in the backend build is not evidence of a working WebSocket endpoint. See [Real-time Messaging](realtime-messaging.md).

## 2. Backend bounded contexts

The backend has three primary business contexts and a supporting notification capability.

### Identity

**Responsibility:** User account lifecycle, authentication, credentials, verification, sessions, and profile management.

Key implementation areas:
- \`identity/auth\`
- \`identity/user/application\`
- \`identity/user/domain\`
- \`identity/user/infrastructure\`
- \`identity/user/presentation\`

### Social

**Responsibility:** User discovery and relationships, including friend requests, friendships, blocking, and muting.

Key implementation area: \`social/friend\`.

### Communication

**Responsibility:** Conversations, messages, attachments, delivery status, reactions, and presence.

Key implementation areas:
- \`communication/conversation\`
- \`communication/messaging\`
- \`communication/presence\`

### Engagement

Notification functionality is organized under \`engagement/notification\`. It is a supporting capability that integrates with identity, social, and communication workflows.

## 3. Layer responsibilities

Within each business context, preserve these responsibilities:

| Layer | Responsibility | Must not own |
|---|---|---|
| Presentation | HTTP binding, validation, authentication context extraction, response mapping | Core business policy or persistence logic |
| Application | Use-case orchestration, transaction boundary, coordination of domain abstractions | HTTP-specific details or JPA mapping |
| Domain | Business rules, invariants, domain models and repository contracts | Spring, JPA, Redis, broker or HTTP dependencies |
| Infrastructure | Persistence adapters, external integrations and framework-specific implementations | Business decisions that belong in domain policy |

The current repository has areas that do not yet fully meet this direction. Treat this table as the target dependency rule, not as proof that every dependency has been audited.

## 4. Repository and platform boundaries

- \`backend/\` contains the Spring Boot application, migrations, and backend tests.
- \`android/\` contains the native Android application.
- \`flutter/\` is reserved for a future independent Flutter client.
- \`docs/\` contains architecture, API, development, standards, and project records.
- \`scripts/\` contains local development helpers.

See [Repository Structure](project-structure.md).

## 5. Technology baseline

### Backend

- Spring Boot plugin: 4.0.6
- Java toolchain: 21
- Gradle wrapper: 9.5.1
- Spring MVC, Spring Security, Spring Data JPA, Redis, Elasticsearch, Flyway, AMQP, Kafka, mail, Quartz, and WebSocket dependencies are declared in the Gradle build.
- Database migration scripts are under \`backend/src/main/resources/db/migration/\`.

A declared dependency does not prove that its integration is configured, used, or tested. Consult the source and tests before relying on a capability.

### Android

- Android Gradle Plugin: 9.2.1
- Compile SDK: 36
- Minimum SDK: 24
- Java source/target compatibility: 11
- Retrofit and OkHttp are used for HTTP networking.

### Local infrastructure declarations

The checked-in Compose file declares PostgreSQL 16, RabbitMQ 3.12-management, Redis 8.2, and Elasticsearch 9.2.8. These are local development image declarations, not guaranteed production service versions.

## 6. Cross-context interactions

- Social and Communication workflows require an authenticated identity.
- Communication operations must respect relevant relationship and account restrictions.
- Notification workflows are invoked by application services where appropriate.

Cross-context dependencies should be narrow and explicit. Avoid direct access to another context's persistence implementation.

## 7. Message flow

### Current behavior

1. Android sends a message through the conversation message REST resource.
2. The backend application service validates the conversation and sender, applies idempotency checks, and persists the message.
3. Android updates its local message list from the REST response.
4. Android's current chat ViewModel polls the REST sync resource every three seconds to discover messages created elsewhere.

This is the checked-in behavior at the current baseline. The exact business rules and response shape are defined by the controller, DTOs, application service, and tests.

### Approved target behavior

1. REST remains responsible for sending messages and loading history.
2. The backend publishes a versioned message event only after the persistence transaction commits.
3. The authenticated WebSocket channel delivers events only to authorized conversation participants.
4. Android merges incoming events idempotently and reconciles history through REST after reconnect.

The target flow is not implemented end-to-end. See [ADR-0002](decisions/ADR-0002-realtime-messaging.md).

## 8. Quality attributes

The design direction prioritizes:

- **Security:** validated JWT configuration, least-privilege authorization, and no secret logging.
- **Consistency:** transaction boundaries, idempotency, and database migrations.
- **Maintainability:** bounded contexts, clear responsibilities, and documented contracts.
- **Testability:** isolated domain rules, adapter tests, integration tests, and end-to-end tests.
- **Operational clarity:** reproducible local setup, health checks, and automated CI validation.

These are engineering goals; their implementation status is tracked in the [current baseline](current-state.md) and validation reports.

## 9. Related documentation

- [Current Implementation Baseline](current-state.md)
- [Bounded Contexts](bounded-contexts.md)
- [Repository Structure](project-structure.md)
- [Real-time Messaging](realtime-messaging.md)
- [Architecture Decision Records](decisions/)
- [API Documentation](../api/)
- [Clean Code Standards](../standards/clean-code.md)
