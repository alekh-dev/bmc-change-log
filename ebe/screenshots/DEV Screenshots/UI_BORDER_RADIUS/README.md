# E-Binder – consistent border-radius (31-Oct-2026)

**Local only – not committed, not pushed, not deployed.** All screenshots: local build (`yarn start`,
http://localhost:3000, user alekhdev, UAT data). Nothing was submitted.

## Standard used (only values the module already had)
| Component | Radius |
|---|---|
| Inputs, selects, dropdown boxes, textareas, date pickers | 12px |
| Cards, sections, panels, table wrappers, empty-state boxes | 12px |
| Modals, dropdown lists / popups | 16px |
| Buttons (incl. icon buttons) | 8px |
| Items inside lists / menus | 10px |
| Inline alert / error messages | 8px |
| Badges, chips, tags, status pills, count tags | 999px (pill) |
| Circles (avatar, dots, icons) | 50% (unchanged) |
| Table cells / header | 0 (unchanged) |

Left as they are on purpose: accent bars (2–3px), skeleton / shimmer placeholders, progress bars, scrollbars, tooltips,
half-rounded corners (`12px 12px 0 0`, `0 0 12px 12px`), computed values, icon tiles.

## Changes
- Phase 1 – shared components (50 values, 13 files): `ebe-forms.css`, `modal/styles.js`, `ui/CustomTable`, `ui/PremiumDropdown`,
  `ui/MultiSelectDropdown`, `ui/SearchAndFilters`, `ui/EnquiryCard`, `ui/StatusBadge`, `ui/StepDetailCard`, `ui/PreviousStepInfo`,
  `ui/WorkflowTimeline`, `ui/ModernDatePicker`, `ui/FormComposer`.
- Phase 2 – pages (147 values, 33 files): DE / PE / Appeal / Review / DE Ready lists, DE and PE detail, Employee Add / Details,
  PE create, PE summary popup, modals (customModal, ActionComment, ReportSubmission, Testcard, Chargesheet), Analytics,
  Legacy, Workflow diagram, SAP approvals, Employee Master, Chargesheet Tracker and small shared forms.
- Follow-up: the filter pills (All / Open / Legacy Live Cases) on PE List, Appeal List and DE Ready List stay on one line
  (`white-space: nowrap`, the pill row does not wrap) – before, text broke into 2–3 lines and the pills became tall ovals.
- Checks: eslint – no new errors (2 old `localStorage` errors in AnalyticsPage existed before); jest 133/133; every changed
  line was checked to differ only in its border-radius value.

## Screenshots (one folder per screen)
| Folder | Screen (localhost) |
|---|---|
| 01_Home_card | /digit-ui/employee (E-Binder card) |
| 02_DE_List | /ebe/DEList (Filters open) |
| 03_DE_Detail | DE 017652 > employee 8955901 |
| 04_DE_Case_Hearing_modal | DE 017652 > Actions menu, Case Hearing modal, dropdown open |
| 05_PE_List | /ebe/PEList (+ filter pills on one line) |
| 06_PE_Detail | PE Z1-ENQ-2026-10-31-001957 |
| 07_Employee_Master | /ebe/master/employees + Add Employee modal |
| 08_Appeal_List | /ebe/AppealList (+ filter pills) |
| 09_Analytics | /ebe/analytics |
| 10_Legacy | /ebe/legacy-equ |
| 11_Workflow_diagram | /ebe/workflow-diagram |
| 12_PE_Create | /ebe/PECreate |
| 13_DE_Ready_List | /ebe/DECreate (filter pills) |

File names: `BEFORE_*` = old code, `AFTER_phase1_*` = after shared components, `AFTER_phase2_*` = after pages.

## Follow-ups (same day)
- **Role fixes (phase 2b/2c, 27 values):** standard values used on the wrong component – e.g. Employee Master text boxes 8px
  -> 12px (now same as its dropdowns), search inputs 8px -> 12px, table wrappers 16px -> 12px, `utils.js` modal 8px -> 16px,
  Legacy "Download CSV" button 12px -> 8px (a phase-2 slip). Every changed line re-checked: only the radius differs.
- **Toolbar wraps when it does not fit:** the list toolbar row (search, FILTER pills, status, dates, records count) on DE List,
  PE List, DE Ready List, Appeal List and Review List wraps whole items to a second line (`flex-wrap`); desktop 1600px keeps
  one line where it fits (PE List only moves "Showing … Records" to line 2).
- **Mobile layout:** PE List, DE Ready List and Review List now use the same breakpoints the DE List / Appeal List pages
  already had (`@media` 1024 / 768 / 480px, `de-*` classes): page header stacks with a full-width button, stat cards go
  2 -> 1 per row (block-wise), filter bar / pills / date fields wrap, search full width. Table pagination wraps on phones.
- Checked at 390px (phone) and 1600px (desktop) on all five lists: no sideways page scroll, nothing past the right edge
  (tables scroll inside their own card, as before). Screenshots: `AFTER_responsive_mobile_390px*`, `AFTER_responsive_desktop_1600px*`
  in 02, 05, 08, 13, 14 folders.
