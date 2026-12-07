# Development Scripts

All commands are run from the repository root. The scripts manage the backend and its Docker Compose infrastructure; Android is developed and run through Android Studio. There is no Web frontend or Node.js development server in this repository.

## Prerequisites

- Java 21+
- Docker Engine/Desktop with Docker Compose plugin
- `curl`
- Gradle wrapper in `backend/` (or a compatible system Gradle installation)
- Android Studio and Android SDK for Android development

## Common commands

| Task | Linux/macOS | Windows PowerShell |
|---|---|---|
| Start backend + infrastructure | `./scripts/start-dev.sh` | `./scripts/start-dev.ps1` |
| Check services | `./scripts/health-check.sh` | `./scripts/health-check.ps1` |
| Stop services | `./scripts/stop-dev.sh` | `./scripts/stop-dev.ps1` |
| Reset local environment | `./scripts/reset-dev.sh` | `./scripts/reset-dev.ps1` |
| Run backend E2E tests | `./scripts/run-e2e.sh` | `./scripts/run-e2e.ps1` |

`reset-dev` removes local Docker volumes unless `--keep-database` / `-KeepDatabase` is supplied. Read the script before running a destructive reset.

## Services

| Service | Default address | Purpose |
|---|---|---|
| Backend API | `http://localhost:8081` | Spring Boot REST API |
| Swagger UI | `http://localhost:8081/swagger-ui/index.html` | API documentation |
| Health endpoint | `http://localhost:8081/actuator/health` | Backend health |
| PostgreSQL | `localhost:5432` | Primary database |
| Redis | `localhost:6379` | Cache / supporting services |
| RabbitMQ | `localhost:5672` | Messaging infrastructure |
| RabbitMQ management | `http://localhost:15672` | Broker administration |
| Elasticsearch | `http://localhost:9200` | Search infrastructure |

Ports may be overridden using the environment variables read by the backend and Docker Compose configuration.

## Environment configuration

Copy `backend/.env.template` to `backend/.env` and fill in local values. Never commit `.env`, private keys, service-account files, local Android `local.properties`, or runtime uploads. The root `.gitignore` excludes these paths.

## Logs and process files

The scripts create local `logs/` and `logs/pids/` directories. These are runtime artifacts and are ignored by Git. Backend logs are written to `logs/backend.log`.

## Android development

Open `android/` in Android Studio. Configure `chatappApiBaseUrl` and required client IDs through Gradle properties, environment variables, or `android/local.properties`. Android emulator access to a backend on the host normally uses `10.0.2.2` instead of `localhost`.

## Real-time messaging status

The target architecture uses authenticated WebSocket events for new messages and REST for history, pagination, and uploads. The current three-second polling code remains active until the backend and Android WebSocket implementation, authorization checks, reconnect behavior, and tests are completed together.
