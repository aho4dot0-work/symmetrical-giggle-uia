# Current Implementation Baseline

**Historical source inventory:** main at commit c13fa77685cede8696a814f37f1b517f677e36f2  
**Configuration remediation:** main at commit b1012326dfc9458da563a70215003d75c1461001  
**JWT configuration tests:** main at commit a1008919f9daf399f8556e59cfacb179bb67ec4c  
**Assessment date:** 2026-12-08

## Latest verified implementation update

**Current main revision at review:** `da29884c1adb6ac48860a00d27a1a69cb7e364ff`

### CI status

- **Android CI baseline:** [Run 48014107333](https://github.com/rango-udi/symmetrical-giggle/actions/runs/48014107333) passed for revision `7c4ff3c861fdf930ad4953d3615dec2afbf9bb58`. It executed `testDebugUnitTest assembleDebug`.
- **Backend CI baseline:** [Run 48011568666](https://github.com/rango-udi/symmetrical-giggle/actions/runs/48011568666) passed for revision `90c2ee8843209d8a582daadc41cdd4f6067652e1`.
- Expanded Android attachment serialization tests are running in [Run 48015031194](https://github.com/rango-udi/symmetrical-giggle/actions/runs/48015031194) for revision `43c7c69ec973fca618679484c09f7fc7336a1280`.
- Expanded backend pending-upload registration tests are running in [Run 48015060935](https://github.com/rango-udi/symmetrical-giggle/actions/runs/48015060935) for revision `da29884c1adb6ac48860a00d27a1a69cb7e364ff`.

The latest two runs were in progress at the time this document was updated; their final results must be checked in GitHub Actions before treating the new tests as passing.

### Attachment lifecycle and client contract

- Authenticated uploads create owner-bound records in `pending_attachments`.
- Message submission accepts server-issued attachment identifiers, locks and validates ownership/expiration, and consumes pending records in the message transaction.
- Attachment metadata is read from persistence rather than trusted from client-supplied URL, type, MIME type, file name, or size.
- Orphan cleanup preserves unexpired pending uploads as well as attachments referenced by persisted messages, then removes expired pending records.
- Android message submission preserves the upload identifier returned by the backend.
- Android now has a dedicated DTO serialization test for the server-issued attachment ID and nested message request payload.
- Backend pending-upload tests cover registration ownership, retention timestamps, metadata provenance, invalid owners, duplicate identifiers, and cross-account claims.

### CI configuration

- `.github/workflows/backend-ci.yml` runs the backend Gradle test task for backend changes.
- `.github/workflows/android-ci.yml` runs Android JVM unit tests and assembles a debug APK for Android changes.
- Android CI supplies non-production placeholder values and does not require the private Firebase `google-services.json`; the Google Services plugin is applied locally only when that file exists.
- Android CI does not currently run emulator-based instrumentation tests or release signing.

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
- Backend and Android CI workflows are now present; expanded attachment tests still require their latest runs to finish successfully.
- Architecture, JavaDoc coverage, and Android instrumentation-test gates remain future work.

## Verification limitations

Changes were made through the GitHub API and reviewed through source reads. Successful GitHub Actions runs are linked above for the exact revisions they tested. Pending runs are explicitly identified and must not be treated as passed. Docker-backed end-to-end tests, emulator instrumentation tests, release signing, and runtime security behavior have not been verified by these CI workflows.
