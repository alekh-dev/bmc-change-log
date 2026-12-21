# Security Audit — ebinder-v1 (EBinder Module)
**Date:** 2026-12-18 | **Source ref:** 3d06064cd | **Module:** `ebinder-v1/` + frontend `packages/modules/ebe/`

---

## CRITICAL (Backend)

### CRIT-1 — SQL Injection in DeEnquiryQueryBuilder (4 Locations)
**File:** `src/main/java/digit/repository/querybuilder/DeEnquiryQueryBuilder.java`  
**Lines:** 325–327, 468–469, 553–554, 793–795  
**Attack class:** SQL Injection

`req.getEnqId()` from client request body concatenated directly into SQL across four query branches:

```java
// Line 325
que.append(" WHERE e.enquiryid ='").append(req.getEnqId()).append("'");
// Line 468
query.append(" d.de_enq_code like '").append(req.getEnqId()).append("%' ");
// Line 553
query.append(" AND d.de_enq_code like '").append(req.getEnqId()).append("%' ");
// Line 793
query.append(" d.de_enq_no like '").append(req.getEnqId()).append("%' ");
```

Sending `{"enqId": "' OR 1=1--"}` to `/get/deEnquiry/history` extracts all disciplinary records including PII, punishment details, employee mobile/email.

**Fix:** Replace all string concatenations with `?` parameters:
```java
query.append(" d.de_enq_code LIKE ? ");
preparedStmtList.add(req.getEnqId() + "%");
```

---

## HIGH (Backend)

### HIGH-1 — No Application-Level Authentication on Any Endpoint
**Files:** All controllers under `src/main/java/digit/web/controllers/`  
**Attack class:** Authentication Bypass / Broken Access Control

No Spring Security configured — no `@PreAuthorize`, `@Secured`, no `SecurityFilterChain`. Role checks in `SapApprovalService` and `PeEnquiryController` read roles from the **client-supplied request body** — easily forged when calling the service directly.

**Attack scenario:** Attacker POSTs to `/sap/event/_authorise` with `RequestInfo.userInfo.roles=[{"code":"LEVEL_1_OFFICER"}]` and authorises any SAP dispatch without valid credentials.

**Fix:** Configure Spring Security with bearer-token filter validating user token against UPYOG auth service.

---

### HIGH-2 — Full PE Enquiry Request Body (PII) Logged to stdout
**File:** `src/main/java/digit/service/PeEnquiryService.java:491-492`  
**Attack class:** Sensitive Data Exposure

```java
System.out.println("🟢 Final Payload going to Kafka:");
System.out.println(new Gson().toJson(request));
```

Entire PE enquiry request — employee mobile numbers, email addresses, designations, personnel action details — logged to stdout (Kubernetes pod logs) on every submission.

**Fix:** Remove lines 491–492. Audit all ~37 `System.out.println` calls in `DeEnquiryController.java` and replace with gated `log.debug(...)`.

---

### HIGH-3 — Migration Endpoints: Unvalidated RequestInfo Form Field + No Role Gate
**Files:**
- `src/main/java/digit/web/controllers/MigrationController.java:75-88`
- `src/main/java/digit/web/controllers/ClosedCasesController.java`

**Attack class:** Authentication Bypass

Migration endpoints accept `requestInfo` as plain JSON in multipart form field (not gateway-verified). `ClosedCasesController` endpoints (`/migration/closed/_import`, `/_syncEmployees`, `/_enrich`) have zero auth. `GET /migration/closed/_search` returns full legacy disciplinary case archive with no authentication.

**Fix:** Require validated admin-role request for all migration endpoints. Never accept `RequestInfo` from form fields.

---

### HIGH-4 — Zone-Based Access Control Relies on Client-Supplied UserInfo
**Files:**
- `src/main/java/digit/util/ZoneAccess.java`
- `src/main/java/digit/repository/querybuilder/DeEnquiryQueryBuilder.java:192,287`
- `src/main/java/digit/repository/querybuilder/PeEnquiryQueryBuilder.java:118-122`

**Attack class:** Broken Access Control / Zone Bypass

Zone filtering (`WHERE ede.zone = ?`) based on zone extracted from client-supplied `requestInfo.getUserInfo()`. A caller can omit or spoof their zone to see disciplinary enquiries across all municipal zones.

**Fix:** Enforce gateway authentication so `userInfo` cannot be forged.

---

### HIGH-5 — xlsx ^0.17.5: CVE-2023-30533 Prototype Pollution (User File Upload)
**File:** `packages/modules/ebe/package.json`  
**Used at:** `pages/employee/analytics/AnalyticsPage.js:2853`  
**Attack class:** Supply Chain / Prototype Pollution

A logged-in user uploads a crafted `.xlsx` to the analytics bulk-filter feature. Triggers prototype pollution (CVSS 7.8) in xlsx parser, potentially corrupting `Object.prototype` and bypassing security checks in the same SPA.

**Fix:** Upgrade to `xlsx >= 0.19.3` or migrate to ExcelJS.

---

## MEDIUM

### MED-1 — Mobile Numbers Logged at INFO Level in NotificationService
**File:** `src/main/java/digit/service/NotificationService.java:61,102,118`  
**Attack class:** PII Leakage

```java
log.info("SMS sent to {} (template {}): {}", mobileNumber, templateId, message);
```
Employee mobile numbers + full SMS text logged at INFO (always-on in production), shipped to centralized logging.

**Fix:** Remove mobile numbers from log statements.

---

### MED-2 — Kafka Topic Typo: "save-pe-enquiryyyyy" Causes Silent Data Loss
**File:** `src/main/java/digit/service/PeEnquiryService.java:83`

```java
producer.push("save-pe-enquiryyyyy", request);
```
No persister mapping for this topic. Data silently dropped. Correct topic at line 101 is `save-pe-enquiry`.

**Fix:** Remove line 83 or change to `save-pe-enquiry`.

---

### MED-3 — @CrossOrigin("*") on Migration Controllers
**Files:** `MigrationController.java:44`, `ClosedCasesController.java:45`

Wildcard CORS combined with missing authentication (HIGH-3) allows any web page in a victim's browser to trigger these write operations cross-origin.

**Fix:** Remove `@CrossOrigin("*")`.

---

### MED-4 — Missing @Valid on Core Write Endpoints
**Files:** `DeEnquiryController.java:64,76,89`, `SdeController.java:22`

`/deEnquiry/_save` and `/_process` lack `@Valid` on `@RequestBody`. `_process` accepts raw `Map<String, Object>` — bypassing Jackson deserialization constraints entirely.

---

### MED-5 — Dev Database URL + Default Credentials in application.properties
**File:** `src/main/resources/application.properties:8,13`

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/sundeep
spring.datasource.username=${DB_USERNAME:odoo}
```
Developer DB name and fallback username `odoo` committed in source. If `DB_USERNAME` env var not set, service starts with predictable credential.

**Fix:** Remove developer DB URL. Use `${DB_USERNAME}` with no fallback.

---

### MED-6 — RestTemplate Without Connection/Read Timeouts
**File:** `src/main/java/digit/config/RestTemplateConfig.java`

Default `new RestTemplate()` with no timeout. Hanging upstream call holds thread indefinitely, exhausting thread pool.

**Fix:** Set `setConnectTimeout(5000)` and `setReadTimeout(15000)`.

---

### MED-7 — ebe Frontend: window.open Without noopener + API-Sourced URL
**File:** `packages/modules/ebe/src/components/modal/form-definitions/table-columns.js:69-88`

`window.open("", "_blank")` without `noopener` — opened tab retains `window.opener`. URL from filestore API not validated against origin allowlist.

**Fix:** Add URL origin validation; use `window.open(url, "_blank", "noopener,noreferrer")`.

---

## LOW / INFO

### LOW-1 — ebe Frontend: console.log Internal State in Production
**File:** `pages/employee/departmental-enquiry/DECreateFromPEPage.js:200,202`

Logs internal workflow flags (`isDeAlreadyInitiated`, `cachedDeEnquiryCode`) to browser console. Not PII but debug artifacts in production.

---

### INFO-1 — All dangerouslySetInnerHTML Uses in ebe Are Static CSS (Safe)
16 occurrences confirmed — all inject only static CSS string literals or local `const` color values. No user data or API response data injected. No XSS risk.

---

### INFO-2 — sessionStorage Used for Workflow State (Safe)
Auth token managed by `Digit.UserService.getUser()` abstraction. Only workflow state keys (enquiry codes, action statuses) in sessionStorage — not PII or credentials.

---

## Priority Actions
| Priority | Action |
|----------|--------|
| P0 | Parameterize SQL in `DeEnquiryQueryBuilder.java` (4 injection points) |
| P1 | Remove `PeEnquiryService.java:491-492` stdout PII dump |
| P1 | Add auth/role gate on all `MigrationController` and `ClosedCasesController` endpoints |
| P1 | Upgrade `xlsx` to `>= 0.19.3` in ebe `package.json` |
| P2 | Remove `@CrossOrigin("*")` from migration controllers |
| P2 | Remove mobile number logging in `NotificationService.java` |
| P2 | Fix Kafka topic typo `save-pe-enquiryyyyy` |
| P3 | Add `@Valid` on write endpoints; configure RestTemplate timeouts |
