# Mahila Bachat Gat (MBG) — Application Workflow

**Status:** Implemented (2026-11-20), pending deployment. Mirrors the Divyang scheme's 3-step
employee review chain (Verify → Cross Verify → Approve). Applies to **both** MBG forms:
Self Help Group (SHG) and Area Level Federation (ALF). Built in isolation — **no change to the
Divyang scheme flow or any other scheme.**

---

## 1. The flow

A citizen submits the SHG/ALF form. The application then moves through three employee steps,
each performed by a different role. A reject at any step ends the application.

```mermaid
stateDiagram-v2
    [*] --> PENDINGFORVERIFICATION : Citizen SUBMIT

    PENDINGFORVERIFICATION --> PENDINGFORCROSSVERIFICATION : FIRST_VERIFY<br/>(MBG_VERIFIER)
    PENDINGFORVERIFICATION --> REJECTED : FIRST_REJECT<br/>(MBG_VERIFIER)

    PENDINGFORCROSSVERIFICATION --> PENDINGFORAPPROVAL : SECOND_VERIFY<br/>(MBG_CROSS_VERIFIER)
    PENDINGFORCROSSVERIFICATION --> REJECTED : SECOND_REJECT<br/>(MBG_CROSS_VERIFIER)

    PENDINGFORAPPROVAL --> APPROVED : APPROVE<br/>(MBG_APPROVER)
    PENDINGFORAPPROVAL --> REJECTED : REJECT<br/>(MBG_APPROVER)

    APPROVED --> [*]
    REJECTED --> [*]
```

### States, actions and roles

| Current status | Employee queue | Action | Role | Next status |
|---|---|---|---|---|
| *(start)* | — (citizen form) | `SUBMIT` | CITIZEN | `PENDINGFORVERIFICATION` |
| `PENDINGFORVERIFICATION` | **Verify Applications** | `FIRST_VERIFY` | `MBG_VERIFIER` | `PENDINGFORCROSSVERIFICATION` |
| `PENDINGFORVERIFICATION` | Verify Applications | `FIRST_REJECT` | `MBG_VERIFIER` | `REJECTED` |
| `PENDINGFORCROSSVERIFICATION` | **Cross Verification** | `SECOND_VERIFY` | `MBG_CROSS_VERIFIER` | `PENDINGFORAPPROVAL` |
| `PENDINGFORCROSSVERIFICATION` | Cross Verification | `SECOND_REJECT` | `MBG_CROSS_VERIFIER` | `REJECTED` |
| `PENDINGFORAPPROVAL` | **Approve Applications** | `APPROVE` | `MBG_APPROVER` | `APPROVED` |
| `PENDINGFORAPPROVAL` | Approve Applications | `REJECT` | `MBG_APPROVER` | `REJECTED` |

`APPROVED` and `REJECTED` are terminal (`SUPERUSER` may act at every step).

---

## 2. Request flow (what happens on each click)

```mermaid
sequenceDiagram
    participant C as Citizen (browser)
    participant E as Employee (browser)
    participant S as bmc-service-v1
    participant WF as egov-workflow-v2
    participant K as Kafka → egov-persister
    participant DB as Postgres

    C->>S: POST /mbg/{shg|alf}/_create  (workflow.action = SUBMIT)
    S->>S: enrich: status = PENDINGFORVERIFICATION, idgen app number
    S->>K: push save-mbg-{shg|alf}
    S->>WF: open process instance (SUBMIT)   %% skipped in LOCAL mode
    K->>DB: INSERT application (+ members / shgs / committee)

    E->>S: POST /mbg/{shg|alf}/_search  (status = <queue status>)
    S->>DB: SELECT by status
    S-->>E: list for the queue

    E->>S: POST /mbg/{shg|alf}/_transit  (action, comment, applicationNumbers[])
    S->>WF: process _transition (validates action vs state + role)
    WF-->>S: new state
    S->>K: push update-mbg-{shg|alf}  (status change)   %% direct DB UPDATE in LOCAL mode
    K->>DB: UPDATE status
    S-->>E: 200 "workflow updated successfully"
```

**LOCAL dev mode** (`mbg.save.direct.enabled=true`): the egov-workflow-v2 and persister calls
are skipped; the service computes the next status from the action and writes straight to the DB.
In deployed envs the flag is `false`, egov-workflow-v2 is authoritative, and status changes flow
through Kafka → persister.

---

## 3. Backend (`bmc-service-v1`)

MBG uses the **generic, scheme-agnostic application API** — one controller serves every scheme; the request's `schemeCode` selects a handler. There is **no per-scheme controller**.

| Component | File | Notes |
|---|---|---|
| Generic controller | `web/controllers/SchemeApplicationV2Controller.java` → `POST /application/v2/{_create,_search,_transit}` | Resolves a `SchemeHandler` by `schemeCode`; same endpoints for all schemes. |
| Handler contract | `scheme/SchemeHandler.java` + `scheme/SchemeHandlerRegistry.java` | A new scheme = one `@Component` handler, auto-registered. |
| MBG handlers | `scheme/handler/MbgShgHandler.java` (`MBG-SHG`), `scheme/handler/MbgAlfHandler.java` (`MBG-ALF`) | Thin: deserialize the JSON payload, delegate to the MBG services below. |
| Business service | `migration/workflow/MBG-BusinessService.json` | `MBG-SHG` + `MBG-ALF`, 3-step graph above. POST to `/egov-wf/businessservice/_create` at deploy. |
| Workflow service | `service/MbgWorkflowService.java` | Opens the instance on create, handles transit. Reuses the shared `WorkflowService` engine. |
| Create/search logic | `service/MbgShgService.java`, `service/MbgAlfService.java` (+ repositories) | SUBMIT → `PENDINGFORVERIFICATION` + opens workflow; a draft stays `DRAFT`. |
| Status update (local) | `repository/MbgShgRepository.updateStatus`, `repository/MbgAlfRepository.updateStatus` | Direct UPDATE for dev. |
| Config | `config/BmcConfiguration.java` | `mbgUpdateShgTopic`, `mbgUpdateAlfTopic`, `mbgWorkflowModuleName`, `mbgShgBusinessService`, `mbgAlfBusinessService`. |

Generic endpoints (context path `/bmc-service-v1`), `schemeCode` = `MBG-SHG` or `MBG-ALF`:
- `POST /application/v2/_create` — body `{ schemeCode, Application: { …scheme payload… } }`
- `POST /application/v2/_search` — body `{ schemeCode, SearchCriteria: { tenantId, status, … } }`
- `POST /application/v2/_transit` — body `{ schemeCode, ApplicationStatus: { action, Comment, ApplicationNumbers[] } }`

---

## 4. Frontend (bmc module, employee side)

New folder `src/pages/employee/mbg/`:

| File | Purpose |
|---|---|
| `mbgEmployeeService.js` | `_search` (SHG + ALF merged) and `_transit` calls. |
| `mbgWorkflowConfig.js` | State graph, queue→status map, action→role map, role gating. |
| `MbgQueue.js` | Lists applications in one status; one component for all three queues. |
| `MbgApplicationDetail.js` | Read-only application view + the workflow action bar (Verify / Cross Verify / Approve / Reject with a remarks modal). |

Routes (added to `src/pages/employee/index.js`, each role-gated, else `AccessDeniedPage`):

| URL | Queue | Role |
|---|---|---|
| `/digit-ui/employee/bmc/mbg/verify` | Verify Applications | `MBG_VERIFIER` |
| `/digit-ui/employee/bmc/mbg/crossVerify` | Cross Verification | `MBG_CROSS_VERIFIER` |
| `/digit-ui/employee/bmc/mbg/approve` | Approve Applications | `MBG_APPROVER` |
| `/digit-ui/employee/bmc/mbg/application/:formType/:applicationNumber` | Application detail + actions | any MBG role |

> The action buttons are derived from the application's current status **and** the user's role, so
> the queues render with or without egov-workflow-v2 reachable; the real transition is always
> enforced server-side. (The Divyang pages read `nextActions` from workflow-v2 directly — functionally
> equivalent once deployed.)

---

## 5. MDMS (`bmc-mdms-data/data/mh`)

- **Roles** (`ACCESSCONTROL-ROLES/roles.json`): `MBG_VERIFIER`, **`MBG_CROSS_VERIFIER`** (new),
  `MBG_APPROVER` (already present: `MBG_DATA_ENTRY`, `MBG_VIEWER`).
- **Actions** (`ACCESSCONTROL-ACTIONS-TEST/actions-test.json`): id `10285` `/mbg/shg/_transit`,
  id `10286` `/mbg/alf/_transit`.
- **Role-actions** (`ACCESSCONTROL-ROLEACTIONS/roleactions.json`): the three MBG roles + `SUPERUSER`
  bound to the transit + search actions.

---

## 6. Persister (`bmc-configs/egov-persister/bmc-welfare-persister.yml`)

Added update mappings `update-mbg-shg` and `update-mbg-alf` (UPDATE status + lastmodified by
applicationnumber). Save mappings `save-mbg-shg` / `save-mbg-alf` already existed.

---

## 7. Deployment checklist

1. Apply DB migrations (SHG + ALF tables) — already created for SHG; run the ALF DDL if not yet applied.
2. Register the workflow: `POST .../egov-workflow-v2/egov-wf/businessservice/_create` with the two
   services in `MBG-BusinessService.json`.
3. Deploy MDMS (`ACCESSCONTROL-ROLES`, `ACCESSCONTROL-ACTIONS-TEST`, `ACCESSCONTROL-ROLEACTIONS`) and
   reload the access-control cache.
4. Deploy the updated `bmc-welfare-persister.yml` and restart egov-persister.
5. Build + deploy `bmc-service-v1`.
6. **Set the local-only flags to `false`** in the deployed env:
   `mbg.save.direct.enabled=false` and `mbg.idgen.fallback.enabled=false`.
7. Assign the three MBG roles to the relevant employee users.

---

## 8. Local testing (Postman / localhost:8085)

Local flags are already `true`, so no workflow/persister/idgen infra is needed.

1. Create (as citizen, via the form or Postman) → application lands in `PENDINGFORVERIFICATION`.
2. `POST /bmc-service-v1/application/v2/_transit`
   ```json
   { "RequestInfo": { "...": "...", "userInfo": { "type": "EMPLOYEE", "roles": [{ "code": "MBG_VERIFIER" }] } },
     "schemeCode": "MBG-SHG",
     "ApplicationStatus": { "action": "FIRST_VERIFY", "Comment": { "label": "ok", "value": "ok" },
       "ApplicationNumbers": ["MBG-SHG-2026-..."] } }
   ```
   → status becomes `PENDINGFORCROSSVERIFICATION`.
3. Repeat with `SECOND_VERIFY` → `PENDINGFORAPPROVAL`, then `APPROVE` → `APPROVED`.
4. `_search` with the matching `status` to confirm each queue, or open the employee UI at the URLs above.
