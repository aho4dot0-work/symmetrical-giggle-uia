# Environment Validation Audit - Action Plan

**Document:** Remediation Plan  
**Based On:** [Environment Validation Audit](environment-validation-audit.md)  
**Created:** June 16, 2026  

---

## Quick Overview

| Severity | Count | Status | Timeline |
|----------|-------|--------|----------|
| 🔴 Critical | 2 | Requires action before production | Immediate |
| 🟠 Important | 5 | Should fix soon | 1 sprint |
| 🟡 Minor | 3 | Nice to have | As time permits |

---

## Action Items by Priority

### Phase 1: Critical Fixes (Immediate)

**Must complete before any production deployment.**

#### 1.1 Add FIREBASE_SERVICE_ACCOUNT_JSON to Documentation

**Issue:** Code references `FIREBASE_SERVICE_ACCOUNT_JSON` environment variable but it's not documented anywhere.

**Files to Update:**
1. **[backend/.env.template](../../backend/.env.template)**
   ```bash
   # Add at end of file:
   
   # Firebase service account (optional) - set when enabling Google Sign-In
   # Instructions: Obtain from Firebase Console > Project Settings > Service Accounts
   # Download the JSON key and set this variable to the file path
   # Example: FIREBASE_SERVICE_ACCOUNT_JSON=/opt/firebase/serviceAccount.json
   # FIREBASE_SERVICE_ACCOUNT_JSON=/path/to/serviceAccount.json
   ```

2. **[docs/development/scripts.md](../../docs/development/scripts.md)**
   - Add section under "Backend Development" explaining Firebase setup
   - Link to FIREBASE_SERVICE_ACCOUNT_JSON variable
   - Include example setup steps

**Acceptance Criteria:**
- ✅ Variable documented in `.env.template` with commented example
- ✅ Instructions in scripts.md for obtaining Firebase credentials
- ✅ Developers can find documentation when searching for Firebase

**Estimated Time:** 30 minutes

---

#### 1.2 Address JWT_SECRET Security Concern

**Issue:** Default JWT secret is weak placeholder; no production validation.

**Files to Update:**
1. **[backend/.env.template](../../backend/.env.template)**
   ```bash
   # Change current line:
   JWT_SECRET=0123456789ABCDEF0123456789ABCDEF
   
   # To:
   # ⚠️ SECURITY: Change this to a strong random string for production (minimum 64 characters)
   # Generate with: openssl rand -hex 32
   JWT_SECRET=0123456789ABCDEF0123456789ABCDEF0123456789ABCDEF0123456789ABCDEF
   ```

2. **[docs/development/environment-variables.md](../../docs/development/environment-variables.md)** (new file)
   - Add security warning section about JWT_SECRET
   - Document minimum requirements (64 chars, random)
   - Include generation command

**Acceptance Criteria:**
- ✅ Default value expanded to safer length
- ✅ Security note added to template
- ✅ Generation instructions provided

**Estimated Time:** 15 minutes

---

### Phase 2: Important Fixes (1 Sprint)

**Should be completed before project stabilizes.**

#### 2.1 Create Centralized Environment Variables Documentation

**Issue:** Environment variables documented scattered across 5+ files.

**Create New File:** `docs/development/environment-variables.md`

**Content:**
```markdown
# Environment Variables Reference

All environment variables used by Chat App (backend, frontend, docker-compose, scripts).

## Quick Reference Table
- Database configuration
- Message broker (RabbitMQ) configuration
- Cache (Redis) configuration
- Search (Elasticsearch) configuration
- Authentication (JWT) configuration
- Firebase integration
- Frontend API configuration
- Script/orchestration configuration

## Backend Variables (Docker Compose)
- POSTGRES_DB, POSTGRES_USER, POSTGRES_PASSWORD, POSTGRES_PORT
- RABBITMQ_DEFAULT_USER, RABBITMQ_DEFAULT_PASS, RABBITMQ_AMQP_PORT, RABBITMQ_MANAGEMENT_PORT
- REDIS_PORT
- ELASTICSEARCH_HTTP_PORT

## Backend Variables (Spring Boot)
- SPRING_DATASOURCE_USERNAME, SPRING_DATASOURCE_PASSWORD
- SPRING_RABBITMQ_HOST, SPRING_RABBITMQ_PORT, SPRING_RABBITMQ_USERNAME, SPRING_RABBITMQ_PASSWORD
- SPRING_REDIS_HOST, SPRING_REDIS_PORT
- SPRING_ELASTICSEARCH_URIS
- JWT_SECRET, JWT_ACCESS_TOKEN_TTL_SECONDS, JWT_REFRESH_TOKEN_TTL_SECONDS
- FIREBASE_SERVICE_ACCOUNT_JSON
- api.error.include-details

## Frontend Variables (Next.js)
- NEXT_PUBLIC_API_URL

## Script Variables (Development)
- BACKEND_PORT, WEB_PORT, POSTGRES_PORT, REDIS_PORT, DB_HOST, BASE_URL

## Development Setup
- How to set up .env files
- Default values for development
- When to override defaults

## Production Setup
- Required configuration
- Security considerations
- Performance tuning parameters
```

**Acceptance Criteria:**
- ✅ New file created with complete variable inventory
- ✅ Includes all 28 variables
- ✅ Organized by layer (Docker, Spring, Frontend, Scripts)
- ✅ Links from other docs point here

**Estimated Time:** 1-2 hours

---

#### 2.2 Document api.error.include-details Property

**Issue:** Configuration property `api.error.include-details` used in code but not documented.

**Files to Update:**
1. **[backend/.env.template](../../backend/.env.template)**
   ```bash
   # Add to appropriate section:
   
   # API Error Handling
   # Whether to include stack traces in error responses (use false in production)
   # API_ERROR_INCLUDE_DETAILS=false
   ```

2. **[docs/development/environment-variables.md](../../docs/development/environment-variables.md)**
   - Document property and its purpose
   - Note development vs production recommendations

**Acceptance Criteria:**
- ✅ Property documented in `.env.template`
- ✅ Purpose explained in centralized docs
- ✅ Development vs production settings documented

**Estimated Time:** 30 minutes

---

#### 2.3 Create Environment Variable Validation Script

**Issue:** No way to verify required variables are set; no checks for insecure defaults.

**Create New File:** `scripts/validate-environment.sh`

**Script Should:**
```bash
#!/bin/bash
# Validate that all required environment variables are set
# Check for unsafe defaults (JWT_SECRET, etc.)
# Provide helpful error messages

# Check Docker Compose variables
# Check Spring Boot variables
# Check frontend variables
# Warn about default JWT secret
# Warn about development defaults in production
```

**Integration:**
- Call from `start-dev.sh` before starting backend
- Also callable standalone: `./scripts/validate-environment.sh`

**Acceptance Criteria:**
- ✅ Script created and executable
- ✅ Validates required variables
- ✅ Warns about insecure defaults
- ✅ Clear error messages for missing variables
- ✅ Called from startup script

**Estimated Time:** 2-3 hours

---

#### 2.4 Create Production Environment Guide

**Create New File:** `docs/operations/environment-production.md`

**Content:**
- Production environment setup
- All required variables for production
- Security recommendations
- Performance tuning
- Troubleshooting checklist

**Acceptance Criteria:**
- ✅ New file created
- ✅ Covers all variables for production
- ✅ Security best practices included
- ✅ Linked from deployment docs

**Estimated Time:** 2-3 hours

---

#### 2.5 Add Elasticsearch Security Warning

**Issue:** Elasticsearch security disabled in docker-compose for development, should be noted.

**Files to Update:**
1. **[backend/docker-compose.yml](../../backend/docker-compose.yml)**
   ```yaml
   # Add comment before xpack settings:
   # ⚠️ SECURITY: These settings disable Elasticsearch security for development.
   # For production, enable security and use strong credentials.
   xpack.security.enabled: false
   ```

**Acceptance Criteria:**
- ✅ Security warning added as comment
- ✅ Clear that this is development-only
- ✅ Notes to enable for production

**Estimated Time:** 15 minutes

---

### Phase 3: Minor Enhancements (As Time Permits)

#### 3.1 Document Environment Variable Naming Conventions

**Create Section in:** `docs/development/coding-standards.md`

**Content:**
- Uppercase snake case for environment variables
- Service prefixes (SPRING_, NEXT_PUBLIC_, etc.)
- When to use kebab-case vs snake_case
- Examples of good naming

**Estimated Time:** 1 hour

---

#### 3.2 Create Firebase Setup Guide

**Create New File:** `docs/development/firebase-setup.md`

**Content:**
- How to enable Firebase authentication
- Obtaining service account JSON
- Setting FIREBASE_SERVICE_ACCOUNT_JSON
- Testing Firebase integration

**Estimated Time:** 2-3 hours

---

#### 3.3 Add .env Schema Validation (Future)

**Consideration for Future:** Use `dotenv-schema` or similar to:
- Define expected variables and types
- Auto-generate documentation
- Validate at runtime
- Type-check environment variables

**Timeline:** Next quarter

**Estimated Time:** 4-5 hours

---

## Implementation Schedule

### Week 1 (Critical Fixes)
- [ ] 1.1 Add FIREBASE_SERVICE_ACCOUNT_JSON documentation
- [ ] 1.2 Address JWT_SECRET security

**Time: ~45 minutes**

### Week 2 (Important Fixes - Part 1)
- [ ] 2.1 Create centralized environment variables documentation
- [ ] 2.2 Document api.error.include-details

**Time: ~2.5 hours**

### Week 3 (Important Fixes - Part 2)
- [ ] 2.3 Create environment variable validation script
- [ ] 2.4 Create production environment guide
- [ ] 2.5 Add Elasticsearch security warning

**Time: ~5-6 hours**

### Week 4 (Minor Enhancements)
- [ ] 3.1 Document naming conventions
- [ ] 3.2 Create Firebase setup guide

**Time: ~3-4 hours**

---

## Testing the Fixes

### Manual Testing Checklist

After implementing fixes:

- [ ] Developers can find Firebase setup instructions
- [ ] Validation script warns about weak JWT secrets
- [ ] All 28 environment variables documented
- [ ] Production setup guide is clear and complete
- [ ] Comments added to docker-compose for security notes
- [ ] Centralized environment variables reference is helpful

### Automated Testing

- [ ] Validation script passes for valid configurations
- [ ] Validation script fails for invalid configurations
- [ ] Validation script warns about development defaults
- [ ] CI/CD runs validation on startup

---

## Success Criteria

**Phase 1 Complete When:**
- ✅ FIREBASE_SERVICE_ACCOUNT_JSON documented
- ✅ JWT_SECRET security addressed
- ✅ No variables used in code are completely undocumented

**Phase 2 Complete When:**
- ✅ All 28 variables documented in centralized location
- ✅ Validation script created and integrated
- ✅ Production guide created
- ✅ Security warnings added to configs

**Phase 3 Complete When:**
- ✅ Naming conventions documented
- ✅ Firebase setup guide created
- ✅ All enhancement tickets completed

---

## Ongoing Maintenance

After completing this audit:

1. **Add to Definition of Done:**
   - New environment variables added to `.env.template`
   - New variables documented in `environment-variables.md`
   - Update validation script if needed

2. **Code Review Checklist:**
   - Reviewer checks for hardcoded configuration
   - Reviewer verifies new env vars are documented

3. **Quarterly Audit:**
   - Review environment variables monthly
   - Keep documentation up-to-date
   - Verify security practices

---

## References

- Full audit: [environment-validation-audit.md](environment-validation-audit.md)
- Environment variables: [docs/development/environment-variables.md](../../docs/development/environment-variables.md) (to be created)
- Backend setup: [backend/.env.template](../../backend/.env.template)
- Frontend setup: [web/.env.example](../../web/.env.example)
- Scripts: [scripts/README.md](../../scripts/README.md)

---

## Sign-Off

**Plan Created:** June 16, 2026  
**Status:** Ready for implementation  
**Owner:** Development Team

