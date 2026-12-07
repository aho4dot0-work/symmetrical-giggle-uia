# Development scripts and workflow

This document describes how to start, stop and manage the local development environment for the Chat App backend.

All commands assume you're running from the repository root: `d:\dev\Android_Studio_Workspace\chat-app`.

## Initial Setup

- Install prerequisites:
  - Docker & Docker Compose
  - Java 21 (for local builds)
  - Git
  - (Optional) `curl` for health checks

- Copy environment template for local overrides (edit values if needed):

  Windows PowerShell:
  - `Copy-Item backend\.env.template backend\.env`

  Linux / macOS / WSL:
  - `cp backend/.env.template backend/.env`

- Make Gradle wrapper executable (Unix-like):
  - `chmod +x backend/gradlew`

## Start Infrastructure

All infra services are defined in `backend/docker-compose.yml`.

- Start services (Postgres, RabbitMQ, Redis, Elasticsearch):
  - `docker compose -f backend/docker-compose.yml up -d`

- Check running containers:
  - `docker compose -f backend/docker-compose.yml ps`

- View logs for a service (example):
  - `docker logs --tail 200 postgres_db`

Notes:
- The compose file exposes Postgres on `${POSTGRES_PORT:-5432}`, RabbitMQ AMQP on `${RABBITMQ_AMQP_PORT:-5672}`, RabbitMQ management on `${RABBITMQ_MANAGEMENT_PORT:-15672}`, Redis on `${REDIS_PORT:-6379}`, and Elasticsearch HTTP on `${ELASTICSEARCH_HTTP_PORT:-9200}`.

## Start Backend

- From repository root, run the Spring Boot application using the Gradle wrapper in `backend/`:
  - Windows: `backend\gradlew.bat bootRun`
  - Unix/WSL/macOS: `./backend/gradlew bootRun`

**Automatic Configuration:**
The development scripts (`start-dev.ps1` and `start-dev.sh`) automatically set `SPRING_PROFILES_ACTIVE=local` before starting the backend. This ensures that:
- `application-local.yaml` is loaded if present.
- Mail health checks are disabled on startup (allowing boot without a local SMTP server).
- Your local SMTP credentials are used if configured.

- Build and run the packaged JAR:
  - `./backend/gradlew clean build -x test`
  - `java -jar backend/build/libs/*-SNAPSHOT.jar` (adjust path to produced artifact)

Environment notes:
- The backend reads env vars (see `backend/.env.template`). Ensure `backend/.env` is present or export required env vars before running.

## Run Migrations

Flyway migrations are executed automatically on application startup if Flyway is enabled in `application.yaml`.

To run migrations explicitly via Gradle (project uses Flyway through Spring Boot):
- `./backend/gradlew flywayMigrate` (only if the Flyway Gradle plugin is configured). If the task does not exist, start the application and the migrations will run at boot.

Verify migrations:
- Check Flyway history table in Postgres: `SELECT * FROM flyway_schema_history;`

## Run Tests

- Run backend unit & integration tests from `backend/`:
  - `./backend/gradlew test`

Notes:
- Integration tests may use Testcontainers and can start ephemeral Docker containers. Ensure Docker is running.

### End-to-end (E2E) tests

The project includes a dedicated E2E test suite that runs HTTP tests against a live backend instance using RestAssured.

- Build & run tests (ensure the backend is running or configure `BASE_URL` to point to a running server):
  - `./backend/gradlew e2eTest`

- Override the base URL with environment variable or Gradle property:
  - `BASE_URL=http://localhost:8081 ./backend/gradlew e2eTest`
  - or `./backend/gradlew e2eTest -PbaseUrl=http://localhost:8081`

The E2E tests are located in `backend/src/e2eTest/java` and will only use public HTTP endpoints.

### Orchestrated E2E run

Use the provided orchestration scripts to run the full stack (infra + backend) and then execute the E2E suite.

- Unix / WSL / macOS:

```bash
./scripts/run-e2e.sh
```

- Windows PowerShell:

```powershell
.\scripts\run-e2e.ps1
```

These scripts will:
- Start Docker Compose infra defined in `backend/docker-compose.yml`
- Start the backend with `./backend/gradlew bootRun`
- Wait for `/actuator/health` to report `UP`
- Run `./backend/gradlew e2eTest`
- Tear down backend/process and Docker Compose volumes when finished

## Open Swagger / OpenAPI

- The project uses SpringDoc OpenAPI. When the backend is running, open the Swagger UI (default path used by SpringDoc):
  - `http://localhost:8081/swagger-ui.html` or `http://localhost:8081/swagger-ui/index.html` (depends on configuration)

Replace `8081` with the port configured in `backend/src/main/resources/application.yaml` if different.

## Stop Everything

- Stop backend (if running via Gradle): press Ctrl+C in the `bootRun` terminal.

- Stop Docker Compose infra:
  - `docker compose -f backend/docker-compose.yml down --volumes`

## Reset Local Environment

Warning: resets remove volumes and data.

- Stop infra and remove volumes:
  - `docker compose -f backend/docker-compose.yml down --volumes`

- Remove backend build artifacts:
  - `./backend/gradlew clean`

- Remove or recreate `backend/.env` as needed (copy from `.env.template`).

## Local Debugging

- Run backend in debug mode (Gradle):
  - `./backend/gradlew bootRun --no-daemon -Dserver.port=8081 -Dspring.profiles.active=local`
  - To enable JVM remote debug on port 5005:
    - `./backend/gradlew bootRun -Dorg.gradle.jvmargs="-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=*:5005"`

Attach your IDE to `localhost:5005` (Debug configuration: Remote JVM).

## Helper scripts

Convenience scripts are provided under `/scripts` to automate common development tasks. All scripts work on Linux/macOS/WSL, and have full PowerShell equivalents for Windows.

### Available Scripts

| Purpose | Linux/macOS/WSL | Windows PowerShell |
|---------|------------------|-------------------|
| **Start all services** | `./scripts/start-dev.sh` | `.\scripts\start-dev.ps1` |
| **Stop all services** | `./scripts/stop-dev.sh` | `.\scripts\stop-dev.ps1` |
| **Restart all services** | `./scripts/restart-dev.sh` | `.\scripts\restart-dev.ps1` |
| **Check service health** | `./scripts/health-check.sh` | `.\scripts\health-check.ps1` |
| **Full reset (wipe data)** | `./scripts/reset-dev.sh` | `.\scripts\reset-dev.ps1` |
| **Reset but keep database** | `./scripts/reset-dev.sh --keep-database` | `.\scripts\reset-dev.ps1 -KeepDatabase` |
| **Run E2E tests** | `./scripts/run-e2e.sh` | `.\scripts\run-e2e.ps1` |

### Windows PowerShell Features

All PowerShell scripts (`*.ps1`) include:
- **Native PowerShell execution** — Run directly in PowerShell without requiring bash or WSL
- **Parameter support** — All options mapped to PowerShell parameters (e.g., `-KeepDatabase`)
- **Verbose output** — Add `-Verbose` flag to any script for detailed output
- **Helpful errors** — Clear guidance if required tools are missing

### Examples

**Start the development stack:**

```bash
# Linux/macOS/WSL
./scripts/start-dev.sh
```

```powershell
# Windows PowerShell
.\scripts\start-dev.ps1
```

**Reset environment but keep database:**

```bash
# Linux/macOS/WSL
./scripts/reset-dev.sh --keep-database
```

```powershell
# Windows PowerShell
.\scripts\reset-dev.ps1 -KeepDatabase
```

**Run with verbose output:**

```bash
# Linux/macOS/WSL
./scripts/start-dev.sh  # Verbose mode depends on shell script content
```

```powershell
# Windows PowerShell
.\scripts\start-dev.ps1 -Verbose
```

For complete script documentation, see [scripts/README.md](../../scripts/README.md).

Usage (Unix / WSL / macOS):
- `./scripts/start-dev.sh`
- `./scripts/stop-dev.sh`
- `./scripts/reset-dev.sh`

Windows users can run the corresponding Gradle and Docker commands directly (or port the scripts to PowerShell as needed).

## Troubleshooting

- If Actuator health shows external services missing, confirm Docker containers are up and ports match `backend/.env`.
- Database connectivity issues: ensure `POSTGRES_PORT`, `POSTGRES_DB`, `POSTGRES_USER`, and `POSTGRES_PASSWORD` in `backend/.env` match the compose file.
- Elasticsearch unavailable: check `docker logs elasticsearch` and ensure `ELASTICSEARCH_HTTP_PORT` matches `SPRING_ELASTICSEARCH_URIS`.
- RabbitMQ management UI: `http://localhost:15672` (default user guest/guest unless overridden).

If you want, I can add Windows PowerShell script variants or make the scripts executable cross-platform.

## Single-command developer scripts

Use the convenience scripts in `scripts/` to start and stop the full local stack.

- Start everything (infra, backend, web): `./scripts/start-dev.sh`
- Stop everything: `./scripts/stop-dev.sh`
- Restart: `./scripts/restart-dev.sh`
- Health checks: `./scripts/health-check.sh`
- Reset (remove volumes, clean builds): `./scripts/reset-dev.sh` (use `--keep-database` to preserve DB)

The scripts manage background processes with PID files in `logs/pids/` and write runtime logs to `logs/backend.log`, `logs/web.log`, and `logs/startup.log`.

If a process is already running, the scripts will skip starting duplicates (idempotent).
