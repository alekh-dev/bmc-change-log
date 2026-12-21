# MBG — MDMS & Workflow

All MDMS edits are in `bmc-mdms-data/data/mh/...`. New endpoints need an action + role-action entry or they
return 401/403; a module needs a citymodule entry or it does not mount.

## Roles — `ACCESSCONTROL-ROLES/roles.json`

| Code | Name |
|------|------|
| `MBG_DATA_ENTRY` | MBG Data Entry Operator |
| `MBG_VERIFIER` | MBG Application Verifier |
| `MBG_APPROVER` | MBG Application Approver |
| `MBG_VIEWER` | MBG Viewer (read-only) |
| `CITIZEN` | Standard DIGIT citizen (gets MBG create/search access) |
| `MBG_CITIZEN` | MBG-specific citizen applicant role |

## Actions — `ACCESSCONTROL-ACTIONS-TEST/actions-test.json`

| id | url | serviceCode |
|----|-----|-------------|
| 10278 | `/bmc-service-v1/mbg/shg/_create` | bmc |
| 10279 | `/bmc-service-v1/mbg/shg/_update` | bmc |
| 10280 | `/bmc-service-v1/mbg/shg/_search` | bmc |
| 10281 | `/bmc-service-v1/mbg/alf/_create` | bmc |
| 10282 | `/bmc-service-v1/mbg/alf/_update` | bmc |
| 10283 | `/bmc-service-v1/mbg/alf/_search` | bmc |

> If these ids clash on your environment, re-number from the current max id and update the role-actions to match.

## Role-actions — `ACCESSCONTROL-ROLEACTIONS/roleactions.json`

| Role | Actions |
|------|---------|
| `MBG_DATA_ENTRY` | all 6 (create/update/search × SHG/ALF) |
| `MBG_VERIFIER` | update + search (SHG & ALF) |
| `MBG_APPROVER` | update + search (SHG & ALF) |
| `MBG_VIEWER` | search only (SHG & ALF) |
| `SUPERUSER` | all 6 |
| `CITIZEN` | create + search (SHG & ALF — IDs 10278, 10280, 10281, 10283) |
| `MBG_CITIZEN` | create + search (SHG & ALF — same 4 IDs) |

## citymodule — `tenant/citymodule.json`

```json
{ "module": "MBG", "code": "MBG", "bannerImage": null, "active": true, "order": 9,
  "tenants": [{ "code": "mh.mumbai", "name": "Mumbai" }] }
```

This is what makes the module mount. The frontend reads citymodule from the **backend MDMS** the app proxies to
(e.g. upyog.tattvagavi.org) — a local file edit only takes effect once that MDMS is reloaded.

## Workflow — `bmc-service-v1/migration/workflow/MBG-BusinessService.json`

Two business services (`MBG-SHG`, `MBG-ALF`) for egov-workflow-v2, served by `bmc-service-v1`.

| State | Action | → next | Roles |
|-------|--------|--------|-------|
| DRAFT (start) | SUBMIT | PENDING_VERIFICATION | MBG_DATA_ENTRY, SUPERUSER |
| PENDING_VERIFICATION | VERIFY | PENDING_APPROVAL | MBG_VERIFIER, SUPERUSER |
| PENDING_VERIFICATION | RETURN | DRAFT | MBG_VERIFIER, SUPERUSER |
| PENDING_APPROVAL | APPROVE | APPROVED (terminal) | MBG_APPROVER, SUPERUSER |
| PENDING_APPROVAL | REJECT | REJECTED (terminal) | MBG_APPROVER, SUPERUSER |
| PENDING_APPROVAL | RETURN | DRAFT | MBG_APPROVER, SUPERUSER |

Apply by POSTing the `BusinessServices` to `/egov-workflow-v2/egov-wf/businessservice/_create` with a valid
RequestInfo (same way EBE's `PE-Service` snapshot is applied).
