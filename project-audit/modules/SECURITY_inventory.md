# Security Audit — inventory
**Date:** 2026-12-18 | **Source ref:** 3d06064cd | **Module:** `inventory/`

---

## CRITICAL

### CRIT-1 — Hardcoded AES-256 Key for Password Decryption
**File:** `src/main/java/digit/web/controllers/InventoryOAuthController.java:53`  
**Attack class:** Hardcoded Secret

```java
private static final String SECRET_KEY = "MySuperSecretEncryptionKe123456!";
```

Used in `decryptAES()` to decrypt passwords sent by the client. Anyone with repo read access can decrypt any password payload. Same key as `aadhar-service-v1`.

**Fix:** Externalize to env var. Remove from git history.

---

## HIGH

### HIGH-1 — Hardcoded DB Password in application.properties
**File:** `src/main/resources/application.properties:11`  
**Attack class:** Credential Exposure

```properties
spring.datasource.password=TattvaAdminUAT123
```

**Fix:** Use env var. **Rotate `TattvaAdminUAT123` immediately.**

---

### HIGH-2 — Unauthenticated Debug Email Endpoints in Production Code
**File:** `src/main/java/digit/web/controllers/EmailTestController.java`  
**Attack class:** Unprotected Debug Endpoint

Three endpoints — `/send-test-email`, `/send`, `/send-reminder` — have no authentication, no `RequestInfo`, no role check:
- Trigger arbitrary emails to arbitrary addresses
- Trigger bulk email reminders to all tenants
- Trigger inventory reminder emails for any `tenantId`

**Fix:** Delete `EmailTestController.java` from production code entirely. Debug endpoints must not ship to production.

---

### HIGH-3 — SQL Injection in InventoryItemsQueryBuilder
**File:** `src/main/java/digit/repository/queryBuilder/InventoryItemsQueryBuilder.java:611-614`  
**Attack class:** SQL Injection

```java
WHERE ec.name = '%s'
""".formatted(category);
```
`category` from user request directly interpolated into SQL.

**Fix:** Use `?` placeholder and pass `category` as JDBC parameter.

---

### HIGH-4 — No In-Process Authentication on Any Endpoint
**Files:** All controllers  
**Attack class:** Authentication Bypass

No `@PreAuthorize`, `@Secured`, or authentication filters. Security entirely delegated to API gateway.

---

## MEDIUM

### MED-1 — Hardcoded OAuth Basic Auth Header
**File:** `src/main/java/digit/web/controllers/InventoryOAuthController.java:195`

```java
headers.set("Authorization", "Basic ZWdvdi11c2VyLWNsaWVudDo=");
```
Decodes to `egov-user-client:` (empty client secret). Should be externalized even if the secret is blank.

---

### MED-2 — SQLi in IdgenRepository (Sequence Name)
**File:** `src/main/java/digit/repository/IdgenRepository.java:115`

```java
"SELECT nextval('" + sequence + "')"
```
Sequence name string-concatenated. If mapping ever accepts user-controlled input, exploitable.

---

### MED-3 — getOriginalFilename() Not Sanitized Before Forwarding
**File:** `src/main/java/digit/util/MultipartInputStreamFileResource.java:14`

Client-supplied filename forwarded to filestore service without sanitization. Potential path traversal at the downstream service.

**Fix:** Sanitize — strip path separators, restrict to safe characters before forwarding.

---

### MED-4 — Production console.log of Sensitive Payload Data (Frontend)
**Files:**
- `inventory/src/components/PurchaseForm.js:254`
- `inventory/src/components/modal/AssignModal.js:272,290,295,386`
- `inventory/src/components/modal/ApprovalModal.js:41`
- `inventory/src/utils.js:1374,1703`

Full purchase payloads, assignment payloads, approval API responses, and row data logged to browser console in production.

**Fix:** Remove all debug console.log calls.

---

### MED-5 — SQL Queries Printed to stdout in Production (System.out.println)
**Files:**
- `src/main/java/digit/repository/InventoryRepository.java:488,508,829,904`
- `src/main/java/digit/repository/InventoryItemRepository.java:199,621,722,727,1151,1167`

`System.out.println("Final Query :: " + query)` in production code — full SQL exposed in pod logs.

**Fix:** Replace with `log.debug(...)` gated by log level, or remove entirely.

---

## Priority Actions
1. **P0:** Rotate `MySuperSecretEncryptionKe123456!` and `TattvaAdminUAT123`
2. **P1:** Delete `EmailTestController.java`
3. **P1:** Parameterize SQL in `InventoryItemsQueryBuilder`
4. **P2:** Remove `System.out.println` SQL logging
5. **P2:** Sanitize `getOriginalFilename()` before forwarding
