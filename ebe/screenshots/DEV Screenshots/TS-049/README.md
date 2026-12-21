# TS-049 - Map Punishment Order and 7.8 user roles to Level 3 along with Levels 2, 1 and 1A.

- Module / area: Roles & Authorisation
- Training session: 16-Sep-2026, point 25
- UAT status: **Passed** (31-Oct-2026, Alekh Banshwar)
- Where to test: DE detail › Actions: Punishment Order and 7.8 Order offered to Level 1A and Level 3 (login as each). Admin must run the Punishment Order role script first.

## Actual result
Role script applied on UAT 31-Oct (Level 1A added to PUNISHMENT_ORDER x2, PUNISHMENT_ORDER_REVIEW, REVIEW, REVIEW_FFDE; backup kept). SDE 017652A (employee at Employee Replied): Level 1A (EBE-10017) and Level 3 (EBE-10015) are offered 'Order/Punishment Order'. New test FFDE Z1-MH-DE-ENQ-2026-10-31-017655 (employee 8955901) taken to Employee Reply: Levels 1A, 3, 2 and 1 are offered '7.8 Report Dispatch Details'; after Level 1A saved it, Level 1A and Level 3 are offered '7.8 Order'.

## Screenshots
- RT01_SDE_017652A_EBE-10015_actions_menu.png
- RT01_SDE_017652A_EBE-10017_actions_menu.png
- RT02_new_FFDE_main_fields.png
- RT03_employee_saved.png
- RT04_initiate_FFDE_after_submit_message.png
- RT05_chargesheet_form.png
- RT06_chargesheet_filled.png
- RT07_chargesheet_after_submit_message.png
- RT11_Dispatch_after_submit_message.png
- RT11_Dispatch_filled.png
- RT12_Acknowledge_after_submit_message.png
- RT12_Acknowledge_filled.png
- RT13_Employee_Reply_after_submit_message.png
- RT13_Employee_Reply_filled.png
- RT20_FFDE_017655_EBE-10014_actions_menu.png
- RT20_FFDE_017655_EBE-10015_actions_menu.png
- RT20_FFDE_017655_EBE-10016_actions_menu.png
- RT20_FFDE_017655_EBE-10017_actions_menu.png
- RT21_Level1A_7.8_Report_Dispatch_Details_after_submit_message.png
- RT21_Level1A_7.8_Report_Dispatch_Details_filled.png
- RT22_after_dispatch_details_EBE-10015_actions_menu.png
- RT22_after_dispatch_details_EBE-10017_actions_menu.png
