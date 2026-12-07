# Current Implementation Baseline

**Verified against:** \`main\` at commit \`748ae06bf14982db075cf86caa94650acad461db\`  
**Assessment date:** 2026-12-08  
**Purpose:** Record what is present in the repository, not what is planned.

## 1. Repository scope

The repository contains a Spring Boot backend and a native Android client. The Web frontend has been removed. The root-level \`flutter/\` directory is a placeholder for a future independent Flutter client; it is not yet a Flutter application.

The checked-in tree contains 710 tracked files at the assessed revision, including 54 files under \`docs/\`.

## 2. Source and test inventory

| Source set | Java files |
|---|---:|
| Backend production: \`backend/src/main/java/\` | 208 |
| Backend unit/integration tests: \`backend/src/test/java/\` | 8 |
| Backend E2E tests: \`backend/src/e2eTest/java/\` | 10 |
| Android production: \`android/app/src/main/java/\` | 137 |
| Android JVM tests: \`android/app/src/test/java/\` | 1 |
| Android instrumentation tests: \`android/app/src/androidTest/java/\` | 1 |

These are file counts from the Git tree, not test execution results.

## 3. Technology declarations

### Backend

- Spring Boot plugin: 4.0.6
- Java toolchain: 21
- Gradle wrapper distribution: 9.5.1
- Declared integration libraries include Spring MVC, Spring Security, JPA, Redis, Elasticsearch, Flyway, RabbitMQ/AMQP, Kafka, mail, Quartz, and WebSocket.
- Database migrations are stored under \`backend/src/main/resources/db/migration/\`.

A declared dependency does not establish that its runtime integration is configured or exercised. Verify each integration in code and tests before describing it as active.

### Android

- Android Gradle Plugin: 9.2.1
- Compile SDK: 36
- Minimum SDK: 24
- Source/target compatibility: Java 11
- Networking dependencies include Retrofit and OkHttp.
- The Android application package namespace is \`com.app.chatapp\`.

### Local infrastructure

The checked-in Compose file declares PostgreSQL 16, RabbitMQ 3.12-management, Redis 8.2, and Elasticsearch 9.2.8. These are local-development image declarations, not a statement about production deployment versions.

## 4. Real-time messaging status

**Status: Not implemented end-to-end.**

Verified source facts:

- The backend build declares \`spring-boot-starter-websocket\`.
- No WebSocket endpoint, handler, handshake interceptor, or subscription authorization implementation is present in the backend Java source tree at this revision.
- Android \`ChatViewModel\` declares \`POLL_INTERVAL = 3000\`, schedules a polling runnable, and calls the REST message synchronization path.
- The backend exposes a REST message synchronization endpoint under the conversation messages resource.

The WebSocket migration is therefore an accepted target only. See [Real-time Messaging](realtime-messaging.md) and [ADR-0002](decisions/ADR-0002-realtime-messaging.md).

## 5. Configuration and security findings

The assessed revision contains configuration that must be remediated before production use:

- \`backend/build.gradle.kts\` contains a literal local database password in the Flyway configuration and hard-coded datasource credentials in the \`bootRun\` task.
- \`application.yaml\` contains a default datasource password and a predictable fallback JWT signing secret.
- \`SecurityConfig\` and \`JwtTokenProvider\` repeat the fallback JWT secret.
- JPA schema mode is \`update\` while Flyway migrations are present.
- SQL statement logging is enabled by default.
- CORS explicitly allows localhost Web origins even though the Web frontend has been removed.
- The development startup scripts do not currently load \`backend/.env\` into the backend process environment.

These findings are recorded for remediation; this baseline does not claim they have already been fixed. Do not reuse the checked-in fallback JWT secret for any deployed environment.

## 6. Documentation and automation status

- JavaDoc requirements are documented in [JavaDoc Standard](../development/java-documentation.md).
- The production source inventory is 208 backend Java files and 137 Android Java files.
- The repository has a root \`CODEOWNERS\` file, but no GitHub Actions workflow is present at the assessed revision.
- API documents are maintained Markdown references and must be checked against current controllers, DTOs, security rules, tests, and generated OpenAPI output.
- Historical audit and implementation reports remain under \`docs/reports/\`; they are point-in-time records, not current specifications.

## 7. Verification limitations

This baseline is a static source-tree inspection. It does not claim that backend compilation, Android compilation, unit tests, E2E tests, container integrations, or runtime WebSocket behavior have passed. Record those results only after executing the relevant commands in a suitable environment.

## 8. Next remediation sequence

1. Remove hard-coded and predictable secrets from runtime and Gradle configuration; load local environment variables explicitly.
2. Correct the real-time messaging implementation and test contract.
3. Add CI for backend and Android validation.
4. Refactor high-responsibility application services behind characterization tests.
5. Increase meaningful JavaDoc coverage across backend and Android production source.
6. Validate and reconcile API and operational documentation against implementation.
