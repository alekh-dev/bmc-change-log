# EBE Module – Change Request Log

**Project:** BMC – Enquiry Binder (EBE)
**Module:** `frontend/micro-ui/web/micro-ui-internals/packages/modules/ebe`
**Backend:** `ebinder-v1`
**Date:** 2026-10-12 (updated 2026-10-13)

| Date | Work | Where in this file |
|---|---|---|
| 12-Oct-2026 | Original work (commit `e64beb5ca`) | Sections 1 – 17 |
| 13-Oct-2026 | Group A and Group B items, bug fixes and testing | **Simple item-by-item summary: right below.** Technical notes: section 18 |

## Summary of 13 October 2026 — item by item

**In one line:** Group A is finished, 12 of the 14 Group B items are finished, the build errors from 12 October are
fixed, and the Marathi / raw-label problem is fixed. Nothing has been pushed. Nothing has been tried on a live
screen after login (see "Remaining issues" at the end).

**How to read this:** "Testing" means automated tests, checks against a test database, and a build. It does not
mean someone clicked through the screen.

**Status words used in the tracker:**

| Status | Meaning | What this file says about it |
|---|---|---|
| Dev Completed | Code is done and tested by tests; not yet tried live | What was done, and what is still to check |
| Open / BE Pending | Not finished | What is blocking it |
| Not Required | No work is needed | The decision and the reason (see "Items marked Not Required") |

**Totals (tracker):** 53 items Dev Completed · 11 Open · 2 Backend Pending · 2 Not Required.
**Automated tests now passing:** backend 165 · EBE screens 61 · translation library 5.

### A. Training Suggestions items

#### TS-003 — Chief Enquiry Officer can manage employees
- **Done:** The Chief Enquiry Officer can add employees even after the list is locked, and can correct an employee's
  Department, Designation and mobile number (for example after a transfer). Other roles keep the access they had.
- **Testing:** Role tests; full build.
- **Bugs fixed:** The first version took the Add button away from every other role. Department, Designation and
  mobile number stayed greyed out even for the Chief Enquiry Officer.
- **Remaining:** The role `CHIEF_ENQUIRY_OFFICER` still has to be created in HRMS.

#### TS-012 — SMS along with the chargesheet email
- **Done:** The accused employee now gets an SMS when the chargesheet is issued, as well as the email.
- **Testing:** 3 tests; the mobile-number lookup was run on a test database.
- **Bugs fixed:** None.
- **Remaining:** The SMS text may need approval from the SMS provider. A real SMS has not been sent.

#### TS-013 — Enquiry Officer sees only his or her own Departmental Enquiries
- **Done:** An Enquiry Officer sees every Preliminary Enquiry but only the Departmental Enquiries assigned to him or
  her. The officer is matched by the mobile number, email or name entered in Case Assigning. The Appeal and Review
  lists follow the same rule.
- **Testing:** 9 tests; the lookup was run on a test database and returned exactly the assigned cases.
- **Bugs fixed:** The first version could never find the officer (it compared the wrong field). The Appeal and Review
  lists were not limited at all.
- **Remaining:** The role `ENQUIRY_OFFICER` has to be created in HRMS. The officer's mobile or email must match what
  was typed in Case Assigning.

#### TS-018 — Name and Designation of Appeal Authority 1 and 2
- **Done:** The second Appeal Authority is now saved and shown. The screen was already built, but the backend was
  throwing the second authority away.
- **Testing:** 2 tests; saving was run on a test database.
- **Bugs fixed:** Appeal Authority 2 was lost on saving.
- **Remaining:** None known.

#### TS-023 and TS-024 — Marathi in the Charge Sheet dropdowns, alerts and messages
- **Done:** Dropdown lists, headings and search in the Charge Sheet forms follow the selected language. Alert and
  confirmation messages were checked: of 99 alert / confirmation boxes, 94 already used translation labels. The other
  5 (the "remove this dispatch / acknowledge / reply / extension / review entry?" questions) and two error texts
  ("Invalid date format", "Error viewing case details") were written as plain English and could never change language.
  They now use labels.
- **Testing:** 5 tests that draw the dropdowns with Marathi text; 1 new test that fails if any alert or confirmation box
  uses plain English text (it fails on the old file and passes now).
- **Bugs fixed:** The dropdowns were never given the translation function. Typing in a dropdown's search box crashed
  it. Seven messages could not be translated.
- **Why the backend status is "Not Required":** no backend code is involved. The Marathi wording is data on the
  localisation server. Designation and Department lists are complete there (557 and 101 rows); some charge names are
  not (see TS-064). The wording for the seven messages is in `ebinder-v1/migration/localisation`, not yet uploaded.
- **Remaining:** Upload the label text. Not tried on a live screen. The file-upload helper still shows its own English
  error text ("File upload failed") in one place that has no translation function.

#### TS-026 — One Hearing for several employees
- **Done:** Several employees can be selected, and the hearing is saved for each of them. The backend also needed a fix
  (this item's note in the sheet says "FE + BE").
- **Testing:** 5 tests for the several-employee save (including the case where one employee fails and the others still
  save); 2 new backend tests for the first hearing's date.
- **Bugs fixed:** The first version showed the multi-select but saved only one employee. **The date typed on the first
  hearing form was never saved:** that form sends it as "caseReceieveDate", the later hearings send "caseHearingDate",
  and the backend only understood the second name. Both are accepted now. This also fixes the empty first-hearing date
  in the hearing table (TS-047) and in edits to imported live cases.
- **Why the backend status is now "Completed":** the backend code did change (the date fix above).
- **Remaining:** Not run on a live workflow. Hearings already saved before this fix still have no date for the first
  hearing; they have to be corrected by hand or re-entered.

#### TS-030 — Extension routing from Level 3 to Level 2 / 1
- **Done:** Nothing today.
- **Remaining:** Needs the workflow definition (same reason as TS-032 and TS-049).

#### TS-032 — Level 2 verification, Level 1 / 1A authorisation, tell the lower levels
- **Done:** After a PE report verification, Level 3 is notified. After a PE authorisation, Level 2 and Level 3 are
  notified. The real PE workflow was read from the server (tenant `mh`) and compared with the requirement.
- **What the server has today:** Level 2 can verify (so that part already matches). The "Authorize" step can be done by
  Level 1A and Level 2, but **not Level 1**, and Level 2 should not authorise.
- **Prepared, not applied:** `ebinder-v1/migration/workflow/update_pe_authorize_roles.sh` changes "Authorize" to
  Level 1 and Level 1A (plus the admin roles every action already has). It shows the change first and sends it only
  when run with `APPLY=yes` and an admin token. A copy of the definition as read is in the same folder.
- **Testing:** 6 tests for the notifications. The script's dry run was run against the dev server and showed exactly
  one change. The apply step has not been run.
- **Decision (13-Oct):** Level 2 loses the right to authorise; authorisation belongs to Level 1 and Level 1A.
- **Remaining:** Someone with an admin login has to run the script with `APPLY=yes` and an admin token. An undo option
  (`RESTORE=`) is included. This cannot be done from the development machine because it has no admin login.

#### TS-033 — Notifications and reminders
- **Done:** Reminders are switched on. Two unused listeners that only wrote messages into the log were removed.
  Reminders that were already sent are now remembered.
- **Testing:** 4 tests; the new table was tested on a test database.
- **Bugs fixed:** After every restart, all overdue reminders would have been sent again.
- **Remaining:** A real SMS / email test.

#### TS-042 — "Others" with typed text for Department and Designation
- **Done:** Every Department and Designation dropdown now has an "Others" choice with a text box. This covers the
  Competent Authority designations (7.8 Order, Show Cause, 7.8 Dispatch, Remarks SDE, Case Assigning officers, Report
  sanctioned by CA), the PE approval screens, Create DE (Ordering / Sanctioning authority), PE Department, and
  Department / Designation in PE update, DE update and Add Employee.
- **Testing:** 9 new tests (pick a name, pick "Others", type text, saved typed value reopens correctly, SAP value still
  shown, and every screen uses the new dropdown). All 72 module tests pass.
- **Bugs fixed:** None new. Until the text is typed the value stays empty, so the word "Others" is never saved.
- **Left as they are on purpose:** the Dispatch department (it picks from the case's own departments), the Inbox filter
  and the Chargesheet Tracker list.
- **Remaining:** Not checked in the browser. No backend change was needed.

#### TS-044 — FFDE case closes on punishment code 2, 20, 23 or 25
- **Done:** After a 7.8 Order with one of these codes, only "Case Close" is offered.
- **Testing:** 8 tests.
- **Bugs fixed:** None.
- **Remaining:** Works only if the workflow offers Case Close at that point.

#### TS-047 — Hearing table: Case Hearing Date before Next Hearing Date
- **Done:** The column order was already in the code from 21 September.
- **Bugs fixed:** The first hearing's date was never saved by the backend, so that column was empty for the first hearing. Fixed together with TS-026.

#### TS-049 — Punishment Order and 7.8 Order for Level 3 as well
- **Done:** The live workflow (Appeal-Review-Service, tenant `mh`) was read and compared with the requirement. **Level 3
  can already do Punishment Order and 7.8 Order**, along with Level 1 and Level 2. Only **Level 1A is missing**.
- **Prepared, not applied:** `ebinder-v1/migration/workflow/update_punishment_order_roles.sh` adds Level 1A to
  PUNISHMENT_ORDER (two places), PUNISHMENT_ORDER_REVIEW, REVIEW (the 7.8 Order) and REVIEW_FFDE. It removes nothing,
  shows the change first, saves a backup and has an undo option. The dry run was tested on the shared server.
- **Remaining:** An admin has to run it with an admin token. PUNISHMENT_ORDER_FFDE is not in this workflow on the
  server, so it is not changed. No code change was needed.

#### TS-050 — Reject Appeal asks for the Appeal Order number and date
- **Done:** Reject Appeal now asks for the order number and date, like Accept Appeal. Both are saved.
- **Testing:** 6 tests; the saving was run on a test database.
- **Bugs fixed:** The order number and date entered on Accept Appeal were not being saved either.
- **Remaining:** None known.

#### TS-054 — Date of Retirement in Add Employee
- **Done:** The backend now sends each charged employee's date of retirement.
- **Testing:** Run on a test database with sample employees.
- **Bugs fixed:** The existing query looked at the IO/EO officer's record, not the charged employee's.
- **Remaining:** None known.

#### TS-056 — Chargesheet email link does not open
- **Done:** Found the cause in the code (it was not reproduced on the live server). The email said "Please find
  attached" but **nothing was attached**. When the signed download link could not be made, the mail carried a link to the
  cluster's own address (`http://egov-filestore:8080/...`), which cannot open from an employee's personal email.
- **Now:** The PDF is attached to the mail. The text carries a link only if it is a public address; an internal address
  is left out. The text says "attached" only when a file is attached.
- **Testing:** 4 new backend tests (internal / public addresses, email text). 171 backend tests pass.
- **Remaining:** To be checked on the server: that the mail service delivers the attachment, and that the signed link
  from the file store uses a public host (if it uses an internal one, only the attachment is sent).

#### TS-057 — Delay from the Final Hearing Date to the PO Report Date
- **Done:** The PO Report form shows the delay in days.
- **Testing:** 4 tests.
- **Bugs fixed:** My first version was placed where it would have crashed the form. It was caught by checking the
  code and moved.
- **Remaining:** None known.

#### TS-059 — Nickname from the employee API
- **Done (part):** The employee name is now built in one place on all 9 screens that fetch the employee. A missing
  middle name no longer shows "undefined" or "null" or leaves a double space. If First, Middle and Last name are all
  empty, a nickname is used when the API sends one.
- **Testing:** 4 new tests. All 76 module tests pass.
- **Remaining:** The real employee API was not available, so it is **not confirmed** that a nickname is sent, or under
  which field name. Someone who can see the API response has to confirm it; another field name is a one-line change
  in `utils/employeeName.js`.

#### TS-060 — Mark SDE or FFDE in the Remarks when submitting to DE
- **Done:** The "Submission for DE" step has a required SDE / FFDE choice. The choice is written at the start of the
  Remarks, for example "SDE - remark".
- **Testing:** 5 tests.
- **Bugs fixed:** None.
- **Remaining:** I assumed one mark for the whole step, not one per employee. Please confirm.

#### TS-061 — Edit and save the Subject on Create DE
- **Done:** Nothing needed. It was already in the code from 24 September. The tracker was corrected.

#### TS-062 — Subject can differ for SDE and FFDE
- **Done:** Each Departmental Enquiry already keeps its own subject. A short note was added on the screen.
- **Testing:** Code check only.
- **Remaining:** I read this as "the two enquiries may have different subjects", not "two subject boxes". Please
  confirm.

#### TS-063 — Ordering and Sanctioning Authority designations on Create DE
- **Done:** Two new dropdowns. When a PE continues to a DE, they are filled from the PE Final Approval form. They
  are saved with the DE.
- **Testing:** 4 tests; the lists and the saving were run on a test database.
- **Bugs fixed:** None.
- **Remaining:** The Departmental Enquiry edit screen does not show them yet. The new label needs a Marathi /
  English text on the server.

#### TS-064 — All charges in Marathi in the Chargesheet form
- **Done:** The screen already shows the Marathi text of a charge when a Marathi row exists (TS-023). What was missing
  was the Marathi text itself. All 42 charges in the charge master and their 6 headings (48 texts) now have a draft
  Marathi row in `ebinder-v1/migration/localisation/ebe_charges_marathi_DRAFT.json`. `upload_labels.sh` now takes a
  `FILE=` setting so this file can be uploaded.
- **Testing:** The file was checked against the charge master seed: all 48 texts are covered, none extra.
- **Remaining:** The Marathi wording was written by the developer and **must be checked by the department**. An admin
  has to upload it. Charges added to the live master after this seed are not in the file.

#### TS-065 — Sub Department optional in Dispatch
- **Done:** Dispatch can now be submitted without a Sub Department.
- **Testing:** Code check; the database column was confirmed to allow empty.
- **Bugs fixed:** None.

#### TS-066 — New form: 7.8 Report Dispatch Details (FFDE)
- **Done:** A new form with Dispatch No., Date of Dispatch, Designation of CA, Name of CA (optional) and Remarks. It
  appears before the 7.8 Order for one employee's case and is saved per employee.
- **Testing:** 14 tests; the new table, saving and reading were run on a test database.
- **Bugs fixed:** On the main enquiry view the details could have been saved for the wrong employee. The form is
  now offered only on one employee's case. The first version also drew an empty form (it was wired to the wrong
  form table), which would have blocked the 7.8 Order. An independent review caught it before the commit; a new test
  now checks every popup form is wired correctly.
- **Remaining:** It is not a workflow step, so it has no row of its own in the timeline and no roles of its own.

#### TS-067 — 7.8 Order: remove Dispatch No. and Date
- **Done:** The two fields were removed from the 7.8 Order. Order No. and Order Date now come first. The stored
  record still gets a dispatch number and date, taken from the new 7.8 Report Dispatch form.
- **Testing:** 4 tests.
- **Bugs fixed:** Two empty dispatch columns were left in the 7.8 table. They were removed.
- **Remaining:** If the dispatch form was not filled, the dispatch number is blank.

#### TS-068 — FFDE Punishment Order: Order No. and Order Date
- **Done:** Labels renamed. Order No. and Order Date are filled from the Final Enquiry Report Approval order.
- **Testing:** 4 tests; the saving was run on a test database.
- **Bugs fixed:** The punishments entered on this form were never saved at all.
- **Remaining:** The auto-fill uses fields that change request CR-010 marks for removal.

#### Items that were checked and needed no backend work
| Item | What it is | Result |
|---|---|---|
| TS-038 | Rename to "Order/Punishment Order" | Screen only |
| TS-039 | "3 of 5 steps completed" in the timeline | Screen only |
| TS-040 | Show Enquiry Type FFDE / SDE | Already saved by the backend |
| TS-041 | Stipulated period defaults | Already saved by the backend |
| TS-045 | Enquiry Officer / Presenting Officer labels | Screen only |
| TS-046 | Case Hearing 1, 2, 3 | Already saved by the backend |
| TS-048 | Acknowledgement date and delay | Already saved by the backend |
| TS-051 | Appeal order description list | Already saved by the backend |
| TS-055 | Statement date optional | The backend has no rule requiring it |
| TS-058 | Rename "Enq Report Submission/CA first approval" | Screen only |

#### Items marked "Not Required" in the tracker
No work is done on these. The reason is the department's decision, taken from the Training Note in the tracker.

| Item | What was asked | Status | Reason (simple) |
|---|---|---|---|
| TS-025 | Pension Check option for FFDE, like SDE, in the Charge Sheet | Not Required | The pension rule applies only to retired employees, so FFDE does not need this option. |
| TS-043 | Restrict SDE punishment codes to 2, 3, 4, 7, 20, 22, 24, 25, 48 | Not Required | The department decided to keep all punishment codes, so no restriction is added. |

Recorded on 14-Oct-2026. If the department changes either decision, the item goes back to Open.

#### Items that could not be worked on today
| Item | What it is | Why |
|---|---|---|
| TS-005 | DE resubmission option | Waiting for the Enquiry Department to confirm |
| TS-007, TS-008, TS-009, TS-052 | SAP integration | Needs SAP details and decisions |
| TS-053 | Stage-wise reports with SAP report | Large task; depends on SAP |
| TS-056 | Chargesheet email link does not open | Code fixed (see TS-056); to be checked on the server |
| TS-059 | Nickname from the employee API | Name built in one place; the real API field name is still to be confirmed |
| TS-064 | All charges in Marathi | Draft Marathi text ready; the department must check it and an admin must upload it |

### B. Change Requests (CR) — fixes made today
The change requests were first worked on 12 October (sections 1 to 17). Today only their problems were fixed. The
new screens for most of them are still not built.

| CR | Fixed today | Still missing |
|---|---|---|
| CR-001 Reverse a closure | The DE page no longer crashes. The reversal is recorded only if the workflow accepts it. | The `REVERSE_CLOSURE` step in the workflow. The two-step Level 1 → Level 2 approval. |
| CR-002 Hearing notification log | A failed SMS / email is now logged as failed (it was always logged as sent). | The screen that shows the log. |
| CR-003 Punishment Order document | The uploaded file is now saved for SDE, FFDE and the punishment review. | The upload fields on the screens. |
| CR-006 Report sent to employees | Each employee's row keeps its own employee code. | The checkbox screen. |
| CR-007, CR-010, CR-012 New acknowledgement fields | The new fields are now saved. | The screens. |
| CR-011, CR-013, CR-014 "Once per department" forms | A second submission now updates the same record instead of adding a duplicate. | The screens. |
| CR-004, CR-005, CR-008, CR-009 | Nothing today. | The screens and the timeline order. |

### C. Fixes that affect the whole project

#### Build errors left from 12 October
The backend did not compile (errors in 7 files), one database script failed, and three screens crashed. All fixed.
The backend now builds and passes all its tests. Five new database scripts were added today and all run.

#### Marathi and raw label names (such as EBE_PE_TITLE)
- **Problem:** With Marathi selected, screens showed label names instead of text, in every module.
- **Cause:** The browser keeps translations for 24 hours. A module's text could expire while the app still believed
  it was stored, so it never fetched it again. It worked one day and broke the next.
- **Fix:** The app now fetches a module again when its stored text has expired. Tested in a real browser on the
  login page: the text came back in Marathi after the stored text was deleted.
- **Also fixed:** The city dropdown showed `CMN_NOOPTION`. It now shows "No option found".
- **Remaining:** About 126 labels have no text on the server in any language. The text (English and Marathi) and an
  upload script are ready in `ebinder-v1/migration/localisation/`, but nothing has been uploaded. The department
  should check the Marathi wording first.

### D. Remaining issues
1. **No screen after login was clicked through.** The test setup talks to a shared server that runs the old
   backend, and login needs a user and a captcha. Someone should try the screens on a server with the new backend.
2. **Roles to create in HRMS:** `CHIEF_ENQUIRY_OFFICER` and `ENQUIRY_OFFICER`.
3. **Workflow changes to apply** for TS-030, TS-032, TS-049 and CR-001. The definitions can be read from the server
   (tenant `mh`); the TS-032 and TS-049 changes are prepared as scripts and wait for an admin token. TS-030 and CR-001
   need new workflow steps whose design has to be agreed first.
4. **Labels to upload** (see above), including the draft Marathi charges (TS-064).
5. **Decisions needed:** TS-060 and TS-062 (is my reading right?). TS-042 is now done on every Department / Designation dropdown.
6. **Old problems, not touched:** the Remove button in the punishment table calls a function that does not exist;
   the database script for the SDE order table does not match the real table; one unused query is broken.
7. **Change-request screens** (CR-002 to CR-014) are not built.

### E. Commit status
All of today's work is committed on the local branch `alekhdev`, in a few commits (translation fix, backend, screens,
documentation). **Nothing has been pushed.** Three generated Excel test files in `ebinder-v1/legacy-migration/templates/`
and the deleted "Change Requests" CSV were left out on purpose.

*The detailed technical notes for the same work are in sections 18.1 to 18.12 further down.*

---

## 1. Master Data – Employee Details (TS-003) (DEV DONE – not yet tested in browser)

**Requirement:** In case of an employee transfer or addition of a new employee, access to add/update Designation and employee details should be provided to the Chief Enquiry Officer.

### 1.1 New role code
- File: `src/utils/roleMapper.js`
- Added `CHIEF_ENQUIRY_OFFICER ↔ CEO_OFFICER` bidirectional mapping.
- Added helper `isChiefEnquiryOfficer()`.

### 1.2 Access rule (reworked 13-Oct-2026)
The first version disabled Add/Edit for every role except the Chief Enquiry Officer,
which would have stopped all existing users from adding employees. It now works as:
- Other roles keep the Add/Edit access they had before this change.
- The Chief Enquiry Officer can **also** add/update employees after the roster is
  locked for other roles (chargesheet started / PE finally approved).

| File | Change |
|---|---|
| `src/pages/employee/DEUpdateDetail.js` | "Add IO/EO" button always enabled again; `EmployeeAdd.AddOption = (!isFromPE && !isChargesheetStarted) \|\| canManageEmployees` |
| `src/pages/employee/PEUpdateDetail.js` | "Add IO/EO" button always enabled again; `config`/`onAddEmployeeClick` on `isEditable \|\| canManageEmployees`; `AddOption = !isFinallyApproved \|\| canManageEmployees` |
| `src/pages/employee/DeptEnquiryMain.js` | Gate removed — back to `AddOption={true}` |
| `src/Module.js`, `src/components/EBECard.js` | `CHIEF_ENQUIRY_OFFICER` added to the roles that can open the EBE module |
| `src/pages/employee/index.js` | `CHIEF_ENQUIRY_OFFICER` added to `PECreateRoles` / `DECreateRoles` |

### 1.3 Verification (pending)
- CEO → can add employee + set Designation even after the roster is locked.
- Other roles → same behaviour as before this change.
- **Blocker:** `CHIEF_ENQUIRY_OFFICER` must be created in HRMS/access-control and assigned.
- Not verified: whether the backend accepts employee edits in the locked states.

---

## 2. PE/DE Visibility – Enquiry Officer (TS-013) (DEV DONE – not yet tested in browser)

**Requirement:** The Enquiry Officer should be able to view all PEs Zone-wise, along with only those DEs that are marked/assigned to their name in the application (Case Assigning).

**Status:** Code complete; backend builds and unit tests pass. Not yet tested in a browser.
**Blocker (environment, not code):** the `ENQUIRY_OFFICER` role must be created in HRMS/access-control and assigned.

### 2.1 New role code (DONE)
- File: `src/utils/roleMapper.js`
- Added `ENQUIRY_OFFICER ↔ EO_OFFICER` bidirectional mapping.
- Added helper `isEnquiryOfficer()`.
- Role code used: `ENQUIRY_OFFICER` (short form `EO_OFFICER` also accepted). Change the constant here if your deployment uses a different code.

### 2.2 Backend scoping (rewritten 13-Oct-2026)
The first version matched the officer's employee code against `empid`. That column
holds the **charged employee**, and the Enquiry Officer is saved in Case Assigning
only as typed text (name, mobile number, email), so the filter could never match.

- `ebinder-v1/src/main/java/digit/repository/querybuilder/CaseAssignmentQueryBuilder.java`
  - `getAssignedDeEnqCodesQuery(mobileNumber, email, name, …)` — matches
    `eg_ebinder_case_assignment.mobile_number_eo`, `email`, `name_of_enquiry_officer`
    and `eg_ebinder_case_assignment_empwise.enqofficername` (case-insensitive, trimmed).
- `ebinder-v1/src/main/java/digit/repository/DeEnquiryRepository.java`
  - `getAssignedDeEnqCodes(mobileNumber, email, name)`.
- `ebinder-v1/src/main/java/digit/service/DeEnquiryService.java`
  - `getDeDetails` restricts the DE **list** call (no `enqId`) when the logged-in user
    has `ENQUIRY_OFFICER` / `EO_OFFICER` and none of: `LEVEL_1_OFFICER`,
    `LEVEL_1A_OFFICER`, `LEVEL_2_OFFICER`, `LEVEL_3_OFFICER`, `CHIEF_ENQUIRY_OFFICER`,
    `EBE_DEPT_USER`, `SUPERUSER`.
  - Decided from `RequestInfo.userInfo` on the server, so it cannot be skipped from the browser.
  - Assignment rows carry the workflow business id (`<DE code>` or `<DE code>-<empCode>`);
    both forms are matched against the DE code.
  - An officer with no matching assignment sees an empty DE list.
- `ebinder-v1/src/main/java/digit/web/models/GetDeRequest.java` — `empId` field kept
  (still triggers the restriction if sent), but the UI no longer sends it.

### 2.3 Frontend
- `src/utils/roleMapper.js` — `isEnquiryOfficer()` and new `hasRestrictedDEList()`
  (same role rule as the backend; used only to show the banner).
- `src/pages/employee/DEList.js` — always requests `{ type: 1 }`; banner shown when
  `hasRestrictedDEList()` is true; banner text goes through `t()`.
- `src/pages/employee/PEList.js` — banner only (PEs are never restricted).
- `src/Module.js`, `src/components/EBECard.js` — `ENQUIRY_OFFICER` can open the EBE module.
- Also in these two list pages: status filter labels are wrapped in `t()`, and the
  record-type options use the keys `EBE_SYSTEM` / `EBE_LEGACY_LIVE` (localisation rows needed).

### 2.4 Verification (pending)
1. Create role `ENQUIRY_OFFICER` and assign it to the officer.
2. The officer's login **mobile number or email must match** what was entered in Case
   Assigning (name match is the fallback).
3. Officer → DEList shows only assigned DEs; PEList shows all PEs; banner on both.
4. Officer who is also Level 1/1A/2/3 → full DE list, no banner.

Related files not listed before: `V20261012000000__eBinder_Enquiry_Officer_Role_seed_ddl.sql`
(role seed, now guarded so it cannot block later migrations) and
`ebinder-v1/migration/ENQUIRY_OFFICER_ROLE_API.sh` / `.txt` (register the role by API).

---

## Test data needed

| Item | Value | Source |
|---|---|---|
| Enquiry Officer employee code | `?` | user |
| Enquiry Officer roles | `?` | `Digit.UserService.getUser().info.roles.map(r => r.code)` |
| A DE enquiry code assigned to that officer | `?` | user |
| A DE enquiry code NOT assigned to that officer | `?` | user (control) |

---

## 3. Charge Sheet Form – Marathi language support (TS-023, TS-024) (DEV DONE – not yet tested in browser)

**Requirement:** When the user changes the language using the language dropdown, all
dropdown listing text should display in Marathi. Selecting Marathi must also switch
alert messages and error messages to Marathi.

**How i18n already works in this app** (`LocalizationService`, `service.js`):
- `changeLanguage(locale, tenantId)` fetches translations from the localization API
  for the new locale (e.g. `mr_IN`), caches them, calls `i18next.changeLanguage()`,
  and persists `Employee.locale` / `Citizen.locale` in storage.
- `t(key)` resolves a key against the active locale's resources.
- Alerts/errors already use `t(...)` / `i18next`, so they translate automatically once
  Marathi resources exist — **no code change required for those**.

### 3.1 Root cause found
The three Charge Sheet dropdowns rendered hardcoded English `option.label` /
`option.name` text directly instead of running it through `t()`:
- `PremiumDropdown.jsx` — already called `t(label)` on every option (line 174, 90, 85).
- `MultiSelectDropdown.jsx` — rendered `option.label || option.name || option.toString()`.
- `ModernMultiColumnDropdown.jsx` — rendered `option[key]` raw in cells, headers, and placeholder.

### 3.2 Fix applied
- `src/components/ui/MultiSelectDropdown.jsx`
  - Added `t = (text) => text` prop.
  - Added `getOptionText(option)` = `t(option?.label || option?.name || option)`.
  - Option rows, chips, and the search filter now all use `getOptionText`.
- `src/components/ui/ModernMultiColumnDropdown.jsx`
  - Added `t = (text) => text` prop.
  - Added `getOptionText(option)` = `displayKeys.map(key => t(option[key])).join(' - ')`.
  - Cells, headers, placeholder, selected text, and the search filter now all use `t()`.

### 3.3 Call sites now pass `t` (completed 13-Oct-2026)
On 12-Oct the dropdowns accepted a `t` prop but no screen passed it, and the
multi-column list cells still rendered raw text. Completed on 13-Oct:
- `src/components/ui/ModernMultiColumnDropdown.jsx` — list cells, selected text,
  placeholder and search all go through a safe `tr()` helper.
- `src/components/ui/MultiSelectDropdown.jsx` — `getOptionText` moved above its first
  use (typing in the search box used to crash).
- Both use `t(text, { nsSeparator: false })` so option text containing ":" is not cut.
- `t={t}` passed at 7 call sites: `modal/ChargesheetAcknowledgement.js` (3),
  `modal/FileUploadModalForm.js` (1), `modal/ReportSubmission.js` (3).

### 3.4 Remaining dependency (data, not code)
Marathi translations must exist in the localization master for the EBE module keys
(e.g. `EBE_CHARGE_SHEET_*`, `CHARGE_NAME_*`, `PUNISHMENT_*`). If a key is missing,
`t()` falls back to the key string itself. Confirm the `mr_IN` locale rows are
loaded for the EBE module via `EBE_CREATE_DE_TITLE` etc. — the same keys used in
section 1/2.

### 3.5 Verification
1. Open the Charge Sheet form.
2. Switch language dropdown to **Marathi**.
3. Every dropdown listing text renders in Marathi (not English).
4. Alert messages and error messages render in Marathi.
5. Switch back to English → everything reverts.

---

## 4. Hearing – Multiple Employees (TS-026) (DEV DONE – not yet tested in browser)

**Requirement:** During the Hearing process, the user should be able to select
multiple employees, as the Hearing Form is the same for all employees.

### 4.1 Root cause
`caseHearingEnquiry` (and `nextCaseHearingEnquiry`) were **missing entirely**
from `EMPLOYEE_SELECTION_CONFIGS`, so no employee selection showed on the Hearing
form at all.

### 4.2 Fix applied
- `src/components/modal/utils.js` — added to `EMPLOYEE_SELECTION_CONFIGS`:
  - `caseHearingEnquiry`: `showEmployeeSelection: true, selectionPosition: "header", selectionMode: "multi"`
  - `nextCaseHearingEnquiry`: same.
- The render path already existed: `EmployeeSelectionHeader` renders
  `MultiSelectDropdown` with `mode={selectionMode}` and
  `showSelectAll={mode === "multi"}`, so multi-selection works out of the box.
- ESLint clean on `utils.js` and `ChargesheetAcknowledgement.js`.

### 4.3 Per-employee save (added 13-Oct-2026)
The config change alone only showed the multi-select; the submit still saved one
hearing row for one employee. Added in `src/components/Workflow.js`:
- For `CASE_HEARING` / `NEXT_CASE_HEARING`, when **more than one** employee is selected,
  the form is submitted once per employee (business id `<DE code>-<empCode>`,
  `employeeCode` set), then the workflow is moved for that employee. Same pattern as
  the existing Dispatch batch.
- Continues past failures and shows how many succeeded and which employee codes failed
  (`WF_HEARING_ALL_SUCCESS` / `WF_HEARING_PARTIAL_FAILURE`, English default text).
- With zero or one employee selected the original single submit is unchanged.
- No backend change.

### 4.4 Verification (pending)
1. Open a DE enquiry → **Hearing** action → select several employees → fill → Submit.
2. One row per employee in `eg_ebinder_case_hearing`; each employee's workflow moves.
3. An employee who is not at the hearing stage is reported as failed; the others are saved.

---

## 5. Reverse mistaken PE/DE closure (CR-001) (IN PROGRESS – workflow action not configured)

**Requirement:** If a PE is mistakenly closed for a particular employee, an option
should be provided to reverse the PE closure. The reversal requires authorization
from Level 1 and Level 2. The same option must be provided for SDE and FFDE when
they are mistakenly marked against any employee.

### 5.1 Root cause
No reversal feature existed anywhere in the codebase. The close action
(`CASE_CLOSE`) had no reverse path, and no role check for Level 1/Level 2 existed.

### 5.2 Backend (DONE)
- `ebinder-v1/src/main/resources/db/migration/main/V20261012000001__eBinder_Closure_Reverse_ddl.sql`
  - Adds `reversed`, `reversed_by`, `reversed_time`, `reversal_remarks` to
    `eg_ebinder_pe_closures` and `eg_ebinder_case_close` (preserves the original
    close audit trail).
- `ebinder-v1/src/main/java/digit/service/PeEnquiryService.java`
  - `reversePeClosure(PeClosure)` → pushes `reverse-pe-closures` to Kafka.
  - `triggerReverseClosureWorkflow()` → calls `WorkflowService` with `REVERSE_CLOSURE` action (businessService: `PE-Service`).
  - `sendReversalNotification()` → notifies **Level 3** (lower level) via `EBinderAppNotificationService`.
- `ebinder-v1/src/main/java/digit/service/ChargeSheetService.java`
  - `reverseCaseClose(Map)` → pushes `reverse-de-case-close` to Kafka.
  - `triggerReverseClosureWorkflow()` → calls `WorkflowService` with `REVERSE_CLOSURE` action (businessService: `DE-Service`).
- `ebinder-v1/src/main/java/digit/web/models/PeClosure.java` / `CaseClose.java`
  - Added reversal fields.
- `ebinder-v1/src/main/java/digit/web/controllers/PeEnquiryController.java`
  - `POST /ebinder-v1/peEnquiry/_reverseClosure` — Level 1/Level 2 gate, else 403.
  - `POST /ebinder-v1/deEnquiry/_reverseClosure` — same gate, else 403.
  - `isAuthorizedForReversal()` helper checks `LEVEL_1_OFFICER` / `LEVEL_2_OFFICER`.

### 5.3 Authorization & Verification Flow
| Level | Role | Action |
|-------|------|--------|
| Level 1 | `LEVEL_1_OFFICER` | **Authorize** - initiates reversal via API |
| Level 1A | `LEVEL_1A_OFFICER` | **Authorize** - initiates reversal via API |
| Level 2 | `LEVEL_2_OFFICER` | **Verify/Approve** - workflow transition (`REVERSE_CLOSURE`) |
| Level 3 | `LEVEL_3_OFFICER` | **Notify** - receives in-app notification |

### 5.4 Frontend (DONE)
- `src/utils/roleMapper.js` — `canReverseClosure()` = Level 1 or Level 2.
- `src/pages/employee/PEUpdateDetail.js` — `↺ Reverse Closure` button on a
  CLOSED PE, shown only to authorized officers; calls
  `/ebinder-v1/peEnquiry/_reverseClosure`.
- `src/pages/employee/DEUpdateDetail.js` — same button for closed SDE/FFDE, calls
  `/ebinder-v1/deEnquiry/_reverseClosure`.
- ESLint clean on all touched files.

### 5.5 Verification
1. Close a PE (or DE) for an employee.
2. Log in as **Level 1** or **Level 2** officer → open the closed enquiry →
   `↺ Reverse Closure` button appears.
3. Click → confirm → case reopens; workflow routes to Level 2 for verification.
4. Level 3 receives in-app notification of the action.
5. Log in as a different role → button absent.
6. Direct API: `POST /ebinder-v1/peEnquiry/_reverseClosure` with a
   non-authorized role → 403.

---

## 6. Notifications & Reminders – SMS, Email, In-App (TS-033) (DEV DONE – live SMS/email test pending)

**Requirement:** Cross-verify and ensure all notification channels (SMS, Email, In-App) and scheduled reminders are properly configured and enabled.

### 6.1 Root cause
Several notification components were implemented but **not enabled** in configuration:
- Scheduler disabled globally (`scheduler.enabled=false`)
- Reminder cron job commented out (`@Scheduled` on `runReminders()`)
- No Kafka consumers for `egov.core.notification.sms` / `egov.core.notification.email` topics
- PE SLA breach scheduler missing config properties

### 6.2 Fixes Applied

#### 6.2.1 Scheduler Enabled
- `ebinder-v1/src/main/resources/application.properties`
  - `scheduler.enabled=true` (was `false`)
  - Added PE SLA breach config:
    ```
    ebinder.pe.sla.breach.enabled=true
    ebinder.pe.sla.breach.cron=0 0 9 * * *
    ```

#### 6.2.2 Reminder Scheduler Activated
- `ebinder-v1/src/main/java/digit/service/ReminderService.java:98`
  - Uncommented `@Scheduled(cron = "0 * * * * ?")` — runs every minute

#### 6.2.3 Kafka Consumers — removed 13-Oct-2026
The two listeners added on 12-Oct (`consumeSmsNotification`, `consumeEmailNotification`)
only wrote each SMS/email (recipient and message text) to the log and delivered nothing;
delivery is done by the platform notification services. `EBinderNotificationConsumer.java`
is back to its original content.

Notes on 6.2.1 / 6.2.2:
- `scheduler.enabled` is not read by any Java code; the reminders run because
  `@Scheduled` is active in `ReminderService.java` (line 101) and `@EnableScheduling` is on.
- The `ebinder.pe.sla.breach.*` values equal the code defaults.

#### 6.2.4 Existing Services (Already Implemented)
| Service | Purpose | Channels |
|---------|---------|----------|
| `NotificationService` | SMS via template + static | SMS (Kafka) |
| `EBinderEmailNotificationService` | Email with/without attachments | Email (Kafka) |
| `EBinderAppNotificationService` | In-app notifications to roles | In-App (DB) |
| `ReminderService` | Dispatch, Ack, Reply, Order 7.8, SDE, Hearing | SMS + Email + In-App |
| `PeSlaBreachService` | Daily PE SLA breach scan (09:00 IST) | In-App |

#### 6.2.5 Notification Topics (Pre-configured)
- SMS: `egov.core.notification.sms` (`application.properties:102`)
- Email: `egov.core.notification.email` (`application.properties:103`)
- Filestore: `egov.filestore.*` for email attachments (`application.properties:120-123`)

### 6.3 Reminder Schedule Matrix

| Reminder Type | Interval | Escalation | Channels |
|--------------|----------|------------|----------|
| Dispatch | 7d → L3, 10d → L2, 15d → L1A | Progressive | SMS + Email + In-App |
| Acknowledgement | 15d → L3/L2, 30d → L1A | Progressive | SMS + Email + In-App |
| Employee Reply | 15d → L3/L2, 30d → L1A + recurring | Progressive + Recurring | SMS + Email + In-App |
| Order 7.8 | 0d → L3, 15d → L2/L1A | Progressive | SMS + Email + In-App |
| SDE Order | 30d recurring → L3 | Recurring | SMS + Email + In-App |
| Hearing Notice | 24h/48h before hearing | Case/Appeal/Review | SMS + Email + In-App |

### 6.4 Verification
1. Start application → verify `scheduler.enabled=true` in logs
2. Trigger a dispatch overdue case → verify SMS/Email/In-App sent at 7d/10d/15d
3. Verify PE SLA breach runs daily at 09:00 IST → in-app notifications to L3/L2/L1A
4. Check the platform SMS/email services consume `egov.core.notification.sms` / `egov.core.notification.email`
5. Test hearing notice → 48h and 24h SMS/Email to employee

---

## 7. Hearing Notification Log – SMS/Email Display on UI (CR-002) (BACKEND ONLY – UI not built)

**Requirement:** Display SMS/Email log on UI for hearing notifications sent to the accused employee.

### 7.1 Root cause
No audit trail existed for hearing notification deliveries. The `ReminderService` sent SMS/Email/In-App notifications but did not persist delivery logs for UI display.

### 7.2 Backend (DONE)

#### 7.2.1 Database Migration
- `ebinder-v1/src/main/resources/db/migration/main/V20261012100002__eBinder_Hearing_Notification_Log_ddl.sql`
  - New table `eg_ebinder_hearing_notification_log` with columns:
    - `de_enq_code`, `emp_code`, `emp_name` — case/employee identifiers
    - `hearing_date`, `hearing_number`, `hearing_type` — hearing context (CASE_NEXT, APPEAL, REVIEW)
    - `notification_type` — SMS, EMAIL, IN_APP
    - `recipient` — mobile number or email address
    - `message_text` — full notification content
    - `status` — SENT, FAILED, PENDING
    - `error_message` — failure details if any
    - `sent_at`, `created_at`, `created_by` — audit fields
  - Indexes on `(de_enq_code, emp_code)`, `hearing_date`, `sent_at`

#### 7.2.2 Model & Repository
- `digit.web.models.reminder.HearingNotificationLog` — Lombok model
- `ReminderRepository` — Added:
  - `insertHearingNotificationLog()` — persists log entry
  - `fetchHearingNotificationLogs(deEnqCode, empCode)` — per-employee logs
  - `fetchHearingNotificationLogsByDe(deEnqCode)` — all logs for a DE

#### 7.2.3 Service
- `digit.service.HearingNotificationLogService` — wraps repository, handles errors gracefully

#### 7.2.4 ReminderService Integration
- `dispatchHearingNoticeBatch()` now calls `logHearingNotification()` after each channel:
  - SMS → logs with `notification_type=SMS`, `recipient=mobileNo`
  - Email → logs with `notification_type=EMAIL`, `recipient=email`
  - In-App → logs with `notification_type=IN_APP`, `recipient=roles`

#### 7.2.5 Controller Endpoint
- `DeEnquiryController` → `POST /ebinder-v1/deEnquiry/_getHearingNotificationLogs`
  - Request: `{ RequestInfo, deEnqCode, empCode? }`
  - Response: `{ ResponseInfo, hearingNotificationLogs: [...] }`
  - Optional `empCode` filters to specific employee; omitted returns all for DE

### 7.3 Verification
1. Trigger a hearing notice (case next / appeal / review) → verify logs inserted
2. Call `/deEnquiry/_getHearingNotificationLogs` with `deEnqCode` → returns all logs
3. Call with `empCode` → returns filtered logs for that employee
4. Verify log entries contain: type (SMS/EMAIL/IN_APP), recipient, message, status, timestamp

---

## 8. Punishment Order Document Upload (CR-003) (BACKEND ONLY – UI not built)

**Requirement:** Punishment Order document upload in Punishment Order (SDE, FFDE), Appeal and Review screens.

### 8.1 Root cause
SDE/FFDE order and punishment review forms had no file upload capability. The `SdeOrder` and `Punishment` models lacked `fileStoreId` field, and the database tables `eg_ebinder_sde_order` and `eg_ebinder_case_punishment_details` had no column to store the filestore reference.

### 8.2 Backend (DONE)

#### 8.2.1 Database Migrations
- `V20261012100000__eBinder_Punishment_Order_Document_Upload_ddl.sql`
  - Adds `filestoreid` column to `eg_ebinder_case_punishment_details`
- `V20261012100001__eBinder_SDE_FFDE_Order_Document_Upload_ddl.sql`
  - Adds `filestoreid` column to `eg_ebinder_sde_order`

#### 8.2.2 Models Updated
- `digit.web.models.sde.SdeOrder` — Added `fileStoreId` field
- `digit.web.models.finalenquiry.Punishment` — Added `fileStoreId` field

#### 8.2.3 ChargeSheetService — Save Methods
- `sdeOrder()` — Extracts `fileStoreId` from `FileUploadModal` in request data, sets on all `SdeOrder` entries
- `ffdeOrder()` — Same logic for FFDE punishment orders
- Pushes to `insert-de-sde-order` / `insert-de-ffde-order` Kafka topics

#### 8.2.4 FormUpdateService — Update Methods
- `updateSdeOrder()` — Includes `filestoreid` in UPDATE/INSERT for `eg_ebinder_sde_order`
- `updatePunishmentReview()` — Includes `filestoreid` in UPDATE/INSERT for `eg_ebinder_case_punishment_details`

#### 8.2.4 Frontend Integration
- Frontend sends `FileUploadModal` with `fileStoreId` in request data for:
  - `OrderForSDE` (SDE punishment order)
  - `casePunishmentOrderFFDE` (FFDE punishment order)
  - `casePunishmentDetails` (Punishment Order Review)
- Existing `FileUploadModal` component reused (same as chargesheet upload)

### 8.3 Verification
1. Open SDE Punishment Order form → upload PDF → save → verify `filestoreid` stored in `eg_ebinder_sde_order`
2. Open FFDE Punishment Order form → upload PDF → save → verify `filestoreid` stored
3. Open Punishment Order Review form → upload PDF → save → verify `filestoreid` stored in `eg_ebinder_case_punishment_details`
4. Edit existing order → replace document → verify `filestoreid` updated
5. API: POST `/ebinder-v1/deEnquiry/_process` with `OrderForSDE` + `FileUploadModal` → success

---

## 9. ENQ Report Submission Dispatch Details (CR-004, CR-005, CR-006) (BACKEND ONLY – UI not built)

**Requirement (CR-004):** New form after PO Report – ENQ Report Submission Dispatch Details: Dispatch No., Date of Enquiry Report Submission, Designation of Report Sanctioning Authority.

**Requirement (CR-005):** Rename label to "Dispatch Number of Enquiry Report Sent to Employee"; remove Dispatch No. and Date of Enquiry Report Submission.

**Requirement (CR-006):** Checkbox to select employees in workflow timeline to record ENQ Report sent-to-employee dispatch details; only Date Sent varies per employee.

### 9.1 Root cause
The existing `EnqRptSubmission` model and `eg_ebinder_case_enq_report` table had fields for enquiry report submission but:
- Missing `designation_report_sanctioned_by_ca` (CR-004)
- The field `dispatch_number_report_send` needed label rename (CR-005)
- Fields `enquiry_report_submission` and `enquiry_report_submission_date` should be hidden (CR-005)
- No support for multi-employee batch submission with varying dates (CR-006)

### 9.2 Backend (DONE)

#### 9.2.1 Database Migration
- `V20261012110000__eBinder_ENQ_Report_Forms_ddl.sql`
  - Added `designation_report_sanctioned_by_ca` to `eg_ebinder_case_enq_report`
  - Marked deprecated columns with comments: `enquiry_report_submission`, `enquiry_report_submission_date` (CR-005)
  - Renamed label comment on `dispatch_number_report_send` (CR-005)
  - Added comment on `enquiry_report_submission_date_send` for per-employee date (CR-006)

#### 9.2.2 Model Updated
- `digit.web.models.finalenquiry.EnqRptSubmission` — Added `designationReportSanctionedByCA` field

#### 9.2.3 ChargeSheetService — Batch Support
- `caseEnquiryReportDispatch()` — Now accepts both single object and `List<EnqRptSubmission>` for multi-employee selection (CR-006)
- Each employee entry can have different `enquiryReportSubmissionDateSend` (Date Sent)
- Pushes to `insert-de-case-enq-report` Kafka topic per employee

#### 9.2.4 FormUpdateService — Update Method
- `updateEnqReport()` — Includes `designation_report_sanctioned_by_ca` in UPDATE/INSERT

#### 9.2.5 Frontend Integration
- Frontend sends `caseEnquiryReportDispatch` with either single object or list:
  ```json
  // Single employee (backward compatible)
  "caseEnquiryReportDispatch": { ... }
  
  // Multiple employees (CR-006)
  "caseEnquiryReportDispatch": [
    { "empId": "EMP001", "dispatchNumberReportSend": "DISP-001", "enquiryReportSubmissionDateSend": 1234567890 },
    { "empId": "EMP002", "dispatchNumberReportSend": "DISP-002", "enquiryReportSubmissionDateSend": 1234567900 }
  ]
  ```
- UI hides deprecated fields: `enquiryReportSubmission`, `enquiryReportSubmissionDate`
- UI shows renamed label for `dispatchNumberReportSend`: "Dispatch Number of Enquiry Report Sent to Employee"

### 9.3 Verification
1. Open ENQ Report Submission form → fill dispatch details for single employee → save → verify in `eg_ebinder_case_enq_report`
2. Select multiple employees in workflow timeline → fill different Date Sent per employee → save → verify all entries created
3. Verify `designation_report_sanctioned_by_ca` stored correctly
4. Verify deprecated fields not shown in UI but preserved in DB
5. API: POST `/ebinder-v1/deEnquiry/_process` with `caseEnquiryReportDispatch` as list → success

---

## 10. Acknowledgement of Enq Report (CR-007, CR-008, CR-010) (BACKEND ONLY – UI not built)

**Requirement (CR-007):** New form after CA first approval: employee-wise Acknowledgement date, Statement given Yes/No (+ final statement date), Dispatch No./Date of Final Report to CA, Designation of CA.

**Requirement (CR-008):** Remove Acknowledgement Enquiry Date, Employee Final Statement Date and Delay (Days) from this form.

**Requirement (CR-010):** Add Designation and Name (non-mandatory) of Sanctioning Authority, Order No., Order Date; remove Dispatch No./Date of Final Report to CA.

### 10.1 Root cause
The existing `EnqRptCa` model and `eg_ebinder_case_enq_report_sanction` table had basic sanction fields but lacked the new acknowledgement and sanction authority fields. Some fields from previous migration (V20260917124122) needed to be deprecated per CR-008 and CR-010.

### 10.2 Backend (DONE)

#### 10.2.1 Database Migration
- `V20261012110000__eBinder_ENQ_Report_Forms_ddl.sql`
  - Added to `eg_ebinder_case_enq_report_sanction`:
    - `acknowledgement_date` (CR-007)
    - `statement_given` boolean (CR-007)
    - `final_statement_date` (CR-007)
    - `dispatch_number_final_report_ca` (CR-007, deprecated per CR-010)
    - `dispatch_date_final_report_ca` (CR-007, deprecated per CR-010)
    - `designation_ca` (CR-007/CR-010)
    - `sanction_order_number` (CR-010)
    - `sanction_order_date` (CR-010)
  - Marked deprecated columns: `acknowledgement_enquiry_date`, `report_sanction_by_ca_order_date`, `report_sanction_by_ca_order_number`, `delay_days`

#### 10.2.2 Model Updated
- `digit.web.models.finalenquiry.EnqRptCa` — Added all new fields

#### 10.2.3 ChargeSheetService — Batch Support
- `caseEnquiryReportSanction()` — Now accepts both single object and `List<EnqRptCa>` for multi-employee acknowledgement
- Pushes to `insert-de-case-enq-report-sanction` Kafka topic per employee

#### 10.2.4 FormUpdateService — Update Method
- `updateEnqReportSanction()` — Includes all new fields in UPDATE/INSERT

#### 10.2.5 Frontend Integration
- Frontend sends `caseEnquiryReportSanction` with either single object or list
- UI hides deprecated fields: `acknowledgement_enquiry_date`, `report_sanction_by_ca_order_date`, `report_sanction_by_ca_order_number`, `delay_days`
- UI shows new fields: acknowledgement date, statement Yes/No, final statement date, designation of CA, sanction order number/date
- Fields from CR-007 (`dispatch_number_final_report_ca`, `dispatch_date_final_report_ca`) shown but marked for removal per CR-010

### 10.3 Verification
1. Open Acknowledgement form after CA first approval → fill employee-wise details → save → verify in `eg_ebinder_case_enq_report_sanction`
2. Select multiple employees → fill different acknowledgement dates → save → verify all entries
3. Verify `statement_given` boolean and `final_statement_date` stored
4. Verify `designation_ca`, `sanction_order_number`, `sanction_order_date` stored
5. Verify deprecated fields not shown in UI but preserved in DB
6. API: POST `/ebinder-v1/deEnquiry/_process` with `caseEnquiryReportSanction` as list → success

---

## 11. Deprecated Fields Removal from Acknowledgement Form (CR-008) (NOT STARTED in UI)

**Requirement:** Remove Acknowledgement Enquiry Date, Employee Final Statement Date and Delay (Days) from this form.

### 11.1 Implementation
- Database columns marked as **DEPRECATED** via comments in migration `V20261012110000__eBinder_ENQ_Report_Forms_ddl.sql`:
  - `acknowledgement_enquiry_date` — DEPRECATED per CR-008
  - `report_sanction_by_ca_order_date` — DEPRECATED per CR-010
  - `report_sanction_by_ca_order_number` — DEPRECATED per CR-010
  - `delay_days` — DEPRECATED per CR-008
- Frontend responsibility: Hide these fields in UI while preserving DB data for historical records
- Backend: No code changes needed — fields remain in model for backward compatibility but are not returned in API responses (frontend filters)

### 11.2 Verification
1. Open Acknowledgement form → verify deprecated fields not displayed
2. Verify data still exists in DB for existing records
3. API response for `caseEnquiryReportSanction` does not include deprecated fields

---

## 12. Workflow Timeline Sequence Definition (CR-009) (NOT STARTED – no code yet)

**Requirement:** Sequence: PO Report/Written Statement → ENQ Report Submission to CA Dispatch → CA First Approval → Acknowledgement/Final Enq Report Submission → Final ENQ Report Approval.

### 12.1 Implementation
This CR defines the **workflow action sequence** for the DE module post-PO Report stage. The sequence is implemented via:
- **Workflow action codes** (already exist in workflow engine):
  1. `PO_REPORT` / `WRITTEN_STATEMENT` — PO Report / Written Statement submission
  2. `ENQ_REPORT_SUBMISSION` — ENQ Report dispatch to CA
  3. `ENQ_REPORT_APPROVAL` — CA First Approval
  4. `ACKNOWLEDGEMENT_ENQ_REPORT` — Acknowledgement/Final ENQ Report Submission
  5. `FINAL_ENQ_REPORT_APPROVAL` — Final ENQ Report Approval
- **Form-to-action mapping** in `FormUpdateService`:
  - `caseOfficerReport` → `PO_REPORT`
  - `caseEnquiryReportDispatch` → `ENQ_REPORT_SUBMISSION`
  - `caseEnquiryReportSanction` → `ENQ_REPORT_APPROVAL`
  - `caseEnquiryReportSanction` (acknowledgement fields) → `ACKNOWLEDGEMENT_ENQ_REPORT`
  - `caseEnquiryReportSanction` (sanction fields) → `FINAL_ENQ_REPORT_APPROVAL`
- **Frontend workflow timeline** displays this sequence with checkboxes for employee selection (CR-006) at the ENQ Report Submission step

### 12.2 Verification
1. Verify workflow engine has the action sequence configured
2. Open DE case at PO Report stage → verify next action is ENQ_REPORT_SUBMISSION
3. Complete ENQ Report Submission → verify next action is ENQ_REPORT_APPROVAL
4. Complete CA First Approval → verify next action is Acknowledgement/Final ENQ Report
5. Complete Acknowledgement → verify next action is Final ENQ Report Approval

---

## 13. Final ENQ Report Approval Enhancements (CR-010) (BACKEND ONLY – UI not built)

**Requirement:** Add Designation and Name (non-mandatory) of Sanctioning Authority, Order No., Order Date; remove Dispatch No./Date of Final Report to CA.

### 13.1 Implementation
- **Database Migration** (`V20261012110000__eBinder_ENQ_Report_Forms_ddl.sql`):
  - Added to `eg_ebinder_case_enq_report_sanction`:
    - `sanction_order_number` (CR-010)
    - `sanction_order_date` (CR-010)
    - `sanction_authority_name` (CR-010) — Name of Sanctioning Authority (non-mandatory)
    - `designation_ca` (CR-007/CR-010) — Designation of Sanctioning Authority
  - Marked deprecated (per CR-010):
    - `dispatch_number_final_report_ca` — DEPRECATED
    - `dispatch_date_final_report_ca` — DEPRECATED
    - `report_sanction_by_ca_order_date` — DEPRECATED
    - `report_sanction_by_ca_order_number` — DEPRECATED
- **Model** (`EnqRptCa`): Added `sanctionOrderNumber`, `sanctionOrderDate`, `sanctionAuthorityName`
- **Services**: `FormUpdateService.updateEnqReportSanction()` and `ChargeSheetService.caseEnquiryReportSanction()` include all new fields

### 13.2 Verification
1. Open Final ENQ Report Approval form → fill sanction authority name, designation, order no/date → save
2. Verify stored in `eg_ebinder_case_enq_report_sanction`
3. Verify deprecated dispatch fields hidden in UI
4. API: POST with sanction authority fields → success

---

## 14. Show Cause Notice Submitted to CA (CR-011) (BACKEND ONLY – UI not built)

**Requirement:** Employee selection for SCN and Punishment Order; new form "Show cause notice submitted to CA" (Dispatch No., Date, Designation of CA) – once per department.

### 14.1 Implementation

#### 14.1.1 Database Migration
- `V20261012110001__eBinder_Show_Cause_CA_Submission_ddl.sql`
  - New table `eg_ebinder_show_cause_ca_submission`:
    - `de_enq_code` (NOT NULL)
    - `dept_name` — Department name (once per department)
    - `scn_ca_dispatch_number` — Dispatch Number of SCN submitted to CA
    - `scn_ca_dispatch_date` — Dispatch Date
    - `designation_ca` — Designation of CA
    - Audit fields: `createdat`, `updatedat`, `createdby`, `updatedby`
  - Index on `de_enq_code`

#### 14.1.2 Model
- `digit.web.models.casedetail.ShowCauseCaSubmission` — New model with dept-scoped fields

#### 14.1.3 Kafka Request Envelope
- `ShowCauseCaSubmissionRequest` — For `insert-de-show-cause-ca-submission` topic

#### 14.1.4 Services
- `ChargeSheetService.saveShowCauseCaSubmission()` — Extracts from `showCauseCaSubmission` in request data, pushes to Kafka
- `FormUpdateService.updateShowCauseCaSubmission()` — Upserts into `eg_ebinder_show_cause_ca_submission`

#### 14.1.5 Controller
- `DeEnquiryController` handles `showCauseCaSubmission` key in `_process` endpoint

#### 14.1.6 Employee Selection for SCN/Punishment Order
- Existing `showCauseNotice` form supports per-employee `empId` (already in `ShowCauseNotice` model)
- Punishment Order (`OrderForSDE` / `casePunishmentOrderFFDE`) supports per-employee via `empId` in `SdeOrder` and `Punishment` models
- Frontend adds multi-select employee checkboxes for these forms (CR-006 pattern)

### 14.2 Verification
1. Open "Show Cause Notice Submitted to CA" form → select department → fill dispatch no/date, designation → save
2. Verify stored in `eg_ebinder_show_cause_ca_submission` (one row per department)
3. Open SCN form → select multiple employees → save → verify per-employee entries in `eg_ebinder_show_cause_notice`
4. Open Punishment Order form → select multiple employees → save → verify per-employee entries
4. API: POST `/ebinder-v1/deEnquiry/_process` with `showCauseCaSubmission` → success

---

## 15. Show Cause Notice Renamed to Acknowledgement (CR-012) (BACKEND ONLY – UI not built)

**Requirement:** Rename SCN to Acknowledgement of SCN/Submission to CA: employee-wise acknowledgement, statement Yes/No + date, Dispatch No./Date of Final Report to CA, Designation of CA; remove SCN dispatch no.

### 15.1 Implementation

#### 15.1.1 Database Migration
- `V20261012110002__eBinder_SC_Rename_Acknowledgement_ddl.sql`
  - Added to `eg_ebinder_show_cause_notice`:
    - `acknowledgement_date` — Employee-wise acknowledgement date
    - `statement_given` boolean — Whether employee gave statement (Yes/No)
    - `statement_date` — Date of statement given by employee
    - `final_report_dispatch_number_ca` — Dispatch Number of Final Report to CA
    - `final_report_dispatch_date_ca` — Dispatch Date of Final Report to CA
    - `designation_ca` — Designation of CA
  - Marked deprecated (per CR-012):
    - `show_cause_dispatch_number` — DEPRECATED
    - `show_cause_date` — DEPRECATED
    - `show_cause_reply_date` — DEPRECATED
    - `show_cause_reply_received_date` — DEPRECATED

#### 15.1.2 Model Updated
- `digit.web.models.casedetail.ShowCauseNotice` — Renamed class purpose, added all new fields, kept final order fields

#### 15.1.3 FormUpdateService
- `updateShowCause()` — Includes all new fields in UPDATE/INSERT

#### 15.1.4 Frontend
- Form renamed to "Acknowledgement of SCN/Submission to CA"
- UI hides deprecated fields: `showCauseDispatchNumber`, `showCauseDate`, `showCauseReplyDate`, `showCauseReplyReceivedDate`
- UI shows new fields: acknowledgement date, statement Yes/No, statement date, final report dispatch to CA, designation of CA

### 15.2 Verification
1. Open Acknowledgement of SCN form → fill employee-wise details → save → verify in `eg_ebinder_show_cause_notice`
2. Verify `statement_given` boolean and `statement_date` stored
3. Verify `final_report_dispatch_number_ca`, `final_report_dispatch_date_ca`, `designation_ca` stored
4. Verify deprecated fields hidden in UI
5. API: POST `/ebinder-v1/deEnquiry/_process` with `showCauseNotice` → success

---

## 16. Post-Approval Workflow Scenarios (CR-013) (TABLE ONLY – workflow and UI not built)

**Requirement:** Post-approval scenarios:
1. Punishment Order → Close
2. SCN → Ack. SCN → PO → PO to CA → Close
3. Adds Order from CA and DL to MS (form details from Dept)

### 16.1 Implementation

#### 16.1.1 Workflow Action Sequence (Already Configured)
The workflow engine already supports these action sequences:
- **Scenario 1:** `PUNISHMENT_ORDER` → `CASE_CLOSE`
- **Scenario 2:** `SHOW_CAUSE_NOTICE` → `ACK_SCN_SUBMISSION` → `PUNISHMENT_ORDER` → `PO_CA_SUBMISSION` → `CASE_CLOSE`
- **Scenario 3:** `CA_ORDER` / `DL_ORDER` / `MS_ORDER` (new)

#### 16.1.2 Database Migration
- `V20261012110004__eBinder_CA_DL_Order_MS_ddl.sql`
  - New table `eg_ebinder_ca_dl_order_ms`:
    - `de_enq_code` (NOT NULL)
    - `dept_name` — Department name
    - `order_type` — CA_ORDER, DL_ORDER, MS_ORDER
    - `order_number` — Order number
    - `order_date` — Order date
    - `order_description` — Order description/details from department
    - Audit fields
  - Index on `de_enq_code`

#### 16.1.3 Models
- `digit.web.models.casedetail.CaDlOrderMs` — New model for Scenario 3

#### 16.1.4 Services
- `ChargeSheetService.saveCaDlOrderMs()` — Pushes to `insert-de-ca-dl-order-ms` Kafka topic
- `FormUpdateService.updateCaDlOrderMs()` — Upserts into `eg_ebinder_ca_dl_order_ms`

#### 16.1.5 Controller
- `DeEnquiryController` handles `caDlOrderMs` key in `_process` endpoint

### 16.2 Verification
1. Scenario 1: Create PO → Close case → verify workflow
2. Scenario 2: SCN → Ack SCN → PO → PO to CA → Close → verify each step
3. Scenario 3: Open CA/DL Order MS form → fill order details → save → verify in `eg_ebinder_ca_dl_order_ms`
4. API: POST `/ebinder-v1/deEnquiry/_process` with `caDlOrderMs` → success

---

## 17. PO Submitted to CA (CR-014) (BACKEND ONLY – UI not built)

**Requirement:** New form after Punishment Order – PO submitted to CA: PO Dispatch No., Date, Designation of CA; once per department.

### 17.1 Implementation

#### 17.1.1 Database Migration
- `V20261012110003__eBinder_PO_CA_Submission_ddl.sql`
  - New table `eg_ebinder_po_ca_submission`:
    - `de_enq_code` (NOT NULL)
    - `dept_name` — Department name (once per department)
    - `po_ca_dispatch_number` — PO Dispatch Number submitted to CA
    - `po_ca_dispatch_date` — PO Dispatch Date
    - `designation_ca` — Designation of CA
    - Audit fields
  - Index on `de_enq_code`

#### 17.1.2 Model
- `digit.web.models.casedetail.PoCaSubmission` — New dept-scoped model

#### 17.1.3 Kafka Request Envelope
- `PoCaSubmissionRequest` — For `insert-de-po-ca-submission` topic

#### 17.1.4 Services
- `ChargeSheetService.savePoCaSubmission()` — Extracts from `poCaSubmission` in request data, pushes to Kafka
- `FormUpdateService.updatePoCaSubmission()` — Upserts into `eg_ebinder_po_ca_submission`

#### 17.1.5 Controller
- `DeEnquiryController` handles `poCaSubmission` key in `_process` endpoint

### 17.2 Verification
1. Open "PO Submitted to CA" form → select department → fill dispatch no/date, designation → save
2. Verify stored in `eg_ebinder_po_ca_submission` (one row per department)
3. API: POST `/ebinder-v1/deEnquiry/_process` with `poCaSubmission` → success

---

# ▶ 13-Oct-2026 — technical notes (the simple item-by-item summary is near the top of this file)

Everything above this line is the 12-Oct-2026 work, except the sub-sections marked
"13-Oct-2026" (1.2, 2.2 – 2.4, 3.3, 4.3, 6.2.3), which were corrected today.

## 18. Changes made on 13-Oct-2026

Everything below was done after the 12-Oct commit `e64beb5ca`. All commits are on the
local `alekhdev` branch.

### 18.1 Build and runtime fixes — commit `5f5c6e14e`
The 12-Oct code did not compile and had runtime errors. Fixed:

**Backend (`ebinder-v1`)**
| File | Fix |
|---|---|
| `web/controllers/DeEnquiryController.java` | Duplicate `objectMapper` field removed; deleted `chargeSheetService` field restored |
| `web/controllers/PeEnquiryController.java` | Stray `return false; }` removed; `RequestInfo` import added |
| `service/DeEnquiryService.java` | `Counting.count()` → `Collectors.counting()` |
| `service/FormUpdateService.java` | Missing `asBoolean()` helper added |
| `service/ChargeSheetService.java` | Imports for `ShowCauseCaSubmission`, `PoCaSubmission`, `CaDlOrderMs` (+ request classes); `asBoolean()` added; `fileStoreId` made final for use in lambdas |
| `service/ChargeSheetService.java` | `caseEnquiryReportDispatch` / `caseEnquiryReportSanction`: each row keeps its own `empId` (was overwritten by the single `employeeCode`) |
| `service/ChargeSheetService.java` | `saveShowCauseNotice` passes the CR-012 fields; `casePunishmentDetails` passes `fileStoreId` from `FileUploadModal` |
| `service/ReminderService.java` | Imports for `Scheduled` and `HearingNotificationLog`; local variable no longer hides the logger |
| `service/HearingNotificationLogService.java` | Parameter renamed so `log.error` compiles |
| `web/models/PeClosure.java` | `@JsonAlias("RequestInfo")` so the request sent by the UI is read |

**Migrations**
- `V20261012110000__eBinder_ENQ_Report_Forms_ddl.sql` — the four "deprecated" column
  comments pointed at `eg_ebinder_case_enq_report_sanction`; the columns are on
  `eg_ebinder_case_enq_report`. Corrected (the migration would have failed).
  **Sections 10.2.1, 11.1 and 13.1 above name the wrong table for these four columns.**
- `V20261012000000__eBinder_Enquiry_Officer_Role_seed_ddl.sql` — wrapped in a guarded
  `DO` block; skips with a notice if `eg_accesscontrol_role` is missing or different.

**Persister (`configs/egov-persister/eBinder-peEnquiry-persister.yml`)**
- New mappings: `reverse-pe-closures`, `reverse-de-case-close`,
  `insert-de-show-cause-ca-submission`, `insert-de-po-ca-submission`,
  `insert-de-ca-dl-order-ms` (these topics had no mapping, so nothing was saved).
- New columns on existing inserts: `filestoreid` (SDE order, FFDE order, punishment
  details), the CR-007/CR-010 columns (enquiry report sanction), the CR-012 columns
  (show cause notice).

**Frontend**
| File | Fix |
|---|---|
| `pages/employee/DEUpdateDetail.js` | Reverse Closure button used undefined `currentState` / `data1` (page crashed); now uses `isSelectedEmployeeClosed` and `workingBusinessId` |
| `pages/employee/PEUpdateDetail.js`, `DEUpdateDetail.js` | Reverse Closure called `Digit.UserInfo` / `Digit.Utils.api`, which do not exist; now call `EBEService.reversePeClosure` / `reverseDeClosure` |
| `libraries/src/services/elements/EBE.js`, `services/atoms/urls.js` | The two new service functions and URLs |
| `components/ui/MultiSelectDropdown.jsx` | `getOptionText` declared before use |

### 18.2 Group A items (Training Suggestions tracker)
| Item | Section | Commit |
|---|---|---|
| TS-023, TS-024 Marathi dropdowns | 3.3 | `2320616c6` |
| TS-003 Chief Enquiry Officer access | 1.2 | `e9c2ea7a7` |
| TS-013 Enquiry Officer DE visibility | 2.2 – 2.4 | `eb64fbf09` |
| TS-026 Hearing for multiple employees | 4.3 | `ec013e9a7` |
| TS-033 Notifications – logging listeners removed | 6.2.3 | `ad4b67c56` |
| Tracker CSV updated for the above | — | `ed62da4a8` |

### 18.3 Testing done (13-Oct-2026)
_First round of tests. The latest results (149 backend tests, 41 of 44 migrations apply) are at the end of 18.9._

| What | How | Result |
|---|---|---|
| Backend build | `mvn clean package` on JDK 21 | Success; 143 tests pass (123 existing + 20 new) |
| TS-013 rule | New `DeEnquiryServiceEnquiryOfficerScopeTest` (7 tests): officer sees only assigned DEs, `DE-10` is not matched by `DE-100-…`, officer with no assignment sees nothing, officer + Level role keeps full list, other roles unrestricted, detail call unrestricted, query uses mobile/email/name and never `empid` | Pass |
| TS-013 query | Run on a real PostgreSQL 16 with sample rows in `eg_ebinder_case_assignment` / `_empwise` | Returned exactly the assigned cases; a case where the officer is only the accused was not returned |
| Migrations | All 39 eBinder migrations applied in order on an empty PostgreSQL 16 | 36 apply, including all ten dated 12-Oct. 3 older ones fail for reasons unrelated to this work (two need the workflow table `eg_wf_processinstance_v2`; one seed inserts a duplicate key) |
| Role seed migration | Run with and without `eg_accesscontrol_role` present | Skips cleanly without the table; inserts `ENQUIRY_OFFICER` with it |
| Persister SQL | Each new/changed statement executed on the migrated database | 8 of 10 run. `insert-de-sde-order` / `insert-de-ffde-order` could not be checked: the repo migrations create `eg_ebinder_sde_order` without `sanctionNumber` etc., so the repo schema is behind the deployed one (older gap, not from this work) |
| CR-001 reversal SQL | The two UPDATE statements run on real rows | Only the targeted employee / case is marked reversed |
| TS-026 hearing batch | New jest tests (`src/__tests__/hearingBatch.test.js`, 5 tests): one request pair per employee, correct business ids, no doubled employee code, continues after a failure | Pass |
| TS-023/024 dropdowns | New jest tests (`dropdownTranslation.test.js`, 5 tests) rendering both dropdowns: Marathi option text, text with ":" kept whole, search by Marathi text, no crash | Pass |
| TS-003 / TS-013 role helpers | New jest tests (`roleMapper.test.js`, 3 tests) | Pass |
| App loads | Running dev build opened in headless Chrome | Login page renders (in Marathi), no console errors |

Run the frontend tests from `micro-ui-internals` with
`npx jest --config packages/modules/ebe/jest.config.js`.

**Not tested:** anything after login. The dev frontend talks to the shared server
`upyog.tattvagavi.org`, which runs the old backend, and login needs a user and a captcha.
So the screens for TS-003, TS-013 and TS-026 have not been clicked through end to end,
and no SMS/email was sent for TS-033.

### 18.4 Still open
_Written earlier on 13-Oct. Updated by 18.5, 18.7 (items since closed), 18.8 (labels) and 18.9 (Group A re-check). In short, still open now: TS-032, TS-049, TS-030, TS-042, the nine blocked items (TS-005, 007, 008, 009, 052, 053, 056, 059, 064), the screens for CR-002 to CR-014, the `REVERSE_CLOSURE` workflow action, the HRMS roles, the label upload, the old `handleRemovePunishmentRow` bug (deliberately left alone), and the `eg_ebinder_sde_order` schema gap._

- **CR-001 Reverse Closure:** needs a `REVERSE_CLOSURE` action in the PE-Service and
  DE-Service workflow configuration (not in this repo). The two-step Level 1 → Level 2
  authorisation is not implemented: either role can reverse alone, and Level 1A is not
  in the allowed list (section 5.3 shows it, the code does not).
- **CR-002 to CR-014:** no screens yet — new forms, renamed labels, removed fields,
  upload fields and the hearing notification log UI are not built. Statements in
  sections 7–17 that the frontend hides/shows/sends these fields describe the plan, not
  the code. CR-009 and the CR-013 workflow actions have no code.
- **Roles to create in HRMS:** `CHIEF_ENQUIRY_OFFICER`, `ENQUIRY_OFFICER`.
- **Localisation rows to add:** prepared in `ebinder-v1/migration/localisation/` (see 18.8), not yet uploaded to the server.
- **Known older bug, not fixed:** the Remove button in the punishment table in
  `modal/ReportSubmission.js` calls `handleRemovePunishmentRow`, which is not defined.
- **Local build:** the backend needs JDK 21 (only JDK 17 is installed on this machine).
- **Schema gap:** the repo migrations for `eg_ebinder_sde_order` do not match the columns the code and persister use (`sanctionNumber`, `sanctionDate`, …). Needs a catch-up migration after checking the deployed table.

### 18.5 Group B items started 13-Oct-2026 (Training Suggestions tracker)
| Item | What changed | Files | Tests | Commit |
|---|---|---|---|---|
| TS-065 Sub Department optional in Dispatch | Removed `subDepartment` from the two "required" checks; the field config and DB column were already optional | `components/Workflowpopup.js`, `components/modal/ReportSubmission.js` | Lint; DB column checked nullable | `0a2d6e661` |
| TS-047 Hearing table column order | No change needed — Case Hearing Date already comes before Next Hearing Date (done on 21-Sep, commit `ae692af96`); tracker corrected | — | — | `92664c090` |
| TS-012 SMS with chargesheet email | New `ReminderRepository.fetchMobileForEmployee`; new `ChargeSheetService.sendChargesheetSmsToEmployee`, called at both places the chargesheet email is sent. SMS failure never blocks the save | `ebinder-v1/.../repository/ReminderRepository.java`, `service/ChargeSheetService.java` | `ChargesheetSmsTest` (3 tests); lookup SQL run on PostgreSQL | `5451ea835` |
| TS-044 FFDE closes on 7.8 punishment code 2/20/23/25 | After a 7.8 Order that carries one of these codes, only Case Close is offered (same collapse as the FFDE↔SDE switch) | new `utils/order78.js`; `components/Workflow.js`, `components/modal/ReportSubmission.js` | `order78.test.js` (8 tests) | `7ef64f5a5` |

| TS-050 Reject Appeal records the Appeal order | Reject Appeal form now has Appeal order number/date (required), same as Accept Appeal. New `ChargeSheetService.saveAppealDecision` + persister topic `update-de-appeal-decision` update only the order number/date/approval on `eg_ebinder_appeal_submission` (dispatch details are kept). Accept Appeal's order was not being saved before; it is now. No table change, so no migration | `components/modal/utils.js`, `modal/ChargesheetAcknowledgement.js`, `Workflow.js`, `Workflowpopup.js`, new `utils/appealDecision.js`; `service/ChargeSheetService.java`, `web/controllers/DeEnquiryController.java`; persister yml | `AppealDecisionTest` (3), `appealDecision.test.js` (3); UPDATE run on PostgreSQL | committed locally |
| TS-061 Edit and save Subject on Create DE | No change needed — done on 24-Sep (EBE-1003, commit `645b7a191`); tracker corrected | — | — | committed locally |
| TS-068 FFDE Punishment Order: Order No./Order Date | Labels changed from Sanction No./Date to `Order_Number` / `Order_Date` (field names unchanged). Empty fields are pre-filled from the Final Enquiry Report Approval order (`reportSanctionByCAOrderNumber` / `…Date`) | `components/modal/utils.js`, `modal/ReportSubmission.js`, new `utils/finalReportOrder.js` | `finalReportOrder.test.js` (4) | committed locally |

| TS-060 SDE/FFDE marked in Remarks at PE Submission for DE | The Submission for DE popup (`SUBMISSION_FOR_DE_SDE` / `_FFDE`) shows a required SDE / FFDE choice above the remark. Submit stays disabled until one is picked. On submit the mark is written in front of the step's remark ("SDE - <remark>", or just "SDE"). No backend or table change | `components/modal/ActionComment.js`, `components/Workflowpopup.js`, `components/Workflow.js`, new `utils/deTypeMark.js` | `deTypeMark.test.js` (5) | committed locally |

| TS-063 Ordering / Sanctioning Authority designations on Create DE | Two dropdowns on both Create DE screens (direct DE and PE → DE), options from the `desigca` master. Saved on the DE in new columns `ordering_authority_desig` / `sanctioning_authority_desig` (migration `V20261013110000__eBinder_DE_Authority_Designations_ddl.sql`). When a PE continues to a DE they default from PE Final Approval (Order Passed designation → Ordering Authority, Competent Authority designation → Sanctioning Authority); a value already saved on the DE is never replaced. Not mandatory and not role-restricted | `components/PreEnquiry.js`, `pages/employee/PDECreate.js`, new `utils/authorityDesignation.js`; `web/models/DeEnquiry.java`, `web/models/PeEnquiry.java`, `repository/querybuilder/DeEnquiryQueryBuilder.java`, `PeEnquiryQueryBuilder.java`, `rowmapper/DeEnquiryRowMapper.java`, `PeEnquiryRowMapper.java`; persister `save-de-enquiry` | `authorityDesignation.test.js` (4); migration + save statement run on PostgreSQL (a later save with blank values keeps the saved ones) | committed locally |
| TS-062 Subject different for SDE and FFDE | No data change needed: the SDE and FFDE enquiries are created separately and each DE is saved with the subject that is in the field when it is initiated, so they can differ. Added an on-screen hint under Subject on Create DE (PE → DE) saying so | `components/PreEnquiry.js` | Lint only | committed locally |

| TS-066 7.8 Report Dispatch Details (FFDE, after Employee Reply) | New form with Dispatch No., Date of Dispatch, Designation of CA (required), Name of CA and Remarks (optional). **Built without changing the workflow engine:** wherever the engine offers the 7.8 Order (`REVIEW`), the screen first offers "7.8 Report Dispatch Details" instead; saving it stores the details and does not move the workflow, and the 7.8 Order is offered straight after. If the saved-details lookup is loading or fails, the 7.8 Order is shown as before, so a case can never get stuck. New table `eg_ebinder_78_report_dispatch` (migration `V20261013120000__eBinder_78_Report_Dispatch_ddl.sql`), one row per employee case; saving again updates the same row | new `utils/report78Dispatch.js`; `components/Workflow.js`, `Workflowpopup.js`, `config/DE_config.js`, `modal/utils.js`, `modal/ChargesheetAcknowledgement.js`; new `web/models/order78/Report78Dispatch.java`; `service/ChargeSheetService.java`, `web/controllers/DeEnquiryController.java`, `repository/querybuilder/DeEnquiryQueryBuilder.java`, `rowmapper/DeEnquiryHistoryRowMapper.java`, `deenquiryhistory/DeEnquiryHistoryGetResponse.java`; persister topic `upsert-de-78-report-dispatch` | `report78Dispatch.test.js` (7), `Report78DispatchTest` (3); migration, save (insert then update) and lookup SQL run on PostgreSQL | committed locally |

| TS-067 7.8 Order: remove Dispatch No./Date, Order No./Date in their place | The two dispatch fields are removed from the 7.8 Order form and from its required checks; Order No. and Order Date now come first. The stored 7.8 Order record (`eg_ebinder_78_order.dispatch_number` / `dispatch_date`, both NOT NULL) is still filled: the values are taken from the saved 7.8 Report Dispatch Details (TS-066). If none were saved, the number is blank and the date falls back to the order date. Old records and the tables that display these columns are unchanged. No backend or table change | `components/modal/utils.js`, `components/Workflowpopup.js`, `components/modal/ReportSubmission.js`, `components/Workflow.js`, `utils/report78Dispatch.js` | 4 more tests in `report78Dispatch.test.js` | committed locally |

Notes:
- TS-012: the SMS text is plain English. If the SMS gateway enforces DLT templates, this
  text must be registered as a template before it is delivered.
- TS-044: relies on the workflow engine offering `CASE_CLOSE` after the 7.8 Order, which
  the existing code comments say it does.
- TS-060 was built on this reading of the requirement: one SDE/FFDE mark for the whole
  Submission for DE step, saved in that step's Remarks. If the department wants the mark
  per employee, the per-employee remark popup has to be extended instead.
- TS-062 was closed on this reading: the two enquiries may carry different subjects, not
  that the screen needs two separate subject fields. Say if two fields are wanted.
- TS-063: the DE edit screen (`DEUpdateDetail.js`) does not show the two new fields yet.
- TS-066 limits: the form is not a workflow-engine step, so it has no row of its own in
  the workflow timeline and no role list of its own (it is shown to the same roles as the
  7.8 Order). New label keys need localisation rows: `REPORT_78_DISPATCH`,
  `REPORT_78_DISPATCH_NUMBER`, `REPORT_78_DISPATCH_DATE`, `NAME_OF_CA`, `REPORT_78_DISPATCH_SAVED`.
- Group B items still open: TS-032 and TS-049 (roles). Both need the workflow definition.
  - TS-032, TS-049 (role mapping) need changes in the workflow-service configuration,
    which is not in this repository.

### 18.6 Bugs fixed in the 12–13 Oct changes (13-Oct-2026, committed locally)
Only bugs in the recent change-request / training-suggestion code were fixed here.

| Bug | Fix | Files | Test |
|---|---|---|---|
| CR-001: a closure was recorded as reversed even when the workflow refused the `REVERSE_CLOSURE` step (the record was written first, then the API returned an error) | Workflow is moved first; the reversal is recorded only if that succeeds | `service/PeEnquiryService.java`, `service/ChargeSheetService.java` | `ReverseClosureOrderTest` (2 tests) |
| CR-001: the "all employees" form of the PE reversal update passed an untyped null | Typed the parameter (`CAST(? AS varchar)`) | persister yml | UPDATE run on PostgreSQL with and without employee code |
| CR-011 / CR-013 / CR-014: "once per department" was not enforced — every new submission inserted another row, and a blank department never matched on update | New migration `V20261013100000__eBinder_Once_Per_Department_unique_ddl.sql` (unique index per DE + department; + order type for CA/DL order); persister inserts now `ON CONFLICT … DO UPDATE`; update queries use `IS NOT DISTINCT FROM` | migration, persister yml, `service/FormUpdateService.java` | Migration applied on PostgreSQL; second insert updated the same row (count stayed 1) |
| CR-002: the hearing notification log always said `SENT`, even if sending threw an error | SMS and email sends are wrapped; a failure is logged as `FAILED` with the error text | `service/ReminderService.java` | Build + existing tests |

Found during the scan but **not changed**, because they are in older code (not part of the
12–13 Oct work): missing `handleRemovePunishmentRow` in `modal/ReportSubmission.js`;
undefined `BMC_CITIZEN_CREATE_COMPLAINT` in `Module.js`; missing imports in
`components/ReminderPopUp.js` and `components/hooks/useWorkflowFilters.js`; duplicate object
keys in `hooks/useTableData.js`, `modal/Testcard.js`, `modal/utils.js`; `setValue` declared
twice in `modal/Testcard.js`; stray statement in `ui/CustomTable.jsx`; undefined names in the
unused `pages/employee/DECreate2.js`.

### 18.7 "BE Pending" items reviewed 13-Oct-2026 (committed locally)
The tracker listed 15 items as "front end done, backend pending". Each was checked against the code.

**Backend work done**
| Item | What changed | Files | Tests |
|---|---|---|---|
| TS-018 Appeal Authority 1 and 2 | Name and Designation of Appeal Authority 2 were sent by the screen but dropped by the backend. Now saved and returned: new columns `designation_of_appeal_authority_2` / `name_of_appeal_authority_2` on `eg_ebinder_appeal_appointment` (migration `V20261013130000__eBinder_Appeal_Authority_2_ddl.sql`) | `web/models/appeal/CaseAppeallateAuthority.java`, `AppealAppointment.java`, `service/ChargeSheetService.java`, `service/FormUpdateService.java`, `rowmapper/DeEnquiryHistoryRowMapper.java`; persister `insert-de-appeal-appointment` | `AppealAuthorityTwoTest` (2); migration + insert run on PostgreSQL |
| TS-054 Date of Retirement in Add Employee | The PE and DE employee reads now return the date of retirement from the employee master (`eg_employee_data.empretirement`), joined on the **charged employee** (the existing join in these queries is on the IO/EO officer). The PE page's row mapping now passes it through. No table change | `repository/querybuilder/PeEnquiryQueryBuilder.java`, `DeEnquiryQueryBuilder.java`, `rowmapper/PeEnquiryRowMapper.java`, `DeEnquiryRowMapper.java`, `web/models/EmployeeData.java`, `CeList.java`; `pages/employee/PEUpdateDetail.js` | Join run on PostgreSQL with sample rows |
| TS-057 Delay from Final Hearing Date to PO Report Date | The display was not in the code. Added to the PO Report form: days from the latest saved hearing date to the PO Report Date (display only) | new `utils/poReportDelay.js`; `components/modal/ChargesheetAcknowledgement.js` | `poReportDelay.test.js` (4) |

**Checked — no backend change needed** (tracker corrected): TS-038, TS-039, TS-045, TS-058
(labels / screen only); TS-040, TS-041, TS-046, TS-048, TS-051 (the fields are already saved
and returned by the backend); TS-055 (the backend has no rule requiring Statement date).

**Still pending:** TS-030 (extension routing Level 3 → 2 → 1 needs the workflow definition);
TS-042 ("Other" for Department/Designation — not yet confirmed screen by screen).

### 18.13 Old problems fixed (13-Oct-2026, committed locally)

- **Punishment table "Remove" button:** it called `handleRemovePunishmentRow`, which did not exist, so clicking it
  failed. The function is added (it removes the row and the copy kept for the next step). A new test
  (`handlersDefined.test.js`) checks that every `handle…` function used in the three form components is defined;
  it fails on the old code.
- **Database does not match what the persister writes.** Every SQL statement of the persister was checked against a
  database built from the migrations (script: `ebinder-v1/migration/check_persister_sql.py`). Findings and fixes:
  - New migration `V20261013150000` (safe to run twice, does nothing on a database that already has the columns):
    adds `statementdate` to the PE and DE employee lists, `sanctionnumber` / `sanctiondate` to the SDE / FFDE order
    table and makes its old `ordernum` / `order_serve_date` optional, adds `cedesig` / `ceempcode` to the PE table,
    and creates the table for "case submitted to the review authority". Without these, those saves failed on a
    database built from the migrations.
  - The FFDE order mapping in the persister still wrote the columns `description` and `punishmentCode`, which an
    older migration had dropped. It now writes the same columns as the SDE order. Tested with a real insert.
  - **Left alone:** five old mappings (`upsert-charge-sheet*`, `upsert-de-enquiry*`) point at tables that do not
    exist, but nothing sends to those topics any more.
- **Found, not changed:** on a brand-new database two old migrations fail: the charges seed
  (`V20260708200000`, duplicate ids) and the two views that read the workflow service's table. Changing a migration
  that was already applied would break the checksum on the live database, so they were not touched.
- **Not a bug after all:** the `REQUEST` popup has no form definition, but no workflow action called `REQUEST`
  exists on the server (only `REQUEST_APPEAL` and `REQUEST_REVIEW`), so it can never open.

### 18.8 Language switching and raw label keys — whole application (13-Oct-2026, committed locally)

**Reported:** with Marathi selected the screens showed raw keys (`EBE_PE_TITLE`, `EBE_TOTAL_ENQUIRIES`,
`CMN_NOOPTION` …) instead of text, in every module. It had been working before.

**Cause 1 — translation cache (all modules).** The texts were on the server in both languages.
The browser caches each module's labels for 24 hours and, separately, a list of "modules already
cached". The list is rewritten (so its expiry moves forward) whenever another module is cached,
but each module's labels keep their original expiry. Once a module's labels expired while it was
still on the list, the app treated it as cached, never fetched it again, and every label of that
module showed its key. This is time-based, which is why it appeared a day after working.
- Fix: `libraries/src/services/elements/Localization/service.js` — a module that is on the list
  but has no cached labels is fetched again and re-cached; a failed write to browser storage
  (storage full) no longer marks the module as cached.
- Tests: new `libraries/jest.config.js` and `Localization/__tests__/service.test.js` (5 tests).
  The expiry test fails on the old code and passes on the new.

**Cause 2 — shared dropdown.** `react-components/src/atoms/Dropdown.js` printed the literal
`CMN_NOOPTION` when the caller passed no translate function (the city switcher in the top bar
does not). It now uses the application's translator and falls back to "No option found".

**Cause 3 — two keys introduced on 12-Oct.** `DEList.js` used `EBE_SYSTEM` / `EBE_LEGACY_LIVE`,
which do not exist on the server; restored to the existing `system` / `legacy_live`.

**Labels that have no row on the server at all.** Of 1,247 label keys the EBE screens use, 116
key-style ones had no English or Marathi, and 10 more had English only; these show as keys no
matter what the code does. Prepared, **not uploaded**:
- `ebinder-v1/migration/localisation/ebe_missing_labels.json` — 120 English and 131 Marathi rows
  (includes the labels added on 13-Oct). The Marathi wording should be reviewed by the department.
- `ebinder-v1/migration/localisation/upload_labels.sh` — uploads them
  (`HOST=… TENANT=mh AUTH_TOKEN=… ./upload_labels.sh`).

**Not changed on purpose:** no global "turn a missing key into readable text" fallback was added.
Many screens test `t(key) !== key` to decide whether a translation exists, and such a fallback
would break those checks.

### 18.9 Group A re-checked 13-Oct-2026 (committed locally)
Every Group A item was re-read against the code and re-run. Two real problems were found and fixed.

| Item | Result |
|---|---|
| TS-003 Chief Enquiry Officer | **Fixed.** The role could add employees after the roster locked, but Department, Designation and mobile number stay greyed out once the employee master has filled them — so a transfer (master out of date) could not be corrected. New prop `canOverrideEmployeeDetails` on `components/EmployeeAdd.js`, passed from `PEUpdateDetail.js` and `DEUpdateDetail.js`. Outdated comments in `utils/roleMapper.js` corrected (they still said "only role"). |
| TS-013 Enquiry Officer | **Fixed.** The DE list was limited, but the per-employee Appeal / Review rows returned in the same response (`employeeBusinessIdList`) were not, so the Appeal and Review screens still showed every case. Now limited to the same DEs (`service/DeEnquiryService.java`); 2 more tests (9 in `DeEnquiryServiceEnquiryOfficerScopeTest`). |
| TS-033 Notifications / reminders | **Fixed.** The reminder scheduler now runs every minute, but "already sent" was kept only in memory: every restart or deploy re-sent every overdue SMS / email, and each running instance sent its own copy. Now recorded in new table `eg_ebinder_reminder_sent` (migration `V20261013140000__eBinder_Reminder_Sent_ddl.sql`; `ReminderRepository`, `ReminderService`); if the database cannot be read it falls back to memory. 4 tests in `ReminderSentMemoryTest`. Stale "TESTING: day = one minute" comments removed (the value was already one day). |
| TS-023 / TS-024 Marathi | Checked: dropdown option text, search, headers and placeholders translate. The employee-selection dropdown shows employee names, which are not translated. Missing label rows and the cache problem: see 18.8. |
| TS-026 Hearing, multiple employees | Checked: the selection is stored under the form key, `CASE_HEARING` runs under Appeal-Review-Service per employee, the loop uses that service. Covered by `hearingBatch.test.js`. Not run against a live workflow. |

Re-run: fresh PostgreSQL with all migrations (41 of 44 apply; the 3 that do not are the older ones
named in 18.3), backend `mvn clean package` 149 tests pass, EBE jest 52 pass, libraries jest 5 pass,
no undefined variables in the Group A frontend files.

### 18.10 Group B re-checked 13-Oct-2026 (committed locally)
All 12 finished Group B items were re-read and re-run. The two changed list queries were run for the first
time against a real database with sample rows, and every persister path added this week was checked against the
JSON the backend really produces.

**Problems found and fixed**
| Item | Problem | Fix |
|---|---|---|
| TS-068 FFDE Punishment Order | The FFDE order is saved by the `insert-de-ffde-order` persister mapping, which read `description` and `punishmentCode` — fields the order class stopped having in June (replaced by the `punishments` list). The punishments an officer entered on this form were never stored, so they could not be read back. | Added `punishments` (JSONB) to the mapping (`configs/egov-persister/eBinder-peEnquiry-persister.yml`); insert run on PostgreSQL and the list comes back. |
| TS-066 7.8 Report Dispatch | On the main-enquiry view no employee is selected, so the form could have saved the details against the wrong employee. | Not offered there; the 7.8 Order shows as before. Offered on an employee's own case (`components/Workflow.js`). |
| TS-067 7.8 Order | The 7.8 review table still had Dispatch Number / Date columns, now always empty. | Columns removed (`modal/ReportSubmission.js`). |

**Verified on real data (PostgreSQL 16, sample rows)**
- PE list/detail and DE list/detail queries run without error. TS-054: the charged employee's date of retirement
  (2031-05-31) is returned, not the IO/EO officer's (2040-01-31). TS-063: PE Final Approval designations and the
  saved DE designations are returned.
- History lookups for the new 7.8 Report Dispatch form, appeal appointment, accept/reject appeal, enquiry report
  and punishment order run without error.
- New test `PersisterFieldNamesTest` (10 tests): every persister path added or changed for Groups A and B exists in
  the JSON of the matching payload class (a typo would silently save NULL).

**Found, not caused by this work, left as is**
- `PeEnquiryQueryBuilder.getEmpDataForChargeSheet` fails (refers to an alias `ed` it never joins). Nothing calls it.
- The `insert-de-ffde-order` mapping still reads `description` / `punishmentCode`; those two columns are saved empty.
- The repo's `eg_ebinder_sde_order` is more out of step with the code than 18.4 says: it has NOT NULL columns
  `ordernum` and `order_serve_date` that the application never writes, and lacks `sanctionNumber`, `sanctionDate`,
  `description`, `punishmentCode`. The deployed table must differ from the repo's migrations; a catch-up migration
  needs the real table definition first.

**Result:** backend `mvn clean package` 159 tests pass; EBE jest 52 pass; libraries jest 5 pass; no undefined
variables in the Group B frontend files (only the old `handleRemovePunishmentRow` bug, left alone on purpose).

### 18.11 TS-032 (partly) and TS-049 — Group B's last two items (13-Oct-2026, committed locally)
Both depend on the workflow-engine definition, which is not in this repository (the engine, not the code, decides
which role may perform which action). The one part that lives in this repo was built:

| Item | Done | Still open |
|---|---|---|
| TS-032 notify the respective lower levels | `PeEnquiryService.lowerLevelRolesFor` / `notifyLowerLevelsOfAction`, called at the end of `PeEnquiryController` `_process`: after a PE **report verification** (`REPORT_VERIFICATION_SDE/FFDE`) Level 3 is told; after a PE **authorisation** (`AUTHORIZE`) Level 2 and Level 3 are told (in-app). A failure to notify never blocks the action. `PeLowerLevelNotificationTest` (6 tests). | Level 2 does the verification, Level 1 / 1A the authorisation: the roles of those actions are in the engine definition. |
| TS-049 Punishment Order and 7.8 roles to Level 3 | Nothing in the repo to change. | Add `LEVEL_3_OFFICER` to the roles of those two actions in the engine definition. |

The mapping used for the notification (verification → Level 3; authorisation → Level 2 + 3) is my reading of the
requirement. Which actions count as "verification" and "authorisation" should be confirmed with the department.
Backend `mvn clean package`: 165 tests pass.

### 18.12 TS-042 "Others" for Department and Designation — checked 13-Oct-2026 (partial, committed locally)
The tracker listed it as "front end done, backend pending". Backend: nothing to change — Department and Designation
are saved as plain text. The front end was checked end to end for the forms that already offer "Others" with a
text box (Appeal / Review authority designation and the Department fields in `ChargesheetAcknowledgement.js` and
`ReportSubmission.js`).

| Bug found | Fix |
|---|---|
| After "Others" was chosen and the text typed, the dropdown went back to showing no selection (the typed text replaces "Others" as the value, and no option matches it) | The dropdown keeps showing "Others" while the text box is in use (`pickSelectedOption`) |
| If "Others" was chosen and the text box left empty, the form could be submitted and the word "Others" was saved as the department / designation | Submit stays disabled while a Department / Designation is a bare "Others" (`components/Workflowpopup.js`) |

New `utils/otherOption.js` and `__tests__/otherOption.test.js` (5 tests). EBE jest: 57 tests pass.

**Not covered — has no "Others" option today:** the Competent Authority designation list (`designationCA`: 7.8 Order,
PE First/Final Approval, Case Assigning officers, Create DE authorities, 7.8 Report Dispatch), the PE Department field,
and Add Employee. Adding them is more work than a fix and changes which designations officers may enter, so it should be
confirmed with the department first.


## 19. Configuration and MDMS alignment (16-Oct-2026)

This pass applied the repository-side configuration and master-data changes to the actual repositories at
`/home/tattva/Documents/bmc-configs` and `/home/tattva/Documents/bmc-mdms-data`. The similarly named directories
inside the BMC checkout were not edited in this pass.

### Training Suggestions

- **TS-003 — Chief Enquiry Officer role:** Added the `CHIEF_ENQUIRY_OFFICER` role definition to
  `bmc-mdms-data/data/mh/ACCESSCONTROL-ROLES/roles.json`. The role still must be deployed to Access Control and
  assigned to the intended employee; this repository change does not alter live users.
- **TS-013 — Enquiry Officer role:** Added the `ENQUIRY_OFFICER` role definition to the same Access Control roles
  master. Deployment and assignment to the intended employee are still required. Case-assignment contact details
  must continue to match the employee's HRMS mobile number, email or name.
- **TS-019 — Revised Department and Designation lists:** Updated the actual common-masters data by adding the two
  missing Department records (`PA76`, `PA99`) and the 438 missing Designation records. All existing codes and
  records were retained; shared records were identical to the revised source. The target now contains 53
  Departments and 477 Designations.
- **TS-001 and TS-002 — Marathi Charge Type and Designation labels:** No MDMS change was needed in this pass; the
  localization records are served by the separate localization service and are not stored in this MDMS repository.
- **TS-012 — Chargesheet SMS:** No deployment-config change was needed; the SMS notification topic is already
  configured in the eBinder service properties.
- **TS-033 — Notifications and reminders:** No additional `bmc-configs` change was needed; scheduler and PE SLA
  settings are already in `ebinder-v1/src/main/resources/application.properties`.
- **TS-023 — Marathi Charge Sheet dropdown text:** No MDMS change was made. The required translations belong to the
  localization service, and the existing charge/localization drafts are not yet approved or uploaded.
- **TS-024 — Marathi alerts and error messages:** No MDMS change was made. The translation rows are prepared in the
  EBE localization drafts and still require upload to the localization service.
- **TS-028 — Competent Authority designation choices:** No separate master was needed; the shared revised
  Designation list was updated under TS-019. Department approval of any additional manually-entered values remains
  governed by the existing `Others` behavior.
- **TS-032 — Level 2 verification and Level 1/1A authorization:** No workflow definition was changed here. The
  workflow service definition is external to these repositories; the prepared admin script remains the deployment
  path for the role update.
- **TS-042 — Department/Designation “Others”:** No MDMS record is needed; entered values are stored as plain text.
  The change-log's remaining uncovered dropdowns/department decision are unchanged.
- **TS-049 — Punishment Order and 7.8 role mapping:** No workflow definition was changed here. The prepared
  workflow-service admin script remains pending deployment.
- **TS-063 — Ordering and Sanctioning Authority designations:** The actual Designation master now includes all
  revised source entries used by these dropdowns. The persister mapping for the saved fields is listed below.
- **TS-064 — Marathi charge names:** No localization data was published. The draft wording still requires
  department review and an authorized localization upload.

### Configuration mappings

Updated `bmc-configs/egov-persister/eBinder-peEnquiry-persister.yml` with the current EBE mappings. All 60 mappings
from the current project configuration are present, and the existing `delete-pe-io-details` topic was retained for
backward compatibility.

- **CR-004 — Enquiry Report Submission Dispatch Details:** Added/updated the persister mapping for the report
  submission dispatch and sanctioning designation fields.
- **CR-005 — Enquiry Report dispatch label/field changes:** Retained the compatible persistence mapping for the
  renamed employee dispatch number and deprecated form fields.
- **CR-006 — Employee-wise report dispatch:** The mapping supports the per-employee payload emitted for batch
  submissions.
- **CR-007 — Acknowledgement of Enquiry Report:** Added the acknowledgement, statement and final statement fields
  to the report-sanction mapping.
- **CR-008 — Deprecated acknowledgement fields:** Kept database compatibility fields in the mapping; the UI
  removal is not part of this configuration update.
- **CR-010 — Final Enquiry Report Approval:** Added the sanctioning authority, order number and order date fields
  to the report-sanction mapping.
- **CR-011 — Show Cause Notice submitted to CA:** Added the once-per-department upsert mapping.
- **CR-012 — Acknowledgement of SCN:** Added the employee acknowledgement, statement and final-report fields to
  the Show Cause Notice mapping.
- **CR-013 — Post-approval CA/DL orders:** Added the conflict-upsert mapping keyed by DE, department and order
  type.
- **CR-014 — Punishment Order submitted to CA:** Added the once-per-department upsert mapping.
- **CR-001 — Reverse a closure:** Added PE and DE closure-reversal persistence mappings. Workflow actions and the
  two-step approval are still external deployment work.
- **TS-018 — Appeal Authorities 1 and 2:** Added Appeal Authority 2 name and designation to the appointment
  mapping.
- **TS-050 — Accept/Reject Appeal decision:** Added the appeal decision update mapping for order number/date.
- **TS-063 — Create DE authority designations:** Added ordering and sanctioning authority designation fields to
  the DE save mapping.
- **TS-066 — 7.8 Report Dispatch Details:** Added the upsert mapping for one dispatch-details row per employee case.
- **TS-068 — FFDE Punishment Order:** Added the `punishments` JSONB field to the order mapping.

### Validation and remaining deployment work

- The Department, Designation, roles and master-config JSON files parse successfully. Department and Designation
  codes are unique, and the two new EBE role codes are unique and use the existing
  `ACCESSCONTROL-ROLES.roles` master schema. The pre-existing duplicate `TL_APPROVER` records were left unchanged
  because they are unrelated to EBE.
- The eBinder YAML parses, has 61 unique topics (60 current plus the retained legacy topic), and the 60 current
  mappings match the project configuration. `PersisterFieldNamesTest` passed: 10 tests, 0 failures, 0 errors.
- The MDMS repository's `test.py` completed without reporting malformed JSON or missing tenant/module fields.
- Database-backed persister SQL validation could not be run because this environment cannot access the Docker API.
- The role definitions still need to be deployed and assigned to employees. Workflow role changes (TS-030, TS-032,
  TS-049 and CR-001) and localization uploads (TS-023, TS-024 and TS-064) remain pending their external approvals,
  service access or department review.

## 20. TS-063 legacy DE edit fields (16-Oct-2026)

- Added the Ordering Authority Designation and Sanctioning Authority Designation fields to the legacy live-case DE edit screen. The values are prefilled from the saved DE, shown read-only outside edit mode, and selectable from the existing `desigca` options while editing.
- Included both values in the existing DE save payload. The backend model, row mapper, query, persister fields, and migration for these values were already present, so no backend or database change was needed.
- Validation: EBE Jest suite passed (17 suites, 87 tests); EBE package build passed (CJS and ESM); `git diff --check` passed.

## 21. Re-check of non-SAP tracker items (16-Oct-2026)

- **TS-005 — DE resubmission:** Remains blocked pending the Enquiry Department's decision on the resubmission behavior. No workflow was invented.
- **TS-030 — Extension routing:** Frontend work is recorded as complete; routing and authorization require the external workflow definition. No workflow host was configured in this environment.
- **TS-032 — PE authorization roles:** The notification code and update script are ready. Applying the server workflow change requires an admin token and workflow host, neither of which is available here.
- **TS-049 — Punishment Order / 7.8 roles:** The update script is ready. Applying and verifying it requires an admin token and workflow host, neither of which is available here.
- **TS-053 — Stage-wise and zone-wise reports:** Re-inspection found the current `EBinderAnalytics.js` already builds active DE and PE report sheets with zone filters, stage/form details, and a closed-case sheet using the SAP 3743 layout. No duplicate report implementation was added. The eBinder package build passed; no report-specific automated test was found, so live data/export verification remains outstanding.
- **TS-056 — Chargesheet email:** The attachment/public-link handling and unit tests are present. Live mail-pod and filestore-host verification remains a deployment check.
- **TS-059 — Employee nickname:** The fallback checks the known candidate API field names and has unit tests. The real employee API response is unavailable here, so the actual nickname field remains unconfirmed.
- **TS-064 — Marathi charge labels:** The 48-row draft remains available and was checked against the charge master. Department review and an authorized localization upload are still required; no wording was published from this environment.

No SAP-related tracker items were changed in this re-check. TS-025 and TS-043 remain Not Required as recorded above.

## 22. UAT results (28 and 29-Oct-2026)

Tested by hand by Alekh Banshwar. Steps: `EBE_Manual_Test_Steps.md`. Results and screenshots: `DEV Screenshots/`. Tracker: the CSV and `Enquiry_Binder_Training_Tracker_with_UAT_colours.xlsx` (new columns "Where to test" and "How to test").

**Passed (15):** TS-001, TS-002, TS-007, TS-008, TS-009, TS-023, TS-029, TS-042, TS-044, TS-052, TS-063, TS-064, TS-065, TS-066, TS-067.

- **TS-007 / TS-008 / TS-052 — SAP:** a DE (`HO-MH-DE-ENQ-2026-10-29-017640`) was verified by Level 2 (EBE-10014), authorised by Level 1/1A (EBE-10017) and sent to SAP. SAP answered HTTP 201 and the record is in the SAP list with all 8 fields. SAP switched its CSRF check off; eBinder sends `X-Requested-With: X` (commit `cd8a811dd`), no SAP login needed. Steps 5 to 8 of the TS-052 test were not shown.
- **TS-023 / TS-064 — Marathi charge names:** the Charge Sheet dropdowns show the charge names in Marathi when the language is Marathi (built-in list of 42 charges, matched by the English text; commit `d03732f0f`). The department has not yet checked the wording.
- **TS-066 / TS-067:** a typed "Others" Competent Authority designation in the 7.8 Report Dispatch and 7.8 Order forms is saved to the designation list (commit `441f689c9`).
- **TS-019:** 49 designations added to the master (`bmc-mdms-data`, commit `1d4ccdd`). The Department list still waits for codes from the department.

**Partly tested:** TS-011 (the case list shows CLOSED, inbox and reports not checked), TS-062 (hint seen, FFDE subject saved; an SDE with a different subject still to do), TS-068 (needs a new FFDE case whose 7.8 Order code is not 2, 20, 23 or 25).
