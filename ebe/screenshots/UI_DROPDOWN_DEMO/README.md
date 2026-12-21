# E-Binder – one dropdown design (31-Oct-2026)

Every single-choice dropdown in the E-Binder (ebe) module now uses the **PremiumDropdown** design (white box, yellow border,
white rounded list, ✓ on the chosen item, search when there are more than 5 options). Multi-selects keep their check boxes
but use the same box and list. Only the look changed: values, filters and saving work as before.

**Status: local only – not committed, not pushed, not deployed.** Screenshots were taken on the local build
(`yarn start`, http://localhost:3000, user alekhdev, UAT data). BEFORE = old code on localhost, AFTER = new code on localhost.

## Pages and URLs (localhost)

| Folder | Page / URL | What changed | Check (old → new) |
|---|---|---|---|
| 01_DE_List_status_filter | http://localhost:3000/digit-ui/employee/ebe/DEList → **Filters** | Status, Charge Type, System/Legacy Live filters | Status "INITIATE FFDE": same rows old and new |
| 02_PE_List_status_filter | http://localhost:3000/digit-ui/employee/ebe/PEList | Status filter | "Initiate": 10 → 6 rows, old and new |
| 03_Appeal_List_status_filter | http://localhost:3000/digit-ui/employee/ebe/AppealList | Status filter | "ENQUIRY CLOSE FFDE": 5 → 4 rows, old and new |
| 04_DE_Ready_List_status_filter | http://localhost:3000/digit-ui/employee/ebe/DECreate | Status filter | "AUTHORIZE": 7 → 7 rows, old and new |
| 05_Per_Page_in_tables | every list table (DE List, PE List, Appeal, Review, DE Ready, detail tables) – bottom "Per Page" | small (compact) dropdown | Per Page 5 → 5 rows, old and new |
| 06_Case_Hearing_form | DE List → DE **017652** → employee 8955901 → Actions → **Case Hearing** | Hearing Stage (was a native select); employee multi-select restyled | value "Trial-Stage" picked and shown |
| 07_7.8_Order_form | DE List → DE **017655** → employee 8955901 → Actions → **7.8 Order** | Enquiry Type, Designation of CA, punishment-code list and charges multi-select restyled | form opens, values shown (BEFORE not taken: the server timed out, 504) |

Changed but no screenshot (no test case at that step right now):
- PE detail → Actions → **Final Approval**: "Enquiry Type" (`Testcard.js`).
- DE detail forms drawn by `ReportSubmission.js`: **Employee Extension** "Grant Status", Appeal / Review Yes/No fields, Case Close.
- **PE details popup** (PE List / DE Ready List): Department and Designation (`PESummaryPopup.js`).
- **Analytics** (http://localhost:3000/digit-ui/employee/ebe/analytics): "Per Page" of the Applications and Legacy tables.
- `ChargesheetTracker.js` and `pagination.js` were changed too, but no route or screen uses them.

Not changed on purpose: Analytics' own filter pills and report-modal pickers (a separate dashboard design, not native selects).

## Files changed (frontend, ebe module)
- New: `components/ui/SelectDropdown.jsx` (native-select replacement built on PremiumDropdown); compact size added to `PremiumDropdown.jsx`.
- Restyled: `MultiSelectDropdown.jsx`, `ModernMultiColumnDropdown.jsx`.
- Native selects / DIGIT Dropdown replaced: `ChargesheetAcknowledgement.js`, `ReportSubmission.js`, `Testcard.js`, `PESummaryPopup.js`,
  `DEListPage.js`, `PEListPage.js`, `DEReadyListPage.js`, `AppealListPage.js`, `ChargesheetTracker.js`, `pagination.js`,
  `CustomTable.jsx`, `AnalyticsPage.js`, `ui/index.js`.
- Checks: eslint (no new errors; 2 old `localStorage` errors in AnalyticsPage were there before), jest 133/133 pass.

Mobile numbers / e-mails in the screenshots are masked (pink).

## 08_Inbox_filter_BMC_module (added later)
`/ebe/inbox` shows the **BMC module's** inbox (`modules/bmc/src/components/InboxFilter.js`), not E-Binder code. At the user's
request its filter dropdown was restyled to the same design (box 12px, list 16px, items 10px, selected item yellow with ✓);
behaviour unchanged (zone picked and shown), filter row width kept so the Apply button stays on screen. This also changes
`/bmc/inbox`. BEFORE/AFTER on localhost.
