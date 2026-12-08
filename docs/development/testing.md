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

The repository GitHub Actions workflow `.github/workflows/android-ci.yml` runs the host-side unit tests and assembles a debug APK on pushes and pull requests that change `android/**`:

```bash
cd android
./gradlew --no-daemon testDebugUnitTest assembleDebug
```

The CI job supplies non-production placeholder values for the API base URL, Google web client ID, GIPHY key, and KLIPY key. It deliberately does not require or generate a Firebase project configuration. The Google Services Gradle plugin is applied only when `android/app/google-services.json` exists. Local developers who need Firebase/Google sign-in must provide their own project configuration and valid web client ID; CI placeholders are not usable credentials and must never be used in a release build.

The Android CI workflow currently verifies JVM unit tests and debug APK assembly. It does not run emulator-based instrumentation tests, release signing, Play integrity checks, or live authentication against Firebase.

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
