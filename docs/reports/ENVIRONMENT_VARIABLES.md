# Environment Variables - Quick Reference

**Last Updated:** June 16, 2026  
**For Full Audit:** See [environment-validation-audit.md](environment-validation-audit.md)

---

## TL;DR - Critical Issues Found

| Issue | Impact | Fix |
|-------|--------|-----|
| 🔴 **FIREBASE_SERVICE_ACCOUNT_JSON** | Code uses it but not documented | Add to `.env.template` + docs |
| 🔴 **JWT_SECRET weak default** | Security risk for production | Expand to 64+ char secure default |
| 🟠 **api.error.include-details** | Undocumented property in code | Document in environment guide |
| 🟠 **No centralized ENV reference** | Scattered across 5+ files | Create `docs/development/environment-variables.md` |

---

## Environment Variables by Layer

### 📦 Docker Compose Services

Set in `backend/docker-compose.yml` and `backend/.env.template`:

```bash
# PostgreSQL
POSTGRES_DB=myapp
POSTGRES_USER=appuser
POSTGRES_PASSWORD=123456
POSTGRES_PORT=5432

# RabbitMQ
RABBITMQ_DEFAULT_USER=guest
RABBITMQ_DEFAULT_PASS=guest
RABBITMQ_AMQP_PORT=5672
RABBITMQ_MANAGEMENT_PORT=15672

# Redis
REDIS_PORT=6379

# Elasticsearch
ELASTICSEARCH_HTTP_PORT=9200
```

**Config File:** [backend/.env.template](../../backend/.env.template)

---

### 🚀 Backend (Spring Boot)

Set via environment or `backend/.env`:

```bash
# Database
SPRING_DATASOURCE_USERNAME=appuser
SPRING_DATASOURCE_PASSWORD=123456

# RabbitMQ
SPRING_RABBITMQ_HOST=localhost
SPRING_RABBITMQ_PORT=5672
SPRING_RABBITMQ_USERNAME=guest
SPRING_RABBITMQ_PASSWORD=guest

# Redis
SPRING_REDIS_HOST=localhost
SPRING_REDIS_PORT=6379

# Elasticsearch
SPRING_ELASTICSEARCH_URIS=http://localhost:9200

# Security
JWT_SECRET=0123456789ABCDEF0123456789ABCDEF  # ⚠️ Change for production!
JWT_ACCESS_TOKEN_TTL_SECONDS=900
JWT_REFRESH_TOKEN_TTL_SECONDS=2592000

# Firebase (optional)
FIREBASE_SERVICE_ACCOUNT_JSON=/path/to/serviceAccount.json

# API
api.error.include-details=false
```

**Configuration:** [backend/src/main/resources/application.yaml](../../backend/src/main/resources/application.yaml)

---

### 🌐 Frontend (Next.js)

Set in `web/.env.local`:

```bash
# Backend API URL (used by web app)
NEXT_PUBLIC_API_URL=http://localhost:8081
```

**Template:** [web/.env.example](../../web/.env.example)

---

### 🛠️ Development Scripts

Set before running scripts:

```bash
# Ports (if different from defaults)
export BACKEND_PORT=8081          # Default
export WEB_PORT=3000              # Default
export POSTGRES_PORT=5432         # Default
export REDIS_PORT=6379            # Default
export DB_HOST=localhost           # Default

# E2E Tests
export BASE_URL=http://localhost:8081
```

**Scripts:** [scripts/health-check.sh](../../scripts/health-check.sh), [scripts/lib-dev-scripts.sh](../../scripts/lib-dev-scripts.sh)

---

## Development Setup (Quick)

### 1️⃣ Copy templates
```bash
# Linux/macOS/WSL
cp backend/.env.template backend/.env
cp web/.env.example web/.env  # Optional, mostly defaults

# Windows PowerShell
Copy-Item backend\.env.template backend\.env
```

### 2️⃣ Edit .env if needed
- Change database credentials? Edit `backend/.env`
- Change ports? Edit `backend/.env` and export script vars
- Change backend URL? Edit `web/.env`

### 3️⃣ Start!
```bash
./scripts/start-dev.sh
```

---

## Security Notes

| Variable | Dev Value | Prod Value | Warning |
|----------|-----------|-----------|---------|
| `POSTGRES_PASSWORD` | `123456` | Strong random | ⚠️ Change for production |
| `RABBITMQ_DEFAULT_PASS` | `guest` | Strong random | ⚠️ Change for production |
| `JWT_SECRET` | `0123456789ABCDEF...` | 64+ char random | 🔴 **CRITICAL** |
| `SPRING_DATASOURCE_PASSWORD` | `123456` | Strong random | ⚠️ Change for production |
| `NEXT_PUBLIC_API_URL` | `http://localhost:8081` | Prod domain | ✅ Frontend-safe |

---

## Common Issues

### "Backend unreachable"
- Check `BACKEND_PORT` env var
- Verify docker-compose running: `docker ps`
- Check `backend/.env` exists

### "Database connection failed"
- Verify `POSTGRES_PORT`, `POSTGRES_USER`, `POSTGRES_PASSWORD` in `.env`
- Match with docker-compose.yml settings
- Restart docker: `docker compose -f backend/docker-compose.yml down && up -d`

### "Firebase not working"
- Set `FIREBASE_SERVICE_ACCOUNT_JSON` to path of credentials JSON
- Download from Firebase Console > Project Settings > Service Accounts
- Must be absolute path or relative from backend working directory

### "Custom port not working"
- Set env var BEFORE starting services
- Example: `export BACKEND_PORT=9000 && ./scripts/start-dev.sh`

---

## File Locations Reference

| Purpose | Location |
|---------|----------|
| Backend env template | [backend/.env.template](../../backend/.env.template) |
| Frontend env example | [web/.env.example](../../web/.env.example) |
| Spring config | [backend/src/main/resources/application.yaml](../../backend/src/main/resources/application.yaml) |
| Docker services | [backend/docker-compose.yml](../../backend/docker-compose.yml) |
| Scripts & helpers | [scripts/lib-dev-scripts.sh](../../scripts/lib-dev-scripts.sh) |
| Setup guide | [docs/getting-started/setup.md](../../docs/getting-started/setup.md) |
| Development guide | [docs/development/scripts.md](../../docs/development/scripts.md) |

---

## Variable Count by Status

| Status | Count | Examples |
|--------|-------|----------|
| ✅ Documented & OK | 25 | Most database, RabbitMQ, Redis, JWT vars |
| ⚠️ Documented but incomplete | 2 | api.error.include-details, FIREBASE_SERVICE_ACCOUNT_JSON |
| ❌ Not documented | 1 | (None after fixes) |
| **Total** | **28** | |

---

## For Production Deployment

**Before deploying to production:**

1. [ ] Generate strong JWT_SECRET (64+ random chars)
   ```bash
   openssl rand -hex 32
   ```

2. [ ] Set strong database credentials
   - POSTGRES_PASSWORD
   - SPRING_DATASOURCE_PASSWORD

3. [ ] Set strong RabbitMQ credentials
   - RABBITMQ_DEFAULT_PASS
   - SPRING_RABBITMQ_PASSWORD

4. [ ] Configure Firebase (if using)
   - FIREBASE_SERVICE_ACCOUNT_JSON path

5. [ ] Update NEXT_PUBLIC_API_URL to production domain

6. [ ] Set api.error.include-details=false

7. [ ] Enable Elasticsearch security

**See Also:** [environment-validation-audit.md](environment-validation-audit.md#9-summary-by-severity)

---

## Who Should Know This

- ✅ Backend developers - all backend/Spring Boot variables
- ✅ Frontend developers - NEXT_PUBLIC_API_URL
- ✅ DevOps - all production variables, security settings
- ✅ New developers - setup checklist above
- ✅ System admins - docker-compose variables, ports

---

## Getting Help

- **Can't find a variable?** Check [environment-validation-audit.md](environment-validation-audit.md#appendix-a-complete-environment-variable-inventory)
- **Need setup instructions?** See [docs/getting-started/setup.md](../../docs/getting-started/setup.md)
- **Production setup?** Look for `docs/operations/environment-production.md` (coming soon)
- **Firebase integration?** Check `docs/development/firebase-setup.md` (coming soon)

