# TS-030 - Record proposed extension at Level 3; route to Level 2/1 for authorisation (notify Level 1 if approved by Level 2); L2/L1 can modify period; granted on final authorisation.

- Module / area: Extension Workflow
- Training session: 16-Sep-2026, point 4
- UAT status: **Passed** (30-Oct-2026, Alekh Banshwar)
- Where to test: DE detail › Actions › Employee Reply Extension (as Level 3). Only the screen works; routing to Level 2 / 1 is not built.

## Actual result
As Level 3 (EBE-10015) on SDE 017499A: Employee Extension recorded (asked 30/10/2026, 15 days, granted Yes, 30/10/2026) and saved; reopened details show 15 days, grant true, order type SDE.

## Remarks (this UAT run)
UAT 30-Oct-2026 (Passed): Routing to Level 2 / Level 1 is not built (as the sheet says, not failed for that). BUG-06: Submit needs 'Reason for not extension' even when granted = Yes (no '*', no message); title shows raw key EMPLOYEE_EXTENSION_SDE; 'EXTENTION' spelling.

## Screenshots
- 01_employee_extension_actions_menu.png
- 01_employee_extension_form_opened.png
- 01b_employee_extension_actions_menu.png
- 01b_employee_extension_form_opened.png
- 02_extension_all_filled_submit_state.png
- 02_extension_filled.png
- 03_extension_after_submit_message.png
- 04_after_extension_actions_menu.png
- 04_reopened_extension_saved.png
- RT_BUG06_1_Dispatch_after_submit_message.png
- RT_BUG06_1_Dispatch_filled.png
- RT_BUG06_2_Acknowledge_after_submit_message.png
- RT_BUG06_2_Acknowledge_filled.png
- RT_BUG06_chargesheet_form.png
- RT_BUG06_cs_chargesheet_after_submit_message.png
- RT_BUG06_cs_filled_chargesheet_filled.png
- RT_BUG06_live_grant_no_reason_required.png
- RT_BUG06_live_grant_yes_no_reason_needed.png
