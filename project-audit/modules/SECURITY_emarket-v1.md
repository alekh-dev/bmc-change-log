# Security Audit — emarket-v1
**Date:** 2026-12-18 | **Source ref:** 3d06064cd | **Module:** `emarket-v1/`

---

## CRITICAL

### CRIT-1 — Legacy Onboarding: Forged RequestInfo Grants Write Access to Demand/Bill/Payment Tables
**File:** `src/main/java/digit/legacyonboarding/web/controllers/LegacyOnboardingController.java:202-228`  
**Attack class:** Authentication Bypass / Privilege Escalation

The `hasAnyRole` check reads roles from a `requestInfo` **multipart form field** — never gateway-verified. An attacker can supply:
```
curl -F masterFile=@x.xlsx -F dryRun=false \
     -F 'requestInfo={"userInfo":{"uuid":"...","roles":[{"code":"SUPERUSER"}]}}' \
     https://host/emarket-v1/legacy-onboarding/upload
```
This endpoint writes directly to `egbs_demand_v1`, `egbs_bill_v1`, and `egcl_payment` — allowing fabrication of demands, bills, and payment receipts for any licence.

**Fix:** Validate `RequestInfo.authToken` against `egov-user`. Take roles from the validated response, never from the request body.

---

## HIGH

### HIGH-1 — Hardcoded Production Credentials in application.properties
**File:** `src/main/resources/application.properties:9,12,15-18,72`  
**Attack class:** Credential Exposure

| Property | Value | Risk |
|----------|-------|------|
| `spring.datasource.password` | `TattvaAdminUAT123` | UAT database |
| `egov.hrms.password` | `Chain$ys!1` | HRMS service account |
| `spring.flyway.password` | `odoo` | Flyway migration DB |
| `spring.flyway.url` | `jdbc:postgresql://182.69.118.52:5432/sundeep` | Second DB IP exposed |

**Fix:** Remove all credential values. Use env vars. **Rotate `TattvaAdminUAT123` and `Chain$ys!1` immediately.**

---

### HIGH-2 — UAT Escalation Config Would Mass-Block All Licences in 4 Minutes
**File:** `src/main/resources/application.properties:257-283`  
**Attack class:** Operational Misconfiguration

UAT demo overrides **not reverted**:
- `escalation.auto.cron=0 */2 * * * ?` — runs every **2 minutes** (should be daily)
- `escalation.second.gap.days=0` — should be `10`
- `escalation.showcause.gap.days=0` — should be `10`
- `escalation.manual.sweep.enabled=true` — should be `false`

In-file comment: *"walks a real licence to a real block in 4 minutes."* If deployed to production, every market licence gets a Rs.1,000 Show Cause charge within minutes.

**Fix:** Revert all four values to production defaults BEFORE any deployment. Use `application-prod.properties` or mandatory env var overrides.

---

### HIGH-3 — Bulk Import: No Authentication, File Validation Commented Out
**File:** `src/main/java/digit/web/controllers/BulkImportController.java:34-88`  
**Attack class:** Broken Authentication / Missing Authorization

`POST /bulk-import/upload` accepts `MultipartFile` with zero authentication. `createdBy` audit field is caller-supplied (can be forged). File extension validation block is **commented out**.

**Fix:** Add `RequestInfo` JWT validation; derive `createdBy` from the token; reinstate file extension/MIME validation.

---

### HIGH-4 — RecordEditRepository: No Allowlist on Table/Column Names
**File:** `src/main/java/digit/repository/RecordEditRepository.java:36-68`  
**Attack class:** SQL Injection (structural risk)

Table and column names concatenated into SQL strings without allowlisting:
```java
String sql = "SELECT " + select + " FROM " + table + " WHERE " + keyColumn + " = ?::uuid FOR UPDATE";
```
Currently called with internal constants, but one new call site with caller-controlled input = SQL injection with write access.

**Fix:** Validate `table` and `keyColumn` arguments against a strict allowlist (Java `enum`) before SQL use.

---

## MEDIUM

### MED-1 — ReadOnlyRoleFence Bypassed by Multipart Uploads
**File:** `src/main/java/digit/service/guard/ReadOnlyRoleFence.java:45`

The fence only covers JSON-body endpoints. Both multipart upload paths (bulk import, legacy onboarding) bypass it. View-only roles (`Emarket_Inspector`, `MARKET_ACCOUNT_OFFICER`) can still write via these paths.

---

### MED-2 — Dead Kafka Topic `save-fireport` — FI Report Data Silently Dropped
**File:** `src/main/java/digit/service/FiReportService.java:24`

Topic `save-fireport` has no persister mapping in `emarket-persister.yml`. All FI report data pushed here is silently discarded. Likely a typo for `save-fi-report`.

**Fix:** Add persister mapping or switch to the correct topic name.

---

### MED-3 — UrlShortenerUtil: Potential SSRF
**File:** `src/main/java/digit/util/UrlShortenerUtil.java:26-37`

`url` parameter passed verbatim to internal URL shortener. If any caller path allows user-controlled URL, this becomes an SSRF relay.

**Fix:** Confirm all callers derive `url` from application-computed values only.

---

### MED-4 — `emarket.readonly.mode` Ships as `AUDIT` (Log-Only, Not Enforced)
**File:** `src/main/resources/application.properties:518`

View-only roles can still perform writes. Must switch to `ENFORCE` after auditing the log.

---

## Priority Actions
1. **P0 — CRITICAL:** Do NOT deploy current `application.properties` to production (UAT escalation config)
2. **P0:** Rotate `TattvaAdminUAT123` and `Chain$ys!1`
3. **P1:** Block network access to `/bulk-import/upload` and `/legacy-onboarding/upload` until JWT check is added
4. **P2:** Add allowlist in `RecordEditRepository`, fix dead Kafka topic
