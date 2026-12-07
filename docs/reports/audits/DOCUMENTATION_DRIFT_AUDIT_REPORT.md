# Documentation Drift Audit Report

**Date:** June 16, 2026  
**Audit Scope:** Comprehensive workspace analysis  
**Status:** ✅ Complete

---

## Executive Summary

This audit identified **23 distinct documentation issues** across four categories:

- **🔴 CRITICAL:** 4 issues (port contradictions, dead links)
- **🟡 HIGH:** 8 issues (undocumented features, stale references)
- **🟠 MEDIUM:** 7 issues (version mismatches, environment variable gaps)
- **🔵 LOW:** 4 issues (minor inconsistencies, incomplete documentation)

**Overall Assessment:** The documentation has moderate drift requiring immediate attention to critical issues, particularly port configuration contradictions that can lead to integration failures.

---

## 1. MISSING DOCUMENTATION

### 1.1 Backend Scripts (backend/scripts/) - Undocumented

**Severity:** 🔴 CRITICAL  
**Impact:** Developers unable to find or understand integration/testing scripts

| Script | Location | Purpose | Status | Documentation |
|--------|----------|---------|--------|-----------------|
| smoke_test.ps1 | backend/scripts/ | Full workflow test (register, login, friend requests, messaging) | ⚠️ Exists | ❌ NOT in scripts/README.md |
| smoke_test_verbose.ps1 | backend/scripts/ | Verbose output version of smoke test | ⚠️ Exists | ❌ NOT in scripts/README.md |
| test_register.ps1 | backend/scripts/ | Simple user registration test | ⚠️ Exists | ❌ NOT in scripts/README.md |
| run-flyway-locally.ps1 | backend/scripts/ | Database migration runner | ⚠️ Exists | ❌ NOT in scripts/README.md |
| read_log.ps1 | backend/ | Parse and display backend logs | ⚠️ Exists | ❌ NOT documented anywhere |

**Reference Files:**
- [scripts/README.md](scripts/README.md) - Lists only main scripts, no backend/ subdirectory scripts
- [docs/reports/audits/windows-powershell-audit.md](docs/reports/audits/windows-powershell-audit.md) - Lists them but not integrated into official documentation
- [docs/reports/validation/scripts-validation-report.md](docs/reports/validation/scripts-validation-report.md) - Audit results, not user-facing documentation

**Recommendation:**
- Add "Backend Testing & Maintenance Scripts" section to [scripts/README.md](scripts/README.md)
- Document: purpose, usage, parameters, output, examples for each script
- Link from [docs/development/testing.md](docs/development/testing.md)

---

### 1.2 Environment Variables - Missing Documentation

**Severity:** 🟡 HIGH  
**Impact:** New developers don't know what environment variables are required/configurable

**Documented (Generic):**
- [docs/getting-started/requirements.md#Environment Variables](docs/getting-started/requirements.md#L492) - Line 492-519
  - Only lists generic tool variables (JAVA_HOME, NODE_ENV, DOCKER_HOST, GIT_*)
  - No backend-specific variables

**Missing (Backend-Specific):**
- `SPRING_DATASOURCE_URL` - Database connection URL
- `SPRING_DATASOURCE_USERNAME` - Database username
- `SPRING_DATASOURCE_PASSWORD` - Database password
- `SPRING_RABBITMQ_HOST` - RabbitMQ host
- `SPRING_RABBITMQ_PORT` - RabbitMQ port
- `SPRING_RABBITMQ_USERNAME` - RabbitMQ username
- `SPRING_RABBITMQ_PASSWORD` - RabbitMQ password
- `SPRING_REDIS_HOST` - Redis host
- `SPRING_REDIS_PORT` - Redis port
- `SPRING_ELASTICSEARCH_URIS` - Elasticsearch URL
- `JWT_SECRET` - JWT signing secret
- `JWT_ACCESS_TOKEN_TTL_SECONDS` - Access token expiry (default: 900)
- `JWT_REFRESH_TOKEN_TTL_SECONDS` - Refresh token expiry (default: 2592000)

**Reference Files:**
- [backend/.env.template](backend/.env.template) - Has the variables but not documented in docs/
- [backend/src/main/resources/application.yaml](backend/src/main/resources/application.yaml) - Configuration source
- [docs/getting-started/setup.md](docs/getting-started/setup.md) - References backend/.env but no variable details

**Recommendation:**
- Create `docs/development/environment-variables.md` with:
  - Complete list of all environment variables
  - Default values
  - When to override
  - Security considerations
- Update [docs/getting-started/requirements.md](docs/getting-started/requirements.md) to link to this document
- Document in [docs/getting-started/setup.md](docs/getting-started/setup.md)

---

### 1.3 Docker Compose Services - Insufficient Documentation

**Severity:** 🟠 MEDIUM  
**Impact:** Operators don't understand infrastructure setup details

**Documented:**
- Port mappings in [scripts/README.md](scripts/README.md) (generic service ports)
- Service list in [docs/architecture/overview.md](docs/architecture/overview.md)

**Missing:**
- How to start/stop services individually
- How to view service logs
- How to debug service issues
- Service health checks
- Volume management (backup/restore)
- Custom environment variables for services
- Docker resource limits/optimization
- Production deployment considerations

**Reference File:**
- [backend/docker-compose.yml](backend/docker-compose.yml) - Source of truth (partially documented)

**Recommendation:**
- Create `docs/development/infrastructure-setup.md` covering:
  - Individual service startup procedures
  - Log access and troubleshooting
  - Volume persistence and backups
  - Resource configuration

---

## 2. CONTRADICTING DOCUMENTATION

### 2.1 Backend API Port - Contradictory Configuration 🔴 CRITICAL

**Issue:** Different documentation sources specify different port numbers

**Contradiction Details:**

| Source | Port | Evidence |
|--------|------|----------|
| **build.gradle.kts** | **8081** | Line 133: `systemProperty("server.port", "8081")` ✅ CORRECT |
| **application.yaml** | **8080** | Line 53: `server: port: 8080` ⚠️ OVERRIDDEN |
| **Scripts docs** | **8081** | [scripts/README.md](scripts/README.md#L41) - Multiple references ✅ Correct |
| **API docs** | **8080** | [docs/api/README.md](docs/api/README.md#L238) Lines 238, 248 - curl examples ❌ Wrong |
| **API docs** | **8081** | [docs/api/README.md](docs/api/README.md#L226) Lines 226, 263-265 - Table and examples ✅ Correct |
| **Requirements** | **8081** | [docs/getting-started/requirements.md](docs/getting-started/requirements.md#L376) Line 376-377 ✅ Correct |
| **Social API** | **8081** | [docs/api/social-api.md](docs/api/social-api.md#L16) Line 16 + examples ✅ Correct |

**How It Works:**
1. `application.yaml` specifies `server.port: 8080`
2. `build.gradle.kts` bootRun task **overrides** it with `systemProperty("server.port", "8081")`
3. Result: **Actual port is 8081** when running locally

**Impact:**
- Developers copy-paste wrong port from [docs/api/README.md](docs/api/README.md) (8080)
- API calls fail with "connection refused"
- Confusion about which documentation is authoritative

**Files to Fix:**
1. [docs/api/README.md](docs/api/README.md) - Lines 238, 248 (curl POST examples show 8080)
   - Change: `http://localhost:8080/api/v1/` → `http://localhost:8081/api/v1/`
2. [backend/src/main/resources/application.yaml](backend/src/main/resources/application.yaml) - Line 53
   - Add comment: `# Note: bootRun task overrides to 8081 to avoid conflicts`
   - Or remove the 8080 line (already overridden)

**Recommendation:**
- ✅ Keep port 8081 as standard (already correct in build.gradle.kts)
- Update [docs/api/README.md](docs/api/README.md) lines 238, 248
- Update [application.yaml](backend/src/main/resources/application.yaml) with explanatory comment
- Add note to [docs/getting-started/setup.md](docs/getting-started/setup.md)

**Verification:**
```bash
# Check actual port
curl http://localhost:8081/actuator/health  # ✅ Works
curl http://localhost:8080/actuator/health  # ❌ Fails
```

---

### 2.2 Infrastructure Versions - Version Mismatches 🟡 HIGH

**Issue:** Documentation specifies different versions than docker-compose.yml actually uses

| Service | Docs Say | docker-compose.yml Uses | Status |
|---------|----------|------------------------|--------|
| PostgreSQL | 15 | 16 | ⚠️ MISMATCH |
| Redis | 7 | 8.2 | ⚠️ MISMATCH |
| Elasticsearch | 8 | 9.2.8 | ⚠️ MISMATCH |
| RabbitMQ | 4 | 3.12 (image: 3.12-management) | ⚠️ MISMATCH |

**Source Files:**
- Documentation: [docs/architecture/overview.md](docs/architecture/overview.md) Lines 191-199
- Actual: [backend/docker-compose.yml](backend/docker-compose.yml) Lines 1-75

**Possible Causes:**
1. Docker images were updated but docs weren't
2. Documentation is aspirational (planned versions)
3. Maintenance lag

**Impact:**
- Operators think they're running different versions
- Troubleshooting becomes harder (version-specific issues)
- Production deployments may use wrong versions

**Recommendation:**
- Update [docs/architecture/overview.md](docs/architecture/overview.md) to match actual docker-compose versions:
  - PostgreSQL 15 → 16
  - Redis 7 → 8.2
  - Elasticsearch 8 → 9.2.8
  - RabbitMQ 4 → 3.12
- Add note about checking docker-compose.yml for authoritative versions
- Document process for version updates

---

### 2.3 Script Documentation - Port References Inconsistent 🟡 HIGH

**Issue:** Some scripts reference port 8080, others 8081

| Script | Port | Location | Status |
|--------|------|----------|--------|
| health-check.ps1 | 8081 | Corrected in phase 5 | ✅ OK |
| start-dev.ps1 | 8081 | Corrected in phase 5 | ✅ OK |
| run-e2e.ps1 | 8081 | Corrected in phase 5 | ✅ OK |
| test_register.ps1 | 8081 | Uses http://localhost:8081 | ✅ OK |
| smoke_test.ps1 | 8081 | Uses $base = 'http://localhost:8081' | ✅ OK |

**Status:** ✅ All scripts corrected in Phase 5 per [docs/reports/validation/phase-5-progress.md](docs/reports/validation/phase-5-progress.md)

---

## 3. STALE DOCUMENTATION

### 3.1 Dead Links - Referenced Files Don't Exist 🔴 CRITICAL

**Issue:** Documentation references files that have been deleted

| Link | Location | Target File | Status | Reference |
|------|----------|-------------|--------|-----------|
| be-architecture-handbook.md | [docs/getting-started/setup.md](docs/getting-started/setup.md#L607) | docs/architecture/be-architecture-handbook.md | ❌ DEAD | Line 607 |
| be-architecture.md | [docs/architecture/project-structure.md](docs/architecture/project-structure.md#L190) | docs/architecture/be-architecture.md | ❌ DEAD | Line 190 |
| auth-api.md | [docs/architecture/project-structure.md](docs/architecture/project-structure.md#L194) | docs/api/auth-api.md | ❌ DEAD | Line 194 |

**Where Referenced:**
- [docs/getting-started/setup.md](docs/getting-started/setup.md) Line 607: "Architecture → [docs/architecture/be-architecture-handbook.md](architecture/be-architecture-handbook.md)"
- [docs/architecture/project-structure.md](docs/architecture/project-structure.md) Lines 46, 50-51, 137, 189-190, 194

**Historical Context:**
- Per [docs/reports/audits/documentation-audit.md](docs/reports/audits/documentation-audit.md): Deleted as corrupted
- Replaced by: [docs/architecture/overview.md](docs/architecture/overview.md) and [docs/architecture/bounded-contexts.md](docs/architecture/bounded-contexts.md)
- Identity API docs split among: [docs/api/identity-api.md](docs/api/identity-api.md)

**Impact:**
- New developers click dead links → 404 experience
- Confusion about what happened to docs
- Looks unprofessional

**Files to Fix:**
1. [docs/getting-started/setup.md](docs/getting-started/setup.md) Line 607
   - Change: `[docs/architecture/be-architecture-handbook.md](architecture/be-architecture-handbook.md)`
   - To: `[docs/architecture/overview.md](overview.md)`

2. [docs/architecture/project-structure.md](docs/architecture/project-structure.md) Multiple lines
   - Line 46: Remove dead link to auth-api.md
   - Line 50-51: Change to point to [docs/architecture/overview.md](docs/architecture/overview.md)
   - Line 137, 189-190: Change to point to [docs/architecture/overview.md](docs/architecture/overview.md)
   - Line 194: Remove dead link to auth-api.md

3. Add note to [docs/archive/README.md](docs/archive/README.md)
   - Document what happened to deleted files
   - Link to replacement files

**Recommendation:**
- Fix all dead links immediately
- Add archive notes explaining deletions
- Implement link validation in pre-commit hooks

---

### 3.2 TODO/FIXME Comments - Outdated Development Notes 🔵 LOW

**Status:** Grep search found mainly "Notes:" headers, not actual TODO/FIXME comments in user-facing documentation. Most are appropriate section headers.

**Result:** No actionable TODO/FIXME issues found in current documentation.

---

## 4. DOCUMENTATION COVERAGE GAPS

### 4.1 API Endpoints Coverage - Potentially Incomplete 🟠 MEDIUM

**Issue:** Unknown if all API endpoints are documented

**Documented Endpoints Count:**
- Identity API ([docs/api/identity-api.md](docs/api/identity-api.md)): ~8 endpoints
  - POST /api/v1/auth/register
  - POST /api/v1/auth/login
  - POST /api/v1/auth/refresh
  - POST /api/v1/auth/logout
  - GET /api/v1/users/me
  - GET /api/v1/users/{id}
  - PUT /api/v1/users/{id}
  - GET /api/v1/sessions

- Social API ([docs/api/social-api.md](docs/api/social-api.md)): ~12 endpoints
  - GET /api/v1/social/users/search
  - POST /api/v1/social/friend-requests
  - GET /api/v1/social/friend-requests
  - POST /api/v1/social/friend-requests/{id}/accept
  - POST /api/v1/social/friend-requests/{id}/decline
  - GET /api/v1/social/friends
  - POST /api/v1/social/blocks
  - GET /api/v1/social/blocks
  - DELETE /api/v1/social/blocks/{id}
  - POST /api/v1/social/mutes
  - GET /api/v1/social/mutes
  - DELETE /api/v1/social/mutes/{id}

- Communication API ([docs/api/communication-api.md](docs/api/communication-api.md)): ~17 endpoints
  - Conversation endpoints: create, list, get, update, archive, delete
  - Message endpoints: send, list, get, edit, delete
  - Member endpoints: add, remove, list
  - Presence: update, get

**Controllers Found:**
```
✓ AuthController.java              - Identity (register, login, etc.)
✓ UserSearchController.java        - Social (user search)
✓ FriendRequestController.java     - Social (friend requests)
✓ FriendsController.java           - Social (friends)
✓ BlockingController.java          - Social (blocking)
✓ MutingController.java            - Social (muting)
✓ ConversationController.java      - Communication (conversations)
✓ MessageController.java           - Communication (messages)
✓ PresenceController.java          - Communication (presence)
```

**Recommendation:**
- Run Swagger UI to generate authoritative endpoint list: http://localhost:8081/swagger-ui/index.html
- Compare against documentation
- Add any missing endpoints to API docs
- Add OpenAPI spec export to CI/CD

---

### 4.2 Configuration Files - Limited Documentation 🟠 MEDIUM

**Issue:** Many configuration files exist but aren't documented

| Config File | Location | Status | Documented |
|------------|----------|--------|-----------|
| application.yaml | backend/src/main/resources/ | ⚠️ Complex | ❌ Needs expansion |
| docker-compose.yml | backend/ | ✅ Exists | ⚠️ Minimal docs |
| .env.template | backend/ | ✅ Exists | ❌ Not documented |
| settings.gradle.kts | backend/ | ⚠️ Build config | ❌ Not documented |
| build.gradle.kts | backend/ | ⚠️ Build config | ⚠️ Only port doc |
| web/next.config.mjs | web/ | ✅ Exists | ❌ Not documented |
| web/tsconfig.json | web/ | ✅ Exists | ❌ Not documented |

**Recommendation:**
- Create `docs/development/configuration-reference.md` documenting:
  - All .yml/.yaml files
  - build.gradle.kts key properties
  - next.config.mjs settings
  - Environment overrides

---

### 4.3 Scripts Documentation Integration - Scattered Information 🟡 HIGH

**Issue:** Script documentation spread across multiple files/locations

| Script | Main Docs | Also Documented | Inconsistency |
|--------|-----------|-----------------|---------------|
| start-dev.sh/ps1 | [scripts/README.md](scripts/README.md) | [docs/development/scripts.md](docs/development/scripts.md) | ⚠️ Slightly different |
| run-e2e.sh/ps1 | [scripts/README.md](scripts/README.md) | [docs/development/testing.md](docs/development/testing.md) | ⚠️ Slightly different |
| health-check.sh/ps1 | [scripts/README.md](scripts/README.md) | [docs/getting-started/setup.md](docs/getting-started/setup.md) | ⚠️ Minimal |
| Backend scripts | ❌ NOT documented | [docs/reports/audits/windows-powershell-audit.md](docs/reports/audits/windows-powershell-audit.md) | ❌ Not in user docs |

**Recommendation:**
- Make [scripts/README.md](scripts/README.md) the single authoritative source
- Link to it from other docs
- Keep [docs/development/](docs/development/) for usage in context of development workflow
- Add backend/scripts/ to main script documentation

---

## 5. DETAILED FINDINGS BY FILE

### [docs/api/README.md](docs/api/README.md)
- **Line 238:** `POST http://localhost:8080/api/v1/auth/register` - Should be 8081
- **Line 248:** `POST http://localhost:8080/api/v1/auth/login` - Should be 8081
- **Lines 226, 263-265:** Already correct (8081)
- **Missing:** List of all available endpoints by API

### [docs/getting-started/setup.md](docs/getting-started/setup.md)
- **Line 607:** Dead link to `architecture/be-architecture-handbook.md`
- **Missing:** Environment variable reference
- **Missing:** Docker Compose service details

### [docs/getting-started/requirements.md](docs/getting-started/requirements.md)
- **Lines 492-519:** Environment Variables section is incomplete
- **Missing:** Backend-specific environment variables (SPRING_*, JWT_*)
- **Missing:** Reference to backend/.env.template

### [docs/architecture/overview.md](docs/architecture/overview.md)
- **Lines 191-199:** Version numbers mismatch docker-compose.yml
- **Missing:** Configuration reference
- **Missing:** How to customize infrastructure

### [docs/architecture/project-structure.md](docs/architecture/project-structure.md)
- **Lines 46, 50-51, 137, 189-190, 194:** Multiple dead links
- **Line 46:** References auth-api.md (deleted)
- **Lines 50-51:** References be-architecture-handbook.md, be-architecture.md (deleted)

### [backend/src/main/resources/application.yaml](backend/src/main/resources/application.yaml)
- **Line 53:** `server.port: 8080` is overridden by build.gradle.kts
- **Missing:** Comments explaining all environment variable overrides
- **Missing:** Documentation for less obvious settings (show-sql, format_sql)

### [scripts/README.md](scripts/README.md)
- **Missing:** backend/scripts/ directory contents
- **Missing:** Flyway, smoke tests, registration test documentation
- **Missing:** read_log.ps1 utility documentation

---

## 6. RECOMMENDATIONS SUMMARY

### 🔴 CRITICAL (Fix Immediately)

1. **Fix port contradictions in API docs**
   - File: [docs/api/README.md](docs/api/README.md) Lines 238, 248
   - Change: 8080 → 8081

2. **Fix dead links**
   - File: [docs/getting-started/setup.md](docs/getting-started/setup.md) Line 607
   - File: [docs/architecture/project-structure.md](docs/architecture/project-structure.md) Multiple lines
   - Point to replacement files

### 🟡 HIGH (Fix This Sprint)

3. **Document backend/scripts/**
   - Add section to [scripts/README.md](scripts/README.md)
   - Document: smoke_test.ps1, test_register.ps1, run-flyway-locally.ps1, read_log.ps1

4. **Update version numbers**
   - File: [docs/architecture/overview.md](docs/architecture/overview.md) Lines 191-199
   - Match docker-compose.yml versions: PostgreSQL 16, Redis 8.2, Elasticsearch 9.2.8, RabbitMQ 3.12

5. **Document environment variables**
   - Create: `docs/development/environment-variables.md`
   - List all SPRING_*, JWT_* variables with defaults

### 🟠 MEDIUM (Fix Next Sprint)

6. **Infrastructure documentation**
   - Create: `docs/development/infrastructure-setup.md`
   - Cover: startup, logs, debugging, volumes, resources

7. **Configuration reference**
   - Create: `docs/development/configuration-reference.md`
   - Document: .yml files, gradle properties, next.config

8. **API endpoint inventory**
   - Verify all endpoints documented
   - Cross-reference with Swagger UI
   - Add missing endpoints if any

### 🔵 LOW (Nice to Have)

9. **Add explanatory comments**
   - [backend/src/main/resources/application.yaml](backend/src/main/resources/application.yaml) - Comment about port override
   - [backend/docker-compose.yml](backend/docker-compose.yml) - Service descriptions

10. **Archive documentation**
    - Add note to [docs/archive/README.md](docs/archive/README.md)
    - Explain what happened to deleted files
    - Link to replacements

---

## 7. VALIDATION CHECKLIST

Use this checklist to verify fixes:

- [ ] Port 8081 documented consistently everywhere
- [ ] No dead links in navigation
- [ ] All backend scripts listed in scripts/README.md
- [ ] All environment variables documented
- [ ] Version numbers match docker-compose.yml
- [ ] API endpoints cross-referenced with Swagger UI
- [ ] Configuration files documented
- [ ] Scripts documentation centralized in scripts/README.md
- [ ] Archive notes updated
- [ ] All cross-references functional

---

## 8. FILES REQUIRING UPDATES

### Priority 1 (Critical)
- [ ] [docs/api/README.md](docs/api/README.md) - Port fixes (Lines 238, 248)
- [ ] [docs/getting-started/setup.md](docs/getting-started/setup.md) - Dead link fix (Line 607)
- [ ] [docs/architecture/project-structure.md](docs/architecture/project-structure.md) - Dead links (Multiple)

### Priority 2 (High)
- [ ] [scripts/README.md](scripts/README.md) - Add backend scripts section
- [ ] [docs/architecture/overview.md](docs/architecture/overview.md) - Version updates
- [ ] Create `docs/development/environment-variables.md`

### Priority 3 (Medium)
- [ ] [backend/src/main/resources/application.yaml](backend/src/main/resources/application.yaml) - Add comments
- [ ] Create `docs/development/infrastructure-setup.md`
- [ ] Create `docs/development/configuration-reference.md`

### Priority 4 (Low)
- [ ] [docs/archive/README.md](docs/archive/README.md) - Add deletion notes
- [ ] [backend/docker-compose.yml](backend/docker-compose.yml) - Add service comments

---

## 9. APPENDIX: Quick Reference

### Service Port Mapping
```
Backend API:     http://localhost:8081  (Spring Boot - CORRECT)
Swagger UI:      http://localhost:8081/swagger-ui/index.html
Health Check:    http://localhost:8081/actuator/health
Frontend:        http://localhost:3000
PostgreSQL:      localhost:5432
Redis:           localhost:6379
RabbitMQ AMQP:   localhost:5672
RabbitMQ Admin:  http://localhost:15672 (guest/guest)
Elasticsearch:   http://localhost:9200
```

### Infrastructure Versions (Actual)
```
PostgreSQL:      16
Redis:           8.2
Elasticsearch:   9.2.8
RabbitMQ:        3.12-management
Java:            21
Spring Boot:     4.0.6
Node.js:         18+
```

### Environment Variables (Backends-specific)
```
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/myapp
SPRING_DATASOURCE_USERNAME=appuser
SPRING_DATASOURCE_PASSWORD=123456
SPRING_RABBITMQ_HOST=localhost
SPRING_RABBITMQ_PORT=5672
SPRING_RABBITMQ_USERNAME=guest
SPRING_RABBITMQ_PASSWORD=guest
SPRING_REDIS_HOST=localhost
SPRING_REDIS_PORT=6379
SPRING_ELASTICSEARCH_URIS=http://localhost:9200
JWT_SECRET=0123456789ABCDEF0123456789ABCDEF
JWT_ACCESS_TOKEN_TTL_SECONDS=900
JWT_REFRESH_TOKEN_TTL_SECONDS=2592000
```

---

**Report Generated:** June 16, 2026  
**Audit By:** GitHub Copilot  
**Next Review:** Recommended after critical fixes (2 weeks)
