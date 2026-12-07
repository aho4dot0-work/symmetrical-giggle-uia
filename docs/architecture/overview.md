# Architecture Overview

High-level system architecture and design principles for the Chat App.

---

## System Architecture

The Chat App follows a **microservice-inspired monolith architecture** with clear domain boundaries. The system is designed to scale and evolve independently within each bounded context.

```
┌─────────────────────────────────────────────────────────────────┐
│                    PRESENTATION LAYER                           │
│                                                                 │
│  Android Client            Backend API (Spring Boot)            │
│  - Native Android UI       - REST controllers                   │
│  - ViewModels / state      - Request validation                 │
│  - Navigation              - Response formatting                 │
│  - WebSocket client        - Authenticated WebSocket endpoint   │
└─────────────────────────────────────────────────────────────────┘
         │                            │
         └────────────┬───────────────┘
                      │
┌─────────────────────────────────────────────────────────────────┐
│              APPLICATION & DOMAIN LAYER                         │
│                                                                 │
│  ┌──────────────┐ ┌──────────────┐ ┌────────────────┐         │
│  │   Identity   │ │    Social    │ │ Communication  │         │
│  │   Context    │ │   Context    │ │   Context      │         │
│  └──────────────┘ └──────────────┘ └────────────────┘         │
│                                                                 │
│  - Domain models      - Domain models      - Domain models     │
│  - Business logic     - Business logic     - Business logic    │
│  - Repositories       - Repositories       - Repositories      │
└─────────────────────────────────────────────────────────────────┘
         │                    │                     │
         └────────┬───────────┴──────────┬──────────┘
                  │                      │
┌─────────────────────────────────────────────────────────────────┐
│              PERSISTENCE LAYER                                  │
│                                                                 │
│  PostgreSQL (Primary)      Redis (Cache)    Elasticsearch      │
│  - User entities           - Sessions       - Message search   │
│  - Relationships           - Cache data     - User profiles    │
│  - Messages                                                     │
│  - Conversations                                               │
└─────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────┐
│              MESSAGING & INFRASTRUCTURE                         │
│                                                                 │
│  RabbitMQ (Messaging)      Docker Compose (Local Dev)         │
│  - Async notifications     - Orchestration                     │
│  - Event publishing        - Service startup                   │
│  - Work queues                                                  │
└─────────────────────────────────────────────────────────────────┘
```

---

## Bounded Contexts

The system is organized into three independent bounded contexts:

### 1. Identity Context

**Responsibility:** User lifecycle, authentication, and profile management

- User registration and login
- JWT token generation and validation
- Email verification
- Password management
- Session tracking
- Profile management

**Key Entities:**
- `User` — Core user account
- `UserSession` — Active user session
- `VerificationToken` — Email verification token
- `PasswordResetToken` — Password reset token

**Key Services:**
- `UserAccountApplicationService` — User lifecycle
- `JwtTokenProvider` — Token generation
- `PasswordHasher` — Password security
- `EmailSender` — Notifications

**Storage:**
- PostgreSQL (users, sessions, tokens)
- Redis (token blacklist, session cache)

---

### 2. Social Context

**Responsibility:** User discovery, relationships, and social controls

- User search with pagination
- Friend request workflow
- Friend relationship management
- Blocking and muting

**Key Entities:**
- `FriendRequest` — Outgoing/incoming friend requests
- `Friendship` — Accepted friend relationship
- `BlockRelationship` — User blocking
- `MuteRelationship` — User muting

**Key Services:**
- `UserSearchService` — User discovery
- `FriendRequestApplicationService` — Request lifecycle
- `FriendshipService` — Friendship management
- `BlockingService` — Blocking logic
- `MutingService` — Muting logic

**Storage:**
- PostgreSQL (relationships)
- Elasticsearch (user search index)

---

### 3. Communication Context

**Responsibility:** Conversations, messaging, and presence

**Three Sub-domains:**

#### 3a. Conversation Management
- One-on-one conversations
- Group conversations
- Conversation member management

**Key Entities:**
- `Conversation` — Chat conversation
- `ConversationMember` — Participant in conversation

**Key Services:**
- `ConversationApplicationService` — Conversation lifecycle

#### 3b. Messaging
- Message sending and retrieval
- Message editing and deletion
- Delivery status tracking

**Key Entities:**
- `Message` — Individual message
- `MessageDeliveryStatus` — Per-recipient status (sent/delivered/read)

**Key Services:**
- `MessageApplicationService` — Message operations

#### 3c. Presence
- User online/away/offline status
- Last seen tracking

**Key Entities:**
- `PresenceStatus` — User presence record

**Key Services:**
- `PresenceService` — Presence management

**Storage:**
- PostgreSQL (conversations, messages, presence)
- Redis (cache, real-time presence)
- RabbitMQ (message notifications)

---

## Technology Stack

### Backend
- **Framework:** Spring Boot 4.0.6
- **Language:** Java 21
- **Build:** Gradle 8.x
- **API Documentation:** SpringDoc OpenAPI
- **Testing:** JUnit 5, RestAssured, Testcontainers

### Android client
- **Framework:** Android SDK
- **Language:** Java
- **Architecture:** ViewModel-based presentation with repository abstractions
- **Networking:** Retrofit/OkHttp
- **IDE:** Android Studio

### Future Flutter client
- `flutter/` is reserved as a separate top-level application directory.
- No Flutter application or Flutter-specific dependency is included yet.

### Persistence
- **Primary Database:** PostgreSQL 15
- **Cache:** Redis 7
- **Search Engine:** Elasticsearch 8
- **Database Migration:** Flyway

### Infrastructure
- **Containerization:** Docker
- **Orchestration:** Docker Compose
- **Message Broker:** RabbitMQ 4

---

## Cross-Cutting Concerns

### Security
- **JWT tokens** for API authentication
- **Password hashing** (bcrypt or similar)
- **Email verification** for account security
- **Blocking mechanism** for user safety

### Data Consistency
- **Optimistic locking** for concurrent updates
- **Database transactions** for multi-step operations
- **Idempotent endpoints** where applicable

### Performance
- **Redis caching** for session and token data
- **Elasticsearch indexing** for user search
- **Pagination** for large result sets
- **Connection pooling** for database access

### Monitoring
- **Health check endpoint** at `/actuator/health`
- **Structured logging** with slf4j
- **Request/response logging**

---

## Integration Points

### Between Contexts

**Identity → Social:**
- Social context requires authenticated user from Identity

**Identity → Communication:**
- Communication context requires authenticated user from Identity

**Social → Communication:**
- Communication honors blocking decisions from Social
- Communication honors muting decisions from Social

### External Services

- **Email Service:** Notification delivery (currently no-op in local dev)
- **Search Engine:** Elasticsearch for user discovery

---

## Data Flow Examples

### User Registration Flow
```
1. Android → POST /api/v1/auth/register
2. Identity validates email and password
3. Identity creates user and sends verification email
4. Android receives tokens for immediate login
5. User verifies email separately
```

### Friend Request Flow
```
1. Android → Search for user via /api/v1/social/search
2. Social searches Elasticsearch index
3. Android → POST /api/v1/social/friend-requests
4. Social validates users are not already friends
5. Social creates request and notifies recipient
6. Recipient → Accept via /api/v1/social/friend-requests/{id}/accept
7. Social creates friendship
```

### Message Send Flow
```
1. Android → POST /api/v1/communication/conversations/{id}/messages
2. Communication validates user permission and blocking
3. Communication stores message in PostgreSQL
4. Communication updates delivery status to SENT
5. Communication publishes message event to RabbitMQ
6. RabbitMQ notifies relevant services
7. Android receives new-message events through the authenticated WebSocket channel; REST history reconciliation recovers missed events after reconnect
```

> The sequence above describes the target real-time flow. The current Android implementation still polls the REST sync endpoint every three seconds; the WebSocket migration is not yet implemented end-to-end.

---

## Design Principles

### 1. Domain Isolation
- Each bounded context manages its own data
- No direct database access between contexts
- Communication via APIs only

### 2. Scalability
- Stateless API servers
- Horizontal scaling possible
- Caching for read-heavy operations

### 3. Reliability
- Database transactions for consistency
- Graceful error handling
- Comprehensive logging

### 4. Maintainability
- Clear separation of concerns
- Layered architecture (presentation, application, domain, persistence)
- Consistent naming conventions

### 5. Testability
- Dependency injection for unit testing
- Integration tests with Testcontainers
- E2E tests for critical flows

---

## Deployment Architecture

For production, the system can be:
1. **Containerized** — Each service in a Docker container
2. **Orchestrated** — Using Kubernetes or similar
3. **Scaled** — Backend replicas behind a load balancer
4. **Managed** — Databases and caches as managed services

---

## Future Enhancements

Potential architectural improvements:
- **Real-time Updates** — Complete authenticated WebSocket delivery for live messages and presence; the three-second Android polling loop is still present until this migration is implemented and verified
- **Event-driven Architecture** — Decouple contexts with event streams
- **Microservices** — Split contexts into independent services
- **Caching Strategy** — Implement cache-aside pattern more broadly
- **API Versioning** — Support multiple API versions for backward compatibility

---

## See Also

- [Bounded Contexts Detail](bounded-contexts.md) — Deep dive into each context
- [Project Structure](project-structure.md) — Code organization
- [API Documentation](../api/) — REST endpoint details
