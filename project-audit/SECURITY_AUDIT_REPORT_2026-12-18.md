# BMC Project — Full Security Audit Report
**Date:** 2026-12-18  
**Source ref:** 3d06064cd (branch: alekhdev)  
**Scope:** ALL modules — bmc-service-v1, aadhar-service-v1, employee-service, deonar-v1, emarket-v1, inventory, ebinder-v1 + all 5 frontend modules (ebe, emarket, deonar, bmc, inventory)  
**Method:** Read-only static source analysis. No code execution, no network calls, no production probing.  
**Prior run:** run-1 (commit b493ac7c) — ebinder-v1 only. This run-2 covers every module.

---

## CRITICAL FINDINGS — Act Immediately

---

### CRIT-1 — Hardcoded AES-256 Encryption Key for Aadhaar / OAuth Passwords
**Files:**
- `aadhar-service-v1/src/main/java/digit/service/VaultService.java:35`
- `inventory/src/main/java/digit/web/controllers/InventoryOAuthController.java:53`

**Severity:** CRITICAL  
**Attack class:** Hardcoded Secret / Credential Exposure

The same AES-256 key `MySuperSecretEncryptionKe123456!` is committed in source for two independent services:

- **aadhar-service-v1** uses it to decrypt Aadhaar numbers at rest in the vault. Any developer with repo access can decrypt every Aadhaar stored in the system.
- **inventory** uses it in `decryptAES()` to decrypt passwords sent by the client. Anyone with repo access can decrypt any password payload.

**Fix:** Externalize to an environment variable (`AES_ENCRYPTION_KEY`). Rotate the key and re-encrypt all vault data. Remove from git history with `git filter-repo`.

---

### CRIT-2 — All Aadhaar Vault Endpoints Completely Unauthenticated
**File:** `aadhar-service-v1/src/main/java/digit/web/controllers/`  
**Severity:** CRITICAL  
**Attack class:** Broken Authentication

All vault endpoints (`/vault/v1/_create`, `/vault/v1/_search`, `/vault/v1/_update`) have zero authentication — no Spring Security, no `RequestInfo` token check, no role gate. Any caller who can reach port 8080 (or any network path that bypasses the API gateway) can read, write, or update Aadhaar vault records directly.

**Fix:** Add `RequestInfo.authToken` validation and role check (`SYSTEM_ADMIN` or equivalent) on all vault endpoints. This cannot rely solely on the API gateway.

---

### CRIT-3 — emarket Legacy Onboarding: Forged RequestInfo Grants Write Access to Demand/Bill/Payment Tables
**File:** `emarket-v1/src/main/java/digit/legacyonboarding/web/controllers/LegacyOnboardingController.java:202-228`  
**Severity:** CRITICAL  
**Attack class:** Authentication Bypass / Privilege Escalation

The `hasAnyRole` check reads roles from a `requestInfo` **multipart form field** that is never gateway-verified. An attacker can supply:
```
curl -F masterFile=@x.xlsx -F dryRun=false \
     -F 'requestInfo={"userInfo":{"uuid":"...","roles":[{"code":"SUPERUSER"}]}}' \
     https://host/emarket-v1/legacy-onboarding/upload
```
This endpoint writes directly to `egbs_demand_v1`, `egbs_bill_v1`, and `egcl_payment` — allowing fabrication of demands, bills, and payment receipts for any licence. The only partial mitigation is a `legacy.import.secret` pre-shared secret; if that secret is known or leaked, the full write capability is exposed.

**Fix:** Validate `RequestInfo.authToken` against `egov-user`. Take roles from the validated response, never from the request body. Restrict this endpoint to internal networks only.

---

## HIGH FINDINGS

---

### HIGH-1 — Hardcoded Production Credentials Committed in Source (Multiple Modules)
**Files:**
- `bmc-service-v1/src/main/resources/application.properties:11,85`
- `emarket-v1/src/main/resources/application.properties:9,12,15-18,72`
- `inventory/src/main/resources/application.properties:11`
- `deonar-v1/src/main/resources/application.properties:8-16`
- `employee-service/src/main/resources/application.properties:53`

**Severity:** HIGH  
**Attack class:** Credential Exposure / Secret Management Failure

| Module | Property | Value (redacted) | Risk |
|--------|----------|-----------------|------|
| bmc-service-v1 | `spring.datasource.password` | `TattvaAdminUAT123` | UAT DB |
| bmc-service-v1 | `egov.hrms.password` | `Chain$ys!1` | HRMS service account |
| emarket-v1 | `spring.datasource.password` | `TattvaAdminUAT123` | UAT DB |
| emarket-v1 | `egov.hrms.password` | `Chain$ys!1` | HRMS service account |
| emarket-v1 | `spring.flyway.password` | `odoo` | Flyway DB |
| inventory | `spring.datasource.password` | `TattvaAdminUAT123` | UAT DB |
| deonar-v1 | `spring.datasource.password` | `odoo` | Dev DB |
| employee-service | `sap.auth.password` | `Chain$ys!1` | SAP integration |

**Fix:** Remove all credential values from tracked `application.properties`. Use environment variables or Kubernetes Secrets. **Rotate `TattvaAdminUAT123` and `Chain$ys!1` immediately** — they appear in multiple services and may already be exposed if the repo has ever been public or shared.

---

### HIGH-2 — SQL Injection in bmc-service-v1 Dashboard and Common Query Builders
**Files:**
- `bmc-service-v1/src/main/java/digit/repository/querybuilder/SchemeApplicationQueryBuilder.java:304-359`
- `bmc-service-v1/src/main/java/digit/repository/querybuilder/CommonQueryBuilder.java:86-202`

**Severity:** HIGH  
**Attack class:** SQL Injection

9 dashboard filter fields (ward, scheme, district, block, etc.) and `getMastersQuery`/`getVisitorsCountQuery` build SQL with string concatenation instead of `?` placeholders. Any authenticated user submitting a dashboard filter request can inject arbitrary SQL.

**Fix:** Replace all `query.append(" field = '" + value + "'")` with parameterized `query.append(" field = ?")` and add the value to the params list.

---

### HIGH-3 — SQL Injection in deonar-v1 Query Builders
**Files:**
- `deonar-v1/src/main/java/digit/repository/querybuilder/SaveStakeholderQueryBuilder.java:396-474`
- `deonar-v1/src/main/java/digit/repository/querybuilder/SecurityCheckQueryBuilder.java:2392-2394`

**Severity:** HIGH  
**Attack class:** SQL Injection

`SaveStakeholderQueryBuilder.getAnimalDetailsQuery()` uses `.formatted(arrivalId, ...)` to inject `arrivalId`, `permissionNumber`, `registrationNumber`, `licenceNumber`, and `flowDairyNumber` directly into SQL. `SecurityCheckQueryBuilder.getDDreferenceQuery()` appends `arrivalId` via string concatenation. All these values come from user request bodies.

**Fix:** Replace `.formatted(userField)` SQL construction with `?` placeholders and `PreparedStatement` parameters throughout.

---

### HIGH-4 — SQL Injection in inventory `InventoryItemsQueryBuilder`
**File:** `inventory/src/main/java/digit/repository/queryBuilder/InventoryItemsQueryBuilder.java:611-614`  
**Severity:** HIGH  
**Attack class:** SQL Injection

```java
WHERE ec.name = '%s'
""".formatted(category);
```
`category` from the user request is directly interpolated into SQL. This allows full SQL injection via the category filter parameter.

**Fix:** Use `?` placeholder and pass `category` as a JDBC parameter.

---

### HIGH-5 — emarket Bulk Import: No Authentication, File Validation Commented Out
**File:** `emarket-v1/src/main/java/digit/web/controllers/BulkImportController.java:34-88`  
**Severity:** HIGH  
**Attack class:** Broken Authentication / Missing Authorization

`POST /bulk-import/upload` accepts a `MultipartFile` with zero authentication. The `createdBy` audit field is caller-supplied (can be forged). The file extension validation block is **commented out**, so non-Excel files are accepted.

**Fix:** Add `RequestInfo` JWT validation; derive `createdBy` from the token; reinstate file extension/MIME validation.

---

### HIGH-6 — emarket UAT Escalation Configuration Would Mass-Block Licences If Deployed
**File:** `emarket-v1/src/main/resources/application.properties:257-283`  
**Severity:** HIGH  
**Attack class:** Operational Misconfiguration

The properties file contains UAT demo overrides that have **not been reverted**:
- `escalation.auto.cron=0 */2 * * * ?` — runs every **2 minutes** (should be daily)
- `escalation.second.gap.days=0` — should be `10`
- `escalation.showcause.gap.days=0` — should be `10`
- `escalation.manual.sweep.enabled=true` — should be `false`

The in-file comment states: *"walks a real licence to a real block in 4 minutes."* If this file reaches production, every live market licence will be escalated, issued a Show Cause notice, and charged Rs.1,000 within 4 minutes.

**Fix:** Revert all four values to production defaults before any deployment. Use separate `application-prod.properties` or mandatory environment variable overrides.

---

### HIGH-7 — inventory Debug Email Endpoints Unauthenticated in Production Code
**File:** `inventory/src/main/java/digit/web/controllers/EmailTestController.java`  
**Severity:** HIGH  
**Attack class:** Unprotected Debug Endpoint

Three endpoints — `/send-test-email`, `/send`, `/send-reminder` — have no authentication, no `RequestInfo`, no role check. Any caller can:
- Trigger arbitrary emails to arbitrary addresses
- Trigger bulk email reminders to all tenants
- Trigger inventory reminder emails for any `tenantId`

**Fix:** Delete `EmailTestController.java` from production code or add proper authentication. Debug endpoints must not ship to production.

---

### HIGH-8 — employee-service Logs `Authorization: Basic` Header to stdout
**File:** `employee-service/src/main/java/digit/service/EmployeeService.java:105,433`  
**Severity:** HIGH  
**Attack class:** Credential Leakage via Logs

The service prints the `Authorization: Basic` header value to stdout when making HRMS API calls. This exposes the Base64-encoded service-account credentials in application logs, which are often collected and stored by logging infrastructure.

**Fix:** Remove the log line. Never log `Authorization` headers. Use structured logging with field-level redaction.

---

### HIGH-9 — aadhar-service-v1 Logs Full Vault Request JSON (Aadhaar PII) at INFO
**File:** `aadhar-service-v1/src/main/java/digit/service/VaultService.java:141`  
**Severity:** HIGH  
**Attack class:** PII Leakage via Logs

Full vault request objects (containing Aadhaar-linked PII) are logged at INFO level. These logs are typically shipped to centralized logging systems and retained long-term, creating a secondary breach surface for Aadhaar data.

**Fix:** Remove INFO-level logging of vault request objects. Log only non-sensitive metadata (tenant, operation type, timestamp).

---

### HIGH-10 — deonar Frontend: Stored XSS via Unescaped Server Data in innerHTML / document.write
**Files:**
- `deonar/src/pages/employee/securityCheck/parking.js:197-245`
- `deonar/src/pages/employee/securityCheck/washingFeePage.js:45-371`
- `deonar/src/pages/employee/securityCheck/parkingPass.js:327`

**Severity:** HIGH  
**Attack class:** Stored XSS

`generateReceiptHTML()` in all three files builds HTML receipt strings using template literals with unescaped server data (`vehicleNumber`, `vehicleName`, `vehicleParkedReference`, etc.) and injects them directly via `innerHTML` or `document.write()`. If any vehicle field from the API contains `<img src=x onerror=alert(1)>`, it executes in the receipt popup.

The `escapeHtml()` helper already exists in `MyCollectionsCard.js:140` but was not used in these receipt generators.

**Fix:** Import and apply the existing `escapeHtml()` helper to all template literal variables in these three files before innerHTML/document.write injection.

---

### HIGH-11 — ebe + bmc Frontend: `xlsx ^0.17.5` — Prototype Pollution (CVE-2023-30533)
**Files:**
- `packages/modules/ebe/package.json`
- `packages/modules/bmc/package.json`

**Severity:** HIGH  
**Attack class:** Supply Chain / Prototype Pollution

SheetJS 0.17.x has CVE-2023-30533 (prototype pollution via crafted Excel file). Pinned to `^0.17.5` which cannot auto-upgrade to the patched line (0.18+ uses SSPL license).

**Fix:** Migrate to ExcelJS or audit whether xlsx is used to process user-uploaded files. If only generating exports from trusted data, the risk is lower — but still upgrade.

---

### HIGH-12 — bmc Frontend: Production console.log of Full User Response (PII)
**File:** `packages/modules/bmc/src/pages/employee/DigitalSignature.js:42,52,58,78-83`  
**Severity:** HIGH  
**Attack class:** Information Disclosure / PII Leakage

```js
console.log("Full user response:", usersResponse);
```
`usersResponse` from `Digit.UserService.userSearch()` likely contains name, mobile number, email, and Aadhaar-linked fields. Additional logs at lines 52, 58, 78-83 expose `signatureFileStoreId`, file blob content, and blob URL to the browser console in production.

**Fix:** Remove all console.log calls that log API response objects. Gate debug logging behind a `process.env.NODE_ENV !== 'production'` check.

---

## MEDIUM FINDINGS

---

### MED-1 — emarket `RecordEditRepository`: No Allowlist on Table/Column Names
**File:** `emarket-v1/src/main/java/digit/repository/RecordEditRepository.java:36-68`

`lockRow` and `updateRow` take `table` and `keyColumn` as method parameters and concatenate them into SQL strings without allowlisting. The comment states values come from fixed service constants, but there is no structural enforcement. One future call site with caller-controlled input = SQL injection with write access.

**Fix:** Validate `table` and `keyColumn` against a strict allowlist enum before use in SQL.

---

### MED-2 — emarket `UrlShortenerUtil`: Potential SSRF via Caller-Supplied URL
**File:** `emarket-v1/src/main/java/digit/util/UrlShortenerUtil.java:26-37`

`url` parameter passed verbatim to internal URL shortener service. If any caller path allows user-controlled URL input, this becomes an SSRF relay.

**Fix:** Confirm all callers derive `url` from application-computed values only. Add URL scheme and host allowlisting at the utility level.

---

### MED-3 — emarket `ReadOnlyRoleFence` Bypassed by Multipart Uploads
**File:** `emarket-v1/src/main/java/digit/service/guard/ReadOnlyRoleFence.java:45`

The fence explicitly notes it only covers JSON-body endpoints. The two multipart upload paths (bulk import, legacy onboarding) bypass it entirely, so view-only roles (`Emarket_Inspector`, etc.) can still write via these paths.

---

### MED-4 — deonar `CollectionQueryBuilder` and `DeadAnimalFilter`: SQLi in Internal Methods
**Files:**
- `deonar-v1/.../CollectionQueryBuilder.java:618-619`
- `deonar-v1/.../DeadAnimalFilter.java:25-42`

String concatenation of `arrivalid`, `animaltypeid`, `token`, `animalType` into SQL predicates. Currently called with internal values, but no structural guard prevents future misuse.

---

### MED-5 — inventory `IdgenRepository`: sequence name String-Concatenated into SQL
**File:** `inventory/src/main/java/digit/repository/IdgenRepository.java:115`

```java
"SELECT nextval('" + sequence + "')"
```
Sequence name from a mapping function. If that mapping ever accepts user-controlled input, this is SQLi.

---

### MED-6 — deonar `partBarcodes.js`: dangerouslySetInnerHTML on Server-Sourced Barcode SVG
**File:** `packages/modules/deonar/src/pages/employee/commonFormFields/partBarcodes.js:353`

```jsx
dangerouslySetInnerHTML={{ __html: code128Svg(barcode.code).replace(...) }}
```
`barcode.code` from API response. If the server returns a code with embedded SVG event handlers, it executes. Risk depends on backend validation of barcode values.

---

### MED-7 — deonar `DeonarCard.js`: window.open with Unvalidated MDMS URL, No noopener
**File:** `packages/modules/deonar/src/components/DeonarCard.js:80`

```js
window.open(l.externalUrl, "_blank")
```
Missing `noopener,noreferrer`. If MDMS config is compromised, `javascript:` URI could be inserted.

---

### MED-8 — inventory Frontend: Production console.log of Sensitive Payload Data
**Files:**
- `packages/modules/inventory/src/components/PurchaseForm.js:254`
- `packages/modules/inventory/src/components/modal/AssignModal.js:272,290,295,386`
- `packages/modules/inventory/src/components/modal/ApprovalModal.js:41`
- `packages/modules/inventory/src/utils.js:1374,1703`

Full purchase payloads, assignment payloads, approval API responses, and row data logged to console in production.

---

### MED-9 — All Frontend Modules: No CSRF Tokens (Custom Header as Sole Protection)
**Scope:** ebe, emarket, deonar, bmc, inventory

No `x-csrf-token` or XSRF cookie pattern in any frontend module. The `auth-token` custom header provides implicit CSRF protection for browser-originated requests, but only if **no endpoint ever accepts session cookie-based auth as a fallback**. If any such fallback exists in the backend, those endpoints are CSRF-vulnerable.

**Fix:** Confirm at the backend layer that no endpoints accept cookie-based auth. If any do, add explicit CSRF tokens.

---

### MED-10 — inventory `MultipartInputStreamFileResource`: Unsanitized Original Filename Forwarded
**File:** `inventory/src/main/java/digit/util/MultipartInputStreamFileResource.java:14`

`file.getOriginalFilename()` is used directly and forwarded to the filestore service without sanitization. Potential path traversal or malformed filename reaching the downstream service.

---

### MED-11 — inventory Backend SQL Queries Printed to stdout in Production
**Files:**
- `inventory/src/main/java/digit/repository/InventoryRepository.java:488,508,829,904`
- `inventory/src/main/java/digit/repository/InventoryItemRepository.java:199,621,722,727,1151,1167`

`System.out.println("Final Query :: " + query)` calls print full SQL (with potential partial user data visible in conditions) to stdout in production.

---

### MED-12 — emarket Dead Kafka Topic `save-fireport` — FI Report Data Silently Dropped
**File:** `emarket-v1/src/main/java/digit/service/FiReportService.java:24`

Topic `save-fireport` has no persister mapping in `emarket-persister.yml`. All FI report data pushed here is silently discarded. Likely a typo for `save-fi-report`.

---

### MED-13 — bmc Frontend: PII in Every API Request Body (`userInfo` with mobile + email)
**File:** `packages/modules/bmc/src/services/schemeApplication.js:20-55` (and 5 other files)

Every API POST body includes `mobileNumber` and `emailId` in `RequestInfo.userInfo`. If any backend service logs request bodies, PII is captured in every server log entry.

---

## LOW / INFORMATIONAL

---

### INFO-1 — emarket `emarket.readonly.mode` Ships as `AUDIT` (Log-Only, Not Enforced)
View-only roles can still perform writes. Must switch to `ENFORCE` after auditing the log.

### INFO-2 — emarket `emarket.jurisdiction.enabled` Ships `false`
All staff can act on all shops regardless of assignment. Intentional per comment but worth tracking.

### INFO-3 — emarket Receipt Correction Endpoints Disabled Pending SQL Migration + Gateway Token Check
Correctly disabled. The comment confirms the endpoint would be insecure if enabled without the gateway token check.

### INFO-4 — ebe Frontend: Multiple Static CSS `dangerouslySetInnerHTML` Usages (16 occurrences)
No user data injected currently. Pattern is established and risky if any future developer adds dynamic content here.

### INFO-5 — emarket Kafka Topic Key Typo: `migartion-batch-count`
`application.properties:52` — `migartion` should be `migration`. Broken channel if a consumer uses the correct spelling.

### INFO-6 — deonar/inventory No Connection Timeout on `RestTemplate`
Both modules create `new RestTemplate()` with no connection/read timeout. Potential for indefinite hang under slow upstream services.

---

## CONSOLIDATED REMEDIATION PRIORITY

### P0 — Rotate Immediately (Credentials in Source Control)
1. `TattvaAdminUAT123` — DB password in bmc-service-v1, emarket-v1, inventory `application.properties`
2. `Chain$ys!1` — HRMS/SAP password in bmc-service-v1, emarket-v1, employee-service `application.properties`
3. `MySuperSecretEncryptionKe123456!` — AES key in aadhar-service-v1 `VaultService.java:35` and inventory `InventoryOAuthController.java:53`
4. Remove from git history with `git filter-repo --path <file> --invert-paths` or force-rotate if history is shared

### P1 — Block Before Next Production Deployment
5. **Do not deploy** `emarket-v1/application.properties` with current UAT escalation settings — will mass-block licences in 4 minutes (HIGH-6)
6. Add `RequestInfo` JWT validation to all aadhar-service-v1 vault endpoints (CRIT-2)
7. Add `RequestInfo` JWT validation to emarket bulk import and legacy onboarding (CRIT-3, HIGH-5)
8. Delete or protect `inventory/EmailTestController.java` (HIGH-7)

### P2 — Fix in Current Sprint
9. Parameterize all SQLi vectors — bmc `SchemeApplicationQueryBuilder`, deonar `SaveStakeholderQueryBuilder`/`SecurityCheckQueryBuilder`, inventory `InventoryItemsQueryBuilder` (HIGH-2, HIGH-3, HIGH-4)
10. Fix XSS in deonar receipt HTML generators — apply existing `escapeHtml()` helper (HIGH-10)
11. Remove PII console.log in bmc `DigitalSignature.js` and `editReviewForm.js` (HIGH-12)
12. Remove PII/credential logging in employee-service and aadhar-service-v1 (HIGH-8, HIGH-9)

### P3 — Plan in Next Sprint
13. Upgrade `xlsx ^0.17.5` to ExcelJS in ebe and bmc (HIGH-11)
14. Add `emarket.readonly.mode=ENFORCE` after auditing view-only role traffic
15. Add URL allowlist in `RecordEditRepository` before any new call sites (MED-1)
16. Remove/gate all production `console.log` calls in inventory frontend (MED-8)
17. Sanitize `getOriginalFilename()` in inventory `MultipartInputStreamFileResource` (MED-10)

---

---

## EBINDER MODULE — Backend (ebinder-v1) + Frontend (ebe)

---

### EBE-CRIT-1 — SQL Injection in DeEnquiryQueryBuilder (4 Locations)
**File:** `ebinder-v1/src/main/java/digit/repository/querybuilder/DeEnquiryQueryBuilder.java`  
**Lines:** 325–327, 468–469, 553–554, 793–795  
**Severity:** CRITICAL  
**Attack class:** SQL Injection

`req.getEnqId()` from the client request body is concatenated directly into SQL using `.append()` and string literals across four separate query branches (`getAppealAndReviewEmpList`, `orderforsde`, `CASE_CLOSE`, `caseReview`):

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

An attacker sends `{"enqId": "' OR 1=1--"}` or a UNION-based payload to `/get/deEnquiry/history`, extracting all disciplinary records including PII, punishment details, employee mobile/email.

**Fix:** Replace all string concatenations with `?` parameters: `query.append(" d.de_enq_code LIKE ? "); preparedStmtList.add(req.getEnqId() + "%");`

---

### EBE-HIGH-1 — No Application-Level Authentication on Any Endpoint
**Files:** All controllers under `ebinder-v1/src/main/java/digit/web/controllers/`  
**Severity:** HIGH  
**Attack class:** Authentication Bypass / Broken Access Control

No Spring Security is configured. No `@PreAuthorize`, `@Secured`, or `SecurityFilterChain` exists anywhere. Every endpoint — including SAP approval workflows, migration imports, and legacy case archives — is reachable with no credentials when contacted directly (bypassing the UPYOG API gateway).

Role checks in `SapApprovalService` and `PeEnquiryController` read roles from `requestInfo.getUserInfo()` in the **client-supplied request body** — easily forged by any direct caller.

**Fix:** Configure Spring Security with a bearer-token filter validating the user token against the UPYOG auth service on every request.

---

### EBE-HIGH-2 — Full PE Enquiry Request Body (PII) Logged to stdout
**File:** `ebinder-v1/src/main/java/digit/service/PeEnquiryService.java:491-492`  
**Severity:** HIGH  
**Attack class:** Sensitive Data Exposure

```java
System.out.println("🟢 Final Payload going to Kafka:");
System.out.println(new Gson().toJson(request));
```

The entire PE enquiry request — employee mobile numbers, email addresses, designations, personnel action details — is serialised to stdout on every submission. Any user with access to Kubernetes pod logs or ELK can harvest employee PII.

**Fix:** Remove lines 491–492. Audit all ~37 `System.out.println` calls in `DeEnquiryController.java` and replace with `log.debug(...)` gated by log level.

---

### EBE-HIGH-3 — Migration Endpoints: Unvalidated RequestInfo via Form Field + No Role Gate
**Files:**
- `ebinder-v1/src/main/java/digit/web/controllers/MigrationController.java:75-88`
- `ebinder-v1/src/main/java/digit/web/controllers/ClosedCasesController.java`

**Severity:** HIGH  
**Attack class:** Authentication Bypass / Broken Access Control

Migration endpoints accept `requestInfo` as a plain JSON string in a multipart form field (`@RequestParam("requestInfo") String requestInfoJson`) — not gateway-verified. `ClosedCasesController` endpoints (`/migration/closed/_import`, `/_syncEmployees`, `/_enrich`) carry **zero authentication or role check**. `GET /migration/closed/_search` returns the full legacy archive of disciplinary cases with no auth.

An attacker calls `POST /migration/closed/_import` with a crafted XLSX to overwrite the case archive, or `GET /migration/closed/_search` to download all disciplinary records.

**Fix:** Require validated authenticated request (admin role) for all migration endpoints. Never accept `RequestInfo` from form fields — enrich from gateway token only.

---

### EBE-HIGH-4 — Zone-Based Access Control Relies on Client-Supplied UserInfo
**Files:**
- `ebinder-v1/src/main/java/digit/util/ZoneAccess.java`
- `ebinder-v1/src/main/java/digit/repository/querybuilder/DeEnquiryQueryBuilder.java:192,287`
- `ebinder-v1/src/main/java/digit/repository/querybuilder/PeEnquiryQueryBuilder.java:118-122`

**Severity:** HIGH  
**Attack class:** Broken Access Control / Tenant Isolation

Zone filtering appends `WHERE ede.zone = ?` based on zone extracted from `requestInfo.getUserInfo()`. Since `userInfo` is client-supplied (see EBE-HIGH-1), a caller can omit or spoof their zone to see disciplinary enquiries across all municipal zones.

**Fix:** Enforce gateway authentication so `userInfo` cannot be forged.

---

### EBE-HIGH-5 — xlsx ^0.17.5: Prototype Pollution CVE-2023-30533 (User File Upload)
**File:** `packages/modules/ebe/package.json`  
**Used at:** `pages/employee/analytics/AnalyticsPage.js:2853` — `XLSX.read(buf, { type: "array" })` on user-uploaded file  
**Severity:** HIGH  
**Attack class:** Supply Chain / Prototype Pollution

A logged-in user uploads a crafted `.xlsx` file to the analytics bulk-filter feature. The malicious file triggers prototype pollution in the xlsx parser (CVE-2023-30533, CVSS 7.8), potentially corrupting `Object.prototype` and bypassing security checks in the same SPA.

**Fix:** Upgrade to `xlsx >= 0.19.3` or migrate to ExcelJS.

---

### EBE-MED-1 — Mobile Numbers Logged at INFO Level in NotificationService
**File:** `ebinder-v1/src/main/java/digit/service/NotificationService.java:61,102,118`  
**Severity:** MEDIUM  
**Attack class:** PII Leakage via Logs

```java
log.info("SMS sent to {} (template {}): {}", mobileNumber, templateId, message);
log.info("Template SMS sent to {}: {}", details.getMobileNumber(), message);
log.info("Static SMS sent to {}: {}", details.getMobileNumber(), message);
```

Employee mobile numbers and full SMS text (potentially including identity details) logged at INFO — always-on in production. Shipped to centralized logging.

**Fix:** Remove mobile numbers from log statements or drop to DEBUG level.

---

### EBE-MED-2 — Kafka Topic Typo: "save-pe-enquiryyyyy" Causes Silent Data Loss
**File:** `ebinder-v1/src/main/java/digit/service/PeEnquiryService.java:83`  
**Severity:** MEDIUM  
**Attack class:** Data Integrity / Silent Data Loss

```java
producer.push("save-pe-enquiryyyyy", request);
```

This misspelled topic has no persister mapping. Data pushed here is silently dropped; no error is surfaced to the caller. The correct topic appears at line 101.

**Fix:** Change to `save-pe-enquiry` or remove line 83 if dead code.

---

### EBE-MED-3 — @CrossOrigin("*") on Migration Controllers
**Files:**
- `ebinder-v1/src/main/java/digit/web/controllers/MigrationController.java:44`
- `ebinder-v1/src/main/java/digit/web/controllers/ClosedCasesController.java:45`

**Severity:** LOW (escalates to MEDIUM combined with missing auth)  
**Attack class:** CORS Misconfiguration

Combined with the missing authentication on these endpoints (EBE-HIGH-3), any web page loaded in a victim's browser can trigger these write operations cross-origin.

**Fix:** Remove `@CrossOrigin("*")`. Restrict to known frontend origins if cross-origin access is needed.

---

### EBE-MED-4 — Missing @Valid on Core Write Endpoints
**Files:**
- `ebinder-v1/src/main/java/digit/web/controllers/DeEnquiryController.java:64,76,89`
- `ebinder-v1/src/main/java/digit/web/controllers/SdeController.java:22`

**Severity:** MEDIUM  
**Attack class:** Input Validation Bypass

`/deEnquiry/_save` and `/deEnquiry/_process` lack `@Valid` on `@RequestBody`. The `_process` endpoint accepts a raw `Map<String, Object>` — bypassing Jackson deserialization constraints entirely.

---

### EBE-MED-5 — Dev Database URL + Default Credentials in application.properties
**File:** `ebinder-v1/src/main/resources/application.properties:8,13`  
**Severity:** MEDIUM  
**Attack class:** Credential Exposure

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/sundeep
spring.datasource.username=${DB_USERNAME:odoo}
```

Developer database name (`sundeep`) and default fallback username `odoo` committed in source. If `DB_USERNAME` env var is not set at deployment, service connects as `odoo`.

**Fix:** Remove developer DB URL. Use `${DB_USERNAME}` with no fallback so startup fails fast if the env var is absent.

---

### EBE-LOW-1 — ebe Frontend: window.open Without noopener + API-Sourced URL
**File:** `packages/modules/ebe/src/components/modal/form-definitions/table-columns.js:69-88`  
**Severity:** LOW  
**Attack class:** Tab-napping / Open Redirect

`window.open("", "_blank")` without `noopener` — the opened tab retains `window.opener` reference back to the main app. URL (`firstUrl`) is from filestore API response, not validated against an origin allowlist. If a compromised backend serves a malicious URL, the opened page could redirect the parent.

**Fix:** Validate `firstUrl` against trusted origins. Use `window.open(firstUrl, "_blank", "noopener,noreferrer")` directly.

---

## COVERAGE NOTES

This report is based on static source analysis only. The following areas were **not** covered and represent gaps for a future audit pass:
- **Dynamic/runtime testing** — none. All injection findings are from code-path analysis only. Actual exploitability depends on the API gateway routing and whether services are directly reachable on their internal ports.
- **Third-party integrations** — SAP, payment gateway, MCGM external APIs not analyzed.
- **Infrastructure** — Kubernetes manifests, Helm charts, Nginx/Zuul gateway configuration, TLS settings not in scope.
- **Dependency vulnerability scanning** — Only xlsx CVE-2023-30533 and EOL packages noted. A full `npm audit` / OWASP Dependency-Check pass is recommended.

---

*Generated: 2026-12-18 | Run: BMC/run-2 | Ref: 3d06064cd*
