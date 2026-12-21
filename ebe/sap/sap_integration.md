# SAP Integration — eBinder and SAP, item by item

**Project:** BMC – Enquiry Binder (EBE), backend `ebinder-v1`, frontend module `ebe`
**Module in the tracker:** "SAP Integration" (`Enquiry_Binder_Training_Tracker.xlsx - Training Suggestions.csv`)
**Last updated:** 2026-10-29
**Replaces:** `TS-007_SAP_Integration_Plan.md` (renamed and rewritten item by item)

## 0. Items at a glance

**2026-10-29: tested on live. A DE was sent to SAP successfully, without a SAP username or password. TS-007, TS-008, TS-009 and TS-052 are marked Passed in the tracker (both the Excel and the CSV).** The table below was updated after that test.

| Item | Requirement (tracker) | Status now | Done | Waiting for |
|---|---|---|---|---|
| **TS-007** | On initiating SDE/FFDE, push records to SAP | Passed (29-Oct-2026) | Done. A DE was sent to SAP (HTTP 201, record `HO-MH-DE-ENQ-2026-10-29-017640` is in the SAP list with all 8 fields). SAP switched its CSRF check off, so no SAP login is needed (section 1.11). | SAP's APIs for the five later steps (Chargesheet, 7.8, Punishment Order …); longer `PreqCode`, `SanctionNo`, `ChargeType` (section 1.7) |
| **TS-008** | SAP does not accept alphanumeric DE numbers; confirm whether SAP validation is removed | Passed (29-Oct-2026) | SAP accepted the DE number with letters and shows it unchanged. No code change was needed. | — |
| **TS-009** | SAP accepts at most 225 characters for Subject | Passed (29-Oct-2026) | Enquiry Subject limited to 225 characters (commit c211ece41). SAP's `ENQ_SUB` is a STRING with no length limit. | — |
| **TS-052** | Before data goes to SAP: verification by Level 2, authorisation by Level 1 and 1A | Passed (29-Oct-2026) | Live: Level 2 (EBE-10014) verified, Level 1/1A (EBE-10017) authorised, then the record went to SAP. Approval is on by default. | Reject / same-person / Level 3 checks (steps 5 to 8 of the test) were not shown |
| **TS-053** | Stage-wise reports with form details, zone-wise PE/DE reports, SAP report | Open (module "Reports", not started) | Nothing | — |

---

## 1. Common: the SAP service and how the integration works

### 1.1 The SAP service (facts seen so far)

| Fact | Value |
|---|---|
| Service URL (public, no VPN according to the SAP mail; the owner reports it opens with a VPN) | `https://r3appdev.sap.mcgm.gov.in/sap/opu/odata/sap/ZE_BINDER_SRV` |
| First URL (no longer used) | `https://vhmmqmedai01.sap.mcgm.gov.in:44300/sap/opu/odata/sap/ZE_BINDER_SRV` |
| Entity set / entity type | `ZDEPT_ENQU_ENT_TYPSet` / `ZDEPT_ENQU_ENT_TYP` (key `DeeqCode`) |
| Login | None is asked for the entity set pages now. eBinder sends no login when `SAP_USERNAME` is empty. |
| What it holds | The Department Enquiry created at Initiate SDE / FFDE (eight fields below) |
| SAP's own test record | `DeeqCode` = `Z1-MH-DE-ENQ-2026-12`, `PreqCode` = `54322`, `SanctionNo` = `89548223`, `SanctionDate` = `01.01.2027`, `ChargeType` = a Marathi name, `OrderType` = `FFD`, `EmpcaType` = `OTHE`, `EnqSub` = `TEXT` |
| Service page flag | The entity set is `sap:creatable="false"`, `updatable="false"`, `deletable="false"` |
| Reading one record by key | Fails: `Method 'ZDEPT_ENQU_ENT_T_GET_ENTITY' not implemented` (`/IWBEP/CM_MGW_RT/021`). Only the list works. |
| A 35 character key | Fails with `Malformed URI literal syntax`; the 20 character test key passes. So `DeeqCode` is shorter than our DE numbers. |
| SSL certificate | The server sends its certificate without the intermediate "Sectigo Public Server Authentication CA DV R36". Browsers fetch it themselves; Java does not. Checked: the chain verifies once that certificate is added. |

The eight fields and what eBinder sends:

| SAP field | Meaning | Sent from the DE record |
|---|---|---|
| `DeeqCode` | Departmental enquiry code | DE code, for example `DE-CELL-MH-DE-ENQ-2026-10-26-017614` |
| `PreqCode` | Preliminary enquiry code | PE code (empty when the DE is created without a PE) |
| `SanctionNo` | Sanction no. | Sanction number |
| `SanctionDate` | Sanction date | Text in the pattern `sap.integration.date-format` (`dd.MM.yyyy`) |
| `ChargeType` | Charge type | Charge type name (Marathi), read from `eg_ebinder_pe_case_type` |
| `OrderType` | Order type | `SDE` or `FFDE` |
| `EmpcaType` | Employee case type | `ACB case`, `Criminal case` or `Other` |
| `EnqSub` | Enquiry subject | Subject, in full |

Only these eight keys are sent (OData rejects unknown keys). All values go as text.

### 1.2 How it works in eBinder

1. The user initiates an SDE / FFDE on `DeptCreate` (the route `createDE/:type/:id` does the same). The browser calls `POST /ebinder-v1/deEnquiry/_save`.
2. `DeEnquiryService.createDe` saves the DE as before (Kafka, then the persister). Right after that it calls `sapDeInitiate`, which never throws.
3. One row is written to the table **`eg_ebinder_sap_event`** (our database): event id, type, action, DE number, payload, status, attempts, SAP http status, response, error, timestamps. This row is written directly by eBinder (JDBC), so it appears even when the persister is down.
4. A scheduled job (`SapIntegrationService.dispatchDue`, every 30 seconds) takes the due rows, fetches the CSRF token, posts the record, and marks it. A failure is retried after 1, 2, 4 ... minutes (up to an hour); after 5 attempts the row is `DEAD`.
5. A problem with SAP never stops the DE from being created. The browser does not see the SAP call: it is a call from the eBinder server.

| Status | Meaning |
|---|---|
| `SKIPPED` | Recorded only. The switch was off, or the event type is not in `send-event-types`. |
| `AWAITING_VERIFICATION` | (TS-052, only with `approval-required=true`) waits for a Level 2 officer |
| `AWAITING_AUTHORISATION` | (TS-052) verified; waits for a Level 1 or Level 1A officer |
| `REJECTED` | (TS-052) rejected at either step; never sent |
| `PENDING` | To be sent (the job takes it within 30 seconds) |
| `SENT` | SAP accepted it (`http_status` 201) |
| `FAILED` | SAP refused it or could not be reached; it is tried again. The reason is in `last_error` / `response`. |
| `DEAD` | Given up after 5 attempts. To send again: `update eg_ebinder_sap_event set status='PENDING', attempts=0 where id=<id>;` |

### 1.3 Settings (`ebinder-v1/src/main/resources/application.properties`)

| Property | Default | Environment variable |
|---|---|---|
| `sap.integration.enabled` | `true` | `SAP_INTEGRATION_ENABLED` |
| `sap.integration.base-url` | the public URL above | `SAP_BASE_URL` |
| `sap.integration.entity-set` | `ZDEPT_ENQU_ENT_TYPSet` | `SAP_ENTITY_SET` |
| `sap.integration.username` / `password` | empty | `SAP_USERNAME` / `SAP_PASSWORD` |
| `sap.integration.auth-type` | empty = automatic (OAuth if a client id is set, else Basic if a username is set, else none) | `SAP_AUTH_TYPE` (`basic`, `oauth2`, `none`) |
| `sap.integration.oauth.token-url` | empty = `/sap/bc/sec/oauth2/token` on the host of the base URL | `SAP_OAUTH_TOKEN_URL` |
| `sap.integration.oauth.client-id` / `client-secret` / `scope` | empty | `SAP_OAUTH_CLIENT_ID` / `SAP_OAUTH_CLIENT_SECRET` / `SAP_OAUTH_SCOPE` |
| `sap.integration.sap-client` | empty (server default, 200 on r3appdev) | `SAP_CLIENT` |
| `sap.integration.csrf-enabled` | `false` (SAP switched the CSRF check off, 1.11) | `SAP_CSRF_ENABLED` |
| `sap.integration.send-event-types` | `DE_INITIATE` | (property only) |
| `sap.integration.record-event-types` | all six types (stored; the ones not sent stay `SKIPPED`) | `SAP_RECORD_EVENT_TYPES` |
| `sap.integration.approval-required` | `true` (since commit `9d0ee7488`) | `SAP_APPROVAL_REQUIRED` |
| `sap.integration.date-format` | `dd.MM.yyyy` | (property only) |
| timeouts, `max-attempts` (5), `retry-base-seconds` (60), `dispatch-interval-ms` (30000), `batch-size` (20) | | (property only) |

No password belongs in this file. A developer's own values can go in `application-local.properties` (it is ignored by git). On the server they go in the ebinder-v1 Deployment `env`; that file is not in the BMC, bmc-configs or bmc-mdms-data repositories (it belongs to DevOps).

### 1.4 How to check

Our database:
```sql
select id, event_type, de_enq_no, status, attempts, http_status,
       left(response,150) as response, left(last_error,150) as error, payload
from eg_ebinder_sap_event order by id desc limit 5;
```
SAP's side (browser, read only): open the list `…/ZE_BINDER_SRV/ZDEPT_ENQU_ENT_TYPSet` and look for the `DeeqCode`. Opening one record by key does not work (see 1.1).

### 1.5 What an error means

| `last_error` / `response` | Meaning | Who fixes |
|---|---|---|
| `unable to find valid certification path` | The server sends an incomplete certificate chain | Fixed in our code (section 1.7). If it appears again, check that the file `sap/sectigo-public-server-ca-dv-r36.pem` is in the build. |
| HTTP 403 `CSRF token validation failed` (error says "SAP gave no CSRF token") | No SAP login: SAP gives a CSRF token only to a logged-on user (section 1.8) | DevOps: set `SAP_USERNAME` / `SAP_PASSWORD` (user from SAP) |
| HTTP 405 / "not implemented" | Create (POST) is not enabled | SAP: implement and enable `ZDEPT_ENQU_ENT_T_CREATE_ENTITY` |
| HTTP 400 with a field name | A field is too long or has another type | SAP / us, from `$metadata` |
| `SKIPPED` | Switch off, or the event type is not sent | Settings |

### 1.6 Files

| File | Purpose |
|---|---|
| `db/migration/main/V20261021140000__eBinder_sap_event_ddl.sql` | Creates `eg_ebinder_sap_event` |
| `digit/sap/SapEventType.java` | Event types (`DE_INITIATE` and the five later steps) |
| `digit/sap/SapIntegrationProperties.java` | The settings |
| `digit/sap/SapPayloadFactory.java` | Builds the records |
| `digit/sap/SapEventRepository.java` | Table access, claims due rows |
| `digit/sap/SapClient.java` | Posts to SAP: server-side login (Basic or OAuth Bearer), CSRF token and cookie, body in `{"d": ...}`, one retry after a renewed token |
| `digit/sap/SapOAuthToken.java` | OAuth 2.0 client-credentials token: kept, renewed 60 s before expiry or after a 401 |
| `digit/sap/SapIntegrationService.java` | Stores the records, sends and retries |
| `digit/service/DeEnquiryService.java` | Hook at DE creation |
| `digit/service/ChargeSheetService.java` | Hooks of the five later steps |
| `digit/sap/SapApproval*.java`, `SapEventView.java` | TS-052: approval service, endpoints and models (section 5) |
| `db/migration/main/V20261027100000__eBinder_sap_event_approval_ddl.sql` | TS-052: approval columns, wider `status` |
| `src/test/java/digit/sap/*`, `DeEnquirySapHookTest.java` | Tests (223 backend tests pass) |

### 1.7 SAP's reply of 2026-10-27 and what it changes

SAP answered the mail of 2026-10-26 (points 1 to 3):

1. **Create (POST)** on `ZDEPT_ENQU_ENT_TYPSet`: SAP asks for a call to discuss the exact problem with enabling the create method. **To do:** fix a time for the call.
2. **Field lengths** (SAP names; the OData names are the camel case ones of section 1.1):

| SAP field | Type | SAP length | Our longest value | Fits? |
|---|---|---|---|---|
| `DEEQ_CODE` | CHAR | 40 | 37 (DE number) | Yes |
| `PREQ_CODE` | CHAR | **20** | **29** (PE numbers are 21 to 29; all 9 DEs made from a PE are too long) | **No** |
| `SANCTION_NO` | CHAR | **20** | **60** (free text; 218 of our DEs are longer than 20) | **No** |
| `SANCTION_DATE` | CHAR | 10 | 10 (`dd.MM.yyyy`) | Yes |
| `CHARGE_TYPE` | CHAR | **25** | **48** (the Marathi names; 6 of the 13 charge types are longer than 25) | **No** |
| `ORDER_TYPE` | CHAR | 20 | 4 | Yes |
| `EMPCA_TYPE` | CHAR | 20 | 13 | Yes |
| `ENQ_SUB` | STRING | none ("0") | 662 | Yes |

   What to ask SAP: widen `PREQ_CODE` to 30 or more, `SANCTION_NO` to 60 or more, `CHARGE_TYPE` to 50 or more. Or decide to limit our form instead (for the sanction number) or to send a charge type code instead of its name. A value that is longer than SAP's field must not be sent: SAP may refuse it or cut it silently.
   SAP also asked us for **our field types and lengths** (Functional Specification / BBP): ours are the `varchar` columns of `eg_ebinder_de_enquiry` (`decode`, `pecode` 255 each; `sanctionno`, `enqsubject` text; `casetype` the id of `eg_ebinder_pe_case_type`, whose `name` is up to 48 characters).
3. **Certificate chain:** SAP's Basis team manages it and SAP says it is not in their scope. So it is **fixed on our side** (below).

**Certificate fix (our code, done):** the SAP server sends its certificate without the intermediate one (Sectigo Public Server Authentication CA DV R36), so Java refused it (`unable to find valid certification path`). The public intermediate certificate is bundled in `ebinder-v1/src/main/resources/sap/sectigo-public-server-ca-dv-r36.pem` and added to the trust of the SAP call only (`SapSslContext`, setting `sap.integration.extra-ca-certificates`). Nothing is switched off: the certificate and the host name are still checked.
- Checked with a real handshake to `r3appdev.sap.mcgm.gov.in` (nothing is sent): default JVM trust is refused (the same error as on the pod); with the bundled certificate it is accepted (TLS 1.3); a wrong host name is still refused.
- The certificate is valid until March 2036. If SAP moves to another certificate authority, replace the file (or point the setting to a new one).

### 1.8 The 403 Forbidden on POST (checked 2026-10-28)

**Proposed fix (from SAP / the Postman test):** 1) GET the service to fetch the token, 2) send it in `X-CSRF-Token` on the POST, 3) send `Accept: application/json` and `Content-Type: application/json`. Postman, done this way, got **201 Created** for SAP's test record.

**Finding:** `SapClient` already did all three steps (GET with `X-CSRF-Token: Fetch`, token and session cookie sent back, both JSON headers). So the proposed fix alone does not remove the 403. The real cause was found by calling SAP from this machine:

| Call (no login) | SAP's answer |
|---|---|
| GET service root, entity set, with `X-CSRF-Token: Fetch` (also lowercase, `sap-client=200`, HTTP/1.1, Postman's User-Agent) | 200, but `x-csrf-token:` **empty**; only cookie `sap-usercontext` |
| POST (deliberately invalid body, so nothing could be created), no token | **403 `CSRF token validation failed`**, `x-csrf-token: Required` |
| POST with Postman's token and our cookie | 403 `CSRF token validation failed` (the token belongs to Postman's session) |
| GET with a wrong Basic login | 401 `Basic realm="SAP NetWeaver Application Server [MED/200]"`, so SAP does take a Basic login |

**Root cause:** the service lets anyone read without a login, but SAP issues a CSRF token **only to a logged-on user**. eBinder sends no login (`SAP_USERNAME` is empty), so the GET returns an empty token, the POST goes without one, and SAP refuses it with 403. Postman got a token (and 2 cookies) because it had a login or session of its own (Authorization tab or a browser session). The token is tied to that session, so it cannot be copied.

**Fix:**
1. **Configuration (needed for the POST to pass):** ask SAP for a technical (system) user of client 200 that may create on `ZE_BINDER_SRV`, and set `SAP_USERNAME` / `SAP_PASSWORD` in the ebinder-v1 Deployment env (DevOps). The code already sends Basic login on the GET and the POST and reuses the session cookie. *Other option (SAP's choice):* SAP switches off the CSRF check for this service (ICF parameter `~CHECK_CSRF_TOKEN=0` in SICF); then no change on our side.
2. **Code (done, `SapClient`, not committed):** when SAP returns no token, a warning is logged and, if the POST is then refused with 403, `last_error` says *"SAP gave no CSRF token, so the POST was refused. SAP gives a token only to a logged-on user: set SAP_USERNAME and SAP_PASSWORD."* before it said only `SAP answered HTTP 403`. The POST is still tried without a token, so nothing changes if SAP switches the check off. New test `SapClientTest.withoutATokenTheRefusalSaysALoginIsNeeded`.

**Tests:** 229 backend tests pass (`mvn test`, JDK 21), 4 in `SapClientTest`. **Not tested:** a real POST that creates a record, because no SAP login is available here. Once `SAP_USERNAME` / `SAP_PASSWORD` are set: create a DE (approve it, since `approval-required` is `true` by default since commit `9d0ee7488`), and check the row turns `SENT` with `http_status` 201. A row already `DEAD` with the 403 can be sent again with the SQL of section 1.2.

### 1.9 Server-side login (2026-10-28)

**Asked:** send records the way the Postman test did (201), with no SAP username or password asked from end users.

**End users never enter a SAP login.** The SAP call is made by the eBinder server's scheduled job, not by the browser. The login is a single **technical login** for the whole application, read from environment variables on the server.

**Methods SAP accepts (checked on `r3appdev`, client 200):**

| Method | Result of the check | Usable |
|---|---|---|
| Basic login (SAP technical user) | `WWW-Authenticate: Basic realm="SAP NetWeaver Application Server [MED/200]"`; a wrong user gets 401 | **Yes**. This is almost certainly what Postman used: it got a token and 2 cookies, and an anonymous call never gets a token. |
| OAuth 2.0 (Bearer) | `/sap/bc/sec/oauth2/token` is active (asks for client authentication); the service checks `Bearer` tokens (`invalid_token` for a wrong one) | Yes, once SAP Basis registers an OAuth client for `ZE_BINDER_SRV` (transaction SOAUTH2) and allows the client-credentials grant |
| API key | An `APIKey` header is ignored (still no CSRF token) | No: an API key needs an API gateway, and there is none in front of this service |
| No login | 200 on GET but no CSRF token, then 403 on POST | No (section 1.8) |

The Postman Authorization tab is not in the screenshots. Check which login it has: that same login (or a technical user made for it) is what goes into the environment.

**Built (`SapClient`, `SapOAuthToken`, settings in 1.3; not committed):**
- `SAP_AUTH_TYPE` = `basic` | `oauth2` | `none`; if it is empty, the method is chosen from the settings that are filled. Secrets only come from the environment (`SAP_USERNAME` / `SAP_PASSWORD`, or `SAP_OAUTH_CLIENT_ID` / `SAP_OAUTH_CLIENT_SECRET` / `SAP_OAUTH_SCOPE`). None is in a file.
- **The same flow as Postman:** GET the service with `X-CSRF-Token: Fetch` (with the login), then POST to `ZDEPT_ENQU_ENT_TYPSet` with the returned `X-CSRF-Token`, the session cookies, `Accept: application/json`, `Content-Type: application/json` and the login. The body is now wrapped in **`{"d": {...}}`** like the Postman body (before, only the 8 fields were sent). The stored payload in `eg_ebinder_sap_event` stays the 8 fields; the wrapping is added at sending time.
- **OAuth token:** fetched with the client-credentials grant (client id/secret as Basic, `grant_type=client_credentials`, optional `scope`). It is kept in memory and renewed 60 seconds before `expires_in` (3600 if SAP gives none). A 401 on the POST discards it, a new one is fetched, and the POST is tried once more.
- **403:** if SAP answers 403 with `X-CSRF-Token: Required` although a token was sent (the token or session expired), a new CSRF token is fetched and the POST is tried once more. A second refusal is recorded as `FAILED` and retried later by the job as before. If SAP gave no token at all, `last_error` says that a login is missing.
- **401:** `last_error` says the login (`basic` / `oauth2`) was not accepted.

**Tests:** 238 backend tests pass (13 in `SapClientTest`: Basic, OAuth token kept, OAuth expiry and renewal, OAuth 401 renewal, CSRF renewal, no second retry, no login, OAuth error, `{"d": ...}` body, choice of method). Live check of the real `SapClient` against `r3appdev` with a deliberately invalid body (nothing can be created): no login gives 403 with the new message; a wrong Basic login gives 401. **A 201 from eBinder is not tested yet**, because no valid SAP login is available here.

**To finish:**
1. Get the login used in Postman (or a technical user / OAuth client from SAP).
2. DevOps sets it in the ebinder-v1 Deployment env (preferably from a Kubernetes Secret): `SAP_USERNAME` + `SAP_PASSWORD`, or `SAP_AUTH_TYPE=oauth2` + `SAP_OAUTH_CLIENT_ID` + `SAP_OAUTH_CLIENT_SECRET` (+ `SAP_OAUTH_SCOPE`).
3. Build and deploy ebinder, create a DE, approve it (TS-052 is on), and check that the row is `SENT` with 201 and that the `DeeqCode` is in SAP's list.

### 1.10 Production readiness and the check after deployment (2026-10-28)

**Status: NOT verified on the live server.** The changes are not committed or deployed, and no valid SAP login is available. The 403 counts as fixed only when a new DE shows `SENT` / 201 on the deployed server. Nothing below replaces that test.

**Checked before deployment:**

| Point | Finding |
|---|---|
| End users | They never give a SAP login. The call runs in the server job (`SapIntegrationService.dispatchDue`) with one technical login from the environment. |
| Secrets | Only in environment variables. No secret is logged (the start-up line shows the login type, not its value). The SAP answer body is stored in `eg_ebinder_sap_event.response` and contains no secret. |
| Several pods | Safe: rows are claimed with `FOR UPDATE SKIP LOCKED`, so no record is sent twice. Each pod keeps its own OAuth token. |
| Token handling | The OAuth token is reused and renewed 60 s before expiry; a 401 makes it fetch a new one and try once more. The CSRF token is fetched fresh for each record; an expired one (403 `Required`) is fetched again once. |
| Retries | A failed record is retried after 1, 2, 4 … minutes and becomes `DEAD` after 5 attempts (re-send SQL in 1.2). A wrong login therefore turns the new records `DEAD` within about 15 minutes, so check soon after deployment. |
| Network from the cluster | The UAT pod did reach SAP on 2026-10-26 (it failed later, at the certificate step, see row id 3). So UAT is not blocked by IP or firewall rules. Production is **not known**. |
| Hardening added | (a) `SAP_CLIENT`: the SAP client number, sent as `sap-client` on every call (a SAP login belongs to one client; dev uses 200). (b) The OAuth token URL now follows the host of `SAP_BASE_URL` unless it is set, so a production URL never takes its token from dev. (c) A start-up log line: `SAP integration: enabled=…, url=…, client=…, login=basic|oauth2|none`, and a warning when the switch is on but no login is set. 240 backend tests pass. |

**Production-specific risks (decide or ask before go-live):**
1. **`SAP_BASE_URL` points to SAP's development system** (`r3appdev`). For production, SAP must give the production URL, its client number, and a production login. The certificate of that host must also be checked: the bundled Sectigo intermediate fits only if production uses the same certificate authority.
2. **SAP permissions:** the technical user needs (on SAP's side) the authorisation for `ZE_BINDER_SRV` (`S_SERVICE`) and for the create method. Without it SAP answers 403 with a message other than `CSRF token validation failed`.
3. **IP allowlist / firewall:** if SAP production allows only known IPs, the cluster's outgoing (NAT) IP must be on their list.
4. Field lengths of section 1.7 (`PreqCode`, `SanctionNo`, `ChargeType`): a valid login can still give a 400 on such records.
5. TS-052 approval is on: a record goes to SAP only after Level 2 and Level 1 / 1A have approved it.

**Settings for DevOps (ebinder-v1 Deployment, values from a Kubernetes Secret):**
```yaml
- name: SAP_USERNAME            # Basic: the technical user (same login as in Postman)
  valueFrom: { secretKeyRef: { name: ebinder-sap, key: username } }
- name: SAP_PASSWORD
  valueFrom: { secretKeyRef: { name: ebinder-sap, key: password } }
# - name: SAP_CLIENT            # only if not the server's default client
# - name: SAP_BASE_URL          # production SAP URL, when SAP gives it
# OAuth instead of Basic: SAP_AUTH_TYPE=oauth2, SAP_OAUTH_CLIENT_ID, SAP_OAUTH_CLIENT_SECRET, SAP_OAUTH_SCOPE
```

**Check after deployment (in this order):**
1. Pod log at start-up: `SAP integration: enabled=true, url=…, client=…, login=basic` (or `oauth2`). If it says `login=none` or warns that no login is set, the env is missing; stop here.
2. Create a DE, then verify (Level 2) and authorise (Level 1 / 1A) it on the SAP Approvals page.
3. Within about 30 seconds:
```sql
select id, de_enq_no, status, attempts, http_status, left(last_error,200) err, left(response,200) resp
from eg_ebinder_sap_event order by id desc limit 5;
```
4. Read the result:

| Result | Meaning | Who fixes |
|---|---|---|
| `SENT`, `http_status` 201, and the `DeeqCode` is in SAP's list | **Fixed.** | — |
| 403 and the error says "SAP gave no CSRF token" | No login reached the pod | DevOps: env / Secret |
| 401 "the SAP login (…) was not accepted" | Wrong user, password or client number, or the user is locked | SAP / DevOps |
| 403 with another SAP message | The user lacks the SAP authorisation | SAP (roles of the technical user) |
| `http_status` 0, "could not be reached", time-out | Firewall or IP allowlist, DNS, or proxy | DevOps / SAP network team |
| `unable to find valid certification path` | The certificate chain of that host is not trusted | Us: add its intermediate certificate (1.7) |
| 400 with a field name | Value too long or wrong type (1.7) | SAP / us |
| 405 / "not implemented" | Create is not enabled on the entity set | SAP |
5. Record the result here and in the tracker (TS-007).

### 1.11 SAP switched the CSRF check off (mail of Mayur Deepak, 2026-10-29)

SAP chose **option 2**: CSRF token validation is disabled for `ZE_BINDER_SRV`. Instead every call must carry these headers:

| Header | Value |
|---|---|
| `X-Requested-With` | `X` |
| `Content-Type` | `application/json` |
| `Accept` | `application/json` |

(SAP will also share a technical user personally, option 1. It is no longer needed for the POST. Production URL: after UAT.)

**Checked from here (body deliberately invalid, so nothing was created):** without `X-Requested-With` SAP answers 403 *"X-CSRF validation failed as X-REQUESTED-WITH request header is missing"*. With `X-Requested-With: X` the CSRF check passes, no token and no login needed (SAP answers 400 only because of the invalid body). The real `SapClient`, without login, got the same 400 from SAP.

**Code change:** `SapClient` sends `X-Requested-With: X` on every call; `sap.integration.csrf-enabled` is now `false` by default (no token GET). No username or password is needed: `login=none` in the start-up log is correct now. If a login is set later, it is still sent. 241 backend tests pass (new: `withoutLoginAndTokenThePostCarriesXRequestedWithAndTheJsonHeaders`).

**Still to confirm on the deployed server:** a real DE (approved by Level 2 and Level 1 / 1A) turns `SENT` with `http_status` 201 and appears in SAP's list. Rows that went `DEAD` with the 403 can be sent again (SQL in 1.2). A 400 on a real record most likely means a value too long for SAP (1.7: `PreqCode`, `SanctionNo`, `ChargeType`).

---

## 2. TS-007 — push records to SAP

**Requirement:** *On initiating SDE/FFDE, push records to SAP for Chargesheet, 7.8, Punishment Order, Appeal Order and Review Order.*

**How it was read:** the field specification (`EBE_SAP_Integration_Field_Spec.xlsx`, v0.1) names five events (Chargesheet, 7.8, Punishment, Appeal, Review). Later SAP sent an API that holds only the Department Enquiry record, which is created at Initiate. So the Initiate record is the one that is sent now.

**Built:**
- `DE_INITIATE`: on every DE creation, the 8 fields (section 1.1) are stored and posted.
- The five later steps are also stored in the same table (2026-11-02 to 2026-11-04 they were not stored at all, commit `98adb21d2`; stored again by an uncommitted change, setting `sap.integration.record-event-types`), but with status `SKIPPED`, because the SAP API has no fields for them. To send them later, add the event names to `sap.integration.send-event-types` once SAP gives matching entities (mapping in Appendix A).
- PE Create sends nothing: none of the documents lists it as a trigger.

**State of the code:** committed and pushed on branch `alekhdev` (commits `bb9965a2f` and `e88b5b7d6`). It is deployed on UAT: rows exist in `eg_ebinder_sap_event` (ids 1 and 2 `SKIPPED` from the earlier build, id 3 `DEAD` with the certificate error). It is not yet in `DEV`.

**Test result so far:** the call reaches SAP's server and fails at the SSL certificate (`DEAD`, 5 attempts). The next errors (create, `DeeqCode` length) can only be seen after SAP fixes the certificate chain.

**Waiting for (SAP):**
1. Enable create (POST) on `ZDEPT_ENQU_ENT_TYPSet`. SAP asks for a call to discuss it.
2. Longer `PREQ_CODE` (20 now), `SANCTION_NO` (20 now) and `CHARGE_TYPE` (25 now), or our decision to cut these on our side (section 1.7).
3. `$metadata`, to check the length and type of the fields as SAP exposes them.
4. Whether an empty `PreqCode` is allowed (a DE can be created without a PE).

Already answered: `DeeqCode` is 40 characters (fits), `OrderType` and `EmpcaType` are 20 (fit), and the certificate chain is handled in our code.

**Done means:** a new DE shows `SENT` (201) in `eg_ebinder_sap_event` and the `DeeqCode` appears in SAP's list.

**To go live:** push, merge `alekhdev` into `DEV` (pull request), build and deploy ebinder from `DEV` (Jenkins job `ebinder`). No MDMS or persister change is needed (the code adds no endpoint and writes its row by JDBC).

---

## 3. TS-008 — SAP does not accept alphanumeric DE numbers

**Requirement:** *SAP does not accept alphanumeric DE numbers; confirm whether SAP validation is to be removed.*

**Meaning:** the old SAP case number is numeric. Our DE number has letters, digits and hyphens.

**What is known:**
- SAP's own test record has `DeeqCode` = `Z1-MH-DE-ENQ-2026-12`: letters and hyphens. So the new field takes text.
- The real obstacle is the **length**: a 35 character DE number is refused as a key.
- Our DE numbers in the database: 22 to 37 characters, none of 20 or less.

**Update 2026-10-27:** SAP gave `DEEQ_CODE` as **CHAR 40**. It is a text field, so letters and hyphens fit, and our longest DE number is 37 characters. The length asked for is now given.

**Done:** nothing in code. eBinder sends the DE number as it is. Tracker remark written.

**Done means:** a real DE is posted and shows `SENT` (201); that proves SAP takes the alphanumeric DE number.

**If SAP says "numeric only":** a separate numeric id and a mapping would be needed. That is a larger change; decide with SAP first.

---

## 4. TS-009 — subject length

**Requirement:** *SAP accepts a maximum of 225 characters for Subject; limitation to be confirmed.*

**Done (2026-10-27, not committed yet):**
- The Enquiry Subject field of Create PE and Create DE (one shared component, `ebe/src/components/PreEnquiry.js`) now allows at most **225** characters (it allowed 500). More text gives the usual "maximum characters allowed" alert and the form does not submit. The number is the constant `ENQUIRY_SUBJECT_MAX_LENGTH`.
- Tracker row: FE Completed 27-Oct-2026, BE Not Required, Overall still Open.

**Update 2026-10-27:** SAP lists `ENQ_SUB` as a **STRING with no length ('0')**. So SAP may take a subject of any length, and the limit of 225 may not be needed. Decide: keep 225 (the tracker says 225), or leave the form as it was (500). The form change is still not committed; nothing is lost either way.

**Not done / to know:**
- Old records can hold up to 662 characters. When such a PE is used to create a DE, the subject must be shortened to 225 to save.
- The backend does not shorten the subject. A longer subject sent to SAP may be refused (`FAILED`, SAP's message).
- The real SAP limit is to be read from `$metadata` (`EnqSub` `MaxLength`). If it is not 225, change the one constant.

---

## 5. TS-052 — verification and authorisation before data goes to SAP

**Requirement:** *Wherever data is pushed to SAP, verification by Level 2; authorisation by Level 1 and 1A.*

**Meaning:** data must not reach SAP on its own. A Level 2 officer checks the record (verification); then a Level 1 or Level 1A officer approves it (authorisation); only then is it sent.

**Status (2026-10-27): built and tested, not committed, not deployed.** It is **switched off by default** (`sap.integration.approval-required=false`), so the SAP test can go on. Turn it on at go-live.

### 5.1 How it works

With `sap.integration.approval-required=true` (and the switch on, and the event type in `send-event-types`), a new record does not go to SAP at once:

```
AWAITING_VERIFICATION --(Level 2 verifies)--> AWAITING_AUTHORISATION --(Level 1 or 1A authorises)--> PENDING --(job)--> SENT
          \--(Level 2 rejects)--> REJECTED                  \--(Level 1 or 1A rejects)--> REJECTED
```

- A rejected record is never sent. The DE itself is not changed.
- The person who verified a record cannot authorise it (checked on the server and shown on the screen).
- With `approval-required=false` nothing changes: a record is `PENDING` at once.
- A record that is not sent anyway (switch off, or event type not in `send-event-types`) stays `SKIPPED`.

### 5.2 What was built

| Part | What |
|---|---|
| Database | Migration `V20261027100000__eBinder_sap_event_approval_ddl.sql`: columns `verified_by`, `verified_at`, `authorised_by`, `authorised_at`, `rejected_by`, `rejected_at`, `reject_reason`; the `status` column widened from 20 to 40 characters (`AWAITING_AUTHORISATION` has 22). Run twice on a Postgres 16 test database. |
| Backend | `SapApprovalService` (roles and rules), `SapApprovalController` (4 endpoints), `SapEventRepository` (list, count, and conditional updates), request/response models. The role is read from the user's roles in `RequestInfo` on the server. |
| Endpoints | `POST /ebinder-v1/sap/event/_search` (list), `_verify`, `_authorise`, `_reject` (reason required, up to 500 characters). A refusal answers HTTP 400 with `error.code` and `error.message`. |
| Who may do what | Verify: `LEVEL_2_OFFICER`. Authorise: `LEVEL_1_OFFICER` or `LEVEL_1A_OFFICER`. Reject: Level 2 at the verification step, Level 1 / 1A at the authorisation step. List: any of the three. `SUPERUSER` has no right here (the requirement names the levels). |
| MDMS (`bmc-mdms-data`, branch `dev`, not committed) | Actions 8055 (search), 8056 (verify), 8057 (authorise), 8058 (reject), mapped in role-actions to the roles above (9 role-action rows: 3 + 1 + 2 + 3). Without them the gateway answers 403. |
| Frontend | Page "SAP Approvals" at `/digit-ui/employee/ebe/sapApprovals` (`SapApprovals.js`): tabs (Waiting for approval, Rejected, Sent to SAP, All), a table with a status badge, "View data" (the JSON that is sent), Verify, Authorise and Reject buttons by role and status, a reason box for Reject, and the server's message when an action is refused. Opens only for the three levels (others get the access denied page). A link "SAP Approvals" is on the EBE home card. Helpers in `utils/sapApproval.js`. Texts have English defaults; translation keys start with `EBE_SAP_`. |
| Tests | Backend: 10 service tests (roles, same person, reject rules, list limits), 3 controller tests, 2 for the new statuses (223 backend tests pass). Frontend: 10 tests for the helpers and 9 render tests of the page (118 of 123 pass; the 5 failures are the old `otherDropdowns` tests, not related). |

One real bug was found by the Postgres test and fixed: the old `status` column was too short for the new status names.

### 5.3 To bring it live

1. Commit and push the changes in `BMC` (backend and frontend) and in `bmc-mdms-data` (the two files), merge into `DEV`.
2. Build and deploy **ebinder** (the migration runs on start) and **digit-ui**; **restart MDMS** so the gateway knows the four new endpoints.
3. Give a test user the role `LEVEL_2_OFFICER` and another one `LEVEL_1_OFFICER` (or `LEVEL_1A_OFFICER`) in HRMS.
4. Set `SAP_APPROVAL_REQUIRED=true` in the ebinder environment (with the SAP switch on) and restart ebinder.
5. Create a DE. A row `AWAITING_VERIFICATION` appears in `eg_ebinder_sap_event` and on the SAP Approvals page. Verify it as the Level 2 user, authorise it as the Level 1 user, and watch it turn `PENDING` and then `SENT` (or `FAILED` with SAP's message until SAP is ready).

Check in the database:
```sql
select id, de_enq_no, status, verified_by, authorised_by, rejected_by, reject_reason, attempts, http_status
from eg_ebinder_sap_event order by id desc limit 10;
```

### 5.4 Decisions taken (defaults) and what is left

| Decision | Taken |
|---|---|
| Events it applies to | Every event type in `send-event-types` (today only `DE_INITIATE`) |
| Level 1 and Level 1A | Either one authorises (not both) |
| Reject | The record stays `REJECTED` and is never sent; the DE is not changed |
| Screen | A separate "SAP Approvals" page |
| Same person | Not allowed to verify and authorise the same record |
| Switch | Off by default until go-live |

To confirm with the client: that the order is really "Level 2 verifies, then Level 1 / 1A authorises" (an old code comment names Level 1 / 1A as the initiators of the PE closure reversal and Level 2 as the approver).

Not done: a notification to the next officer (the page has to be opened), and a button to send a rejected record again (a new DE record is needed).

---

## 6. TS-053 — reports (module "Reports")

**Requirement:** *Stage-wise reports with complete form details, including zone-wise PE and DE reports, along with SAP report.*

**Status:** not started, and not part of this module. The SAP part could read `eg_ebinder_sap_event` (what was sent, when, with what answer).

---

## 7. All open points for the SAP team (one list)

Sent so far: a mail of 2026-10-26 (create, `DeeqCode` length, `$metadata`) and a follow-up of 2026-10-27 that adds the certificate chain. **SAP replied on 2026-10-27** (section 1.7).

Still open with SAP:
0. **A technical user (client 200) allowed to create on `ZE_BINDER_SRV`**, for the CSRF token (section 1.8), or the CSRF check switched off for this service.
1. A call about enabling create (POST) on `ZDEPT_ENQU_ENT_TYPSet` (they asked for it).
2. Widen `PREQ_CODE` (20), `SANCTION_NO` (20) and `CHARGE_TYPE` (25), or tell us what to send instead.
3. `$metadata`, to check all lengths and types.
4. `PreqCode` empty: allowed?
5. Will the service stay open without a login? If not, which login?
6. A way to see the received record on their side, and a test employee.
7. For the later steps: separate entities for Chargesheet, 7.8, Punishment, Appeal and Review Order.

Asked by SAP, to do on our side: send our field types and lengths (Functional Specification / BBP).

Closed: `DeeqCode` length (40), `OrderType` / `EmpcaType` lengths (20), `ENQ_SUB` (no limit), the certificate chain (fixed in our code).

---

## Appendix A — the five later steps (stored, not sent)

From the field specification. Records use the column names of the table each step is saved to, plus `event_type`, `event_id`, `de_enq_no`, `emp_code`. A chargesheet gives one record per charge.

| Event | Workflow action | Method that saves it (`ChargeSheetService`) | Table | Columns |
|---|---|---|---|---|
| `CHARGESHEET` | `CASE_CHARGESHEET_SDE/FFDE` | `saveChargeSheet`, `saveChargeSheetNew` | `eg_ebinder_charge_sheet`, `…_details`, `…_attachment` | `de_enq_number`, `emp_code`, `charge_sheet_date`, `no_of_charges`, `charge_id`, `details`, `file_storeid` |
| `ORDER_7_8` | `REVIEW` | `process78OrderData` | `eg_ebinder_78_order` | `dispatch_number`, `dispatch_date`, `comp_auth_desig`, `comp_auth_name`, `order_number`, `order_date`, `enqtype`, `charges`, `otherharges`, `punishments` |
| `PUNISHMENT_ORDER` | `PUNISHMENT_ORDER` (SDE), `PUNISHMENT_ORDER_REVIEW` (FFDE), `PUNISHMENT_ORDER_FFDE` | `sdeOrder`, `casePunishmentDetails`, `ffdeOrder` | `eg_ebinder_sde_order`, `eg_ebinder_case_punishment_details` | `sanctionnumber`/`punishment_order`, `sanctiondate`, `punishments`, `cedept` |
| `APPEAL_ORDER` | `HEARING_COMPLETE_APPEAL` | `caseAppealOrder` | `eg_ebinder_appeal_order` | `appeal_authority_order_number`, `appeal_authority_order_date`, `appeal_order_description`, `appeal_order_dispatch_number`, `appeal_order_dispatch_date`, `appeal_hearing_remark`, `appeal_department` |
| `REVIEW_ORDER` | `HEARING_COMPLETE_REVIEW` | `appealOrder` | `eg_ebinder_case_review_appeal_order` | `review_authority_no`, `review_authority_order_date`, `review_order_description`, `review_order_dispatch_no`, `review_order_dispatch_date`, `review_hearing_remark` |

`punishments` is JSONB in the database and goes as a JSON string. Dates are epoch milliseconds as saved.

Data SAP wants but eBinder does not capture (field specification, Open Points): punishment begin date, end date, duration and penalty amount; appeal and review outcome as a code; punishment codes 100 to 118 are written differently in SAP (A0 to A18); "Changed by" is a SAP user; the appeal department is saved empty (the screen sends `department`, the backend expects `appealDepartment`; this bug was left unfixed on purpose); `PUNISHMENT_ORDER_FFDE` writes to columns that were dropped earlier.

## Appendix B — timeline

| Date | What happened |
|---|---|
| 2026-10-05 | Field specification v0.1 written (five events) |
| 2026-10-14 | SAP items first marked as another person's work |
| 2026-10-21 | The owner asked for TS-007. Plan written; code for the five later steps built and tested (17 tests); table `eg_ebinder_sap_event` added |
| 2026-10-26 | SAP mail 1: URL `vhmmqmedai01…`. SAP mail 2: new URL and the 8 fields. Code changed to send the Initiate record; entity set, date and charge type taken from SAP's own test record. Code pushed to `alekhdev` and deployed on UAT. The first posts failed at the SSL certificate. A mail to SAP asked for create, the `DeeqCode` length and `$metadata`. |
| 2026-10-27 | SAP replied: field lengths, create needs a call, certificate chain is not SAP's scope. The certificate is fixed in our code (checked with a real handshake). TS-052 built and tested (section 5), not committed, switched off by default. Certificate chain diagnosed (intermediate missing). Follow-up mail sent. TS-009: subject limit set to 225 (not committed). Tracker rows of TS-007, 008, 009 updated. This document renamed and rewritten item by item. |
| 2026-10-28 | The 403 on POST diagnosed: SAP issues no CSRF token without a login (section 1.8). Server-side login built: Basic or OAuth 2.0 client credentials, token renewal, one retry after 401/403, body in `{"d": ...}` (section 1.9). 238 backend tests pass; not committed. |
| 2026-10-29 | SAP switched the CSRF check off; eBinder sends `X-Requested-With: X`, no token fetch, no login (section 1.11). Checked against SAP with an invalid body: CSRF check passes. |

A copy of the Initiate code (as a patch) is kept in `change-log/TS-007_new_sap_api_paused/` (from the day it was taken out of the working tree for a while). The code is back and pushed, so the folder is only a copy.
