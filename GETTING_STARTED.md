# Getting Started

This repository contains a Spring Boot backend and a native Android client. A Flutter client is reserved as a separate top-level platform and has not yet been scaffolded. There is no Web frontend.

## Prerequisites
- Java 21+
- Docker Engine/Desktop with Docker Compose
- Android Studio and Android SDK
- Git
- OpenSSL

## Configure local environment

```bash
cp backend/.env.template backend/.env
```

Set POSTGRES_PASSWORD and SPRING_DATASOURCE_PASSWORD to the same strong local password. Set JWT_SECRET to the output of `openssl rand -hex 32`. The startup scripts load backend/.env and reject unconfigured template values. Never commit backend/.env.

## Start backend

Linux/macOS:
```bash
./scripts/start-dev.sh
```

Windows PowerShell:
```powershell
.\scripts\start-dev.ps1
```

The API is available at http://localhost:8081, Swagger UI at http://localhost:8081/swagger-ui/index.html, and health at http://localhost:8081/actuator/health.

## Run Android

Open android/ in Android Studio. Configure chatappApiBaseUrl, google.web_client_id, and optional third-party keys through Gradle properties, environment variables, or the untracked android/local.properties. For the Android emulator, use 10.0.2.2 to reach services on the host machine.

See scripts/README.md, docs/development/android-setup.md, and docs/architecture/overview.md.
