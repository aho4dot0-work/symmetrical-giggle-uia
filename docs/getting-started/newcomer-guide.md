# Newcomer Guide

This guide introduces the current repository: a Spring Boot backend and a native Android client. There is no Web frontend. Flutter is reserved as a separate top-level client directory and has not yet been scaffolded.

## 1. Understand the repository

| Path | Responsibility |
|---|---|
| `backend/` | Spring Boot application, domain modules, REST APIs, persistence, migrations and infrastructure configuration |
| `android/` | Native Android application |
| `flutter/` | Reserved for a future independent Flutter application |
| `docs/` | Architecture, API, setup and testing documentation |
| `scripts/` | Backend and infrastructure development scripts |

Start with [architecture overview](../architecture/overview.md), [bounded contexts](../architecture/bounded-contexts.md), and [repository structure](../architecture/project-structure.md).

## 2. Prepare your environment

Backend development requires Java 21+, Docker with the Docker Compose plugin, and Git. Android development additionally requires Android Studio and the Android SDK. See [requirements](requirements.md) for the full list.

## 3. Configure and start the backend

```bash
cp backend/.env.template backend/.env
# Edit backend/.env with local service credentials.
./scripts/start-dev.sh
```

On Windows PowerShell:

```powershell
Copy-Item backend/.env.template backend/.env
.\scripts\start-dev.ps1
```

The default backend endpoints are:

- REST API: `http://localhost:8081`
- Swagger UI: `http://localhost:8081/swagger-ui/index.html`
- Health: `http://localhost:8081/actuator/health`

## 4. Run Android

Open the `android/` directory in Android Studio. Configure the API base URL and required Google web client ID using Gradle properties, environment variables, or the untracked `android/local.properties` file. When using the Android emulator to reach a backend running on the host, use `10.0.2.2` instead of `localhost`.

See [Android design](../android/DESIGN.md) and [Android setup](../development/android-setup.md).

## 5. Run tests

Backend unit and integration tests are under `backend/src/test/`; end-to-end tests are under `backend/src/e2eTest/`. Android unit and instrumentation tests are under `android/app/src/test/` and `android/app/src/androidTest/` respectively. See the [testing guide](../development/testing.md).

## 6. Messaging architecture status

REST remains responsible for message history, pagination, uploads and request/response operations. The target design uses authenticated WebSocket events for real-time message delivery. The Android chat screen still contains the legacy three-second polling loop; this is not considered migrated until backend authorization, event delivery, Android lifecycle handling, reconnect/reconciliation and tests are complete.

## 7. Contribution rules

- Keep backend, Android and future Flutter clients as separate top-level projects.
- Do not reintroduce a Web frontend into this repository without an explicit scope change.
- Do not commit `.env`, local credentials, build output, logs, or `backend/uploads/` runtime data.
- Keep domain logic out of presentation and infrastructure layers.
- Add tests for behavior changes and JavaDoc for public Java API elements.
