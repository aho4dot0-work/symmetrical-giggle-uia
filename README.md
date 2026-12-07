# Chat Application

A multi-platform chat application repository containing a Spring Boot backend and a native Android client. A Flutter client is planned as a separate top-level platform directory.

## Repository layout

| Directory | Responsibility |
|---|---|
| `backend/` | Spring Boot API, persistence, messaging and infrastructure |
| `android/` | Native Android application |
| `flutter/` | Reserved for the future Flutter client |
| `docs/` | Architecture, API and development documentation |
| `scripts/` | Repository helper scripts |

## Prerequisites

- Java 21 for the backend
- Gradle wrapper included in `backend/`
- Android Studio and the Android SDK for the native client
- PostgreSQL and the external services configured by the backend

## Backend

```bash
cd backend
./gradlew bootRun
```

Configure secrets and service endpoints through environment variables or local, untracked configuration. Do not commit credentials.

## Android

Open the `android/` directory in Android Studio. Configure the required API base URL and third-party client/API keys through Gradle properties, environment variables, or local `local.properties`.

## Flutter

The `flutter/` directory is reserved. The Flutter application has not yet been scaffolded.

## Architecture and real-time messaging

See `docs/architecture/REPOSITORY_STRUCTURE.md` for the platform layout and the intended REST/WebSocket responsibility boundary. The authenticated WebSocket migration is a required next implementation step. Until that migration is completed and tested end-to-end, the existing Android chat polling implementation remains active; do not treat WebSocket support as complete.
