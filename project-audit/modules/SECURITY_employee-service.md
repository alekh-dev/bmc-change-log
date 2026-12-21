# Security Audit — employee-service
**Date:** 2026-12-18 | **Source ref:** 3d06064cd | **Module:** `employee-service/`

---

## HIGH

### HIGH-1 — SAP Password Hardcoded in application.properties
**File:** `src/main/resources/application.properties:53`  
**Attack class:** Credential Exposure

```properties
sap.auth.password=Chain$ys!1
```

No environment variable fallback — the actual password is committed in source. Any developer with repo access has the SAP integration password.

**Fix:** Change to `sap.auth.password=${SAP_AUTH_PASSWORD}` with no fallback. Rotate `Chain$ys!1`.

---

### HIGH-2 — `Authorization: Basic` Header Printed to stdout
**File:** `src/main/java/digit/service/EmployeeService.java:105,433`  
**Attack class:** Credential Leakage via Logs

The service prints the `Authorization: Basic` header value to stdout when making HRMS API calls. This exposes the Base64-encoded service-account credentials in Kubernetes pod logs and any centralized logging system.

**Fix:** Remove the log line. Never log `Authorization` headers.

---

## Priority Actions
1. **P0:** Rotate `Chain$ys!1` SAP password
2. **P1:** Remove `Authorization: Basic` stdout logging
3. **P1:** Externalize `sap.auth.password` to env var with no default
