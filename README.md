# Chat Application

A multi-platform chat application repository containing a Spring Boot backend and a native Android client. A Flutter client is planned as a separate top-level platform directory. The former Web frontend is not part of this repository.

## Repository layout

| Directory | Responsibility |
|---|---|
| \`backend/\` | Spring Boot API, domain modules, persistence, migrations and infrastructure |
| \`android/\` | Native Android application |
| \`flutter/\` | Reserved for a future independent Flutter application |
| \`docs/\` | Architecture, API, development standards and project records |
| \`scripts/\` | Local development and repository helper scripts |

## Prerequisites

- Java 21 for the backend
- Docker Engine and Docker Compose for local infrastructure
- Android Studio and Android SDK for Android development
- Git

## Start the backend

Copy \`backend/.env.template\` to \`backend/.env\`, configure local credentials, then follow the [getting-started guide](GETTING_STARTED.md). Do not commit local environment files or secrets.

## Run Android

Open the \`android/\` directory in Android Studio. Configure the API base URL and required Google client ID through Gradle properties, environment variables, or the untracked \`android/local.properties\` file. For the Android emulator, the host machine is normally reachable through \`10.0.2.2\`, not \`localhost\`.

## Flutter

The \`flutter/\` directory is reserved for a future independent client. It is not currently a Flutter application.

## Architecture and implementation status

The backend is organized as a single Spring Boot application with feature-oriented domain packages. See the [architecture overview](docs/architecture/overview.md), [current implementation baseline](docs/architecture/current-state.md), and [architecture decision records](docs/architecture/decisions/).

**Real-time messaging is implemented across Backend and Android.** The backend exposes an authenticated `/ws/conversations` endpoint, authorizes active conversation membership, and publishes versioned message lifecycle events after transaction commit. Android uses an authenticated OkHttp WebSocket client, validates event version and conversation scope, reconnects with bounded backoff, and reconciles recent history through REST. The former three-second polling loop has been removed. The initial in-memory session registry is single-instance only; additional security integration, lifecycle instrumentation, durable recovery, and multi-instance delivery remain release gates. See the [real-time messaging decision and migration contract](docs/architecture/realtime-messaging.md). REST remains authoritative for commands and message history.

## Documentation

Start with the [documentation index](docs/README.md). The documentation governance rules are in [Documentation Standards](docs/standards/documentation-governance.md), and the source-code quality principles are in [Clean Code Standards](docs/standards/clean-code.md).

## Copyright and license

This project is maintained by [Rango Udi](https://github.com/rango-udi). Copyright in original project materials created or lawfully owned by Rango Udi is stated in [COPYRIGHT](COPYRIGHT). The project is distributed under GNU GPL v3; see [LICENSE](LICENSE). Third-party components and contributor-authored materials retain their respective rights and notices.
