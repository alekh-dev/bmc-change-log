# Daily change log — alekh — 2026-12-15

## Summary

Two tracks of work today:

1. **ebinder Analytics dashboard** — morning. Case Hierarchy counts now auto-load and refresh silently; Applications table switched to server-paged fetch on click so a counts-only visit doesn't pull the whole case list.
2. **bmc-service-v1 inbox "Failed to fetch applications"** — afternoon. Root cause traced on PROD (via logs + local repro), fixed in two layers (SQL + defensive null safety). Push on `alekhdev` triggered CI; unit tests were still asserting the old ORDER BY column, those were updated in a follow-up commit.

---

## Commits (most recent first, all authored by `alekh-dev`)

### `18086b23b` — 16:37 — `alekhdev`
**fix(test): update ORDER BY column in SchemeApplicationQueryBuilderTest**

CI build broke on `alekhdev` push: 6 tests in `SchemeApplicationQueryBuilderTest` were still hard-coding the old `ewsv.lastmodifiedtime` in their expected SQL strings. Updated all 6 assertions to the new `ewsv.state_entry_time`.

- Files: `bmc-service-v1/src/test/java/digit/repository/querybuilder/SchemeApplicationQueryBuilderTest.java`
- Verified: `mvn test -Dtest=SchemeApplicationQueryBuilderTest` → exit 0
- Status: committed, **not yet pushed**

### `e79e11e4e` — 16:19 — `alekhdev` (pushed)
**update inbox application list**

Actual root-cause fix for inbox "Failed to fetch applications". The pagination commit `339fcb6f2` added `ORDER BY ewsv.lastmodifiedtime DESC LIMIT ...` to the dashboard applications query, but the new transaction view `eg_bmc_application_transaction_record` has no `lastmodifiedtime` column (it uses `state_entry_time` / `state_exit_time`). Any user whose roles flip the query onto the transaction view (SUPERUSER / ACCOUNTS / APP_ACCOUNTS) got `BadSqlGrammarException`, which the controller caught and reported as "Failed to fetch applications."

Switched the ORDER BY to `ewsv.state_entry_time`, which exists in both the old `bmc_current_application_sla` view and the new transaction view.

Also included: defensive null-safety in `BmcApplicationService.getAllApplications` enrichment loop (null `userID`, null `applicationNumber`, null `stateEntryTime` would have NPE'd on dirty prod rows once the SQL started returning data).

- Files:
  - `bmc-service-v1/src/main/java/digit/repository/querybuilder/SchemeApplicationQueryBuilder.java`
  - `bmc-service-v1/src/main/java/digit/service/BmcApplicationService.java`
- Verified locally: `_getAll` on local returns `Exiting the try block` with no error log after the fix (confirmed via logback file appender while reproducing).

### `2022eb6a8` — 15:52 — `DEV` (pushed)
**fix: null-safe enrichment in BmcApplicationService.getAllApplications**

First attempt at fixing the PROD inbox issue — assumed the error was NPE in the enrichment stream over dirty transaction-view rows. This commit alone does not fix the "Failed to fetch applications" error (the real cause is the SQL ORDER BY). It is still good hygiene and is not harmful; it's a strict superset of the enrichment code that was there. Can stay, or be dropped if we want to minimize the diff on DEV.

- Files: `bmc-service-v1/src/main/java/digit/service/BmcApplicationService.java`
- Branch: `DEV` (needs cherry-pick / merge-forward of `e79e11e4e` + `18086b23b` for the real fix to reach UAT/PROD)

### `d69c17df7` — 11:35 — `alekhdev` (pushed)
**[200~ Analytics dashboard loads Case Hierarchy counts automatically and refreshes them silently every 60 s; the Applications table no longer ships on page load — it fetches one server-paged page per click through a new POST /analytics/_records endpoint, so a visit that only reads the counts does not pull the whole case list**

ebinder analytics dashboard rework. Case Hierarchy counts load on page open and refresh every 60 s in the background. Applications table is now lazy: page load does not pull the whole case list, and clicking fetches one server-paged page via the new `POST /analytics/_records` endpoint.

Note: the commit subject starts with `[200~` — that is a terminal bracketed-paste escape sequence that got captured when pasting a multi-line message. Harmless, but if we care about a clean history we can either amend here or clean it up when squashing on the way to DEV.

- Files (highlights):
  - `ebinder-v1/src/main/java/digit/repository/AnalyticsRepository.java`
  - `ebinder-v1/src/main/java/digit/service/EBinderAnalyticsService.java`
  - `ebinder-v1/src/main/java/digit/web/controllers/CommonApiController.java`
  - `ebinder-v1/src/test/java/digit/sap/SapIntegrationServiceTest.java`
  - `frontend/micro-ui/web/micro-ui-internals/packages/libraries/src/hooks/ebe/useEBinderRecords.js`
  - `frontend/micro-ui/web/micro-ui-internals/packages/libraries/src/services/elements/EBE.js`
  - `frontend/micro-ui/web/micro-ui-internals/packages/modules/ebe/src/pages/employee/analytics/AnalyticsPage.js`
  - Cross-module logback-spring.xml / GlobalExceptionHandler / kafka producer updates (aadhar, bmc-service-v1, deonar, emarket, inventory, employee-service) — observability + exception hygiene

---

## Where each fix lives right now

| Change | `alekhdev` | `DEV` | `UAT` | `PROD` |
|---|---|---|---|---|
| ebinder Analytics dashboard (`d69c17df7`) | ✅ pushed | ❌ | ❌ | ❌ |
| Null-safe enrichment (`2022eb6a8`) | ❌ (same code as `e79e11e4e`'s second hunk) | ✅ pushed | ❌ | ❌ |
| SQL ORDER BY fix (`e79e11e4e`) | ✅ pushed | ❌ | ❌ | ❌ |
| Test assertion fix (`18086b23b`) | ✅ committed, not pushed | ❌ | ❌ | ❌ |

---

## Pending next steps

1. Push `18086b23b` to `origin/alekhdev` so CI re-runs clean and the image builds.
2. PR / merge `alekhdev` → `DEV` → `UAT` → `PROD` so the ORDER BY fix reaches live. Without it, any SUPERUSER / ACCOUNTS / APP_ACCOUNTS user hitting the GBS inbox on PROD will keep seeing "Failed to fetch applications."
3. `hotfix-oauth-enabled-bmc-service` does **not** have this fix either — if that branch is going out separately, it needs the same two commits cherry-picked (`e79e11e4e` + `18086b23b`).

## Known, related, not fixed today

- `SchemeApplicationQueryBuilder.getEmployeeWard(...)` reads only `result.get(0)` from `eg_bmc_employeewardmapper`. An employee with two mapped wards (e.g. H-East + H-West) only sees the first one's data in the inbox list — tile counts use a correct EXISTS clause and show both, so the UI looks inconsistent. Separate bug, not fixed here.
