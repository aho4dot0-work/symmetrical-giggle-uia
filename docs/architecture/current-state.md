# Current Implementation Baseline

**Historical source inventory:** main at commit c13fa77685cede8696a814f37f1b517f677e36f2  
**Configuration remediation:** main at commit b1012326dfc9458da563a70215003d75c1461001  
**JWT configuration tests:** main at commit a1008919f9daf399f8556e59cfacb179bb67ec4c  
**Assessment date:** 2026-12-08

## Latest verified implementation update

**Reviewed main revision:** `e1b522162a14a9b974c61a4ebbe838268128f0f6`  
**Backend CI verification:** [Run 48011568666](https://github.com/rango-udi/symmetrical-giggle/actions/runs/48011568666) passed for backend revision `90c2ee8843209d8a582daadc41cdd4f6067652e1`. Later commits in this update contain documentation and the Android attachment-ID compatibility correction; the Android source is not covered by the current CI workflow.

### Attachment lifecycle

- Authenticated uploads create owner-bound records in `pending_attachments`.
- Message submission accepts server-issued attachment identifiers, locks and validates ownership/expiration, and consumes pending records in the message transaction.
- Attachment metadata is taken from persistence rather than client-supplied URL, type, MIME type, file name, or size.
- Orphan cleanup now preserves unexpired pending uploads as well as attachments referenced by persisted messages, then removes expired pending records.
- Android message submission preserves the upload identifier returned by the backend. Existing-message attachment forwarding still requires an explicit authorized copy/re-upload flow.

The backend CI passed after the pending-attachment implementation and related test updates. The repository workflow currently runs backend tests only; it does not compile or test the Android application.

## Repository scope and inventory

The repository contains a Spring Boot backend and native Android application. The Web frontend is absent. flutter/ is reserved for a future independent Flutter client.

| Production source set | Java files |
|---|---:|
| Backend | 208 |
| Android | 137 |
| Total | 345 |

The historical Git tree contained 710 tracked files, including 54 files under docs/. Counts are Git-tree inventories, not build or test results.

## Technology declarations

- Backend Spring Boot plugin: 4.0.6; Java toolchain: 21; Gradle wrapper: 9.5.1.
- Android Gradle Plugin: 9.2.1; compile SDK: 36; minimum SDK: 24; Java compatibility: 11.
- Backend declares MVC, Security, JPA, Redis, Elasticsearch, Flyway, AMQP, Kafka, mail, Quartz, and WebSocket dependencies.
- Database migrations are under backend/src/main/resources/db/migration/.
- Local Compose declares PostgreSQL 16, RabbitMQ 3.12-management, Redis 8.2, and Elasticsearch 9.2.8.

Dependency declarations do not prove that integrations are active or tested.

## Real-time messaging

**Status: Not implemented end-to-end.**
- Backend build declares spring-boot-starter-websocket, but no backend Java WebSocket endpoint, handler, handshake interceptor, or subscription authorization is present.
- Android ChatViewModel still declares POLL_INTERVAL = 3000 and calls the REST sync endpoint.
- REST remains the current message synchronization mechanism.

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
- High-responsibility application services still require characterization tests and incremental decomposition.
- WebSocket delivery and end-to-end tests are not implemented.
- API references and historical reports require continued reconciliation against source and tests.
- CI currently validates the backend test task; Android CI and architecture/JavaDoc coverage gates remain future work.

## Verification limitations

Changes were made through the GitHub API and statically reviewed through source reads. Backend compilation and test execution, Android compilation, Docker startup, and runtime security behavior have not been executed in this environment. The presence of a test class or CI workflow is not evidence that the test has passed.
