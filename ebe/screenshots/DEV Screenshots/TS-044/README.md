# TS-044 - If Punishment code 2, 20, 23 or 25 is selected, case should be closed (FFDE).

- Module / area: FFDE – Case Closure
- Training session: 16-Sep-2026, point 19
- UAT status: **Passed** (31-Oct-2026, Alekh Banshwar)
- Where to test: DE detail (FFDE) › Actions › 7.8 Order form: Punishment Code 2, 20, 23 or 25 › next step is only Case Close.

## Actual result
Retest on live after deployment (31-Oct): FFDE 017653, employee 8955902, 7.8 Order with code 2 - Level 3 (EBE-10015) has no Actions button (no Case Assigning); Level 2/1 (EBE-10014) gets only 'Case Close'.

## Screenshots
- LOCAL_RT02_after_code2_EBE-10015_actions_localhost_build.png
- R01_Acknowledge_after_submit_message.png
- R01_Acknowledge_filled.png
- R02_Employee_Reply_after_submit_message.png
- R02_Employee_Reply_filled.png
- R03_7.8_Report_Dispatch_Details_after_submit_message.png
- R03_7.8_Report_Dispatch_Details_filled.png
- R05_78_order_actions_menu.png
- R05_78_order_code_2_filled.png
- R05_78_order_form_opened.png
- R06_78_order_code_2_after_submit_message.png
- R07_after_code2_EBE-10014_actions_menu.png
- R07_after_code2_EBE-10015_actions_menu.png
- RT01_after_code2_EBE-10014_actions_menu.png
- RT01_after_code2_EBE-10015_actions_menu.png
- RT03_live_after_deploy_EBE-10014_actions_menu.png
- RT03_live_after_deploy_EBE-10015_actions_menu.png
- TS-044_28-Oct_FFDE-code-2-opens-Case-Close.png
