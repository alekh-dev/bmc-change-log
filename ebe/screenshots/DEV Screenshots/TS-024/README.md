# TS-024 - On selecting Marathi, all text including alert and error messages should change to Marathi.

- Module / area: Localisation
- Training session: 15-Sep-2026, point 2
- UAT status: **Fixed – Pending Deployment** (31-Oct-2026, Alekh Banshwar)
- Where to test: Language Marathi. DE detail › Actions › Dispatch / Acknowledge / Employee Reply / Employee Reply Extension: REMOVE of a table row; wrong date in any date field; Chargesheet Tracker page for the case-details error.

## Actual result
Retest on live after deployment (31-Oct): code parts pass - calendar month/day names in Marathi, impossible date 45/19/2026 shows the Marathi error, status badges translated, MMC default in Marathi Chargesheet. Labels are NOT on UAT yet (checked in the localisation service): REVIEW still 'पुनरावलोकन' (should be '7.8 आदेश'); EBE_MORE, Back to Main Enquiry Workflow, REMARKS_DEPT, EMPLOYEE_EXTENSION_SDE, PO Acknowledgment Date missing (raw keys show).

## Screenshots
- 01_marathi_78_order_actions_menu.png
- 01_marathi_78_order_no_actions.png
- 02_marathi_78_order_form.png
- 03_marathi_invalid_date_message.png
- 04_marathi_non_numeric_date_message.png
- 05_marathi_acknowledge_actions_menu.png
- 05_marathi_acknowledge_form_opened.png
- RT01_marathi_processed_list_status_badge.png
- RT02_marathi_actions_menu.png
- RT03_marathi_calendar_month_day_names.png
- RT04_marathi_impossible_date_45_19_2026.png
