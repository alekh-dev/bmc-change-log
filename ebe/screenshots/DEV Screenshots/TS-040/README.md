# TS-040 - Display Enquiry Type – FFDE and SDE (if type changed and case closed for an employee, new FFDE/SDE generated manually).

- Module / area: SDE
- Training session: 16-Sep-2026, point 15
- UAT status: **Passed** (30-Oct-2026, Alekh Banshwar)
- Where to test: DE detail › Actions › 7.8 Order form and Remarks form: Enquiry Type (FFDE / SDE) field.

## Actual result
Enquiry Type is shown: FFDE 017495 7.8 Order form 'ENQUIRY TYPE' = FFDE (options FFDE / SDE); SDE 017456-A 'Remarks from Enquiry Department (SDE)' form 'ENQUIRY TYPE' = SDE (locked).

## Remarks (this UAT run)
UAT 30-Oct-2026 (Passed): Remarks form reached as Level 2 (BUG-08 for Level 3).

## Screenshots
- 01_actions_menu.png
- 02_78_report_dispatch_actions_menu.png
- 02_78_report_dispatch_form_opened.png
- 03_78_report_dispatch_filled_name_of_CA_empty.png
- 04_78_report_dispatch_after_submit_message.png
- 05_after_78_dispatch_actions_menu.png
- 06_78_order_actions_menu.png
- 06_78_order_form_opened.png
- 06b_78_order_actions_menu.png
- 06b_78_order_form_opened.png
- 07_78_order_filled_enquiry_type_FFDE.png
- 08_78_order_after_submit_message.png
- 09_SDE_remarks_form_enquiry_type_SDE.png
