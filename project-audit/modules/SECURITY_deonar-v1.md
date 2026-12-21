# Security Audit — deonar-v1
**Date:** 2026-12-18 | **Source ref:** 3d06064cd | **Module:** `deonar-v1/`

---

## HIGH

### HIGH-1 — SQL Injection in SaveStakeholderQueryBuilder (5 Fields)
**File:** `src/main/java/digit/repository/querybuilder/SaveStakeholderQueryBuilder.java:396-474`  
**Attack class:** SQL Injection

`getAnimalDetailsQuery` uses `.formatted(arrivalId, ...)` and direct string interpolation for `permissionNumber`, `registrationNumber`, `licenceNumber`, `flowDairyNumber`, and `arrivalId`. All come from user request bodies.

```java
// Example — line 451
"WHERE arrivalid = '%s'".formatted(arrivalId)
```

**Fix:** Replace all `.formatted(userField)` SQL construction with `?` placeholders and JDBC parameters.

---

### HIGH-2 — SQL Injection in SecurityCheckQueryBuilder
**File:** `src/main/java/digit/repository/querybuilder/SecurityCheckQueryBuilder.java:2392-2394`  
**Attack class:** SQL Injection

```java
.append("' where edaa.arrivalid = '").append(arrivalId)
```
`arrivalId` string directly embedded in SQL.

**Fix:** Use `?` parameter.

---

### HIGH-3 — No In-Process Authentication on Any Endpoint
**Files:** All controllers under `src/main/java/digit/web/controllers/`  
**Attack class:** Authentication Bypass

No `@PreAuthorize`, `@Secured`, or Spring Security filters. Security entirely delegated to API gateway. Direct access to service port bypasses all authorization. `TracerFilter` and `TraceContextFilter` are tracing-only, not authentication.

---

### HIGH-4 — Stored XSS in Receipt HTML Generators (Frontend)
**Files:**
- `deonar/src/pages/employee/securityCheck/parking.js:197-245`
- `deonar/src/pages/employee/securityCheck/washingFeePage.js:45-371`
- `deonar/src/pages/employee/securityCheck/parkingPass.js:327`

**Attack class:** Stored XSS

```js
// Template literal with unescaped API data injected via innerHTML
`<p><strong>Vehicle Number:</strong> ${data?.vehicleNumber || "N/A"}</p>`
// then: element.innerHTML = generateReceiptHTML(receiptData)
```

The `escapeHtml()` helper exists in `MyCollectionsCard.js:140` but was not used here.

**Fix:** Apply the existing `escapeHtml()` helper to all template literal variables in these three files before innerHTML injection.

---

## MEDIUM

### MED-1 — SQLi in CollectionQueryBuilder (Internal Methods)
**File:** `src/main/java/digit/repository/querybuilder/CollectionQueryBuilder.java:618-619`

`arrivalid`, `animaltypeid`, `token` appended via string concatenation. Currently called with internal values but no structural guard prevents future misuse.

---

### MED-2 — SQLi in DeadAnimalFilter
**File:** `src/main/java/digit/repository/querybuilder/DeadAnimalFilter.java:25-42`

`arrivalId`, `animalType`, `token` concatenated into SQL predicates without quoting or parameterization.

---

### MED-3 — dangerouslySetInnerHTML on Server-Sourced Barcode SVG (Frontend)
**File:** `deonar/src/pages/employee/commonFormFields/partBarcodes.js:353`

```jsx
dangerouslySetInnerHTML={{ __html: code128Svg(barcode.code).replace(...) }}
```
`barcode.code` from API response. If server returns a code with embedded SVG event handlers, it executes.

**Fix:** Verify server-side barcode validation restricts to Code 128 characters. Consider DOMPurify sanitization.

---

### MED-4 — window.open with Unvalidated MDMS URL, No noopener (Frontend)
**File:** `deonar/src/components/DeonarCard.js:80`

```js
window.open(l.externalUrl, "_blank")  // no noopener,noreferrer
```
`externalUrl` from MDMS config. If MDMS is compromised, `javascript:` URI could be inserted.

**Fix:** Validate URL scheme is `https://` before `window.open`. Add `"noopener,noreferrer"`.

---

### MED-5 — RequestInfo.userInfo Trusted from Request Body
Multiple service files trust `userInfo.getUserName()`, `uuid()`, `tenantId()` from client payload without in-service token verification. Relies entirely on API gateway enforcement.

---

### MED-6 — DB Credentials in application.properties
**File:** `src/main/resources/application.properties:8-16`

`spring.datasource.password=odoo`, `spring.flyway.password=odoo` committed in source (dev values).

---

## Priority Actions
1. **P1:** Fix XSS in deonar receipt HTML generators (parking.js, parkingPass.js, washingFeePage.js)
2. **P1:** Parameterize SQL in SaveStakeholderQueryBuilder and SecurityCheckQueryBuilder
3. **P2:** Remove dev DB credentials from committed properties file
4. **P2:** Add URL validation in DeonarCard.js window.open
