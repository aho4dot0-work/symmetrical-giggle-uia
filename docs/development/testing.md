# Testing Guide

This repository currently contains backend and Android test suites. The removed Web frontend has no test project in the current scope.

## Backend tests

- Unit and slice/integration tests: `backend/src/test/java/`
- End-to-end tests: `backend/src/e2eTest/java/`
- Test resources: `backend/src/test/resources/`

Run the backend unit/integration suite:

```bash
cd backend
./gradlew test
```

Run the configured end-to-end test task:

```bash
cd backend
./gradlew e2eTest
```

The E2E suite uses Testcontainers and requires a working Docker environment. Review the Gradle task definitions in `backend/build.gradle.kts` if task names change.

## Android tests

- Local JVM tests: `android/app/src/test/`
- Instrumentation tests: `android/app/src/androidTest/`

Run tests from Android Studio or use the Android Gradle wrapper from the `android/` directory:

```bash
cd android
./gradlew test
./gradlew connectedAndroidTest
```

Instrumentation tests require a configured emulator or physical device.

## Test expectations for messaging changes

The WebSocket migration must include tests for:

1. JWT-authenticated connection establishment and rejection of invalid/expired tokens.
2. Subscription authorization based on active conversation membership.
3. Message event publication only after the message transaction commits.
4. Delivery to all authorized online participants, excluding unauthorized sessions.
5. Duplicate/idempotent message handling.
6. Reconnection and REST reconciliation so events missed while offline are recovered.
7. Android lifecycle behavior: connect on active conversation, unsubscribe/disconnect when appropriate, and avoid leaking sockets across ViewModel or Activity lifecycles.

Until these tests and the Android client migration are complete, the three-second polling loop remains active and the WebSocket migration must be marked incomplete.
