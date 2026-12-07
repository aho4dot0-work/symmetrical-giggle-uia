# Getting Started

This repository contains a Spring Boot backend and a native Android client. A Flutter client is reserved as a separate top-level platform and has not yet been scaffolded. There is no Web frontend.

## Prerequisites

- Java 21+
- Docker Engine/Desktop with the Docker Compose plugin
- Android Studio and Android SDK (for Android development)
- Git

Verify the backend prerequisites:

```bash
java --version
docker --version
docker compose version
```

## Start the backend

```bash
cp backend/.env.template backend/.env
# Edit backend/.env with local credentials and service configuration.
./scripts/start-dev.sh
```

The backend API is available at `http://localhost:8081`; Swagger UI is at `http://localhost:8081/swagger-ui/index.html` and health is at `http://localhost:8081/actuator/health`.

On Windows PowerShell:

```powershell
Copy-Item backend/.env.template backend/.env
# Edit backend/.env, then:
.\scripts\start-dev.ps1
```

## Run Android

Open `android/` in Android Studio. Configure `chatappApiBaseUrl`, `google.web_client_id`, and optional third-party API keys through Gradle properties, environment variables, or the untracked `android/local.properties` file. For the Android emulator, the host machine is normally reached through `10.0.2.2` rather than `localhost`.

## Stop and verify

```bash
./scripts/health-check.sh
./scripts/stop-dev.sh
```

See [scripts/README.md](scripts/README.md), [Android setup](docs/development/android-setup.md), and [architecture overview](docs/architecture/overview.md) for details.
