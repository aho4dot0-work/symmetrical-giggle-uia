# Development Environment Setup

## 1. Clone the repository

```bash
git clone <repository-url>
cd symmetrical-giggle
```

## 2. Configure backend environment

```bash
cp backend/.env.template backend/.env
```

Edit `backend/.env` with local database, cache, broker, email and JWT settings as required by the template. Keep this file untracked.

## 3. Start infrastructure and backend

Linux/macOS:

```bash
./scripts/start-dev.sh
```

Windows PowerShell:

```powershell
.\scripts\start-dev.ps1
```

The scripts start Docker Compose infrastructure and the Spring Boot backend. Verify with `./scripts/health-check.sh` or `./scripts/health-check.ps1`.

## 4. Configure Android

Open `android/` in Android Studio. Set `chatappApiBaseUrl` and `google.web_client_id` in Gradle properties, environment variables, or `android/local.properties`. For the Android emulator, the host machine is usually reachable at `10.0.2.2`; for a physical device, use a reachable LAN address or configured HTTPS endpoint.

## 5. Useful endpoints

- Backend health: `http://localhost:8081/actuator/health`
- Swagger UI: `http://localhost:8081/swagger-ui/index.html`

## 6. Stop and reset

Use `scripts/stop-dev.*` to stop the backend and infrastructure without deleting database volumes. Use `scripts/reset-dev.*` only when you intentionally want to reset local data; pass `--keep-database` or `-KeepDatabase` to preserve database volumes.

## Scope note

The Web frontend has been removed. `flutter/` is a reserved root directory for a future Flutter client, not a submodule of Android.
