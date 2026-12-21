# E-Binder (Enquiry Binder) - UAT test report, 30-Oct-2026

**System:** UAT site https://upyog.tattvagavi.org (deployed code; local fixes from today are *not* deployed)
**Source of items:** Google Sheet "Enquiry_Binder_Training_Tracker_with_UAT" (Training Suggestions), local copy
`Enquiry_Binder_Training_Tracker_with_UAT_colours.xlsx` (updated item by item, plus a "UAT Bugs" sheet)
**Tested by:** Claude, real Chrome browser driven with Playwright, one tab per login
**Evidence:** `DEV Screenshots/<TS-id>/` (README + screenshots per item), `DEV Screenshots/BUGS/<bug>/` (README with steps / expected / actual), index in `DEV Screenshots/README.md`
**Fixes:** `UAT_Fixes_2026-10-30.md`

## 1. Summary

| | Count |
|---|---|
| Items in the tracker | 67 (TS-005 removed at the user's request) |
| ✅ Passed | **50** (all verified on live UAT today, including a re-check of the 22 items that had passed earlier) |
| 🔵 Fixed – Pending Deployment | **2** - TS-009, TS-044 (bug found in the re-check, fixed locally) |
| ❌ Failed | **6** - TS-002, TS-019, TS-024, TS-026, TS-027, TS-050 |
| ⛔ Blocked | **7** - TS-003, TS-012, TS-032, TS-033, TS-049, TS-053, TS-056 |
| ➖ Not Required | **2** - TS-025, TS-043 |
| ⏳ Pending | **0** |
| Bugs found | **18** (BUG-01 ... BUG-18): 7 fixed locally – Pending Deployment, 11 open |

**Overall status:** the E-Binder flows work end to end on UAT (PE -> DE (SDE and FFDE) -> chargesheet ... punishment order -> case close -> appeal -> review), with 6 failed items, 2 waiting for deployment of a fix, 7 blocked by environment / admin tasks, and 18 bugs (3 High). **Not ready to sign off** until the High bugs (BUG-01, BUG-07, BUG-14) are fixed and the failed items are resolved.

## 2. Failed items

| Item | What fails | Bug |
|---|---|---|
| TS-002 | (re-check) A designation saved in English (employees added through Employee Master, e.g. 'Junior Engineer ( B&R)') stays English; Marathi text exists. | BUG-13 |
| TS-050 | (re-check) After Reject Appeal the offered Case Close always fails (workflow has no CASE_CLOSE), so the case stays UNDER APPEAL. | BUG-14 (High) |
| TS-019 | Designation dropdown repeats names (e.g. "Dy. Municipal Secretary" 6 times; 20 names, 38 extra rows). New designations and "विभक्त कर्मचारी" are present. | BUG-02 (data decision) |
| TS-024 | In Marathi: 7.8 Order shows as "पुनरावलोकन" (Review); several texts stay English; impossible dates are silently changed so the invalid-date message never shows. The listed alert texts themselves are translated. | BUG-04, BUG-05 (fixed locally), rest open |
| TS-026 | One hearing for several employees cannot be used: the Case Hearing form never shows the employee picker. | BUG-11 |
| TS-027 | Warning / fine / follow-up remark is saved on the employee (View Remark) but the PE Workflow Action Timeline does not show the Submission For Closure step or the remark. | BUG-12 |

## 3. Blocked items and reasons

| Item | Reason | Who can unblock |
|---|---|---|
| TS-003 | No login has the role CHIEF_ENQUIRY_OFFICER | HRMS admin: create the role, give it to a test user |
| TS-012, TS-033, TS-056 | No email or SMS reaches testers on UAT (mail service topic, `sms.enabled`, DLT template) | DevOps / BMC IT |
| TS-032 | Workflow on UAT: PE AUTHORIZE still allowed for Level 2, not for Level 1 (Level 2-only login is offered Authorize) | Admin: run `update_pe_authorize_roles.sh` (APPLY=yes) |
| TS-049 | Workflow on UAT: Punishment Order not allowed for Level 1A | Admin: run `update_punishment_order_roles.sh` (APPLY=yes) |
| TS-053 | Stage-wise reports not built | Development |

## 4. Bugs

| Bug | Severity | Item | Status |
|---|---|---|---|
| BUG-01 DE page opened by URL / reload shows the previously opened DE | High | all DE items | Fixed – Pending Deployment (`f8f1776e7`) |
| BUG-02 Designation names repeated | Medium | TS-019 | Open (department to choose codes) |
| BUG-03 Appeal authority labels raw keys / misspelt headers | Low | TS-018 | Labels fixed – Pending upload (`c7e06d501`); spelling open |
| BUG-04 Marathi "7.8 Order" reads "Review" | Medium | TS-024 | Fixed – Pending upload of labels (`c7e06d501`) |
| BUG-05 Impossible dates silently changed (45/19/2026 -> 14/08/2027) | Medium | TS-024 | Fixed – Pending Deployment (`672e5c7ac`) |
| BUG-06 Extension: reason required even when granted; raw key title | Low/Medium | TS-030 | Fixed – Pending Deployment (`e6c257dbc`, `c7e06d501`) |
| BUG-07 SDE: after Employee Extension the workflow moves to Appeal-Review-Service; first Employee Reply fails | High | TS-030, TS-037 | Open |
| BUG-08 SDE Remarks action for Level 3 opens an empty form | Medium | TS-037, TS-040 | Open |
| BUG-09 Analytics: closed / appealed DE counted under "Track OTHER" | Medium | TS-022 | Open |
| BUG-10 Timeline "Reject Appeal Details" shows no data | Low | TS-050 | Fixed – Pending Deployment (`d26b6efaf`) |
| BUG-11 Case Hearing multi-employee picker never shown | Medium | TS-026 | Open |
| BUG-12 PE closure step / remark not in the timeline | Medium | TS-027 | Open |
| BUG-13 English-stored designation not shown in Marathi | Medium | TS-002 | Open |
| BUG-14 Case Close after Reject Appeal always fails | High | TS-050 | Open (workflow config) |
| BUG-15 Marathi Chargesheet loses the MMC Act default | Low/Medium | TS-010, TS-034 | Open |
| BUG-16 Duplicate DE_INITIATE SAP records for one DE | Medium | TS-007, TS-052 | Open (to confirm) |
| BUG-17 Pasted subject over 225 characters dropped | Low | TS-009 | Fixed – Pending Deployment (`29e3125b3`) |
| BUG-18 Level 3 offered Case Assigning after a closing 7.8 code | Medium | TS-044 | Fixed – Pending Deployment (`4faabbb38`) |

All local commits are on branch `alekhdev`, **not pushed, not deployed**. Labels need `ebinder-v1/migration/localisation/upload_labels.sh` with an admin token.

## 5. Role-wise results

| Login | Role(s) | Used for | Result |
|---|---|---|---|
| EBE-10015 Neeraj | Level 3 | PE create / initiate / case assessment ... report writing; DE chargesheet, 7.8 order, case assigning, hearing, PO report, punishment order; appeal request | Works; Employee Master is "Access Denied" (expected); offered the empty SDE Remarks action (BUG-08); session ended twice during the day (re-login needed) |
| EBE-10014 Utkarsh Mishra | Level 2 + Level 1 | First Approval, Case Close, appeal (submit to CA, reject) | Works |
| EBE-10016 Bal Krishna yadav | Level 2 only (tracker said Level 1) | Report Verification, Final Approval, Submission for DE, Create DE, SDE Remarks | Works; **is offered PE Authorize** (TS-032) |
| EBE-10017 Bal Krishna | Level 1A (+ DYGM) | PE Authorize | Works; not offered Punishment Order (TS-049) |
| alekhdev | SUPERUSER, HRMS_ADMIN | Employee Master, Request Review and review steps | Works |
| Chief Enquiry Officer / Enquiry Officer | - | TS-003, TS-013/014 EO parts | No login exists |

## 6. Test data created today (all marked "UAT TEST" / remarks "UAT test 30-Oct-2026")

- PEs: Z1-ENQ-2026-10-30-001951 (authorised), -001953 (authorised), -001954 (submission for closure)
- DEs: Z1-MH-DE-ENQ-2026-10-30-017650A (SDE; SAP record verified, waiting for authorisation - authorising it sends it to SAP), -017652 (FFDE, 2 employees, at Case Assigning), -017652A (SDE; SAP record rejected), -017653 (FFDE without PE, employee 8955902, 7.8 Order code 2). Creating DEs also writes SAP records.
- Test employees in Employee Master: 8955901 "UAT Testone", 8955902 "UAT Testtwo" (contact = the user's own test details)
- Steps submitted on existing test DEs: 017558 (enquiry report approval, punishment order, case close, appeal rejected), 017475 (hearings 1-2, PO report), 017495 (7.8 dispatch, 7.8 order), 017499A (acknowledge, extension, reply, SDE punishment order), 017456-A (acknowledge, reply), 017494 (appeal: request, submit to CA, accept, appoint officer, hearing, hearing completed), DE-CELL 017560 (review up to Hearing (Review))
- No real (legacy) case was changed.

## 6b. Re-check round (same day)
All 22 items that had passed before 30-Oct were checked again on live UAT with fresh screenshots (`R0n_*.png` in each item folder):
18 confirmed Passed, TS-002 and TS-050 Failed (BUG-13, BUG-14), TS-009 and TS-044 Fixed – Pending Deployment (BUG-17, BUG-18).
TS-052: the final authorise by a second officer was not repeated (it would send test data to SAP).

## 7. Observations to check (not raised as bugs yet)

- PE Department chosen at PE creation shows "Select department" on the PE page and on Create DE (may not be saved, or saved in English while the list is Marathi).
- Opening Create DE for a second PE in the same tab showed the first PE's two authority designations (may be real data; check).
- Case Assessment dates are pre-filled one day after Initiate (31/10 for a 30/10 initiate).
- Every visit to PE Create uses up a new Enquiry Code number.
- Accept Appeal overwrites the Appeal Sanction Number entered at Submit to CA.
- Review Order Description is free text, while the Appeal Order Description is a 118-code dropdown.
- Unit test `otherDropdowns.test.js` fails (5 tests) on the committed code: it expects an `onSelectionChange` prop and hint text that `NameDropdownWithOther` does not have.

## 8. Retest after deployment (next round)

Retest **all 67 items** with fresh screenshots. In particular: BUG-17 (paste 300 characters into the subject), BUG-18 (7.8 code 2 as Level 3), BUG-01 (reload a DE URL), BUG-05 (type 45/19/2026), BUG-06 (extension Yes without reason), BUG-10 (Reject Appeal timeline), labels after `upload_labels.sh` (BUG-03/04/06), TS-032 / TS-049 after the role scripts, TS-003 / TS-013 / TS-014 with Chief Enquiry Officer and Enquiry Officer logins, TS-012 / TS-033 / TS-056 once mail and SMS work.



-- 1. Do the DE columns exist?
SELECT column_name FROM information_schema.columns
WHERE table_name = 'eg_ebinder_de_enquiry'
  AND column_name IN ('ordering_authority_desig','sanctioning_authority_desig','pedepartment','pesubdepartment');

-- 2. Which E-Binder migrations have run? (Flyway history table, visible in your list as "ebinder-v1_schema")
SELECT version, description, success, installed_on
FROM "ebinder-v1_schema" ORDER BY installed_rank DESC LIMIT 30;
