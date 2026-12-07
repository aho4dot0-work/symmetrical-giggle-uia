# Current Implementation Baseline

**Historical source inventory:** main at commit c13fa77685cede8696a814f37f1b517f677e36f2  
**Configuration remediation:** main at commit b1012326dfc9458da563a70215003d75c1461001  
**Assessment date:** 2026-12-08

## Repository scope and inventory

The repository contains a Spring Boot backend and native Android application. The Web frontend is absent. flutter/ is reserved for a future independent Flutter client.

| Production source set | Java files |
|---|---:|
| Backend | 208 |
| Android | 137 |
| Total | 345 |

The historical source tree contained 710 tracked files, including 54 files under docs/. Counts are Git-tree inventories, not build or test results.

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

## Configuration remediation in b101232

The following source changes are now present on main:
- JWT settings are centralized in JwtProperties and require an environment-supplied secret of at least 32 UTF-8 bytes.
- SecurityConfig and JwtTokenProvider use the same validated JWT properties; the predictable built-in JWT fallback was removed.
- application.yaml no longer supplies a default datasource password.
- Hibernate schema mode is validate and SQL statement logging is disabled by default.
- CORS origins are configurable and empty by default for the Android-only repository.
- Flyway Gradle credentials are sourced from environment variables rather than a checked-in password.
- Bash and PowerShell startup scripts load backend/.env and validate local PostgreSQL/JWT settings.

The local .env template contains placeholders, not usable credentials. Developers must set matching PostgreSQL passwords and generate a unique JWT secret before startup.

## Remaining quality work

- JavaDoc coverage is not complete. Production source inventory is 208 backend and 137 Android Java files.
- High-responsibility application services still require characterization tests and incremental decomposition.
- WebSocket delivery and CI automation are not yet implemented/verified.
- API references and historical reports require continued reconciliation against source and tests.

## Verification limitations

The configuration change has been statically reviewed through GitHub source reads. Backend compilation, unit tests, E2E tests, Android compilation, Docker startup, and runtime security behavior have not been executed in this environment. Do not interpret source inspection as a passing build.
