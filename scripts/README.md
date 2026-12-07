# Development Scripts

Run commands from the repository root. These scripts manage the backend and Docker Compose infrastructure. Android is developed through Android Studio; there is no Web frontend.

## Prerequisites
- Java 21+
- Docker Engine/Desktop with Docker Compose
- curl
- Gradle wrapper in backend/
- Android Studio and Android SDK for Android work
- OpenSSL to generate a local JWT secret

## Commands
| Task | Linux/macOS | Windows PowerShell |
|---|---|---|
| Start backend + infrastructure | ./scripts/start-dev.sh | ./scripts/start-dev.ps1 |
| Check services | ./scripts/health-check.sh | ./scripts/health-check.ps1 |
| Stop services | ./scripts/stop-dev.sh | ./scripts/stop-dev.ps1 |
| Reset local environment | ./scripts/reset-dev.sh | ./scripts/reset-dev.ps1 |
| Run backend E2E tests | ./scripts/run-e2e.sh | ./scripts/run-e2e.ps1 |

reset-dev may remove Docker volumes. Read the script before using destructive reset options.

## Local environment
1. Copy backend/.env.template to backend/.env.
2. Replace POSTGRES_PASSWORD with a strong local password.
3. Set SPRING_DATASOURCE_PASSWORD to the same value.
4. Set JWT_SECRET to a random value from openssl rand -hex 32.

Both startup scripts load backend/.env and validate the required values. The backend requires a JWT secret of at least 32 UTF-8 bytes. Never commit .env files, private keys, service-account files, Android local.properties, or runtime uploads.

## Service endpoints
| Service | Default address |
|---|---|
| Backend API | http://localhost:8081 |
| Swagger UI | http://localhost:8081/swagger-ui/index.html |
| Health | http://localhost:8081/actuator/health |
| PostgreSQL | localhost:5432 |
| Redis | localhost:6379 |
| RabbitMQ | localhost:5672 |
| RabbitMQ management | http://localhost:15672 |
| Elasticsearch | http://localhost:9200 |

## Android
Open android/ in Android Studio. The Android emulator normally reaches a backend on the host through 10.0.2.2 rather than localhost.

## Real-time messaging status
Authenticated WebSocket delivery is the accepted target, not the current implementation. Android's three-second polling loop remains active until backend and Android WebSocket delivery, authorization, reconnect, and tests are completed together.
