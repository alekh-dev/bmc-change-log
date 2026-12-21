# Security Audit — aadhar-service-v1
**Date:** 2026-12-18 | **Source ref:** 3d06064cd | **Module:** `aadhar-service-v1/`

---

## CRITICAL

### CRIT-1 — Hardcoded AES-256 Key for Aadhaar Decryption
**File:** `src/main/java/digit/service/VaultService.java:35`  
**Attack class:** Hardcoded Secret

```java
private static final String KEY = "MySuperSecretEncryptionKe123456!";
```

This key decrypts every Aadhaar number stored in the vault. Any developer with repo access can decrypt all Aadhaar data in the system.

**Fix:** Externalize to env var `AES_ENCRYPTION_KEY`. Rotate the key and re-encrypt vault data. Remove from git history with `git filter-repo`.

---

### CRIT-2 — All Aadhaar Vault Endpoints Completely Unauthenticated
**Files:** All controllers under `src/main/java/digit/web/controllers/`  
**Attack class:** Broken Authentication

No Spring Security, no `@PreAuthorize`, no `RequestInfo` token check on any vault endpoint (`/vault/v1/_create`, `/vault/v1/_search`, `/vault/v1/_update`). Any caller reaching port 8080 directly can read/write Aadhaar vault records.

**Fix:** Add `RequestInfo.authToken` validation and role check on all vault endpoints. Cannot rely solely on API gateway.

---

## HIGH

### HIGH-1 — Full Vault Request JSON (Aadhaar PII) Logged at INFO
**File:** `src/main/java/digit/service/VaultService.java:141`  
**Attack class:** PII Leakage via Logs

Full vault request objects (Aadhaar-linked PII) logged at INFO level and shipped to centralized logging.

**Fix:** Remove INFO-level logging of vault request objects. Log only non-sensitive metadata (tenant, operation type, timestamp).

---

## Priority Actions
1. **P0:** Rotate `MySuperSecretEncryptionKe123456!` and re-encrypt vault data
2. **P1:** Add authentication on all vault endpoints
3. **P2:** Remove PII logging at INFO
