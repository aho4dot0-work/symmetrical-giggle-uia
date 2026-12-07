# Windows Quick Reference

Run these commands from the repository root in PowerShell.

| Task | Command |
|---|---|
| Copy backend environment template | `Copy-Item backend/.env.template backend/.env` |
| Start backend + Docker services | `.\scripts\start-dev.ps1` |
| Check backend and infrastructure | `.\scripts\health-check.ps1` |
| Show service endpoints | `.\scripts\health-check.ps1 -Endpoints` |
| Stop services without deleting volumes | `.\scripts\stop-dev.ps1` |
| Reset local database and build output | `.\scripts\reset-dev.ps1` |
| Reset while keeping database | `.\scripts\reset-dev.ps1 -KeepDatabase` |
| Run backend E2E tests | `.\scripts\run-e2e.ps1` |

## Default endpoints

- Backend API: `http://localhost:8081`
- Swagger UI: `http://localhost:8081/swagger-ui/index.html`
- Health: `http://localhost:8081/actuator/health`
- PostgreSQL: `localhost:5432`
- Redis: `localhost:6379`
- RabbitMQ: `localhost:5672`

## Android

Open `android/` in Android Studio. Configure local properties outside version control. For an Android emulator connecting to a backend on the same host, use `10.0.2.2` instead of `localhost`.

There is no Web frontend or Node.js setup in this repository. The `flutter/` directory is reserved for future work.
