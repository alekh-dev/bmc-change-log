# Enquiry Binder - How to test each change (step by step)

This guide lets anyone check, by hand, that each change in the Enquiry Binder works.
You do not need to know programming. Follow the steps and compare what you see with "You should see".

The list of changes comes from the training tracker (68 items, TS-001 to TS-068).

---

## Status of every item (one row per item)

This table lists **every** item of the training tracker on its own line, so you can see at once which are finished.

| Status | Meaning |
|---|---|
| ✅ Passed | Tested by hand and it worked |
| ⬜ Not tested yet | Built, waiting for someone to test it by hand |
| ⏳ Waiting | Cannot be fully tested yet (the reason is in the Note column) |
| 🚫 Not built | Not developed yet |
| ➖ Not needed | No change needed |

Total: ✅ Passed 22, ⏳ Waiting 7, ⬜ Not tested yet 35, 🚫 Not built 2, ➖ Not needed 2 (of 68).

| Item | What it is about | Status | Note | Steps |
|---|---|---|---|---|
| TS-001 | Charge Type should be displayed in Marathi by default, even when English is sele | ✅ Passed | Tested 28-Oct-2026, Alekh Banshwar | [open](#ts-001---charge-type-is-shown-in-marathi) |
| TS-002 | Designation should be displayed in Marathi, even when English is selected | ✅ Passed | Tested 28-Oct-2026, Alekh Banshwar | [open](#ts-002---designation-is-shown-in-marathi) |
| TS-003 | On employee transfer or addition of a new employee, provide the Chief Enquiry Of | ⏳ Waiting | admin creates the roles | [open](#ts-003---chief-enquiry-officer-can-add-and-correct-employees) |
| TS-004 | Provide the remarks field next to the respective checkbox instead of at the end  | ✅ Passed | Tested 29-Oct-2026, Alekh Banshwar | [open](#ts-004---de-submission-remarks-next-to-the-tick-box) |
| TS-005 | Provide a DE resubmission option if correction is required after authorisation | 🚫 Not built | Waiting for the Enquiry Department to confirm | [open](#ts-005---de-resubmission-after-authorisation-not-built-yet) |
| TS-006 | Remove the "-" before the SDE DE number; the letter "A" should directly follow t | ✅ Passed | Tested 29-Oct-2026, Alekh Banshwar | [open](#ts-006---sde-number) |
| TS-007 | On initiating SDE/FFDE, push records to SAP for Chargesheet, 7.8, Punishment Ord | ✅ Passed | Sent to SAP 29-Oct-2026 (HTTP 201) | [open](#ts-007---case-details-are-sent-to-sap) |
| TS-008 | SAP does not accept alphanumeric DE numbers; confirm whether SAP validation is t | ✅ Passed | SAP accepted the letters in the DE number | [open](#ts-008---de-numbers-with-letters-are-accepted-by-sap) |
| TS-009 | SAP accepts a maximum of 225 characters for Subject; limitation to be confirmed | ✅ Passed | 225 characters, 29-Oct-2026 | [open](#ts-009---enquiry-subject-length) |
| TS-010 | "Punishable under MMC Act" field should display 83(3) by default | ✅ Passed | Tested 30-Oct-2026, Alekh Banshwar | [open](#ts-010---sde-chargesheet-shows-the-mmc-act-default) |
| TS-011 | Closed cases still show status "Initiate SDE"; update status to "Closed" in UI a | ✅ Passed | Tested 30-Oct-2026, Alekh Banshwar (E-Binder has no separate inbox) | [open](#ts-011---closed-case-shows-the-status-closed) |
| TS-012 | Send SMS along with email to the accused employee regarding the Chargesheet | ⏳ Waiting | Code done, tested in the app; email and SMS not received (live mail / SMS setup needed, see section) | [open](#ts-012---sms-with-the-chargesheet) |
| TS-013 | Enquiry Officer should view all PEs zone-wise and only those DEs assigned to the | ✅ Passed | Tested 30-Oct-2026, Alekh Banshwar (Enquiry Officer-only login not tested) | [open](#ts-013---enquiry-officer-sees-only-their-own-cases) |
| TS-014 | Case Received Date to be greyed out for Level 3; after assignment, Enquiry Offic | ✅ Passed | Tested 30-Oct-2026, Alekh Banshwar (Enquiry Officer part not tested) | [open](#ts-014---case-received-date-in-case-assigning) |
| TS-015 | Add Written Statement Received – Yes/No | ⏳ Waiting | Part tested 30-Oct-2026: Yes with date and the label "*" seen; empty-date and No checks still to do | [open](#ts-015---po-report-written-statement-received) |
| TS-016 | Reduce space between Punishment Code and Description so the full description is  | ⬜ Not tested yet |  | [open](#ts-016---punishment-order-code-and-description) |
| TS-017 | Appeal Sanction No | ⬜ Not tested yet |  | [open](#ts-017---appeal-sanction-number-and-date) |
| TS-018 | Add Name and Designation of Appeal Authority 1 and 2 in Appoint Appeal Officer f | ⬜ Not tested yet |  | [open](#ts-018---appoint-appeal-officer-two-authorities) |
| TS-019 | Update revised Department and Designation list provided by Enquiry Department | ⏳ Waiting | Designation list updated; Department list waits for codes from the department | [open](#ts-019---updated-department-and-designation-lists) |
| TS-020 | Display Punishment Order details in Hearing Completed (Appeal) screen for revisi | ⬜ Not tested yet |  | [open](#ts-020---hearing-completed-appeal) |
| TS-021 | Display Punishment Order details in Review process for revision or retention | ⬜ Not tested yet |  | [open](#ts-021---review) |
| TS-022 | If Punishment Order is passed and Acknowledgement Date entered before Appeal sta | ⬜ Not tested yet |  | [open](#ts-022---case-closed-count-and-status) |
| TS-023 | On changing language, all dropdown list text in Charge Sheet form should display | ✅ Passed | Tested 28-Oct-2026, Alekh Banshwar | [open](#ts-023---charge-sheet-dropdowns-in-marathi) |
| TS-024 | On selecting Marathi, all text including alert and error messages should change  | ⬜ Not tested yet |  | [open](#ts-024---all-messages-in-marathi) |
| TS-025 | Pension Check option for FFDE, similar to SDE, during Charge Sheet action | ➖ Not needed |  | - |
| TS-026 | Allow selection of multiple employees during Hearing, as the Hearing form is the | ⬜ Not tested yet |  | [open](#ts-026---one-hearing-for-many-employees) |
| TS-027 | Reflect follow-up actions, precautionary actions, warning or fine imposed on acc | ⬜ Not tested yet |  | [open](#ts-027---follow-up-warning-and-fine-in-the-pe-workflow) |
| TS-028 | Update Designation of Ordering Authority dropdown with Competent Authority desig | ⬜ Not tested yet |  | [open](#ts-028---ordering-authority-designation-in-a-pe) |
| TS-029 | Ensure Marathi conjunct characters (संयुक्त अक्षरे) render correctly in all repo | ✅ Passed | Excel report checked 28-Oct-2026; PDF not checked | [open](#ts-029---marathi-joined-letters-in-reports) |
| TS-030 | Record proposed extension at Level 3; route to Level 2/1 for authorisation (noti | ⏳ Waiting | only the screen can be tested | [open](#ts-030---extension-request-by-level-3-screen-only) |
| TS-031 | Enquiry Type dropdown to include: PE Closure (Entire PE Closed); PE Closure + Ot | ⬜ Not tested yet |  | [open](#ts-031---enquiry-type-at-pe-final-approval) |
| TS-032 | Verification by Level 2; authorisation rights to Level 1 and 1A; notify action/s | ⏳ Waiting | admin role script | [open](#ts-032---pe-level-2-verifies-level-1--1a-authorises) |
| TS-033 | Cross-verify email and SMS notifications and reminders are properly configured a | ⬜ Not tested yet |  | [open](#ts-033---reminders) |
| TS-034 | Punishable MMC Act default: SDE – "31 – Punishable MMC Act 83(3)"; FFDE – "34 –  | ⬜ Not tested yet |  | [open](#ts-034-ts-036---chargesheet-punishable-under-mmc-act) |
| TS-035 | Provide preview of uploaded file before proceeding | ⬜ Not tested yet |  | [open](#ts-035---preview-of-the-uploaded-file) |
| TS-036 | Replace "Breach of Pension Rule" with "Punishable under MMC Act" at current posi | ⬜ Not tested yet |  | [open](#ts-034-ts-036---chargesheet-punishable-under-mmc-act) |
| TS-037 | Remove "7.8 Order" label from the entire "Remarks from Enquiry Department" form | ⬜ Not tested yet |  | [open](#ts-037---no-78-order-label-in-sde-remarks) |
| TS-038 | Rename form to "Order/Punishment Order" for both FFDE and SDE | ⬜ Not tested yet |  | [open](#ts-038---form-name) |
| TS-039 | Display completed steps out of total steps (e.g., 3 of 5 steps completed) | ⬜ Not tested yet |  | [open](#ts-039---steps-completed-in-the-timeline) |
| TS-040 | Display Enquiry Type – FFDE and SDE (if type changed and case closed for an empl | ⬜ Not tested yet |  | [open](#ts-040---enquiry-type-shown) |
| TS-041 | Stipulated period default: SDE – 30 days; FFDE – show both 30 and 60 days | ⬜ Not tested yet |  | [open](#ts-041---stipulated-period) |
| TS-042 | Add "Other" option with manual input for Department and Designation across the a | ✅ Passed | Employee Master checked; other screens still to check | [open](#ts-042---others-choice-in-department-and-designation-dropdowns) |
| TS-043 | Restrict SDE punishment codes to 2,3,4,7,20,22,24,25,48 | ➖ Not needed |  | - |
| TS-044 | If Punishment code 2, 20, 23 or 25 is selected, case should be closed (FFDE) | ✅ Passed | Tested 28-Oct-2026 (local build, UAT backend) | [open](#ts-044---ffde-some-punishment-codes-close-the-case) |
| TS-045 | Add labels "Enquiry Officer details" and "Presenting Officer details"; use full  | ⬜ Not tested yet |  | [open](#ts-045---labels-in-case-assigning) |
| TS-046 | Rename Next case hearing as Case hearing 1, 2…; show Date of Hearing against eac | ⬜ Not tested yet |  | [open](#ts-046---case-hearing-1-2-3) |
| TS-047 | In Case hearing table, show Case hearing date first, then Next hearing date | ⬜ Not tested yet |  | [open](#ts-047---order-of-columns-in-the-case-hearing-table) |
| TS-048 | Rename to "Acknowledgement of enquiry report by employee" (manual); calculate de | ⬜ Not tested yet |  | [open](#ts-048-and-ts-058---enq-report-submission-form) |
| TS-049 | Map Punishment Order and 7.8 user roles to Level 3 along with Levels 2, 1 and 1A | ⏳ Waiting | admin role script | [open](#ts-049---punishment-order-and-78-order-for-all-levels) |
| TS-050 | Submit to CA (Appeal): if rejected, stop flow and provide fields for Appeal Orde | ⬜ Not tested yet |  | [open](#ts-050---submit-to-ca-appeal-reject) |
| TS-051 | Appeal Order Description: dropdown of code and description for all 118 punishmen | ⬜ Not tested yet |  | [open](#ts-051---appeal-order-description) |
| TS-052 | Wherever data is pushed to SAP, verification by Level 2; authorisation by Level  | ✅ Passed | Verified, authorised, sent 29-Oct-2026 (steps 5 to 8 not shown) | [open](#ts-052---level-2-verifies-level-1--1a-authorises-then-it-goes-to-sap) |
| TS-053 | Stage-wise reports with complete form details, including zone-wise PE and DE rep | 🚫 Not built |  | - |
| TS-054 | Show Date of Retirement against each employee in Add Employee | ⬜ Not tested yet |  | [open](#ts-054---date-of-retirement-in-add-employee) |
| TS-055 | Make Statement date non-mandatory in Add Employee | ⬜ Not tested yet |  | [open](#ts-055---statement-date-is-optional-in-add-employee) |
| TS-056 | Chargesheet link in email to employee's personal email does not open and shows e | ⬜ Not tested yet |  | [open](#ts-056---chargesheet-email-to-a-personal-email-address) |
| TS-057 | Show delay in days from Final Hearing Date (Hearing form) to PO Report Date | ⬜ Not tested yet |  | [open](#ts-057---po-report-days-of-delay) |
| TS-058 | Rename form to "Enq Report Submission/CA first approval" | ⬜ Not tested yet |  | [open](#ts-048-and-ts-058---enq-report-submission-form) |
| TS-059 | Check whether nickname is provided in API; consider it for fetching employee nam | ⬜ Not tested yet |  | [open](#ts-059---employee-name) |
| TS-060 | SDE/FFDE to be marked in PE stage Submission for DE in Remarks | ⬜ Not tested yet |  | [open](#ts-060---choose-sde-or-ffde-when-submitting-a-pe-for-de) |
| TS-061 | Provide option to edit and save Subject in Create Departmental Enquiry screen | ✅ Passed | Tested 29-Oct-2026, Alekh Banshwar | [open](#ts-061---edit-and-save-the-subject-in-create-de) |
| TS-062 | Subject to be different for SDE and FFDE | ⬜ Not tested yet |  | [open](#ts-062---sde-and-ffde-can-have-different-subjects) |
| TS-063 | Add Designation of Ordering Authority and Sanctioning Authority dropdowns in DE/ | ✅ Passed | Tested 29-Oct-2026; PE auto-fill works, shown as Others | [open](#ts-063---ordering-and-sanctioning-authority-in-create-de) |
| TS-064 | All charges in Chargesheet form to show in Marathi | ✅ Passed | Passed on local build 28-Oct-2026; live needs deploy or upload; department to confirm wording | [open](#ts-064---all-charges-in-marathi-draft) |
| TS-065 | Make Sub Department non-mandatory in Dispatch | ✅ Passed | Tested 28-Oct-2026 (local build, UAT backend) | [open](#ts-065---dispatch-sub-department-is-optional) |
| TS-066 | New form after Employee Reply (FFDE only): 7.8 Report Dispatch Details – Dispatc | ✅ Passed | Tested 28-Oct-2026 (local build, UAT backend) | [open](#ts-066---new-form-78-report-dispatch-details-ffde-only) |
| TS-067 | Remove Dispatch No./Date of 7.8 Order; move Order No./Order Date of 7.8 Order in | ✅ Passed | Tested 28-Oct-2026 (local build, UAT backend) | [open](#ts-067---78-order-form) |
| TS-068 | Rename Sanction No./Date to Order No./Order Date; auto-fetch from Final Enquiry  | ⬜ Not tested yet |  | [open](#ts-068---ffde-punishment-order) |

---

## All items (click to jump)

✅ = passed (tested by hand). The others are not passed yet; see the status table above.

- ✅ [TS-001 - Charge Type is shown in Marathi](#ts-001---charge-type-is-shown-in-marathi)
- ✅ [TS-002 - Designation is shown in Marathi](#ts-002---designation-is-shown-in-marathi)
- [TS-003 - Chief Enquiry Officer can add and correct employees](#ts-003---chief-enquiry-officer-can-add-and-correct-employees)
- ✅ [TS-004 - DE Submission: remarks next to the tick box](#ts-004---de-submission-remarks-next-to-the-tick-box)
- 🚫 [TS-005 - DE resubmission after authorisation (not built yet)](#ts-005---de-resubmission-after-authorisation-not-built-yet)
- ✅ [TS-006 - SDE number](#ts-006---sde-number)
- ✅ [TS-007 - Case details are sent to SAP](#ts-007---case-details-are-sent-to-sap)
- ✅ [TS-008 - DE numbers with letters are accepted by SAP](#ts-008---de-numbers-with-letters-are-accepted-by-sap)
- ✅ [TS-009 - Enquiry Subject length](#ts-009---enquiry-subject-length)
- ✅ [TS-010 - SDE Chargesheet shows the MMC Act default](#ts-010---sde-chargesheet-shows-the-mmc-act-default)
- [TS-034, TS-036 - Chargesheet: "Punishable under MMC Act"](#ts-034-ts-036---chargesheet-punishable-under-mmc-act)
- ✅ [TS-011 - Closed case shows the status Closed](#ts-011---closed-case-shows-the-status-closed)
- [TS-022 - Case Closed count and status](#ts-022---case-closed-count-and-status)
- [TS-012 - SMS with the Chargesheet](#ts-012---sms-with-the-chargesheet)
- ✅ [TS-013 - Enquiry Officer sees only their own cases](#ts-013---enquiry-officer-sees-only-their-own-cases)
- ✅ [TS-014 - Case Received Date in Case Assigning](#ts-014---case-received-date-in-case-assigning)
- [TS-015 - PO Report: Written Statement Received](#ts-015---po-report-written-statement-received)
- [TS-016 - Punishment Order: code and description](#ts-016---punishment-order-code-and-description)
- [TS-017 - Appeal: sanction number and date](#ts-017---appeal-sanction-number-and-date)
- [TS-018 - Appoint Appeal Officer: two authorities](#ts-018---appoint-appeal-officer-two-authorities)
- [TS-019 - Updated Department and Designation lists](#ts-019---updated-department-and-designation-lists)
- [TS-020 - Hearing Completed (Appeal)](#ts-020---hearing-completed-appeal)
- [TS-021 - Review](#ts-021---review)
- ✅ [TS-023 - Charge Sheet dropdowns in Marathi](#ts-023---charge-sheet-dropdowns-in-marathi)
- [TS-024 - All messages in Marathi](#ts-024---all-messages-in-marathi)
- [TS-026 - One hearing for many employees](#ts-026---one-hearing-for-many-employees)
- [TS-027 - Follow-up, warning and fine in the PE workflow](#ts-027---follow-up-warning-and-fine-in-the-pe-workflow)
- [TS-028 - Ordering Authority designation in a PE](#ts-028---ordering-authority-designation-in-a-pe)
- ✅ [TS-029 - Marathi joined letters in reports](#ts-029---marathi-joined-letters-in-reports)
- [TS-030 - Extension request by Level 3 (screen only)](#ts-030---extension-request-by-level-3-screen-only)
- [TS-031 - Enquiry Type at PE Final Approval](#ts-031---enquiry-type-at-pe-final-approval)
- [TS-032 - PE: Level 2 verifies, Level 1 / 1A authorises](#ts-032---pe-level-2-verifies-level-1--1a-authorises)
- [TS-033 - Reminders](#ts-033---reminders)
- [TS-035 - Preview of the uploaded file](#ts-035---preview-of-the-uploaded-file)
- [TS-037 - No "7.8 Order" label in SDE Remarks](#ts-037---no-78-order-label-in-sde-remarks)
- [TS-038 - Form name](#ts-038---form-name)
- [TS-039 - Steps completed in the timeline](#ts-039---steps-completed-in-the-timeline)
- [TS-040 - Enquiry Type shown](#ts-040---enquiry-type-shown)
- [TS-041 - Stipulated period](#ts-041---stipulated-period)
- ✅ [TS-042 - "Others" choice in Department and Designation dropdowns](#ts-042---others-choice-in-department-and-designation-dropdowns)
- ✅ [TS-044 - FFDE: some punishment codes close the case](#ts-044---ffde-some-punishment-codes-close-the-case)
- [TS-045 - Labels in Case Assigning](#ts-045---labels-in-case-assigning)
- [TS-046 - Case hearing 1, 2, 3](#ts-046---case-hearing-1-2-3)
- [TS-047 - Order of columns in the Case Hearing table](#ts-047---order-of-columns-in-the-case-hearing-table)
- [TS-048 and TS-058 - Enq Report Submission form](#ts-048-and-ts-058---enq-report-submission-form)
- [TS-049 - Punishment Order and 7.8 Order for all levels](#ts-049---punishment-order-and-78-order-for-all-levels)
- [TS-050 - Submit to CA (Appeal): Reject](#ts-050---submit-to-ca-appeal-reject)
- [TS-051 - Appeal Order Description](#ts-051---appeal-order-description)
- ✅ [TS-052 - Level 2 verifies, Level 1 / 1A authorises, then it goes to SAP](#ts-052---level-2-verifies-level-1--1a-authorises-then-it-goes-to-sap)
- [TS-054 - Date of Retirement in Add Employee](#ts-054---date-of-retirement-in-add-employee)
- [TS-055 - Statement date is optional in Add Employee](#ts-055---statement-date-is-optional-in-add-employee)
- [TS-056 - Chargesheet email to a personal email address](#ts-056---chargesheet-email-to-a-personal-email-address)
- [TS-057 - PO Report: days of delay](#ts-057---po-report-days-of-delay)
- [TS-059 - Employee name](#ts-059---employee-name)
- [TS-060 - Choose SDE or FFDE when submitting a PE for DE](#ts-060---choose-sde-or-ffde-when-submitting-a-pe-for-de)
- [TS-061 - Edit and save the Subject in Create DE](#ts-061---edit-and-save-the-subject-in-create-de)
- [TS-062 - SDE and FFDE can have different Subjects](#ts-062---sde-and-ffde-can-have-different-subjects)
- ✅ [TS-063 - Ordering and Sanctioning Authority in Create DE](#ts-063---ordering-and-sanctioning-authority-in-create-de)
- ✅ [TS-064 - All charges in Marathi (draft)](#ts-064---all-charges-in-marathi-draft)
- ✅ [TS-065 - Dispatch: Sub Department is optional](#ts-065---dispatch-sub-department-is-optional)
- ✅ [TS-066 - New form "7.8 Report Dispatch Details" (FFDE only)](#ts-066---new-form-78-report-dispatch-details-ffde-only)
- ✅ [TS-067 - 7.8 Order form](#ts-067---78-order-form)
- [TS-068 - FFDE Punishment Order](#ts-068---ffde-punishment-order)

---

## 1. Before you start

### Where to test
1. Open `https://upyog.tattvagavi.org/digit-ui/employee` and log in as an employee.
2. On the Home page, scroll down and open the **E-Binder Enquiry** card. All the Enquiry Binder screens open from the links inside this card.
3. Do not type `/digit-ui/employee/ebe` in the address bar. It shows "404 page not available".
4. If you do not see a recent change, press **Ctrl + Shift + R** (hard refresh), or open the site in a private (Incognito) window.
5. When a test creates data (for example a new case), make a **new** case. Old cases can confuse the result.

### Language
The language button is at the top right of the page (ENGLISH / मराठी). Some tests say "set the language to English" or "to Marathi". Set it before you start that test.

### Who you need to log in as
Some changes can only be seen by a particular officer. Ask your admin for a login for each of these:

| Officer | Used for |
|---|---|
| Level 3 officer | Creates cases, assigns cases |
| Level 2 officer | Verifies |
| Level 1 officer and Level 1A officer | Authorise (give the final approval) |
| Enquiry Officer | Sees only the cases given to them |
| Chief Enquiry Officer | Can add employees even after the list is locked |

### Some tests need an admin to do a job first
If the admin has not done it, you cannot test that item. Write "Waiting" as the result.

| Items | What the admin must do first |
|---|---|
| TS-003, TS-013 | Create the roles "Chief Enquiry Officer" and "Enquiry Officer" and give them to a test user |
| TS-023, TS-024, TS-057, TS-060, TS-063, TS-066, TS-068 | Upload the new Marathi / English screen texts to the server |
| TS-032 | Run the PE approval role script |
| TS-049 | Run the Punishment Order role script |
| TS-064 | The department checks the Marathi wording, then the admin uploads it |
| TS-007, TS-008 | Done. SAP switched its CSRF check off on 29-Oct-2026 |

### Do not test these now
| Item | Why |
|---|---|
| TS-005 | Not built yet. We are waiting for the Enquiry Department to confirm. |
| TS-025 | Not needed. |
| TS-043 | Not needed. All punishment codes stay. |
| TS-053 | Reports. Not started yet. |
| TS-030 | Only the screen can be tested. Sending the request from Level 3 to Level 2 / Level 1 is not built yet. |

### How to write the result
After each test, write **Pass** (it worked as described), **Fail** (it did not), or **Waiting** (cannot test yet).
If it fails, take a screenshot and note the item number (for example TS-014) and what you saw.

---

## 2. Steps for each item (in item order)

(PE = Pre-Enquiry, DE = Departmental Enquiry, SDE and FFDE are the two kinds of DE.)

For TS-007, TS-008 and TS-052: SAP is the other system of the Corporation. When an SDE or FFDE is started, the case details are sent to SAP. More details: the file `sap_integration.md`.

### TS-001 - Charge Type is shown in Marathi
1. Set the language to **English**.
2. Open any screen that shows a Charge Type, for example the Chargesheet form or a case list.
You should see: the Charge Type written in Marathi, even though the language is English.
Result: ✅ **Pass** (28-Oct-2026, Alekh Banshwar)

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-002 - Designation is shown in Marathi
1. Set the language to **English**.
2. Open any screen that shows a Designation, for example an employee list or Case Assigning.
You should see: the Designation written in Marathi.
Result: ✅ **Pass** (28-Oct-2026, Alekh Banshwar)

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-003 - Chief Enquiry Officer can add and correct employees
1. Log in as the **Chief Enquiry Officer**.
2. Open a case where the employee list is already locked.
3. Add a new employee.
4. Open an employee that came from the employee master and change the Department, Designation and mobile number. Save.
You should see: adding and changing both work.
5. Now log in as a different officer (for example Level 3) and open a locked list.
You should see: no extra permission. It works as before.
Result: ______

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-004 - DE Submission: remarks next to the tick box
The tick box and the Remarks button are in the Employee list table of the PE page. The table shows them only after the PE has reached Final Approval, so a PE has to be taken through the steps first. Use a new PE, or an old PE that has reached Final Approval.
1. Open Preliminary Enquiry from the left menu and click Initiate New Enquiry (page /ebe/PECreate). Fill the form (zone, order no., order date, ordering authority designation, charge type, case type, department, subject) and add one IO/EO and one employee. Click Actions, then Initiate, and Submit. Note the PE number (for example HO-ENQ-2026-10-29-001948).
2. Open the PE (Preliminary Enquiry list, filter All, click the PE number). Click Actions and go through the steps one by one. At each step fill the dates and a short remark and Submit. Always choose the forward action, not "Back To ...". Order used in the test: Case Assessment, Case Assessment Extension (if Document Collection gives an error straight after Case Assessment), Document Collection, Statement Recording, Report Writing, Report Verification.
3. At First Approval fill the PE Report Submission Number, date, Designation of Competent Authority and Enquiry Sanctioning Authority, and Submit.
4. At Final Approval fill the Final Approval Number, date, both designations and Enquiry Type (FFDE for an FFDE case; choose SDE/FFDE if you also want to test TS-062), and Submit.
5. Scroll down to the Employee list table (below IO/EO Details). The page now says "For closing individual or multiple employees, select them, add remarks, and perform submission for closure action".
You should see: the first column SELECT has the tick box, and the Status column right after it shows the Active chip and the Add Remark button. The remark is next to the tick box, not at the end of the row.
6. (Optional) Click Actions, then Submission For DE. This popup has no tick boxes; it only has the Enquiry Type (SDE/FFDE), dates and a Remark. Choose the type, Submit, and go on to Create DE.
Result: ✅ **Pass** (29-Oct-2026, Alekh Banshwar). Checked on the PE page of HO-ENQ-2026-10-29-001948 after Final Approval (before Submission for DE was submitted). In the Employee list, the tick box (SELECT) is the first column and the Status chip with the "Add Remark" button comes straight after it, in the second column. It is not at the end of the row. Screenshot: DEV Screenshots/TS-004/PASS_employee-list-remark-next-to-tickbox_135.png. Note: the Submission For DE popup itself has no tick boxes; the tick box and remark are in the Employee list table.

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-005 - DE resubmission after authorisation (not built yet)
Asked for: if a DE has to be corrected after it was authorised, there should be a "resubmit" option.
Status: 🚫 Not built. The Enquiry Department has not yet confirmed how resubmission should work (who can resubmit, which fields can change, and where the case goes after resubmission), so nothing was developed.
Nothing to test now.
When it is built, the test will be: authorise a DE, ask for a correction, resubmit it, and check that the corrected DE goes through the approval again.
Result: 🚫 Not built (waiting for the Enquiry Department)

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-006 - SDE number
1. Open an SDE case.
You should see: the letter "A" comes right after the DE number, with no "-" before it.
Result: ✅ **Pass** (29-Oct-2026, Alekh Banshwar). In the DE list the SDE case MH-DE-ENQ-2026-10-29-017645A (made today from PE Z1-ENQ-2026-10-29-001947, status Initiate SDE) has "A" straight after the number, with no "-". Another new SDE, MH-DE-ENQ-2026-09-22-017499A, looks the same. The old SDE MH-DE-ENQ-2026-09-09-017456-A still shows "-A" because it was made before this fix. Screenshot: DEV Screenshots/TS-006/PASS_DE-list_SDE-number-017645A-no-dash_138.png

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-007 - Case details are sent to SAP
1. Start an SDE or an FFDE (create a DE).
2. Open the **SAP Approvals** page (see TS-052) and press **View data** on the new line.
You should see: exactly these 8 fields: DeeqCode, PreqCode, SanctionNo, SanctionDate, ChargeType, OrderType, EmpcaType, EnqSub. PreqCode is empty when the DE was started without a PE. This is correct.
3. After the approval (see TS-052), the status of the line is **Sent to SAP**.
Result: ✅ **Pass** (29-Oct-2026, Alekh Banshwar). DE HO-MH-DE-ENQ-2026-10-29-017640 (FFDE) was sent to SAP. SAP answered HTTP 201 (Created) on the first try (checked in the database), and the record is in the SAP list (…/ZE_BINDER_SRV/ZDEPT_ENQU_ENT_TYPSet) with all 8 fields the same as we sent. SAP switched its CSRF check off, so no SAP login is needed. The five later steps (Chargesheet, 7.8, Punishment Order and so on) stay recorded only until SAP gives APIs for them.

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-008 - DE numbers with letters are accepted by SAP
1. Create a DE (its number has letters and numbers, for example `HO-MH-DE-ENQ-2026-10-29-017640`).
You should see: when SAP accepts it, the line shows "Sent to SAP".
Result: ✅ **Pass** (29-Oct-2026, Alekh Banshwar). SAP accepted the DE number HO-MH-DE-ENQ-2026-10-29-017640 (letters, numbers and dashes) and shows it unchanged in its list. No code change was needed.

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-009 - Enquiry Subject length
1. In Create PE (and in Create DE), paste more than 225 characters in the Enquiry Subject box.
You should see: it stops at 225 characters. Exactly 225 is accepted.
Result: ✅ **Pass** (29-Oct-2026, tested by hand, Alekh Banshwar). The Enquiry Subject is limited to 225 characters; SAP's ENQ_SUB is a STRING without a length limit. In Create PE (/ebe/PECreate) a long text was pasted and typed into the Enquiry Subject box; the box kept exactly 225 characters and the message "Maximum 225 characters allowed" came up. The same message came up in Create DE (/ebe/DeptCreate). Screenshots: DEV Screenshots/TS-009/.

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-010 - SDE Chargesheet shows the MMC Act default
1. Open the Chargesheet form of an **SDE** (for example MH-DE-ENQ-2026-10-29-017645A: DE list, open the DE, Actions, Chargesheet).
2. Look at the field "Punishable under MMC Act". You do not need to choose anything.
You should see: "31 – Punishable MMC Act 83(3)" is already selected when the form opens.
Fail if: the field is empty or shows another choice.
You only need to open the form; do not submit the Chargesheet.
Result: ✅ **Pass** (30-Oct-2026, Alekh Banshwar). SDE case Z1-MH-DE-ENQ-2026-10-29-017645A, Actions, Chargesheet: the field "Punishable under MMC Act" opens with "30 - Municipal ACT 1888 83(3)" already selected (nothing was chosen by hand). In this server the 83(3) charge has id 30, not 31, so the default is now found by its Act section (83(3) only) and not by a fixed id. The field "Breach Pension Rule" shows "Not applicable for SDE". Screenshot: DEV Screenshots/TS-010/PASS_SDE-chargesheet-MMC-83-3-prefilled_146.png

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-034, TS-036 - Chargesheet: "Punishable under MMC Act"
1. Open the Chargesheet form of an **SDE**.
You should see: the 83(3) charge is already selected ("30 - Municipal ACT 1888 83(3)" on this server; the number differs from server to server). This is the same check as TS-010.
2. Open the Chargesheet form of an **FFDE**.
You should see: "34 - Municipal Act 1888 – 83(1) and 83(3)" is already selected.
3. Look at the position: "Punishable under MMC Act" is where "Breach of Pension Rule" used to be, and "Breach of Pension Rule" is lower down.
Result: ______

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-011 - Closed case shows the status Closed
1. Open Departmental Enquiry (left menu, `/ebe/DEList`). In the search box type the number of a closed case, for example 017494.
You should see: the status column shows "CLOSED", not "Initiate SDE" or "Initiate FFDE".
2. Open Analytics (`/ebe/analytics`). In the Applications table, search the same case.
You should see: the status shows "CASE CLOSED" and the progress is 100%.
3. Inbox: E-Binder has no separate enquiry inbox. The page `/ebe/inbox` is the Pension Schemes inbox and shows no enquiries, so there is nothing to check there.
Fail if: a closed case still shows "Initiate SDE" or "Initiate FFDE" anywhere.
Result: ✅ **Pass** (30-Oct-2026, Alekh Banshwar). The closed case MH-DE-ENQ-2026-09-21-017494 shows "CLOSED" in the DE list and "CASE CLOSED" (progress 100%) in Analytics. The inbox was not checked (see step 3). Screenshots: DEV Screenshots/TS-011/.

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-022 - Case Closed count and status
1. Take a case where a Punishment Order was passed and the Acknowledgement Date was entered before the Appeal stage.
You should see: it is counted in "Case Closed" and its status is "Case Closed".
You need such a case first. Take an FFDE case through the steps up to the Punishment Order and enter the Acknowledgement Date before any Appeal step.
Result: ______

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-012 - SMS with the Chargesheet

Use your **own** mobile number and email for the test employee, so that no one else gets a message. The SMS and the email go to the mobile number and the email saved for the employee in the case.

**Step 1. Make a test employee**

- Open Employee Master (left menu, `/ebe/master/employees`) and click **Add Employee**.
- Fill Employee Code (exactly 7 digits), First Name, Designation, Department, Zone, your own **Mobile Number** and your own **Email**.
- Click **Save**. You should see "Employee added successfully".

**Step 2. Put the employee in a DE**

- Open Departmental Enquiry (`/ebe/DEList`) and open a DE that is at "Initiate SDE" or "Initiate FFDE" and was made with **Initiate New Enquiry** (for example HO-MH-DE-ENQ-2026-10-29-017640). A DE made from a PE cannot take a new employee.
- In the **Employee list**, click **Add Employees** and add the test employee.
- You should see: the employee in the Employee list.

**Step 3. Do the Chargesheet**

- Click **Actions**, then **Chargesheet**.
- In the top list choose the test employee.
- Fill **Total Charges** and **MMSCR 1999**, add a small PDF, and click **Submit**.
- You should see: the employee in the **Processed Employee List** with the status "CASE CHARGESHEET".

**Step 4. Check the email and the SMS**

- Open your email and your mobile. Wait up to 3 minutes.
- You should see: the Chargesheet email, and an SMS: "A chargesheet has been issued to you under Departmental Enquiry <DE number>. Please check your registered email or contact the DE Cell."
- Fail if: only the email comes and no SMS. The SMS company may need to approve the message text first; tell the developer.

**Result:** ⏳ **Waiting** (30-Oct-2026, Alekh Banshwar). Not passed yet: the email and the SMS did not arrive.

**Done so far**

- The code is written (the SMS goes out with the Chargesheet email) and was tested in the app: a test employee (8955837, own mobile and email) was added to the FFDE DE HO-MH-DE-ENQ-2026-10-29-017640 and the Chargesheet was submitted. The case moved to "CASE CHARGESHEET FFDE" and the employee shows in the Processed Employee List.
- The employee code in Employee Master is now fixed to 7 digits (needed to make the test employee).
- Screenshots: DEV Screenshots/TS-012/ (steps 1 to 4).

**Still to do (to be taken up later)**

- Find out why the email and the SMS did not arrive. The app only puts the message on Kafka (topics `egov.core.notification.email` and `egov.core.notification.sms`); the services `egov-notification-mail` and `egov-notification-sms` send it. Their repo settings look like placeholders: the mail service listens to `ws-national-dashboard` (not the email topic), SMTP user is `test`, and `sms.enabled` ends as `false`.
- Ask DevOps for the real settings on UAT: are both services running; which Kafka topic does the mail service listen to; is `sms.enabled=true`; the SMTP account; the NIC SMS user, password and sender id.
- The SMS needs a DLT-approved template (the app sends `templateId = null` now). Get the Template ID from the SMS vendor / BMC IT and then add it in the app; the SMS text must match the approved text word for word: "A chargesheet has been issued to you under Departmental Enquiry <DE number>. Please check your registered email or contact the DE Cell."
- Check in Employee Master (Edit employee 8955837) that the Email is filled, and check whether the email and mobile reach the DE's employee row (the Employee list in the DE shows the mobile but no email column).
- Then repeat Steps 2 to 4 with a new DE and check the email and the SMS again. Pass only when both arrive.
- Also noted on 30-Oct-2026: while testing TS-014 / TS-015 on the DE Z1-MH-DE-ENQ-2026-09-23-017558, no email came after the Case Assigning step either. The app has no email or SMS in the Case Assigning, Case Hearing and PO Report steps (it sends mail and SMS only with the Chargesheet and in the reminders), so that is not a fault; but it shows that no mail or notification has reached the tester on UAT so far, which fits the missing mail / SMS service setup above.

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-013 - Enquiry Officer sees only their own cases

Who sees what: lists of PE and DE are zone-wise. SUPERUSER, Chief Enquiry Officer and DE Dept user see all zones. Level 1, 1A, 2 and 3 officers see all the cases of their own zone. A user whose only role is Enquiry Officer sees all PEs of their zone, and of the DEs only those given to them in Case Assigning (plus the DEs of their own zone).

**Step 1. Level 2 or Level 3 officer**

- Log in as a Level 2 or Level 3 officer and open Departmental Enquiry (`/ebe/DEList`).
- You should see: all the DEs of their own zone, not only the assigned ones.

**Step 2. Admin / all-zone user**

- Log in as the admin (or another all-zone user) and open the same list.
- You should see: the DEs of all zones.

**Step 3. Enquiry Officer (needs a login that has only the role ENQUIRY_OFFICER)**

- A DE must first be given to this person in Case Assigning (name, mobile or email must match).
- Log in as this officer. Preliminary Enquiry list: all PEs of the zone. Departmental Enquiry, Appeal and Review lists: only the DEs given to this officer.
- Fail if: the officer sees all DEs, or none of the given ones.

**Result:** ✅ **Pass** (30-Oct-2026, Alekh Banshwar, as decided by the tester). Steps 1 and 2 were checked: Level 3 officer Neeraj (EBE-10015) sees 16 DEs, all Zone Z1; Level 2 and 1 officer Utkarsh Mishra (EBE-10014) sees only Z1 DEs (2 pages); Level 1A officer Bal Krishna (EBE-10017, also DYGM) and the admin login see 554 DEs of all zones. **Step 3 was not tested**: there is no login with only the Enquiry Officer role yet. Screenshots: DEV Screenshots/TS-013/.

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-014 - Case Received Date in Case Assigning

The Case Assigning form is a step of the DE workflow. It comes after the Employee Reply and the 7.8 Order. The "Case Receive Date" is filled by the Enquiry Officer after the case is assigned, so it is grey for a Level 3 officer.

**Step 1. Reach the Case Assigning form (Level 3 officer, for example Neeraj, in a Zone Z1 DE)**

- Open Departmental Enquiry (`/ebe/DEList`) and open a DE of your own zone (for example Z1-MH-DE-ENQ-2026-09-23-017558).
- Click **Actions** and do the steps one by one (Acknowledge, Employee Reply, 7.8 Order). Always take the forward action.
- In the **7.8 Order** leave the **Punishment Code empty**. Codes 2, 20, 23 and 25 are the only codes the form offers and each of them closes the case, so Case Assigning would not come.
- In **Actions** choose **Case Assigning**. The form opens.

**Step 2. Look at "Case Receive Date"**

- You should see: the field is **grey and empty**, has **no "*"**, and the calendar **does not open** when you click it. The "Enquiry Officer Appointment Order" date next to it opens a calendar as usual.
- Fail if: a Level 3 officer can pick or type a date in "Case Receive Date".
- Do not submit the form; close it with Cancel (submitting would assign an Enquiry Officer).

**Step 3. Enquiry Officer (needs a login with only the role ENQUIRY_OFFICER)**

- Log in as the assigned Enquiry Officer, open the case and fill the "Case Receive Date".
- You should see: the case moves on to the next step.

**Result:** ✅ **Pass** (30-Oct-2026, Alekh Banshwar, as decided by the tester). Steps 1 and 2 were checked: Level 3 officer Neeraj opened the Case Assigning form of the Z1 DE Z1-MH-DE-ENQ-2026-09-23-017558 (employee 1689987) and "Case Receive Date" was grey, empty, without "*" and its calendar did not open. **Step 3 was not tested**: there is no login with only the Enquiry Officer role yet. Note: the 7.8 Order form offers only the codes 2, 20, 23 and 25 (all close the case), so Case Assigning is reached only when the Punishment Code is left empty.

**Screenshots (DEV Screenshots/TS-014/, in order)**

- step01: alekhdev login, DE 017640 (HO zone), "1 of 12 steps completed" (not used for the check; a Level 3 officer of Zone Z1 cannot see an HO DE).
- step02: Level 3 officer Neeraj, DE 017558 (Zone Z1), status DISPATCH FFDE.
- step03: Acknowledge form filled.
- step04: Employee Reply form filled.
- step05: 7.8 Order form with punishment code 2 (this code closes the case, so it was not submitted).
- step06: 7.8 Order form with punishment code 25 (closes the case, not submitted).
- step07: the punishment code list of the 7.8 Order shows only 2, 20, 23 and 25.
- step08: 7.8 Order form with the punishment code left empty (submitted).
- step09: **Case Assigning form: "Case Receive Date" is grey and empty (the pass evidence).**

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-015 - PO Report: Written Statement Received

The PO Report form ("PO Report/Written Statement") comes after the Case Hearing. To reach it, take a DE of your own zone through Case Assigning (put your own test employee 8955837 as Enquiry Officer and Presenting Officer), Case Hearing and Next Case Hearing. The form is submitted only once per case, so the checks below must be done before pressing Submit.

**Step 1. Written Statement Received = Yes**

- Choose **Yes** and clear the **Written Statement Date** (click the X).
- You should see: the label has a "*" and **Submit does not work** until a date is entered.

**Step 2. Written Statement Received = No**

- Choose **No** and leave the date empty.
- You should see: the "*" is gone from the label and **Submit works without a date**.

**Step 3. Delay in Enq. Report Submission (next step, "Enq Report Submission/CA First Approval")**

- The delay (shown as "DELAY (DAYS)") is worked out like this: **Delay = (Employee Final Statement Date - Acknowledgement of Enquiry Report by Employee) - 10 days grace, and never less than 0.** The first 10 days do not count.
- Example from the test: Final Statement Date 23/12/2026 minus Acknowledgement 30/10/2026 = 54 days; 54 - 10 = **44 days**.
- If the PO Report said **No**, there is no Written Statement Date to count from, so the delay stays **0** and the Employee Final Statement Date is left empty. If it said **Yes**, the Final Statement Date comes from the Written Statement Date of the PO Report.
- You should see (after "No"): delay 0 and an empty final statement date.

**Result:** ⏳ **Waiting** (30-Oct-2026). Seen so far on DE Z1-MH-DE-ENQ-2026-09-23-017558 (Level 3 officer Neeraj): with **Yes** the Written Statement Date label has a "*" and the PO Report was submitted with a date (23/12/2026); with **No** the "*" is gone and Submit stayed active; the Enq Report Submission form showed the delay as 44 days (Yes). **Not yet seen:** Yes with an empty date (Submit must not work), No with an empty date (Submit must work), and the delay being 0 after No. The PO Report of this DE was already submitted with Yes, so these checks need another DE that has reached the PO Report form. Screenshots: DEV Screenshots/TS-015/ (steps 1 to 9).

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-016 - Punishment Order: code and description
1. Open the Punishment Order form and choose a code.
You should see: the gap between the code and the description is small, and the full description can be read.
Result: ______

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-017 - Appeal: sanction number and date
1. In "Submit to CA" (Appeal), enter the Appeal Sanction No. and Sanction Date.
2. Open "Appoint Appeal Officer".
You should see: both are already filled.
Result: ______

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-018 - Appoint Appeal Officer: two authorities
1. Open the form. It has the Name and Designation of Appeal Authority 1 and 2.
2. Submit with all four empty. It must show an error (at least one authority is required).
3. Fill only Authority 1 and submit. It must work. Do the same with only Authority 2.
4. Fill both, save, open again. Both must be shown.
Result: ______

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-019 - Updated Department and Designation lists
1. Open any Department dropdown and any Designation dropdown.
2. Check that the lists are complete: 53 Departments (including the new "विभक्त कर्मचारी" and "Others") and 527 Designations (49 new designations were added on 28-Oct-2026 after the list was compared with the Excel). The developer has already checked these counts in the master data files; on the screen, just confirm that these names appear in the dropdowns.
You should see: the new names are in the list, and no name appears twice in a row.
Result: ______

**Status of TS-019 (28-Oct-2026)**

Done:
- Designation list: all 238 designations of the Excel were compared with the master. 133 already matched (50 exactly, 83 with a different abbreviation or spelling). 49 were missing and are now added to `Designation.json` (codes `BMC_DESIG_438` to `BMC_DESIG_486`). The file is valid and the 478 old entries are unchanged.
- Department list: all 95 rows of the Excel were compared with the 53 departments of the master. 39 matched, 12 need a check, 44 are missing.
- Both Excel files (Department Final, Designation of Competent Authority Final) now have the columns MDMS Status, MDMS Name, MDMS Code and Match Type / Note.

Still pending:
1. **44 missing departments:** they are NOT added, because a department code (PAnn) is needed for each one. Waiting for the codes from the department (message sent to Ma'am).
2. **12 departments and 56 designations marked "Needs Review":** the department has to confirm whether the similar name in the master is the same post. Nothing is added for these until then.
3. **The 49 new designations are only in the file.** The change is not committed or pushed, and the master data has to be loaded and MDMS restarted before they show in the dropdowns.
4. **Marathi text for the 49 new designations:** it comes from the localisation service, so the Marathi rows must be uploaded. Until then the new designations show in English.
5. **Screen check** of the dropdowns (the steps above) after points 3 and 4.

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-020 - Hearing Completed (Appeal)
1. Open the "Hearing Completed" screen of an Appeal.
You should see: the Punishment Order details, with a choice to revise or keep it.
Result: ______

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-021 - Review
1. Open the Review step of a case.
You should see: the Punishment Order details, with a choice to revise or keep it.
Result: ______

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-023 - Charge Sheet dropdowns in Marathi
1. Open the Charge Sheet form and set the language to **Marathi**.
2. Open each dropdown in the form.
You should see: all the options in Marathi.
Result: ✅ **Pass** (28-Oct-2026, Alekh Banshwar)

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-024 - All messages in Marathi
1. Set the language to **Marathi**.
2. Make these messages appear: the five "remove this entry" confirmation boxes, the "Invalid date format" message (type a wrong date), and the error in the case tracker.
You should see: every message in Marathi, not English.
Result: ______

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-026 - One hearing for many employees
1. Open the Hearing form of a case that has several employees.
2. Select two or more employees, set the hearing, save.
3. Open each of those employees.
You should see: the hearing is saved for every one of them, including the date of the first hearing.
Result: ______

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-027 - Follow-up, warning and fine in the PE workflow
1. On a PE, record a follow-up action, a precautionary action, a warning or a fine for an accused employee.
2. Open the workflow of that PE.
You should see: these actions are shown in the workflow.
Result: ______

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-028 - Ordering Authority designation in a PE
1. Open the Ordering Authority designation in the PE form.
You should see: the list of Competent Authority designations, and an "Other" choice where you can type.
Result: ______

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-029 - Marathi joined letters in reports
1. Download a report or PDF that has Marathi text.
2. Look at joined letters such as क्ष, ज्ञ, श्र, त्र, द्य.
You should see: the letters are complete, not broken and not overlapping.
Result: ✅ **Pass** (Excel report, 28-Oct-2026, Alekh Banshwar). Checked in eBinder_DE_Report_All_2026-10-28.xlsx: all five joined letters are complete, nothing is broken. The PDF download is not checked yet.

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-030 - Extension request by Level 3 (screen only)
1. As a Level 3 officer, record a proposed extension.
You should see: the screen works and saves.
The request does not go to Level 2 / Level 1 yet. That is not built, so do not mark it as failed for this.
Result: ______

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-031 - Enquiry Type at PE Final Approval
1. Open PE Final Approval and open the Enquiry Type dropdown.
You should see: "PE Closure (Entire PE Closed)" and "PE Closure + Other Orders".
Result: ______

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-032 - PE: Level 2 verifies, Level 1 / 1A authorises
Before this test, the admin must run the PE approval role script.
1. A Level 3 officer submits a PE. A Level 2 officer verifies it.
You should see: Level 3 gets a notification, and Level 2 is not offered "Authorise".
2. A Level 1 or Level 1A officer authorises it.
You should see: it works, and Level 2 and Level 3 are notified.
Result: ______

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-033 - Reminders
1. After the server has been restarted, check that SMS and emails for items that were already reminded are not sent again.
2. A new overdue item must get its reminder once.
Result: ______

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-035 - Preview of the uploaded file
1. In the Chargesheet form, upload a file.
You should see: a preview of the file before you go to the next step.
Result: ______

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-037 - No "7.8 Order" label in SDE Remarks
1. Open the "Remarks from Enquiry Department" form of an SDE.
You should see: the words "7.8 Order" nowhere on the form.
Result: ______

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-038 - Form name
1. Open the Punishment Order form of an SDE and of an FFDE.
You should see: the title "Order/Punishment Order" in both.
Result: ______

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-039 - Steps completed in the timeline
1. Open the workflow timeline of a case.
You should see: a line like "3 of 5 steps completed".
Result: ______

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-040 - Enquiry Type shown
1. Open the 7.8 Order form and the Remarks form.
You should see: the Enquiry Type (FFDE or SDE) is shown.
Result: ______

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-041 - Stipulated period
1. Open Case Closure of an SDE.
You should see: 30 days already filled.
2. Open Case Closure of an FFDE.
You should see: both 30 and 60 days.
Result: ______

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-042 - "Others" choice in Department and Designation dropdowns
Do these steps in every place listed below.
1. Open the dropdown. "Others" must be in the list.
2. Choose "Others". A box appears where you can type.
3. Leave the box empty and save. The word "Others" must not be saved.
4. Type a new name, save, then open the record again. Your typed name must be there.
5. In Employee Master, the new name is also added to the shared list: open the dropdown again (or on the next employee) and search for it. It must be in the list.
6. For a new Department, it also asks for a Department code. If you type a code that already exists, you should see an error.

Places: the Competent Authority designation in 7.8 Order, Show Cause, 7.8 Dispatch, Remarks (SDE), Case Assigning officers and Report sanctioned by CA; the approvals in a PE; the Ordering and Sanctioning Authority in Create DE; the Department in a PE; the Department and Designation when updating a PE or DE and in Add Employee.
Not changed on purpose (no "Others" here): Dispatch department, the Inbox filter and the Chargesheet Tracker list.
Result: ✅ **Pass** (Employee Master, 28-Oct-2026, Alekh Banshwar). The typed designation was saved and shows in the dropdown list ("test designation", "test1", "test2"). Other places in the list above are still to be checked.

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-044 - FFDE: some punishment codes close the case
1. In an FFDE, give a 7.8 Order with punishment code **2**.
You should see: only "Case Close" is offered next. Repeat with 20, 23 and 25.
2. Repeat with another code, for example 3.
You should see: the normal next steps.
Result: ✅ **Pass** (28-Oct-2026, Alekh Banshwar). In an FFDE, Punishment Code 2 in the 7.8 Order opened the Case Close form. The other codes (20, 23, 25) were not tried.

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-045 - Labels in Case Assigning
1. Open Case Assigning.
You should see: the labels "Enquiry Officer details" and "Presenting Officer details" in full, not "EO" and "PO".
Result: ______

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-046 - Case hearing 1, 2, 3
1. Add two hearings to one case.
You should see: they are called "Case hearing 1" and "Case hearing 2" (not "Next case hearing"), and the workflow timeline shows the Date of Hearing next to each.
Result: ______

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-047 - Order of columns in the Case Hearing table
1. Open the Case Hearing table.
You should see: "Case Hearing Date" first, then "Next Hearing Date". The date of the first hearing is not empty.
Result: ______

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-048 and TS-058 - Enq Report Submission form
1. Open the form.
You should see: the title "Enq Report Submission/CA first approval".
2. Look for the field "Acknowledgement of enquiry report by employee". Enter a date.
You should see: the delay is calculated from this date and the final statement date. More than 10 days counts as a delay.
Note: a later change request (CR-008, 23 September) asks to remove these fields.
Result: ______

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-049 - Punishment Order and 7.8 Order for all levels
Before this test, the admin must run the Punishment Order role script.
1. Log in as Level 1A, and then as Level 3.
You should see: both are offered Punishment Order and 7.8 Order. Level 2 and Level 1 still have them.
Result: ______

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-050 - Submit to CA (Appeal): Reject
1. Choose "Reject Appeal".
You should see: the Appeal order number and date are required, the same as for Accept.
2. Save. The flow must stop at Case Close.
3. Choose "Accept Appeal", fill the order number and date, save, and open again. They must be saved.
Result: ______

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-051 - Appeal Order Description
1. Open the Appeal Order form.
You should see: a dropdown with all 118 punishment orders (code and description). The one you choose is saved.
Result: ______

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-052 - Level 2 verifies, Level 1 / 1A authorises, then it goes to SAP
Before this test, the admin must have switched the approval step on (SAP_APPROVAL_REQUIRED = true) and the new screens must be live.
1. Create a DE. Open `/digit-ui/employee/ebe/sapApprovals` (or the "SAP Approvals" link in the E-Binder Enquiry card). The new line is under **Waiting for approval** with the status "Waiting for verification".
2. Log in as Level 1A or Level 1. You must see only "View data", no Verify or Authorise button yet.
3. Log in as **Level 2** and press **Verify**. The status becomes "Waiting for authorisation".
4. Log in as **Level 1 or Level 1A** and press **Authorise**. The status becomes Pending, and then it is sent to SAP and shows "Sent to SAP".
5. Use one person for both Verify and Authorise. You must see an error "same person".
6. Create another DE. As Level 2, press **Reject** and give a reason. The status becomes Rejected and it is never sent.
7. Log in as a Level 3 officer. The "SAP Approvals" link must not be shown.
8. The tabs are in this order: All, Waiting for approval, Rejected, Sent to SAP.
Result: ✅ **Pass** (29-Oct-2026, Alekh Banshwar). DE HO-MH-DE-ENQ-2026-10-29-017640: verified by EBE-10014 (Level 2) at 12:49:16, authorised by EBE-10017 at 12:49:30, then sent to SAP at 12:49:47 and shown under "Sent to SAP" (screenshots saved, database checked). Steps 5 to 8 (same person error, Reject, Level 3 has no link) are not in the screenshots.

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-054 - Date of Retirement in Add Employee
1. Open Add Employee in a PE and in a DE that already has employees.
You should see: each employee row shows a Date of Retirement (the accused employee's date).
Result: ______

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-055 - Statement date is optional in Add Employee
1. Add an employee and leave the Statement date empty. Save.
You should see: it saves without an error.
Result: ______

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-056 - Chargesheet email to a personal email address
1. Do the Chargesheet step for an employee with a personal email address.
2. Open the email.
You should see: the Chargesheet PDF attached (a very big file, over 700 KB, comes as a link instead).
3. A link in the text must open from outside the office network. A link that starts with `http://egov-filestore:8080` must **not** appear.
4. The text must not say "attached" when nothing is attached.
Result: ______

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-057 - PO Report: days of delay
1. Take a case that has a saved hearing. Open the PO Report form and enter a PO Report Date.
You should see: the number of days between the last hearing date (Final Hearing Date) and the PO Report Date.
Result: ______

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-059 - Employee name
1. Open any screen that looks up an employee.
You should see: the name as First + Middle + Last. There must be no word "undefined" or "null", and no double space when there is no middle name.
2. Open the browser developer tools (F12), go to the Network tab, find the employee request and note whether a "nickname" is sent and what the field is called. This is still not confirmed.
Result: ______   Nickname field name: ______

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-060 - Choose SDE or FFDE when submitting a PE for DE
1. On a PE, open the "Submission for DE" box.
2. Submit without choosing SDE or FFDE. It must ask you to choose.
3. Choose SDE, write a remark, submit.
4. Open the remarks of that step.
You should see: the remark starts with "SDE - " followed by your text.
Result: ______

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-061 - Edit and save the Subject in Create DE
1. Open Create DE (from a PE) and change the Subject. Save.
2. Open the DE again.
You should see: the changed Subject.
Result: ✅ **Pass** (29-Oct-2026, Alekh Banshwar). On Create DE for DE-CELL-MH-DE-ENQ-2026-10-29-017641 (FFDE, from PE DE-CELL-ENQ-2026-10-29-001946), the Subject was changed to "TS061 subject changed" and saved. After reload the changed Subject was shown. Checked on screen only (the DB used here does not hold this DE).

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-062 - SDE and FFDE can have different Subjects
1. From one PE, create an SDE and an FFDE with two different subjects.
You should see: each DE keeps its own subject. A short hint about this is shown on the screen.
Result: ______

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-063 - Ordering and Sanctioning Authority in Create DE
1. At PE Final Approval, fill the Ordering Authority and Sanctioning Authority designations.
2. Go on to Create DE.
You should see: both fields are already filled.
3. Change them, save, and open again. The saved values must come back.
Result: ✅ **Pass** (29-Oct-2026, Alekh Banshwar). Create DE saves both designations and shows them again when the DE is opened. From PE HO-ENQ-2026-09-01-001887, the Create DE screen came pre-filled: Ordering Authority = ADDL. MUNICIPAL COMMISSIONER (E.S.), Sanctioning Authority = ADDL. MUNICIPAL COMMISSIONER (CITY), as set in the PE Final Approval. Note: both show as "Others" with the name typed in the box (capital letters), because the saved text is in capitals and the dropdown list has it in normal case.

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-064 - All charges in Marathi (draft)
1. After the department has checked the wording and the admin has uploaded it, open the Chargesheet form in Marathi.
You should see: all charges and their headings in Marathi.
Before the upload, only check that the English text is still shown and nothing is blank.
Result: ✅ **Pass** (28-Oct-2026, Alekh Banshwar). In the Chargesheet form with Marathi selected, the charges (for example 1, 27, 29) and the field headings show in Marathi. Checked on the local build (localhost:3000), where the Marathi wording is built into the code. It will show on the live site only after this code is deployed (or the draft Marathi text is uploaded). The department has not yet confirmed the wording.

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-065 - Dispatch: Sub Department is optional
1. Open a Dispatch form, leave Sub Department empty and submit.
You should see: it submits without an error.
Result: ✅ **Pass** (28-Oct-2026, Alekh Banshwar). In a new FFDE case (Z1-MH-DE-ENQ-2026-09-23-017558), the Dispatch was submitted with Sub Department empty and it was saved (Dispatch No. TEST3434, checked in the database).

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-066 - New form "7.8 Report Dispatch Details" (FFDE only)
1. Take an FFDE case after the Employee Reply.
You should see: the new form "7.8 Report Dispatch Details", before the 7.8 Order.
2. It has these fields: Dispatch No., Date of Dispatch, Designation of CA, Name of CA (optional) and Remarks. Leave Name of CA empty and save. It must save.
3. Open the case again. The saved data must be there.
Note: this form is offered only when the case has one employee.
Result: ✅ **Pass** (28-Oct-2026, Alekh Banshwar). On a new FFDE case, the form "7.8 Report Dispatch Details" opened after the Employee Reply and before the 7.8 Order. Dispatch No., Date, Designation of CA, Name of CA and Remarks were saved, and the Dispatch No. shows later in the 7.8 Order and Case Close screens. Leaving Name of CA empty was not tried.

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-067 - 7.8 Order form
1. Open the 7.8 Order of that FFDE.
You should see: no Dispatch No. or Date. "Order No." and "Order Date" are at the top.
2. Save. The saved 7.8 Order uses the dispatch number and date from the 7.8 Report Dispatch Details form.
3. In the 7.8 review table there must be no two empty dispatch columns.
Result: ✅ **Pass** (28-Oct-2026, Alekh Banshwar). The 7.8 Order form has Order No. and Order Date at the top, and no Dispatch No. / Date. The Dispatch No. comes from the 7.8 Report Dispatch form (shown in the Case Close screen).

[↑ Back to the item list](#all-items-click-to-jump)

---

### TS-068 - FFDE Punishment Order
1. Open the Punishment Order of an FFDE.
You should see: "Order No." and "Order Date", already filled from the Final Enquiry Report Approval.
2. Add punishments, save, and open again. The list of punishments must be saved.
Result: ______

[↑ Back to the item list](#all-items-click-to-jump)

---

## 3. Suggested order of testing

1. Quick checks that need no setup: TS-001, 002, 004, 006, 010, 016, 034 to 041, 045, 058, 065.
2. Forms where you fill in data: most items from TS-004 onward.
3. Items that wait for the admin: TS-003, 013, 023, 024, 032, 049, 064.
4. SAP: TS-052 first. TS-007 and TS-008 last, when SAP has fixed their side.
5. SMS and email: TS-012, 033, 056 (need a real mobile and email).

## 4. How to report the result

- Write Pass, Fail or Waiting on the "Result" line of each item above.
- Send the developer a short message: item number, Pass or Fail, and for a Fail the screenshot and what you saw.
- The developer then updates the tracker (UAT Testing, UAT Tested On, Tested By and Remarks columns).
