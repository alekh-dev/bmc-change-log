# TS-037 - Remove "7.8 Order" label from the entire "Remarks from Enquiry Department" form.

- Module / area: SDE
- Training session: 16-Sep-2026, point 12
- UAT status: **Passed** (30-Oct-2026, Alekh Banshwar)
- Where to test: DE detail (SDE) › Actions › Remarks from Enquiry Department (SDE) form: no '7.8 Order' label.

## Actual result
SDE DE 017456-A after Employee Reply, as Level 2 (EBE-10016): 'Remarks from Enquiry Department (SDE)' form has no '7.8' text anywhere (labels: Dispatch Number, Date of Dispatch Number, Designation / Name of CA, Order Number, Order Date, Enquiry Type, Charges Details).

## Remarks (this UAT run)
UAT 30-Oct-2026 (Passed): BUG-08: a Level 3 officer is only offered REMARKS_DEPT, which opens an empty form; the real form is for Level 1A / 2. Form opened and cancelled.

## Screenshots
- 00_SDE_017499A_actions_menu.png
- 01_acknowledge_actions_menu.png
- 01_acknowledge_form_opened.png
- 02_acknowledge_after_submit_message.png
- 02_acknowledge_filled.png
- 03_after_ack_actions_menu.png
- 04_employee_reply_actions_menu.png
- 04_employee_reply_form_opened.png
- 05_employee_reply_after_submit_message.png
- 05_employee_reply_filled.png
- 06_after_reply_actions_menu.png
- 07_after_reply_retry_actions_menu.png
- 08_remarks_from_enquiry_dept_SDE_form.png
- 09_remarks_form_lower_part.png
- 10_017456A_acknowledge_actions_menu.png
- 10_017456A_acknowledge_form_opened.png
- 11_017456A_acknowledge_after_submit_message.png
- 11_017456A_acknowledge_filled.png
- 12_017456A_reply_actions_menu.png
- 12_017456A_reply_form_opened.png
- 13_017456A_reply_after_submit_message.png
- 13_017456A_reply_filled.png
- 14_017456A_after_reply_L2_actions_menu.png
- 15_remarks_SDE_L2_actions_menu.png
- 15_remarks_SDE_L2_form_opened.png
- 16_remarks_SDE_no_78_label.png
- 17_remarks_SDE_lower_part.png
- RT_BUG08_live_remarks_form.png
