# Windows Development Integration Guide

The repository's Windows development scripts run natively in PowerShell; WSL or Git Bash is not required for the documented workflows.

## Prerequisites

- Java 21+
- Docker Desktop with Docker Compose enabled
- Android Studio and Android SDK for Android work
- Git for Windows

## Start the backend

```powershell
Copy-Item backend/.env.template backend/.env
# Edit backend/.env with local values.
.\scripts\start-dev.ps1
```

The script starts the Docker Compose services defined in `backend/docker-compose.yml`, then launches the Spring Boot backend with the `local` profile.

## Validate and stop

```powershell
.\scripts\health-check.ps1 -Endpoints
.\scripts\stop-dev.ps1
```

Stopping services does not remove database volumes. To intentionally reset the local database, use `.\scripts\reset-dev.ps1`; use `-KeepDatabase` to preserve it.

## Android

Open `android/` in Android Studio. Set `chatappApiBaseUrl`, `google.web_client_id`, and optional provider keys using Gradle properties, environment variables, or the ignored `android/local.properties` file. Android emulators normally access the host through `10.0.2.2`.

## Troubleshooting

- If Docker services do not start, confirm Docker Desktop is running and `docker compose version` succeeds.
- If Gradle cannot resolve dependencies, verify network access and the configured Gradle JDK.
- If the Android app cannot reach the backend, verify the backend health endpoint and use the correct emulator/device host address.
- Inspect `logs/backend.log` for backend startup errors.

There is no Web frontend in the current repository scope. Flutter remains a separate future client under `flutter/`.
