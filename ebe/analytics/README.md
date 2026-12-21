# EBE Analytics - Change Log

Documentation for every change to the eBinder Analytics dashboard
(`/digit-ui/employee/ebe/analytics`).

## Contents

| File | What it covers | Date |
|---|---|---|
| [EBE_Analytics_Records_API.pdf](EBE_Analytics_Records_API.pdf) | New lazy records API (`POST /ebinder-v1/analytics/_records`), background Case Hierarchy auto-refresh, server-side pagination, MDMS access-control setup. | 2026-12-15 |
| [EBE_Analytics_Refresh_Cooldown.pdf](EBE_Analytics_Refresh_Cooldown.pdf) | Server-side 25 s floor between MV refreshes (`MIN_REFRESH_GAP_MS`), client interval 60 s → 30 s, URL `?node=` sync removed, table cards hidden until a hierarchy node is clicked, first-load hint banner, mobile sticky-first-column disabled below 768 px. | 2026-12-21 |

## Summary - 2026-12-15 (branch `alekhdev`)

### What changed

- **Backend (`ebinder-v1`)** - new endpoint `POST /analytics/_records` returning one
  page of application rows at a time, filtered by business service, track
  (SDE/FFDE/other) and status (active/closed). Server-side `COUNT(*)` for the pager.
- **Frontend** - new `Digit.Hooks.ebe.useEBinderRecords` hook (lazy; only fires
  after the user clicks a Case Hierarchy node). `AnalyticsPage.js` now:
  - shows a placeholder in the table area until the first node click,
  - refreshes the Case Hierarchy counts silently every 60 s (`forceRefresh()`
    triggers REFRESH MATERIALIZED VIEW; concurrent callers coalesce
    server-side),
  - drives pagination from server totals once a node is clicked.
- **MDMS (`bmc-mdms-data`)** - **required**, or the gateway returns 403:
  - action id `10318` added to `ACCESSCONTROL-ACTIONS-TEST/actions-test.json`
    for `/ebinder-v1/analytics/_records`,
  - `EMPLOYEE` roleaction added in `ACCESSCONTROL-ROLEACTIONS/roleactions.json`.

### Files touched

```
ebinder-v1/src/main/java/digit/repository/AnalyticsRepository.java
ebinder-v1/src/main/java/digit/service/EBinderAnalyticsService.java
ebinder-v1/src/main/java/digit/web/controllers/CommonApiController.java

frontend/micro-ui/web/micro-ui-internals/packages/libraries/src/services/atoms/urls.js
frontend/micro-ui/web/micro-ui-internals/packages/libraries/src/services/elements/EBE.js
frontend/micro-ui/web/micro-ui-internals/packages/libraries/src/hooks/ebe/useEBinderRecords.js  (new)
frontend/micro-ui/web/micro-ui-internals/packages/libraries/src/hooks/index.js
frontend/micro-ui/web/micro-ui-internals/packages/modules/ebe/src/pages/employee/analytics/AnalyticsPage.js

bmc-mdms-data/data/mh/ACCESSCONTROL-ACTIONS-TEST/actions-test.json
bmc-mdms-data/data/mh/ACCESSCONTROL-ROLEACTIONS/roleactions.json
```

### Deployment order

1. Deploy the new `ebinder-v1` jar (adds `/analytics/_records`).
2. Ship the MDMS changes (`actions-test.json` + `roleactions.json`).
3. Refresh MDMS cache:
   `curl -X POST "$HOST/egov-mdms-service/v1/_cacherefresh" -H "auth-token: $AUTH_TOKEN"`
4. Deploy the frontend bundle.
5. Sign out / sign back in so the new role-action lands in the user's session.
6. Reload `/digit-ui/employee/ebe/analytics` - click any Case Hierarchy count,
   confirm `/analytics/_records` returns `200` and the table paginates on the
   server.

### Known issue seen during verification

The first live test on `upyog.tattvagavi.org` returned **HTTP 403** on
`/analytics/_records` while `/analytics/_summary` worked. Root cause was the
missing MDMS action entry (step 2 above); fix is to apply steps 2-5 and hard
reload.

See the PDF for full backend SQL, hook signature, node-to-filter mapping,
rollback plan and verification checklist.

## Summary - 2026-12-21 (branch `alekhdev`)

### What changed

- **Backend (`ebinder-v1`)** - `EBinderAnalyticsService.getOrStartRefresh()` now
  enforces a `MIN_REFRESH_GAP_MS = 25_000L` floor. A `/summary?refresh=true`
  call that arrives inside that window skips REFRESH and returns the last
  stamp; the caller still reads the current MV. Client interval and DB
  refresh rate are now decoupled.
- **Frontend (`AnalyticsPage.js`)**:
  - `BACKGROUND_REFRESH_MS` 60 s → 30 s (DB load bounded by the server floor).
  - URL `?node=` sync removed - selection is in-memory only.
  - Applications and Legacy Closed Cases table cards are now hidden until a
    Case Hierarchy count is clicked; only the matching card appears.
  - First-load hint banner appears below the hierarchy ("Click any count...")
    until a selection is made.
- **Frontend sticky-first-column (mobile fix)** - all three sticky-left rule
  sources wrapped in `@media (min-width: 768px)`:
  - `components/ui/stickyFirstColumn.js` (Legacy archive, Analytics,
    SAP approvals)
  - `components/ui/CustomTable.jsx` (PEList, DEList, DEReadyList, ...)
  - `components/customTable.js` (legacy ebe table component)
- **No MDMS change** - no new endpoint or role action.

### Files touched

```
ebinder-v1/src/main/java/digit/service/EBinderAnalyticsService.java

frontend/micro-ui/web/micro-ui-internals/packages/modules/ebe/src/pages/employee/analytics/AnalyticsPage.js
frontend/micro-ui/web/micro-ui-internals/packages/modules/ebe/src/components/ui/stickyFirstColumn.js
frontend/micro-ui/web/micro-ui-internals/packages/modules/ebe/src/components/ui/CustomTable.jsx
frontend/micro-ui/web/micro-ui-internals/packages/modules/ebe/src/components/customTable.js
```

### Deployment order

1. Deploy the new `ebinder-v1` jar (adds `MIN_REFRESH_GAP_MS` cooldown).
2. Deploy the frontend bundle (30 s client, UX changes, mobile fix).
3. Hard reload `/digit-ui/employee/ebe/analytics`: hierarchy + hint should
   show without any table card; click a count to reveal the matching table.
4. Open DevTools Network and watch `/analytics/_summary?refresh=true` -
   two successive ticks within 25 s should return the same
   `lastRefreshedAt` (server skipped the second REFRESH).
