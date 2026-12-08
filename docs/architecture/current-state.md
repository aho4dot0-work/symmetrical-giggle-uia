# Current Implementation Baseline

**Historical source inventory:** main at commit c13fa77685cede8696a814f37f1b517f677e36f2  
**Configuration remediation:** main at commit b1012326dfc9458da563a70215003d75c1461001  
**JWT configuration tests:** main at commit a1008919f9daf399f8556e59cfacb179bb67ec4c  
**Assessment date:** 2026-12-08

## Latest verified implementation update

**Latest CI-verified backend revision:** `e52f767bf2eadff315cc8e40ea76cffd69fe8786`  
**Latest Android CI-verified revision:** `8214ef6aa2001d7a44e721c98c23131bac260470`

### CI status

- **Android CI baseline:** [Run 48015031194](https://github.com/rango-udi/symmetrical-giggle/actions/runs/48015031194) passed for revision `43c7c69ec973fca618679484c09f7fc7336a1280`, including `testDebugUnitTest assembleDebug`.
- **Backend attachment baseline:** [Run 48015060935](https://github.com/rango-udi/symmetrical-giggle/actions/runs/48015060935) passed for revision `da29884c1adb6ac48860a00d27a1a69cb7e364ff`.
- Recipient-notification extraction and focused tests passed in [Run 48021776978](https://github.com/rango-udi/symmetrical-giggle/actions/runs/48021776978) for commit `80ec0ea`.
- Delivery-state extraction, controller delegation, and focused tests passed in [Run 48033145063](https://github.com/rango-udi/symmetrical-giggle/actions/runs/48033145063) for commit `eaab613`.
- Sender/administrator authorization extraction passed in [Run 48034213534](https://github.com/rango-udi/symmetrical-giggle/actions/runs/48034213534) for commit `36ae4ea`.
- The initial authenticated WebSocket transport, after-commit event publication, and focused handler tests passed in [Run 48035794022](https://github.com/rango-udi/symmetrical-giggle/actions/runs/48035794022) for commit `e52f767`.
- Android WebSocket client integration and debug APK assembly passed in [Run 48039848269](https://github.com/rango-udi/symmetrical-giggle/actions/runs/48039848269) for commit `59c90aa`.
- Timestamp precision normalization and its JVM regression tests passed in the latest [Android CI Run 48040579815](https://github.com/rango-udi/symmetrical-giggle/actions/runs/48040579815) for commit `8214ef6`; the job completed successfully with `testDebugUnitTest assembleDebug`.
- Earlier rapid-push runs were cancelled by the workflow concurrency policy. Android CI Run 48039537157 failed on an intermediate revision because a call to `notifyFailure` omitted its required status-code argument; the subsequent fix and latest successful run verify that this compile failure is no longer present.

### Attachment lifecycle and client contract

- Authenticated uploads create owner-bound records in `pending_attachments`.
- Message submission accepts server-issued attachment identifiers, locks and validates ownership/expiration, and consumes pending records in the message transaction.
- Attachment metadata is read from persistence rather than trusted from client-supplied URL, type, MIME type, file name, or size.
- Orphan cleanup preserves unexpired pending uploads as well as attachments referenced by persisted messages, then removes expired pending records.
- Android message submission preserves the upload identifier returned by the backend.
- Android has a dedicated DTO serialization test for the server-issued attachment ID and nested message request payload.
- Backend pending-upload tests cover registration ownership, retention timestamps, metadata provenance, invalid owners, duplicate identifiers, and cross-account claims.

### Recipient notification responsibility

- `MessageApplicationService` delegates recipient fan-out to `MessageRecipientNotificationService`.
- The extracted service creates per-recipient delivery-state records and selects standard, reply, or mention notification types.
- The extracted operation uses `Propagation.MANDATORY` so it can only execute inside the caller's message transaction; delivery-state and notification writes therefore remain part of message creation atomicity.
- Focused unit tests cover standard notifications, reply notifications, mention notifications, and the message-service delegation boundary.

### Delivery-state responsibility

- `MessageDeliveryService` owns recipient-specific delivered/read transitions and delivery-state lookup.
- `MessageApplicationService` no longer depends on `MessageDeliveryStatusRepository` or exposes delivery-state mutation methods.
- `MessageController` delegates explicit delivered/read acknowledgements and automatic read acknowledgements from history/sync to `MessageDeliveryService`.
- Delivery transitions authorize the recipient against the route conversation and message before querying or updating the recipient state.
- Focused unit tests cover delivered/read transitions, inactive-member rejection, and the default `SENT` state when no recipient record exists.

### Message modification authorization

- `MessageAuthorizationService` owns the shared message modification policy used by edit and delete operations.
- A message sender may modify their own message; another actor must have an active `ADMIN` participant record in the same conversation.
- The authorization service validates message-to-route conversation scope and active conversation membership before checking the sender/administrator rule.
- `MessageApplicationService` delegates edit/delete authorization and no longer queries `ConversationParticipantRepository` directly.
- Focused tests cover sender access, active administrator access, regular-member rejection, inactive administrator rejection, and message/conversation scope checks.

### Real-time messaging integration

- `ConversationWebSocketConfig` registers the authenticated raw WebSocket endpoint at `/ws/conversations`; the existing stateless JWT resource-server filter chain protects the HTTP upgrade request.
- Clients authenticate with the existing bearer access token and subscribe using JSON `SUBSCRIBE` / `UNSUBSCRIBE` commands scoped to a conversation identifier.
- `ConversationWebSocketHandler` authorizes the authenticated principal against active conversation membership before registering a subscription and rechecks membership before every event delivery.
- `MessageRealtimeEventPublisher` creates version-one message event envelopes for message creation, editing, and deletion. `@TransactionalEventListener(AFTER_COMMIT)` prevents delivery for rolled-back transactions.
- The event payload is an explicit transport record; domain aggregates are not serialized directly.
- Backend unit tests cover authorized and unauthorized subscriptions, unsubscribe behavior, and event fan-out; the backend transport passed CI as recorded above.
- Android `ConversationRealtimeClient` uses OkHttp WebSocket with a Bearer access token, bounded exponential reconnect backoff, and token refresh after HTTP 401 handshakes.
- `ChatViewModel` subscribes while the chat screen is active, maps message lifecycle events into the local message list, and reloads the latest 50 messages through REST after each successful connection.
- `MessageRepositoryImpl` validates event schema version and active conversation scope before mapping event payloads into `Message` domain objects.
- `ChatFragment` now starts and stops the WebSocket connection with its visible lifecycle; the three-second message polling loop has been removed.
- Android JVM tests cover valid event mapping, unsupported schema versions, mismatched conversation IDs, and ISO timestamp normalization for zero-, milli-, micro-, and nanosecond precision. Android unit tests and debug APK assembly passed in Run 48040579815 for commit `8214ef6`.
- The connection registry is in-memory and supports only a single backend instance; cross-instance fan-out remains future work.

### CI configuration

- `.github/workflows/backend-ci.yml` runs the backend Gradle test task for backend changes.
- `.github/workflows/android-ci.yml` runs Android JVM unit tests and assembles a debug APK for Android changes.
- Android CI supplies non-production placeholder values and does not require the private Firebase `google-services.json`; the Google Services plugin is applied locally only when that file exists.
- Android CI does not currently run emulator-based instrumentation tests or release signing.

## Repository scope and inventory

The repository contains a Spring Boot backend and native Android application. The Web frontend is absent. flutter/ is reserved for a future independent Flutter client.

| Production source set | Java files |
|---|---:|
| Backend | 221 |
| Android | 138 |
| Total | 359 |

The historical Git tree contained 710 tracked files, including 54 files under docs/. Counts are Git-tree inventories, not build or test results.

## Technology declarations

- Backend Spring Boot plugin: 4.0.6; Java toolchain: 21; Gradle wrapper: 9.5.1.
- Android Gradle Plugin: 9.2.1; compile SDK: 36; minimum SDK: 24; Java compatibility: 11.
- Backend declares MVC, Security, JPA, Redis, Elasticsearch, Flyway, AMQP, Kafka, mail, Quartz, and WebSocket dependencies.
- Database migrations are under backend/src/main/resources/db/migration/.
- Local Compose declares PostgreSQL 16, RabbitMQ 3.12-management, Redis 8.2, and Elasticsearch 9.2.8.

Dependency declarations do not prove that integrations are active or tested.

## Real-time messaging

**Status: Backend and Android implementation integrated; production verification remains incomplete.**
- Backend provides JWT-authenticated `/ws/conversations`, active-member subscription authorization, after-commit message event publication, and focused handler tests.
- Android uses OkHttp WebSocket, subscribes to the active conversation, maps version-one message events, and reconnects with bounded exponential backoff.
- REST remains authoritative for message commands, initial history, and reconnect reconciliation; Android reloads the latest 50 messages after reconnect.
- The former three-second message polling loop has been removed.
- JWT handshake integration tests, rollback/no-event integration coverage, removed-member delivery integration coverage, Android lifecycle instrumentation tests, deeper offline history recovery, and multi-instance fan-out remain open.

See realtime-messaging.md and decisions/ADR-0002-realtime-messaging.md.

## Configuration remediation

The following source changes are present on main:
- JWT settings are centralized in JwtProperties and require an environment-supplied secret of at least 32 UTF-8 bytes.
- SecurityConfig and JwtTokenProvider use the same validated JWT properties; the predictable built-in JWT fallback was removed.
- application.yaml no longer supplies a default datasource password.
- Hibernate schema mode is validate and SQL statement logging is disabled by default.
- CORS origins are configurable and empty by default for the Android-only repository.
- Flyway Gradle credentials are sourced from environment variables rather than a checked-in password.
- Bash and PowerShell startup scripts load backend/.env and validate local PostgreSQL/JWT settings.
- Unit tests cover valid and invalid JWT configuration values.

The local .env template contains placeholders, not usable credentials. Developers must set matching PostgreSQL passwords and generate a unique JWT secret before startup.

## Remaining quality work

- JavaDoc coverage is not complete. Production source inventory is 208 backend and 137 Android Java files.
- Remaining high-responsibility application services still require characterization tests and incremental decomposition; recipient fan-out, delivery-state management, and sender/administrator modification authorization have been extracted.
- WebSocket backend transport and Android client integration are implemented. Backend CI passed for the backend transport; Android CI verification of the client integration passed in Run 48039848269 for commit `59c90aa`.
- API references and historical reports require continued reconciliation against source and tests.
- Backend and Android CI workflows are present. Sender/administrator authorization and the initial WebSocket backend transport pass Backend CI. The latest backend transport CI-verified revision is `e52f767`; Android integration verification passed in Run 48039848269 for commit `59c90aa`.
- Architecture, JavaDoc coverage, and Android instrumentation-test gates remain future work.

## Verification limitations

Changes were made through the GitHub API and reviewed through source reads. Successful GitHub Actions runs are linked above for the exact revisions they tested. The sender/administrator authorization refactor passed in Backend CI. The WebSocket backend transport changes passed Backend CI in Run 48035794022 for `e52f767`. Docker-backed end-to-end tests, emulator instrumentation tests, release signing, and runtime security behavior have not been verified by these CI workflows.
