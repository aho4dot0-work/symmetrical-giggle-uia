# Second-Pass Validation: Critical Issues Found

**Date:** June 16, 2026  
**Status:** ISSUES DISCOVERED & PRIORITIZED FOR FIXING

---

## PHASE 1 FINDINGS: COMPREHENSIVE RE-AUDIT RESULTS

### 🔴 CRITICAL ISSUES (Must Fix Immediately)

#### 1. **Port Configuration Drift in Documentation - Active Documentation Files**

Files with stale 8080 references that are actively used by developers:

| File | Lines | Issue | Severity |
|------|-------|-------|----------|
| docs/getting-started/requirements.md | 376-377 | Verification checklist has 8080 URLs | 🔴 CRITICAL |
| docs/getting-started/newcomer-guide.md | 123-125, 146, 171, 345, 391, 398, 541, 576, 585 | Multiple 8080 references in main onboarding doc | 🔴 CRITICAL |
| docs/getting-started/setup.md | 22-23, 139, 181, 215-217, 229, 259, 297, 458, 465, 506, 509, 533, 542 | 15+ references, includes env variables and comments | 🔴 CRITICAL |
| scripts/run-e2e.sh | 6 | `BACKEND_PORT=${BACKEND_PORT:-8080}` should be 8081 | 🔴 CRITICAL |
| scripts/run-e2e.ps1 | 35 | Example URL has 8080 | 🔴 CRITICAL |

**Impact:** New developers will fail immediately when trying to follow documentation or run tests.

---

#### 2. **Script Environment Variables Inconsistent**

| Variable | Current | Should Be | File | Impact |
|----------|---------|-----------|------|--------|
| BACKEND_PORT default | 8080 | 8081 | scripts/run-e2e.sh:6 | E2E tests fail |

---

#### 3. **Dead Content Exists**

| Location | Content | Action |
|----------|---------|--------|
| docs/project/README.md:13 | "*Project roadmap coming soon*" | Document or remove |
| docs/platform-guides/README.md:24 | "*Coming soon - macOS-specific setup*" | Document target completion or remove |
| docs/platform-guides/README.md:30 | "*Coming soon - Linux-specific setup*" | Document target completion or remove |

---

### 🟡 HIGH PRIORITY ISSUES

#### 4. **Historical/Audit Document Port References**

These are historical records - updating would obscure the audit trail, but should be noted:

| File | Type | Status |
|------|------|--------|
| docs/reports/audits/documentation-audit.md | Historical audit | Keep as-is (historical context) |
| docs/reports/audits/scripts-audit.md | Historical audit | Keep as-is (historical context) |
| docs/reports/audits/windows-powershell-audit.md | Historical audit | Keep as-is (historical context) |
| docs/reports/validation/scripts-validation-report.md | Validation report | Keep as-is (historical context) |

---

#### 5. **Comment/Example References in scripts/README.md**

Multiple references in example output and comments (non-functional but misleading):

| Line | Content | Type |
|------|---------|------|
| 130-131 | Backend API:  http://localhost:8080 (comment) | Example output comment |
| 154-155 | Backend API:      http://localhost:8080 (comment) | Example output comment |
| 314 | Waiting for backend HTTP health on http://localhost:8080/actuator/health (example) | Example output |
| 320-321 | Backend API: http://localhost:8080 (example) | Example output |
| 445 | Backend unreachable (http://localhost:8080/actuator/health) (example) | Example error message |
| 661-662 | Backend API: http://localhost:8080 (comment) | Comment block |
| 729 | Swagger: http://localhost:8080/swagger-ui/index.html (comment) | Comment block |
| 843-845 | Port checking examples (8080) | Port checking example |
| 915 | Port already in use: check for conflicts on 8080 | Troubleshooting text |
| 951 | Default: `http://localhost:8080` | Configuration text |
| 1038 | SPRING_SERVER_PORT=8080 | Environment variable example |
| 1048 | BACKEND_PORT=8080 | Environment variable example |

**Impact:** Low - These are examples/comments not functional code, but misleading to developers.

---

### 📋 SUMMARY TABLE: FILES NEEDING FIXES

#### Critical (Fix Now)
- [ ] requirements.md - 2 references
- [ ] newcomer-guide.md - 9 references
- [ ] setup.md - 13 references
- [ ] scripts/run-e2e.sh - 1 variable default
- [ ] scripts/run-e2e.ps1 - 1 example

#### High Priority (Fix)
- [ ] scripts/README.md - 12 references in examples/comments

#### Documentation (Decide)
- [ ] docs/project/README.md - Dead content
- [ ] docs/platform-guides/README.md - Dead content

#### Historical (Preserve - Don't Touch)
- [ ] All audit/validation reports - Keep as historical records

---

## PHASE 2-3: CONSISTENCY AUDIT

### Port Configuration Consistency Check

| Context | Port | Consistency |
|---------|------|-------------|
| **Source of Truth** | 8081 | build.gradle.kts systemProperty |
| **Main docs (README.md)** | 8081 | ✅ Consistent |
| **Getting started (GETTING_STARTED.md)** | 8081 | ✅ Consistent |
| **API docs** | 8081 | ✅ Consistent |
| **Architecture docs** | 8081 | ✅ Consistent |
| **Android setup docs** | 8081 | ✅ Consistent |
| **Scripts README** | Mixed (table 8081, examples 8080) | ⚠️ Inconsistent comments |
| **Requirements** | 8080 | ❌ WRONG |
| **Newcomer guide** | 8080 | ❌ WRONG |
| **Setup guide** | 8080 | ❌ WRONG |
| **E2E script defaults** | 8080 | ❌ WRONG |

---

## PHASE 4: ENVIRONMENT VARIABLE VALIDATION

### Variables That Should Exist

| Variable | Current Status | Expected Default | Files |
|----------|---|---|---|
| BACKEND_PORT | Exists (wrong default) | 8081 | scripts/run-e2e.sh |
| POSTGRES_PORT | Correctly documented | 5432 | docs/ |
| RABBITMQ_AMQP_PORT | Correctly documented | 5672 | docs/ |
| RABBITMQ_MANAGEMENT_PORT | Correctly documented | 15672 | docs/ |
| REDIS_PORT | Correctly documented | 6379 | docs/ |
| ELASTICSEARCH_HTTP_PORT | Correctly documented | 9200 | docs/ |
| WEB_PORT | Correctly documented | 3000 | docs/ |

---

## RECOMMENDED FIX ORDER

1. **Immediate (Fix Now)**
   - [ ] Fix scripts/run-e2e.sh BACKEND_PORT default
   - [ ] Fix requirements.md
   - [ ] Fix newcomer-guide.md
   - [ ] Fix setup.md
   - [ ] Fix scripts/run-e2e.ps1 example

2. **Soon After**
   - [ ] Fix scripts/README.md examples/comments

3. **After Content Review**
   - [ ] Decide on docs/project/README.md deadlock
   - [ ] Decide on docs/platform-guides/README.md dead content

4. **Preserve (Don't Touch)**
   - [ ] Leave all audit/validation reports as historical records

---

## VERIFICATION CHECKLIST

After fixes applied:

- [ ] All developer-facing docs reference port 8081
- [ ] scripts/run-e2e.sh uses BACKEND_PORT=${BACKEND_PORT:-8081}
- [ ] No 8080 in requirements.md verification section
- [ ] No 8080 in newcomer-guide.md
- [ ] No 8080 in setup.md (except env variable examples that explain the override)
- [ ] Port consistency verified across all files
- [ ] Dead content addressed (documented or removed)
