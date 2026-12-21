# E-Binder UAT screenshots (UAT site, 30-Oct-2026)

One folder per tracker item (`TS-xxx/`), each with a README (requirement, status, actual result, list of images).
Bugs found during UAT are in `BUGS/` (one folder per bug, README with steps, expected, actual).

Status count: Blocked 4, Fixed – Pending Deployment 1, Not Required 2, Passed 60 (of 67 items)

| Item | Requirement | UAT status | Images | Folder |
|---|---|---|---|---|
| TS-001 | Charge Type should be displayed in Marathi by default, even when English is selected. | Passed | 2 | [TS-001/](TS-001/) |
| TS-002 | Designation should be displayed in Marathi, even when English is selected. | Passed | 4 | [TS-002/](TS-002/) |
| TS-003 | On employee transfer or addition of a new employee, provide the Chief Enquiry Officer acce | Passed | 6 | [TS-003/](TS-003/) |
| TS-004 | Provide the remarks field next to the respective checkbox instead of at the end of the ent | Passed | 24 | [TS-004/](TS-004/) |
| TS-006 | Remove the "-" before the SDE DE number; the letter "A" should directly follow the DE numb | Passed | 2 | [TS-006/](TS-006/) |
| TS-007 | On initiating SDE/FFDE, push records to SAP for Chargesheet, 7.8, Punishment Order, Appeal | Passed | 3 | [TS-007/](TS-007/) |
| TS-008 | SAP does not accept alphanumeric DE numbers; confirm whether SAP validation is to be remov | Passed | 3 | [TS-008/](TS-008/) |
| TS-009 | SAP accepts a maximum of 225 characters for Subject; limitation to be confirmed. | Passed | 6 | [TS-009/](TS-009/) |
| TS-010 | "Punishable under MMC Act" field should display 83(3) by default. | Passed | 4 | [TS-010/](TS-010/) |
| TS-011 | Closed cases still show status "Initiate SDE"; update status to "Closed" in UI and reports | Passed | 13 | [TS-011/](TS-011/) |
| TS-012 | Send SMS along with email to the accused employee regarding the Chargesheet. | Blocked | 4 | [TS-012/](TS-012/) |
| TS-013 | Enquiry Officer should view all PEs zone-wise and only those DEs assigned to them. | Passed | 8 | [TS-013/](TS-013/) |
| TS-014 | Case Received Date to be greyed out for Level 3; after assignment, Enquiry Officer enters  | Passed | 10 | [TS-014/](TS-014/) |
| TS-015 | Add Written Statement Received – Yes/No. If Yes, Written Statement Date mandatory; if No,  | Passed | 15 | [TS-015/](TS-015/) |
| TS-016 | Reduce space between Punishment Code and Description so the full description is visible. | Passed | 3 | [TS-016/](TS-016/) |
| TS-017 | Appeal Sanction No. and Sanction Date from Submit to CA form should auto-reflect in Appoin | Passed | 18 | [TS-017/](TS-017/) |
| TS-018 | Add Name and Designation of Appeal Authority 1 and 2 in Appoint Appeal Officer form; at le | Passed | 9 | [TS-018/](TS-018/) |
| TS-019 | Update revised Department and Designation list provided by Enquiry Department. | Passed | 9 | [TS-019/](TS-019/) |
| TS-020 | Display Punishment Order details in Hearing Completed (Appeal) screen for revision or rete | Passed | 10 | [TS-020/](TS-020/) |
| TS-021 | Display Punishment Order details in Review process for revision or retention. | Passed | 39 | [TS-021/](TS-021/) |
| TS-022 | If Punishment Order is passed and Acknowledgement Date entered before Appeal stage, includ | Passed | 10 | [TS-022/](TS-022/) |
| TS-023 | On changing language, all dropdown list text in Charge Sheet form should display in Marath | Passed | 3 | [TS-023/](TS-023/) |
| TS-024 | On selecting Marathi, all text including alert and error messages should change to Marathi | Fixed – Pending Deployment | 11 | [TS-024/](TS-024/) |
| TS-025 | Pension Check option for FFDE, similar to SDE, during Charge Sheet action. | Not Required | 0 | [TS-025/](TS-025/) |
| TS-026 | Allow selection of multiple employees during Hearing, as the Hearing form is the same for  | Passed | 44 | [TS-026/](TS-026/) |
| TS-027 | Reflect follow-up actions, precautionary actions, warning or fine imposed on accused emplo | Passed | 121 | [TS-027/](TS-027/) |
| TS-028 | Update Designation of Ordering Authority dropdown with Competent Authority designations; a | Passed | 3 | [TS-028/](TS-028/) |
| TS-029 | Ensure Marathi conjunct characters (संयुक्त अक्षरे) render correctly in all reports withou | Passed | 2 | [TS-029/](TS-029/) |
| TS-030 | Record proposed extension at Level 3; route to Level 2/1 for authorisation (notify Level 1 | Passed | 18 | [TS-030/](TS-030/) |
| TS-031 | Enquiry Type dropdown to include: PE Closure (Entire PE Closed); PE Closure + Other Orders | Passed | 4 | [TS-031/](TS-031/) |
| TS-032 | Verification by Level 2; authorisation rights to Level 1 and 1A; notify action/status to r | Passed | 50 | [TS-032/](TS-032/) |
| TS-033 | Cross-verify email and SMS notifications and reminders are properly configured and impleme | Blocked | 0 | [TS-033/](TS-033/) |
| TS-034 | Punishable MMC Act default: SDE – "31 – Punishable MMC Act 83(3)"; FFDE – "34 – Municipal  | Passed | 5 | [TS-034/](TS-034/) |
| TS-035 | Provide preview of uploaded file before proceeding. | Passed | 4 | [TS-035/](TS-035/) |
| TS-036 | Replace "Breach of Pension Rule" with "Punishable under MMC Act" at current position; move | Passed | 2 | [TS-036/](TS-036/) |
| TS-037 | Remove "7.8 Order" label from the entire "Remarks from Enquiry Department" form. | Passed | 28 | [TS-037/](TS-037/) |
| TS-038 | Rename form to "Order/Punishment Order" for both FFDE and SDE. | Passed | 4 | [TS-038/](TS-038/) |
| TS-039 | Display completed steps out of total steps (e.g., 3 of 5 steps completed). | Passed | 1 | [TS-039/](TS-039/) |
| TS-040 | Display Enquiry Type – FFDE and SDE (if type changed and case closed for an employee, new  | Passed | 13 | [TS-040/](TS-040/) |
| TS-041 | Stipulated period default: SDE – 30 days; FFDE – show both 30 and 60 days. | Passed | 8 | [TS-041/](TS-041/) |
| TS-042 | Add "Other" option with manual input for Department and Designation across the application | Passed | 4 | [TS-042/](TS-042/) |
| TS-043 | Restrict SDE punishment codes to 2,3,4,7,20,22,24,25,48. | Not Required | 0 | [TS-043/](TS-043/) |
| TS-044 | If Punishment code 2, 20, 23 or 25 is selected, case should be closed (FFDE). | Passed | 18 | [TS-044/](TS-044/) |
| TS-045 | Add labels "Enquiry Officer details" and "Presenting Officer details"; use full names inst | Passed | 2 | [TS-045/](TS-045/) |
| TS-046 | Rename Next case hearing as Case hearing 1, 2…; show Date of Hearing against each in workf | Passed | 12 | [TS-046/](TS-046/) |
| TS-047 | In Case hearing table, show Case hearing date first, then Next hearing date. | Passed | 1 | [TS-047/](TS-047/) |
| TS-048 | Rename to "Acknowledgement of enquiry report by employee" (manual); calculate delay from t | Passed | 2 | [TS-048/](TS-048/) |
| TS-049 | Map Punishment Order and 7.8 user roles to Level 3 along with Levels 2, 1 and 1A. | Passed | 22 | [TS-049/](TS-049/) |
| TS-050 | Submit to CA (Appeal): if rejected, stop flow and provide fields for Appeal Order No. as i | Passed | 29 | [TS-050/](TS-050/) |
| TS-051 | Appeal Order Description: dropdown of code and description for all 118 punishment orders. | Passed | 5 | [TS-051/](TS-051/) |
| TS-052 | Wherever data is pushed to SAP, verification by Level 2; authorisation by Level 1 and 1A. | Passed | 7 | [TS-052/](TS-052/) |
| TS-053 | Stage-wise reports with complete form details, including zone-wise PE and DE reports, alon | Blocked | 0 | [TS-053/](TS-053/) |
| TS-054 | Show Date of Retirement against each employee in Add Employee. | Passed | 4 | [TS-054/](TS-054/) |
| TS-055 | Make Statement date non-mandatory in Add Employee. | Passed | 2 | [TS-055/](TS-055/) |
| TS-056 | Chargesheet link in email to employee's personal email does not open and shows error. | Blocked | 0 | [TS-056/](TS-056/) |
| TS-057 | Show delay in days from Final Hearing Date (Hearing form) to PO Report Date. | Passed | 1 | [TS-057/](TS-057/) |
| TS-058 | Rename form to "Enq Report Submission/CA first approval". | Passed | 3 | [TS-058/](TS-058/) |
| TS-059 | Check whether nickname is provided in API; consider it for fetching employee name. | Passed | 3 | [TS-059/](TS-059/) |
| TS-060 | SDE/FFDE to be marked in PE stage Submission for DE in Remarks. | Passed | 10 | [TS-060/](TS-060/) |
| TS-061 | Provide option to edit and save Subject in Create Departmental Enquiry screen. | Passed | 1 | [TS-061/](TS-061/) |
| TS-062 | Subject to be different for SDE and FFDE. | Passed | 58 | [TS-062/](TS-062/) |
| TS-063 | Add Designation of Ordering Authority and Sanctioning Authority dropdowns in DE/Create DE  | Passed | 6 | [TS-063/](TS-063/) |
| TS-064 | All charges in Chargesheet form to show in Marathi. | Passed | 2 | [TS-064/](TS-064/) |
| TS-065 | Make Sub Department non-mandatory in Dispatch. | Passed | 15 | [TS-065/](TS-065/) |
| TS-066 | New form after Employee Reply (FFDE only): 7.8 Report Dispatch Details – Dispatch No., Dat | Passed | 5 | [TS-066/](TS-066/) |
| TS-067 | Remove Dispatch No./Date of 7.8 Order; move Order No./Order Date of 7.8 Order in their pla | Passed | 5 | [TS-067/](TS-067/) |
| TS-068 | Rename Sanction No./Date to Order No./Order Date; auto-fetch from Final Enquiry Report App | Passed | 8 | [TS-068/](TS-068/) |

## Bugs

