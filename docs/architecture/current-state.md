# Current Implementation Baseline

**Verified against:** main at commit c13fa77685cede8696a814f37f1b517f677e36f2  
**Assessment date:** 2026-12-08

## Repository scope and inventory
The repository contains a Spring Boot backend and native Android application. The Web frontend is absent. flutter/ is reserved for a future independent Flutter client.

| Production source set | Java files |
|---|---:|
| Backend | 208 |
| Android | 137 |
| Total | 345 |

The assessed Git tree contains 710 tracked files, including 54 files under docs/. These are source-tree counts, not build or test results.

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

## Configuration findings at this revision
- Flyway Gradle configuration contained a literal database password and bootRun hard-coded datasource credentials.
- application.yaml contained predictable datasource and JWT fallbacks.
- SecurityConfig and JwtTokenProvider repeated the JWT fallback.
- Hibernate ddl-auto was update despite Flyway migrations.
- SQL statement logging was enabled by default.
- CORS allowed localhost Web origins despite removal of the Web frontend.
- Startup scripts did not consistently load backend/.env into the backend process.

This is a historical baseline for the security remediation commit; verify the resulting code and runtime after that change.

## Documentation and verification
The documentation governance, Clean Code standards, current architecture baseline, WebSocket decision, and ADR index are maintained under docs/. JavaDoc coverage is not complete. The tree at the assessed revision contains no GitHub Actions workflow.

This is static source inspection. Backend/Android compilation, tests, Docker integration, and WebSocket runtime behavior have not been verified.
