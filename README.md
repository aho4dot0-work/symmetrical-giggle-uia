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
cp backend/.env.template backend/.env
# Configure backend/.env before starting.
cd backend
set -a
source .env
set +a
./gradlew bootRun
```

Configure secrets and service endpoints through environment variables or local, untracked configuration. Do not commit credentials.

## Android

Open the `android/` directory in Android Studio. Configure the required API base URL and third-party client/API keys through Gradle properties, environment variables, or local `local.properties`.

## Flutter

The `flutter/` directory is reserved. The Flutter application has not yet been scaffolded.

## Architecture and real-time messaging

See `docs/architecture/REPOSITORY_STRUCTURE.md` for the platform layout and `docs/architecture/realtime-messaging.md` for the authenticated WebSocket protocol. The chat screen now subscribes to conversation events over WebSocket; REST remains responsible for history and message mutations. End-to-end runtime verification is still pending because the current build environment cannot download the Gradle distribution.

## Architecture references

- [Realtime messaging architecture](docs/architecture/realtime-messaging.md)

## Backend configuration

The backend requires a unique `JWT_SECRET` (at least 32 characters) and matching non-empty `POSTGRES_PASSWORD` / `SPRING_DATASOURCE_PASSWORD` values. Copy `backend/.env.template` to `backend/.env`, generate a JWT secret with `openssl rand -hex 32`, configure the database passwords, and keep `.env` out of version control. CORS is closed to cross-origin browser requests by default. Explicit trusted origins can be configured through `APP_CORS_ALLOWED_ORIGINS` if a browser-based integration is introduced in the future; this repository does not contain a Web frontend.

## Copyright and license

This project is maintained by [Rango Udi](https://github.com/rango-udi). Copyright in original project materials created or lawfully owned by Rango Udi is stated in [`COPYRIGHT`](COPYRIGHT). The project is distributed under GNU GPL v3; see [`LICENSE`](LICENSE). Third-party components and contributor-authored materials retain their respective rights and notices.
