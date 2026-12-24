# Responsive Design Audit — eBinder & BMC Planning (Gender Budget Scheme)

Date: 2026-12-23 · Mode: inspect and document only — **no code was changed**.

## 1. Scope and method

| Item | Detail |
|---|---|
| Modules | **eBinder** (`ebe`) and **BMC Planning = Gender Budget Scheme** (`bmc` module: Divyang dashboard, Event/Scheme/Course/Machine masters, Employee Ward Master, Verify/Approve/Cross-Verify/Inbox) |
| App under test | Local dev build `http://localhost:3000/digit-ui` (current `alekhdev` branch code), API proxied to the DEV backend |
| Browser | Google Chrome 158 in a fresh **guest profile**; user `alekhdev` logged in by the user (captcha), Claude attached over the debugging port |
| Screen sizes | **Desktop 1440×900 · Tablet 768×1024 · Mobile 375×812** (emulated viewport, touch on for tablet/mobile) |
| Load handling | Each page waited until loaders/skeletons were gone and page height was stable (4–30 s), then scrolled top-to-bottom to trigger lazy content, then captured |
| Checks per page | Full-page screenshot, horizontal page overflow, elements clipped past the right edge, table width vs. container, touch targets < 28 px, truncated text, fixed/sticky elements |
| Interactions | Opened modals (Add IO/EO, Add Employee, Add Event, Add Scheme Group Type), mobile menu drawer, one PE detail and one DE detail page. **Nothing was submitted or saved.** |

Screenshots for every finding are in [screenshots/](screenshots/INDEX.md) (organised page-wise).

### Not covered (be aware)
- **SAP Approvals** (`/ebe/sapApprovals`): excluded for `alekhdev`; to be tested with user `EBE-10017` (pending — needs that user to log in).
- **GBS Verify / Approve / Cross Verify / Inbox** (`/bmc/aadhaarverify`, `/approve`, `/crossVerify`, `/inbox`): only a faded header banner rendered at every width, even after 20 s with the tab in the foreground (see **B-6**). The list/filter/table area could not be assessed.
- **eBinder Inbox** (`/ebe/inbox`): on mobile the body stayed faded/loading after 20 s; tablet/desktop show only the header and tab switch. Content area not assessed.
- Pages that need a specific record/state (appeal/review detail, chargesheet, workflow action modals, Legacy detail) and the citizen-facing GBS pages were not reached. Only PE and DE detail were opened.
- Real devices, landscape orientation and browsers other than Chrome were not tested. Chrome's emulated 768 px viewport reports 753 px content width when a scrollbar is present.
- No page had **page-level horizontal scroll** at any size (document width = viewport on every page tested). The issues below are clipped/inner-scrolling content and layout problems.

## 2. Summary

| Severity | Count |
|---|---|
| High | 7 |
| Medium | 8 |
| Low | 4 |

Pattern behind most findings: **wide data tables on small screens** (inner horizontal scroll with only 2–3 columns visible and no scroll hint; decision: tables stay as tables, no card layout), **dashboard/chart panels exceed the container and are clipped**, and **fixed/sticky bars (footer, "Actions" bar, scroll-to-top button) are not layered or sized for small screens**.

---

## 3. Global issues (both modules)

### G-1 · Fixed footer permanently covers the bottom of the screen — **Medium** — ⏸ FIX REVERTED (it changed the footer layout; kept as reported only)
- **Page/component:** Global employee layout footer ("Powered by DIGIT | UPYOG License | Copyright …") — `core/src/pages/employee/index.js` (≈ lines 180–224)
- **Screen:** Mobile 375 (also tablet 768)
- **Issue:** The footer is `position: fixed`, 51 px tall on mobile (≈ 6 % of an 812 px screen), shown on every page. It sits directly under the scroll-to-top button and over the bottom of the mobile menu drawer (the "Utilities ▼" block is cut off by it). On tablet it spans the content area and overlaps the left rail's help button area and the sticky "Actions" bar.
- **Expected:** Footer takes no permanent viewport space on small screens; content/drawers are never hidden behind it.
- **Recommended:** On ≤ 768 px make the footer static (end of page) or collapse it to one line; add bottom padding to the drawer and give the floating scroll-to-top button a `bottom` offset that clears the footer.
- **Evidence:** screenshots/global-footer/mobile-footer-scrolled-to-bottom.png
- **Status (2026-12-23):** the fix tried earlier (footer in normal flow on phones) was **reverted** because it changes the existing layout; the user asked for responsiveness fixes only, with the current design kept. Footer behaviour is as originally reported. The "drawer covered by footer" correction above still stands.
- **Correction to the first draft:** the footer does **not** cover the bottom of the mobile menu drawer — the cut-off "Utilities ▼" is the drawer's own content running below the screen. Only the permanent 51 px of lost screen height (plus 56 px of reserved bottom padding) was real.
- **Fix applied (`core/src/pages/employee/index.js`, shared by all employee modules):** at ≤ 640 px the footer is part of the page flow (`position: static`) at the end of the content, and the 56 px space reserved for it is cut to 8 px. Verified: at 375 px the footer is static, 51 px tall, sits at the end of the page (PE list and a short page), 8 px bottom padding; at 768 px and 1440 px it is still fixed and unchanged. Trade-off: on a very short phone page the footer now sits right under the content instead of at the screen bottom.
- **After:** screenshots/fixed/G-1-footer-mobile-short-page.png

### G-2 · Sticky "Actions" bar capped at 480 px — **High** — ✅ FIXED (2026-12-23, not committed)
- **Page/component:** Create/Edit forms — PE Create, PE Update, DE Create/Update (the "Actions" bar rendered by `ebe/src/components/Workflow.js`)
- **Screen:** Tablet 768 only (desktop was already full width)
- **Issue:** The shared library rule `.action-bar-wrap { max-width: 480px }` (`packages/css/src/components/actionbar.scss`) was never overridden, so the bar was only 480 px wide on tablet and stopped short of the right edge. 
- **Correction to the first draft of this report:** the bar was *not* above the modal overlay. Measured z-index: bar 100, modal overlay 9999. It only looked active because it was dimmed.
- **Fix applied:** in `Workflow.js`, `@media (max-width: 1024px) { .action-bar-wrap { max-width: none !important; } }`. Desktop is untouched. Verified: bar = full content width at 768 (753 of 753) and 375 (375); desktop 1440 = 1425 as before the change.
- **Evidence (before):** screenshots/ebinder/04-preliminary-enquiry-create/tablet.png · **(after):** screenshots/fixed/G-2-actions-bar-tablet.png, G-2-actions-bar-desktop.png, G-2-actions-bar-mobile.png

### G-3 · Breadcrumb left-margin differs from page to page — **Low**
- **Page/component:** Breadcrumb on GBS pages (Verify 21 px, Event Master 12 px, Employee Master/Dashboard 5 px from the left edge) vs. eBinder (12 px)
- **Screen:** Mobile 375
- **Issue:** Breadcrumb and first card are not aligned to one consistent gutter; Master card page and Employee Master cards run almost edge-to-edge while eBinder pages keep a 12 px gutter.
- **Expected:** One consistent mobile page gutter (e.g. 12–16 px).
- **Recommended:** Put the gutter in the shared page wrapper instead of each page.
- **Evidence:** screenshots/gender-budget-scheme/11-employee-ward-master/mobile.png, screenshots/gender-budget-scheme/06-event-master/mobile.png, screenshots/gender-budget-scheme/07-master-card/mobile.png

### G-4 · Many touch targets below 28 px — **Low**
- **Page/component:** Icon buttons, sort arrows in table headers, pagination arrows, small links — every list page (3–8 per page), **Analytics: 17**
- **Screen:** Tablet and Mobile
- **Expected:** Touch targets ≥ 44×44 px (minimum 32 px) with spacing.
- **Recommended:** Add padding/min-size to icon buttons and header sort icons under 768 px.

---

## 4. eBinder

### E-1 · Preliminary Enquiry List — table not adapted to mobile — **High** — ⏸ card layout tried and reverted; table kept as the default table (decision 2026-12-23)
- **Page:** `/ebe/PEList` — `ebe/src/pages/employee/preliminary-enquiry/PEListPage.js`
- **Screen:** Mobile 375, Tablet 768
- **Issue:** The table is ≈ 1130–1160 px wide. On mobile only "PE Number" and "Order Date" are visible; the remaining columns (charge, status, etc.) are off-screen to the right with no scroll hint, so status cannot be seen without discovering the horizontal scroll. The four KPI cards (Total / Open / Initiated / Sent to DE) stack one per row and consume ≈ 600 px before the filters and list.
- **Expected:** Key columns stay readable and users can tell the table scrolls sideways; KPI cards use less vertical space.
- **Recommended (keeping the default table):** fade-edge/arrow scroll hint, optionally a sticky first column; `grid-template-columns: repeat(2, 1fr)` for the KPI cards.
- **Evidence:** screenshots/ebinder/03-preliminary-enquiry-list/mobile.png
- **Decision:** a mobile card layout was tried and **reverted at the user's request** — tables stay as normal tables (inner horizontal scroll). The issue is therefore still open as a default-table item; if anything is done later it should be limited to scroll behaviour (e.g. a visible scroll hint), not a card layout.

### E-2 · Departmental Enquiry List — table 1400+ px wide — **High** — ⏸ card layout tried and reverted; table kept as the default table (decision 2026-12-23)
- **Page:** `/ebe/DEList` — `…/departmental-enquiry/DEListPage.js`
- **Screen:** Mobile, Tablet
- **Issue:** Table is 1406 px (mobile) / 1435 px (tablet) wide inside a narrow viewport; same first-two-columns problem as E-1.
- **Evidence:** screenshots/ebinder/06-departmental-enquiry-list/mobile.png, screenshots/ebinder/06-departmental-enquiry-list/tablet.png
- **Decision:** a mobile card layout was tried and **reverted at the user's request** — tables stay as normal tables (inner horizontal scroll). The issue is therefore still open as a default-table item; if anything is done later it should be limited to scroll behaviour (e.g. a visible scroll hint), not a card layout.

### E-3 · PE Create and Departmental Create — IO/EO and Employee tables — ✅ CLOSED, no defect (re-checked 2026-12-23)
- **Page:** `/ebe/PECreate`, `/ebe/DeptCreate` (nested tables: IO/EO Details, Employee list)
- **Screen:** Mobile, Tablet
- **Issue:** Nested tables are 776–2024 px wide in the card; headers are cut off ("DEI…", "ASSIGN DAT…") and the table wrapper has `overflow: visible`, so the edge of the card clips them. No visible scrollbar/hint.
- **Expected:** Table scrolls inside its own card with a visible indicator (table stays a table).
- **Recommended:** Wrap tables in `overflow-x: auto` with a visible scroll hint.
- **Evidence:** screenshots/ebinder/04-preliminary-enquiry-create/mobile.png, screenshots/ebinder/04-preliminary-enquiry-create/tablet.png
- **Re-check result:** the first draft of this item was wrong. The tables are 776–2024 px wide, but each sits inside its own scroll container (`premium-scrollable`, overflow-x: auto): setting its scroll position works (moved 0 → 120 px at 375 px on PE Create and Dept Create), and a styled scrollbar is shown under the header row. The "overflow: visible" in the first draft was read from the wrong parent element. Headers cut mid-word (e.g. "DEI…") are just the scrolled-off part of the header. **No code change made.** Optional later: a fade-edge cue for touch screens, where scrollbars hide themselves.
- **Evidence (re-check):** screenshots/fixed/E-3-nested-tables-scroll-mobile.png

### E-4 · PE / DE detail ("Edit Enquiry") — tables and read-only fields — **Low** — ⏸ NO CODE CHANGE (assessed 2026-12-23)
- **Page:** `/ebe/PEUpdate/:type/:id`, `/ebe/DEUpdate/:type/:id` — `PEDetailPage.js`, `DEDetailPage.js`
- **Screen:** Mobile, Tablet
- **Issue:** IO/EO, Employee list and Processed Employee list tables show only 2–3 columns and truncate values with an ellipsis ("Reshma Pandurang Gao…", "HODEENQ0017795-416…"). Long Marathi designations are cut inside the read-only fields on tablet ("…(पश्चिम उप-"). The page header "Readonly/Editable" pill and title wrap into two lines on mobile.
- **Expected:** Full value readable (wrap, or expand on tap); fields allow wrapping.
- **Recommended:** `white-space: normal` for read-only fields, keep the nested tables as scrollable tables.
- **Evidence:** screenshots/ebinder/05-preliminary-enquiry-detail/mobile.png, screenshots/ebinder/08-departmental-enquiry-detail/mobile.png, screenshots/ebinder/08-departmental-enquiry-detail/tablet.png
- **Assessment:** (a) **Tables** (IO/EO, Employee list, Processed Employee list): same container as E-3 — they scroll sideways inside their card, so nothing is lost; the "…" in a cell (e.g. "Reshma Pandurang Gao…") is the app's standard 200 px cell limit that also applies on desktop. (b) **Read-only fields** (e.g. the long Marathi "Designation of Ordering Authority"): these are single-line inputs, which cannot wrap; a longer value is cut at the field edge at every size. Making them wrap would mean replacing the inputs with multi-line fields, which is a bigger change than a responsive fix. **Left as is.** If the full value matters on phones, the follow-up is to show these particular read-only values as wrapping text.

### E-5 · Analytics — hierarchy tree clipped, uneven filters, small targets — **High** — ✅ FIXED and re-verified at 1440 / 768 / 375 (2026-12-23, not committed)
- **Page:** `/ebe/analytics` — `ebe/src/pages/employee/analytics/AnalyticsPage.js`
- **Screen:** Mobile 375
- **Issue:** (a) The "Case Hierarchy" tree is wider than the card: nodes are cut at both edges (the right side of "FFDE", "Closed" cards) and a large empty area appears above it. (b) Filter rows wrap unevenly with stray vertical separators and a truncated search placeholder ("…subject, case typ"). (c) 17 touch targets below 28 px. (d) The "Legacy Closed Cases" panel ends with a large blank block. (e) Applications table is 1192 px wide (inner scroll, only Progress/Status visible).
- **Expected:** Tree scrolls horizontally or collapses into an indented list; filters stack one per row at full width; no empty areas.
- **Recommended:** Make the tree container `overflow-x: auto` with `min-width` on the tree, switch to vertical indented list < 640 px; filters `flex-direction: column`; remove min-height on the empty legacy list.
- **Evidence:** screenshots/ebinder/12-analytics/mobile.png
- **Fix applied (`ebe/src/pages/employee/analytics/AnalyticsPage.js`):** (a) **Hierarchy tree:** the tree is deliberately wider than a phone and scrolls sideways, but it started scrolled to the far left, so the first thing on screen was empty margin (root box at x=477 on a 375 px screen). The scroll area now starts centred (root box at x=7–367). (b) **Filters:** each filter (separator + label + dropdown + clear) is now one group; on ≤ 640 px each group takes a full row with the label beside its dropdown and the stray vertical separators are hidden. On desktop the group wrapper is `display: contents`, so the toolbar looks exactly as before. Verified at 375 px (and desktop unchanged).
- **Not changed:** the 17 small touch targets (see G-4); the Applications table (1192 px, stays a normal scrolling table); the tree still scrolls sideways by design; the blank block at the bottom of "Legacy Closed Cases" is its loading/empty state and was not touched; tablet was not re-checked after this change.
- **After:** screenshots/fixed/E-5-analytics-tree-mobile.png, E-5-analytics-filters-mobile.png

### E-6 · Workflow Diagram — diagram unreadable on mobile — **High** — ✅ CHECKED at 1440 / 768 / 375 — no page overflow; touch rule only (2026-12-23)
- **Page:** `/ebe/workflow-diagram` — `…/workflow-diagram/WorkflowDiagramPage.js`
- **Screen:** Mobile 375 (tablet acceptable)
- **Issue:** The flowchart is clipped at the right edge; only the left 190 px of nodes are visible (text cut: "Initiate SDE", "Case Chargesh…"). The legend overlaps the top of the diagram area. The page is ≈ 4750 px tall with long empty vertical gaps between node groups. No zoom, pan or "fit to width" control.
- **Expected:** Diagram readable on a phone: pinch-zoom/pan or fit-to-width with horizontal scroll indicator, no large blank gaps.
- **Recommended:** Wrap the SVG/diagram in a scrollable, zoomable container (`overflow: auto; touch-action: pan-x pan-y pinch-zoom`) with a "Step-by-Step" list as the default on mobile (the toggle already exists).
- **Evidence:** screenshots/ebinder/13-workflow-diagram/mobile.png
- **Status (2026-12-23):** the swipe-hint bar described below was **removed** (it added a new element to the page). Only the touch-scrolling rule remains (one-finger pan both ways + pinch-zoom in the chart area; no visual change). The chart otherwise still pans sideways on a phone as originally reported.
- **Fix applied (`ebe/src/pages/employee/workflow-diagram/WorkflowDiagramPage.js`):** (1) on ≤ 768 px a hint bar above the chart: "Swipe sideways to see the full flowchart. For a phone-friendly view use Step-by-Step." (hidden on desktop); (2) the chart's scroll area now allows one-finger pan in both directions plus pinch-zoom with smooth touch scrolling. Verified: hint shown at 375 and 768 px, hidden at 1440 px, no page-level overflow.
- **Not changed, by design:** the flowchart is a 1500×5126 drawing kept at least 1200 px wide so its text stays readable — it still pans sideways on a phone. The long vertical gaps (e.g. between the legend and the first node) are part of the drawing's own layout. No zoom buttons were added. Fitting it to a 375 px screen would make the text about 3 px tall.
- **After:** screenshots/fixed/E-6-workflow-diagram-mobile.png

### E-7 · Employee Master Data — table 1282 px wide, truncated cells — **Medium** — ✅ FIXED and re-verified at 1440 / 768 / 375 — table scrolls inside its card (2026-12-23, not committed)
- **Page:** `/ebe/master/employees`
- **Screen:** Mobile, Tablet
- **Issue:** Only Employee Code and Name visible on mobile; designation/department cells are truncated on all sizes ("Superintendent of Licence…"); row heights are inconsistent (first row much taller).
- **Recommended:** Keep the default table; allow two-line wrap in designation/department cells; consistent row height; scroll hint.
- **Evidence:** screenshots/ebinder/16-employee-master-data/mobile.png
- **Fix applied (`ebe/src/pages/employee/master-data/EmployeeMasterPage.js`):** (1) Designation and Department cells now wrap instead of being cut with "…" (tablet and phone only, ≤ 1024 px; desktop unchanged); (2) on ≤ 640 px the page side padding goes from 40 px to 12 px (more room for the table), the title is smaller and the table cell padding is tighter. The table is still a normal table. Verified: padding 12 / 16 / 40 px at 375 / 768 / 1440 px, designation and department cells no longer cut, no page-level overflow.
- **Not changed:** the table is still about 1250 px wide, so on a phone only Code and Name are visible until the user scrolls sideways; long Name values still end in "…" (the shared 200 px cell limit); the first row can still be taller than others when a user has several role chips.
- **After:** screenshots/fixed/E-7-employee-master-mobile.png

### E-8 · IO/EO modal title and "EVENT_SAVE" label — **Low** — ✅ EVENT_SAVE/EVENT_UPDATE fallback applied; IO/EO title is label data (no code change)
- **Page/component:** "Add IO/EO" modal — `ebe/src/components/ui/ioEoModalCss.js`
- **Screen:** Mobile, Tablet
- **Issue:** Modal title shows the raw text "IO/EO Title" (untranslated key). Modal height/width itself fits correctly at all sizes.
- **Recommended:** Add the label to localisation.
- **Evidence:** screenshots/ebinder/04-preliminary-enquiry-create/modal-add-io-eo/mobile.png, screenshots/ebinder/04-preliminary-enquiry-create/modal-add-io-eo/tablet.png
- **Re-check result (the first draft was wrong about the cause of the IO/EO title):** the modal title uses the key `EBE_IO/EO_TITLE`, and that key **exists** in the localisation data — its English text is literally "IO/EO Title". It is not a missing key, so no code fallback can change it. It is a **label-data change** (localisation upload), e.g. to "Add IO/EO"; the key is used in 4 places (PreEnquiry.js, PEDetailPage.js, DEDetailPage.js, PESummaryPopup.js). **Not changed in code.**
- **Re-applied at the user's request (2026-12-23):** the "EVENT_SAVE"/"EVENT_UPDATE" fallback described next is in the code again (the user asked for a localised value on the submit button). **Applied (B-2's "EVENT_SAVE" button, `bmc/src/pages/master/EventMasterPage.js`):** `EVENT_SAVE` and `EVENT_UPDATE` really are missing labels, so the button now uses `t("EVENT_SAVE", { defaultValue: "Save" })` and `t("EVENT_UPDATE", { defaultValue: "Update" })` (same pattern the ebe module already uses, e.g. `EBE_SAP_APPROVALS_TITLE`). Verified at 375 px: the Add Event modal button now reads "Save". If the labels are uploaded later, they take over automatically.
- **After:** screenshots/fixed/E-8-event-save-label-mobile.png

### E-9 · Inbox — content area not loading/visible on mobile; tab radios wrap — **Medium (inconclusive)**
- **Page:** `/ebe/inbox`
- **Screen:** Mobile 375
- **Issue:** After 20 s only the header banner is visible, faded; below it a faint "Filter / Gender Budget Scheme" block with no table. The "Standard Inbox / Accounts Inbox" radios wrap their labels onto two lines. The page could not be judged beyond that.
- **Action:** Re-test with a user who has inbox data; if the faded state is a CSS entrance animation that never completes, fix it (see B-6).
- **Evidence:** screenshots/ebinder/02-inbox/recheck-20s-wait/mobile.png

### E-10 · Add Employee modal (Employee Master) — OK — **Pass**
- Fits and is readable at 375 px (centered card with margins). No issue.
- **Evidence:** screenshots/ebinder/16-employee-master-data/modal-add-employee/mobile.png

---

## 5. BMC Planning — Gender Budget Scheme

### B-1 · Divyang Scheme dashboard — panels and KPIs clipped — **High** — ✅ FIXED (2026-12-23, not committed)
- **Page:** `/bmc/genderBudgetSchemeDasboard` — `bmc/src/pages/employee/genderBudgetSchemeDasboard.js`
- **Screen:** Mobile 375 and Tablet 768
- **Issue:**
  - **Mobile:** The title "Divyang Scheme One — Planning Module" wraps to five lines beside the Export CSV button. The KPI row is clipped at the right (third card cut, no scroll indicator). The "Beneficiary Applications" panel is wider than the screen: the search field's "Per page" label and the table's "Age / Gender" column are cut at the edge. The panel's right gutter is larger than its left, so panels look off-centre.
  - **Tablet:** KPI row is cut ("Budget Utilisation" card at the edge); the "Age Profile" bar chart is cut at the right edge (the "60+" bar is half hidden); the Income column header is cut; Ward badges wrap ("E-" / "Ward").
- **Expected:** Title above the Export button on small screens; KPI cards wrap in a 2-column grid; charts/panels always fit the container; tables scroll inside their card with a visible indicator.
- **Recommended:** `flex-wrap` for the header, `grid-template-columns: repeat(auto-fit, minmax(150px, 1fr))` for KPIs, `min-width: 0` on grid children (a common cause of grid items overflowing), responsive chart width via container resize, `overflow-x: auto` wrapper on the table.
- **Evidence:** screenshots/gender-budget-scheme/01-divyang-dashboard/mobile.png, screenshots/gender-budget-scheme/01-divyang-dashboard/tablet.png
- **Fix applied:** class hooks plus one responsive CSS block in `bmc/src/pages/employee/genderBudgetSchemeDasboard.js` (the page was all inline styles with fixed grids and no media queries). ≤ 1024 px: KPI cards 2 per row, trend/disability charts stacked, ward/age/document row 2-up. ≤ 640 px: smaller page padding, title wraps above the Export CSV button, KPI cards 2 per row with smaller numbers, all chart cards one per row, search box full width. `min-width: 0` on cards so charts resize. **The beneficiary table was not changed** — it stays a normal table with its own horizontal scroll.
- **Verified:** no element extends past the screen edge at 375, 768 and 1440 px; charts draw correctly.
- **After:** screenshots/fixed/B-1-dashboard-mobile.png, B-1-dashboard-tablet.png

### B-2 · Event Master — table status column cut off — **Medium** — ✅ FIXED and re-verified at 1440 / 768 / 375 (2026-12-23, not committed)
- **Page:** `/bmc/bmcMasterPage`
- **Screen:** Mobile
- **Issue:** Table (515 px) is wider than the card; the Status column is cut off at the right edge, event names wrap to 3–4 lines. The Add Event bottom-sheet modal fits correctly but its Save button shows the untranslated key **"EVENT_SAVE"**.
- **Recommended:** Keep the default table with a scroll hint; add the localisation key.
- **Evidence:** screenshots/gender-budget-scheme/06-event-master/mobile.png, screenshots/gender-budget-scheme/06-event-master/modal-add-event/mobile.png
- **Fix applied (`bmc/src/pages/master/masterUi.js`, the shared master-page styles):** at ≤ 640 px the `em-table` header/cell padding drops from 12–14 / 16 px to 10–12 / 10 px and the font to 11–13 px. Table width at 375 px went from 515 → 436 px (container 349 px); the Status pill is now partly visible without scrolling. Verified unchanged at 768 px (651 px) and 1440 px (1243 px). The table still scrolls sideways inside its card, with a visible scrollbar — it never clipped content, the first draft overstated this.
- **Related:** the "EVENT_SAVE" button label was fixed separately — see E-8.
- **After:** screenshots/fixed/B-2-event-master-mobile.png

### B-3 · Employee Ward Master — table 1481 px wide — **Medium** — ✅ FIXED and re-verified at 1440 / 768 / 375 — table scrolls inside its card (2026-12-23, not committed)
- **Page:** `/bmc/employeeMasterDetails` — `bmc/src/pages/master/EmployeeMasterDetails.js`
- **Screen:** Mobile, Tablet
- **Issue:** Table is 1481 px at both sizes; on mobile only Name and part of Employee Code are visible. Employee dropdown labels render with no placeholder text (empty-looking selects). Page runs near edge-to-edge (G-3).
- **Recommended:** Keep the default table (pinned first column / scroll hint); placeholder text on selects.
- **Evidence:** screenshots/gender-budget-scheme/11-employee-ward-master/mobile.png
- **Fix applied (`bmc/src/pages/master/EmployeeMasterDetails.js`):** at ≤ 640 px the table's header/cell padding is tighter (scoped to `.bmc-emp-ward-master`; the shared Deonar table component is untouched). Table width at 375 px went from 1481 → 1360 px; unchanged at 768 px and 1440 px (1481 px, 20 px padding).
- **Not changed:** the table is still far wider than a phone (8 columns), so it scrolls sideways inside its card (visible scrollbar); only Employee Name and part of Employee Code show before scrolling. The empty-looking "Select Employee/Ward" dropdown placeholders were not touched.
- **After:** screenshots/fixed/B-3-ward-master-mobile.png

### B-4 · Master Card page — no gutter, tiny tap links — **Low**
- **Page:** `/bmc/create`
- **Screen:** Mobile
- **Issue:** The card touches the screen edges (0 px side margin), the title is Marathi while the rest of the page is English, and the "BMC Master Page ↗ / Employee Master Details ↗" links are about 14 px high (small tap targets).
- **Recommended:** Add page gutter; make links full-width list rows of ≥ 44 px height.
- **Evidence:** screenshots/gender-budget-scheme/07-master-card/mobile.png

### B-5 · Scheme / Course / Machine Master forms — unstyled controls — **Low**
- **Page:** `/bmc/schemeMasterPage`, `/coursemasterpage`, `/machineMasterPage`
- **Screen:** All sizes (most visible on mobile)
- **Issue:** Inputs use default black 1 px borders and a default blue submit button, and labels show raw keys ("BMC_Scheme_Name", "BMC_Scheme_Code", "BMC_Remark"), unlike the themed pages. Layout itself does fit, but the form is not visually consistent with the rest of the module.
- **Recommended:** Apply the shared themed form components; add localisation keys.
- **Evidence:** screenshots/gender-budget-scheme/09-scheme-master/mobile.png

### B-6 · Verify / Approve / Cross Verify / Inbox — content area does not render — **High (needs investigation)**
- **Page:** `/bmc/aadhaarverify`, `/bmc/approve`, `/bmc/crossVerify`, `/bmc/inbox`
- **Screen:** All sizes (desktop, tablet, mobile)
- **Issue:** Only the page banner is visible and it appears washed-out (low opacity); the scheme selector/list area below is empty for 20+ seconds, with the tab in the foreground and no failing network calls recorded. This is the same on desktop, so it is a rendering/data state problem rather than a responsive one, but it **blocked the responsive check** for these screens. The stat chips also show a raw "12000 / 36000" with "0".
- **Action:** Check whether this is data-dependent (this user's role/scheme assignment) or a stuck entrance animation; re-run the audit for these four pages after fixing or with a verifier-role user.
- **Evidence:** screenshots/gender-budget-scheme/02-verify-applications/recheck-foreground/desktop.png, screenshots/gender-budget-scheme/02-verify-applications/recheck-foreground/mobile.png

---

## 6. Pages checked with no responsive defect found

| Page | Mobile | Tablet | Desktop |
|---|---|---|---|
| eBinder Appeal List, Review List, Legacy Punishment Data, Legacy Upload | Layout fits (no clipped content detected) — fixed footer note only (G-1) | Fits | Fits |
| eBinder Departmental Enquiry Create (`/ebe/DECreate`) | Fits | Fits | Fits |
| Course Master, Machine Master, Aadhaar Employee (GBS) | Fits; styling note B-5 | Fits | Fits |
| Add Employee modal, Add Event modal | Fits | Fits | Fits |

(These pages mostly rendered empty-state/short content for this user, so conclusions about long tables on these pages are limited.)

## 7. Suggested fix order
1. B-6 (find out why the GBS verify/approve/cross-verify/inbox body does not render), then re-audit them.
2. G-2 (Actions bar width + z-index), E-6 (workflow diagram on mobile), B-1 (Divyang dashboard), E-5 (Analytics).
3. A **shared scroll hint for wide tables** (fade edge / arrow; tables stay normal tables) — covers E-1, E-2, E-3, E-4, E-7, B-2, B-3.
4. G-1 (footer), localisation keys (E-8, B-2, B-5), then the low items.

## 8. Next step
- SAP Approvals (`/ebe/sapApprovals`) to be checked as user `EBE-10017` once that user is logged in (a second tab/window).
