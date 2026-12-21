# Security Audit — bmc-service-v1
**Date:** 2026-12-18 | **Source ref:** 3d06064cd | **Module:** `bmc-service-v1/`

---

## HIGH

### HIGH-1 — Hardcoded DB and HRMS Credentials in application.properties
**File:** `src/main/resources/application.properties:11,85`  
**Attack class:** Credential Exposure

| Property | Value | Risk |
|----------|-------|------|
| `spring.datasource.password` | `TattvaAdminUAT123` | UAT database |
| `egov.hrms.password` | `Chain$ys!1` | HRMS service account |

**Fix:** Remove credentials from tracked properties file. Use env vars. **Rotate both values immediately.**

---

### HIGH-2 — SQL Injection in SchemeApplicationQueryBuilder (9 Filter Fields)
**File:** `src/main/java/digit/repository/querybuilder/SchemeApplicationQueryBuilder.java:304-359`  
**Attack class:** SQL Injection

9 dashboard filter fields (ward, scheme, district, block, etc.) built via string concatenation instead of `?` PreparedStatement placeholders. Any authenticated user submitting a dashboard filter request can inject arbitrary SQL.

**Fix:** Replace all `query.append(" field = '" + value + "'")` with `query.append(" field = ?")` and add value to params list.

---

### HIGH-3 — SQL Injection in CommonQueryBuilder
**File:** `src/main/java/digit/repository/querybuilder/CommonQueryBuilder.java:86-202`  
**Attack class:** SQL Injection

`getMastersQuery` and `getVisitorsCountQuery` build SQL with string concatenation from user-supplied filter values.

**Fix:** Same — parameterize all concatenated values.

---

## MEDIUM (Frontend)

### MED-1 — PII in Every API Request Body (`userInfo` with mobile + email)
**File:** `packages/modules/bmc/src/services/schemeApplication.js:20-55` (and 5 other files)  
**Attack class:** PII Over-transmission

Every API POST body includes `mobileNumber` and `emailId` in `RequestInfo.userInfo`. If any backend service logs request bodies, PII is captured in every server log entry.

---

### MED-2 — Production console.log of Full User Response (PII)
**File:** `packages/modules/bmc/src/pages/employee/DigitalSignature.js:42,52,58,78-83`  
**Attack class:** Information Disclosure

```js
console.log("Full user response:", usersResponse);
```
Logs full user API response (name, mobile, email, Aadhaar-linked fields) to browser console in production. Any extension with devtools access or XSS payload can read it.

**Fix:** Remove all console.log calls that log API response objects.

---

## Priority Actions
1. **P0:** Rotate `TattvaAdminUAT123` and `Chain$ys!1`
2. **P1:** Parameterize SQL in SchemeApplicationQueryBuilder and CommonQueryBuilder
3. **P2:** Remove PII console.log in DigitalSignature.js
