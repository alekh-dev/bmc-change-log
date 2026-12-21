# Security Audit — Module Index
**Date:** 2026-12-18 | **Source ref:** 3d06064cd | **Full report:** `../SECURITY_AUDIT_REPORT_2026-12-18.md`

---

## Module Files

| Module | File | Highest Severity | Key Issues |
|--------|------|-----------------|------------|
| aadhar-service-v1 | [SECURITY_aadhar-service-v1.md](SECURITY_aadhar-service-v1.md) | CRITICAL | Hardcoded AES key, unauthenticated vault endpoints |
| bmc-service-v1 | [SECURITY_bmc-service-v1.md](SECURITY_bmc-service-v1.md) | HIGH | SQLi in dashboard filters, hardcoded DB password, PII console.log |
| employee-service | [SECURITY_employee-service.md](SECURITY_employee-service.md) | HIGH | Hardcoded SAP password, Authorization header in stdout |
| emarket-v1 | [SECURITY_emarket-v1.md](SECURITY_emarket-v1.md) | CRITICAL | Forged role bypass, UAT escalation config, unauthenticated bulk import |
| deonar-v1 | [SECURITY_deonar-v1.md](SECURITY_deonar-v1.md) | HIGH | SQLi in stakeholder/security-check builders, XSS in receipt HTML |
| inventory | [SECURITY_inventory.md](SECURITY_inventory.md) | CRITICAL | Hardcoded AES key, unauthenticated email endpoints, SQLi |
| ebinder-v1 | [SECURITY_ebinder-v1.md](SECURITY_ebinder-v1.md) | CRITICAL | SQLi in DeEnquiryQueryBuilder, no auth, PII stdout dump, xlsx CVE |

---

## Cross-Module P0 Actions (Do Immediately)

| # | Action | Modules |
|---|--------|---------|
| 1 | Rotate `TattvaAdminUAT123` DB password | bmc, emarket, inventory |
| 2 | Rotate `Chain$ys!1` HRMS/SAP password | bmc, emarket, employee-service |
| 3 | Rotate `MySuperSecretEncryptionKe123456!` AES key | aadhar-service-v1, inventory |
| 4 | Do NOT deploy emarket `application.properties` as-is | emarket |
| 5 | Parameterize SQL in DeEnquiryQueryBuilder | ebinder-v1 |
| 6 | Delete `EmailTestController.java` | inventory |
| 7 | Add auth on aadhar vault endpoints | aadhar-service-v1 |
