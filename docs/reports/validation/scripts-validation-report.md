# Development Scripts Validation & Repair Report

**Date:** June 16, 2026
**Status:** In Progress - Phase 1-2 Complete

---

## Phase 1: Script Inventory

### Complete Script Listing

#### Core Development Lifecycle Scripts

| # | Script | Type | Purpose | Paired Script | Status |
|---|--------|------|---------|---------------|--------|
| 1 | start-dev.sh | Bash | Start all dev services (infra, backend, web) | start-dev.ps1 | ✅ Found |
| 2 | start-dev.ps1 | PowerShell | Windows wrapper for start-dev.sh | start-dev.sh | ✅ Found |
| 3 | stop-dev.sh | Bash | Stop all dev services | stop-dev.ps1 | ✅ Found |
| 4 | stop-dev.ps1 | PowerShell | Windows wrapper for stop-dev.sh | stop-dev.sh | ✅ Found |
| 5 | restart-dev.sh | Bash | Restart all dev services | restart-dev.ps1 | ✅ Found |
| 6 | restart-dev.ps1 | PowerShell | Windows wrapper for restart-dev.sh | restart-dev.sh | ✅ Found |
| 7 | reset-dev.sh | Bash | Reset env, drop DB, clean volumes | reset-dev.ps1 | ✅ Found |
| 8 | reset-dev.ps1 | PowerShell | Windows wrapper for reset-dev.sh | reset-dev.sh | ✅ Found |
| 9 | health-check.sh | Bash | Verify all services are healthy | health-check.ps1 | ✅ Found |
| 10 | health-check.ps1 | PowerShell | Windows wrapper for health-check.sh | health-check.sh | ✅ Found |
| 11 | run-e2e.sh | Bash | Run end-to-end tests | run-e2e.ps1 | ✅ Found |
| 12 | run-e2e.ps1 | PowerShell | Windows wrapper for run-e2e.sh | run-e2e.sh | ✅ Found |

#### Supporting Scripts

| # | Script | Type | Purpose | Location |
|---|--------|------|---------|----------|
| 13 | lib-dev-scripts.sh | Bash | Library of helper functions | scripts/ |
| 14 | WinDevHelper.psm1 | PowerShell | PowerShell native helper module for process and Docker orchestration | scripts/ |
| 15 | README.md | Markdown | Script documentation | scripts/ |
| 16 | smoke_test.ps1 | PowerShell | Smoke test automation | backend/scripts/ |
| 17 | smoke_test_verbose.ps1 | PowerShell | Verbose smoke test | backend/scripts/ |
| 18 | run-flyway-locally.ps1 | PowerShell | Flyway database migration runner | backend/scripts/ |
| 19 | test_register.ps1 | PowerShell | Registration test | backend/scripts/ |

**Summary:**
- ✅ **All shell scripts have corresponding PowerShell wrappers**
- ✅ **No missing pairs** (12/12 core scripts paired)
- ✅ **Support libraries present** (lib-dev-scripts.sh, WinDevHelper.psm1)
- ⚠️ **Additional backend scripts** (4 in backend/scripts/) - integration needed

---

## Phase 2: Static Validation

### Expected Services & Ports

From `backend/docker-compose.yml`:
```
PostgreSQL:        5432 (env: POSTGRES_PORT)
RabbitMQ AMQP:     5672 (env: RABBITMQ_AMQP_PORT)
RabbitMQ UI:      15672 (env: RABBITMQ_MANAGEMENT_PORT)
Redis:             6379 (env: REDIS_PORT)
Elasticsearch:     9200 (env: ELASTICSEARCH_HTTP_PORT)
Backend API:       8080 (env: BACKEND_PORT, from start-dev.sh)
Web Frontend:      3000 (env: WEB_PORT, from start-dev.sh)
```

### Environment File Status

**File:** `backend/.env`
**Status:** ✅ EXISTS with test credentials

```
POSTGRES_DB=myapp
POSTGRES_USER=appuser
POSTGRES_PASSWORD=123456
POSTGRES_PORT=5432
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/myapp
SPRING_DATASOURCE_USERNAME=appuser
SPRING_DATASOURCE_PASSWORD=123456
RABBITMQ_DEFAULT_USER=guest
RABBITMQ_DEFAULT_PASS=guest
RABBITMQ_AMQP_PORT=5672
RABBITMQ_MANAGEMENT_PORT=15672
SPRING_RABBITMQ_HOST=localhost
SPRING_RABBITMQ_PORT=5672
SPRING_RABBITMQ_USERNAME=guest
SPRING_RABBITMQ_PASSWORD=guest
ELASTICSEARCH_HTTP_PORT=9200
SPRING_ELASTICSEARCH_URIS=http://localhost:9200
REDIS_PORT=6379
SPRING_REDIS_HOST=localhost
SPRING_REDIS_PORT=6379
```

### Path Validation

#### Directory Existence
- ✅ `backend/` exists
- ✅ `web/` exists
- ✅ `backend/docker-compose.yml` exists
- ✅ `backend/gradlew` exists and executable
- ✅ `scripts/` exists
- ✅ `logs/` exists (or will be created)

#### Key Dependencies Check

**Required Commands:**
- docker - (needed to run services)
- docker-compose - (needed to orchestrate)
- java - (needed for Spring Boot)
- gradle/gradlew - (needed to build/run backend)
- node/npm - (needed for frontend)
- curl - (needed for health checks)
- nc (netcat) - (needed for port checks in health-check.sh)

**Potential Issues:**
- ⚠️ `nc` command may not be available on all systems
- ⚠️ `npm` vs `pnpm` - need to verify which is used

### Script Function Analysis

#### lib-dev-scripts.sh Functions

✅ `ensure_dirs()` - Creates log and PID directories
✅ `check_cmd()` - Verifies command exists
✅ `check_dependencies()` - Checks all required commands
✅ `is_running_pidfile()` - Checks if process is running
✅ `start_background()` - Starts process in background with logging
✅ `wait_for_http()` - Polls HTTP endpoint until available
✅ `wait_for_port()` - Polls TCP port until available
✅ `start_docker_compose()` - Starts Docker containers
✅ `stop_docker_compose()` - Stops Docker containers
✅ `start_backend()` - Starts Spring Boot app
✅ `start_web()` - Starts Next.js dev server
✅ `stop_pidfile_process()` - Stops process and cleans up PID file

#### Health Check Logic

**backend/actuator/health** - Spring Boot health check endpoint
**swagger-ui/index.html** - Swagger UI availability
**Frontend on port 3000** - Basic HTTP GET
**PostgreSQL on port 5432** - TCP port check
**Docker Compose services** - `docker compose ps` check

### Critical Issues Found

#### Issue 1: `nc` command dependency
- **Location:** `health-check.sh` line uses `nc -z localhost $POSTGRES_PORT`
- **Problem:** `nc` may not be installed on Windows or minimal Linux
- **Severity:** HIGH - health checks will fail
- **Fix:** Use alternative port check or test curl with timeout

#### Issue 2: npm run command syntax
- **Location:** `lib-dev-scripts.sh` line `npm run --prefix $dir dev`
- **Problem:** `npm run --prefix` may have issues; could use `cd` instead
- **Severity:** MEDIUM - may fail in some npm versions
- **Fix:** Use `(cd $dir && npm run dev)` syntax

#### Issue 3: Missing error handling
- **Location:** Multiple scripts
- **Problem:** No validation that docker-compose actually started services
- **Severity:** MEDIUM - could appear successful when services failed
- **Fix:** Add post-startup health checks

#### Issue 4: Race condition potential
- **Location:** `start-dev.sh` - Docker services and backend start quickly
- **Problem:** Backend might start before database is ready
- **Severity:** MEDIUM - could cause startup failures
- **Fix:** Add database readiness check

#### Issue 5: PowerShell `nc` equivalent missing
- **Location:** `health-check.ps1` delegates to `health-check.sh`
- **Problem:** `nc` may fail on Windows even in WSL/Git Bash
- **Severity:** HIGH - health checks fail on Windows
- **Fix:** Use PowerShell Test-NetConnection or alternative

---

## Phase 3: Execution Testing (Next)

Will execute:
1. ✅ start-dev.sh
2. ✅ health-check.sh
3. ✅ stop-dev.sh
4. ✅ Repeat on Windows with PowerShell wrappers

---

## Issues Summary

### Critical
- [ ] `nc` command not universally available

### High Priority
- [ ] PowerShell port checking needs alternative
- [ ] Docker startup not validated

### Medium Priority
- [ ] npm run --prefix syntax
- [ ] Database readiness check
- [ ] Better error messages

---

## Next Steps

1. Fix critical path issues
2. Test each script in sequence
3. Verify cross-platform compatibility
4. Update documentation
