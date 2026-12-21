# Security Audit Report — BMC / EBinder (ebinder-v1)

**Run ID:** bmc-ebe-audit-run-1  
**Source ref:** b493ac7c22aeb3be17b1184324f76f6d19ad1afc (branch: alekhdev)  
**Audit date:** 2026-12-03  
**Profile:** standard  
**Coverage units:** 13 (5 candidate, 8 covered)

---

## Executive Summary

A security review of the `ebinder-v1` Spring Boot service (eBinder/E-Binder disciplinary enquiry module) covering 13 attack surfaces across access control, injection, resource exhaustion, secrets handling, and business logic.

**3 confirmed findings** were identified and fixed in source:

| # | Severity | Finding | Fixed |
|---|----------|---------|-------|
| 1 | High | ZIP decompression bomb in `MigrationFileParser.readZip()` | Yes |
| 2 | Medium | Hardcoded DB credentials in `application.properties` | Yes |
| 3 | Low | Dead Kafka topic `save-pe-enquiryyyyy` (typo) in `PeEnquiryService` | Yes |

**2 needs-validation findings** require deployment-environment checks:

| # | Finding | Status |
|---|---------|--------|
| A | Migration/analytics endpoints may lack MDMS gateway registration | Needs MDMS config verification |
| B | SAP approval roles read from RequestInfo without server-side token re-validation | Needs deployment trust-model confirmation |

**6 candidates rejected** after source-level analysis confirmed adequate mitigations.

---

## Confirmed Findings (Fixed)

### FINDING-1: ZIP Decompression Bomb (HIGH)

**File:** `ebinder-v1/src/main/java/digit/migration/parser/MigrationFileParser.java:172`  
**Fingerprint:** `MigrationFileParser.readZip:zis.readAllBytes-no-size-bound`

`readZip()` called `zis.readAllBytes()` on each ZIP entry with no size limit. The multipart upload cap is 50 MB (compressed), but a specially crafted ZIP can expand to gigabytes of decompressed content, exhausting JVM heap.

**Fix applied:** Added `readBounded()` helper with a 200 MB total decompressed budget across all entries, and a 50-entry count cap. Exceeding either limit throws `CustomException` with a clear error code.

---

### FINDING-2: Hardcoded Database Credentials (MEDIUM)

**File:** `ebinder-v1/src/main/resources/application.properties:9-16`  
**Fingerprint:** `application.properties:spring.datasource.password-odoo-hardcoded-default`

`spring.datasource.password=odoo` and `spring.flyway.password=odoo` were hardcoded with no environment-variable reference. If the properties file is ever exposed (e.g., via an actuator endpoint, container image inspection, or SCM leak), the DB password is revealed.

**Fix applied:** Changed to `${DB_PASSWORD:}` (and `${DB_USERNAME:odoo}`) so production deployments set `DB_PASSWORD` in the environment. Local dev falls back to empty password, prompting operators to set it.

---

### FINDING-3: Dead Kafka Topic Typo (LOW)

**File:** `ebinder-v1/src/main/java/digit/service/PeEnquiryService.java:83` (before fix)  
**Fingerprint:** `PeEnquiryService.save:dead-kafka-topic-save-pe-enquiryyyyy`

`producer.push("save-pe-enquiryyyyy", request)` (extra `y` characters) was called when `empData` was null or empty. This topic has no persister mapping, so the message is delivered nowhere. The write itself is not lost (line 101 always fires the correct `save-pe-enquiry` topic), but the dead branch emits undeliverable Kafka messages silently.

**Fix applied:** Removed the dead branch entirely.

---

## Needs-Validation Findings

### NV-A: Migration/Analytics Endpoints — MDMS Gateway Registration

**Fingerprint:** `MigrationController.requestInfo-optional:no-service-level-auth`  
**Coverage unit:** MIGR-AUTH

`MigrationController` migration endpoints and `CommonApiController` analytics endpoints accept `requestInfo` as optional or absent and perform no server-side role check. Access security relies entirely on the MDMS ACCESSCONTROL gateway.

The in-repo copy of `bmc-mdms-data/data/mh/ACCESSCONTROL-ROLEACTIONS/roleactions.json` contains **zero EBinder entries**, and `actions-test.json` registers only 6 EBinder actions (SAP endpoints only). Migration and analytics endpoints are absent.

**Risk if unregistered:** Any authenticated DIGIT user (or unauthenticated caller on internal networks) could invoke bulk data import or read all analytics data.

**Validation needed:** Compare the in-repo MDMS files against the deployed MDMS config on the target environment to confirm whether these endpoints are registered and gated.

---

### NV-B: SAP Approval — RequestInfo Role Trust Model

**Fingerprint:** `SapApprovalService.roleCodes:requestinfo-roles-spoofable-direct-service`  
**Coverage unit:** SAP-AUTH

`SapApprovalService.roleCodes()` reads roles from `requestInfo.getUserInfo().getRoles()` without JWT re-verification at the service layer. The dual-control maker-checker logic (verify/authorise by different users, same-person check) is correctly implemented, but the roles themselves are trust-delegated to the DIGIT API gateway.

**Risk if improperly deployed:** If the service is reachable without going through the DIGIT tracer/gateway, an attacker who can craft a RequestInfo with arbitrary roles can bypass the maker-checker guard.

**Validation needed:** Confirm the service is network-isolated so it is reachable only via the DIGIT gateway, or add an internal token validation step.

---

## Rejected Candidates

| Fingerprint stub | Reason |
|-----------------|--------|
| fileStoreId path traversal | fileStoreId passed to URL resolver, never opened as local path |
| Analytics SQL injection | All values parameterised via JDBC PreparedStatement |
| FormUpdateService SQL injection | Table/column names are hardcoded caller-side literals |
| CORS wildcard CSRF | Spring MVC blocks credentials+wildcard combination |
| progressId enumeration | 122-bit UUID entropy; internal admin tool |
| PE query builder injection | All filter values in preparedStmtList with ? placeholders |

---

## Scope Notes

- **Not in scope (source-invisible):** MDMS deployed config, Kafka persister topic mapping, egov-workflow-v2 state machine, network isolation of internal services.
- **Not in scope (intentional design):** Zone isolation roles (`ALL_ZONE_ROLES`) expand access for senior officers by design.
- **Flyway disabled in-app:** `spring.flyway.enabled=false`; migrations applied by separate Docker image. DB migration SQL reviewed only where referenced by persister queries.
