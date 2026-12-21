# TS-032 - Verification by Level 2; authorisation rights to Level 1 and 1A; notify action/status to respective lower levels.

- Module / area: Roles & Authorisation
- Training session: 16-Sep-2026, point 7
- UAT status: **Passed** (31-Oct-2026, Alekh Banshwar)
- Where to test: PE detail › Actions (login as Level 3, Level 2, then Level 1 / 1A): Report Verification, First Approval, Final Approval, Authorize. Admin must run the PE role script first.

## Actual result
Role script applied on UAT 31-Oct (AUTHORIZE: Level 1 + 1A, Level 2 removed; backup kept). New test PE Z1-ENQ-2026-10-31-001957 taken to Submitted for DE: Report Verification done by Level 2 (EBE-10016); at Authorize the Level 2-only user EBE-10016 gets no action, Level 1 (EBE-10014) and Level 1A (EBE-10017) get 'Authorize'; authorised by Level 1 (EBE-10014) -> CLOSED. Notifications: Level 3 told of verification and authorisation, Level 2 told of authorisation.

## Screenshots
- 01_authorize_menu_EBE-10016_menu.png
- 01_authorize_menu_EBE-10017_menu.png
- 02_authorize_L1A_after_submit_message.png
- 02_authorize_L1A_filled.png
- 02_authorize_L1A_form.png
- 02_authorize_L1A_menu.png
- RT01_05_initiate_popup.png
- RT01_06_initiate_after_submit_message.png
- RT01_PE_main_fields.png
- RT01_ioeo_added.png
- RT02_after_submit_message.png
- RT02_filled.png
- RT02_form.png
- RT02_menu.png
- RT03_after_submit_message.png
- RT03_filled.png
- RT03_form.png
- RT03_menu.png
- RT04_after_submit_message.png
- RT04_filled.png
- RT04_form.png
- RT04_menu.png
- RT05_after_submit_message.png
- RT05_filled.png
- RT05_form.png
- RT05_menu.png
- RT07_after_submit_message.png
- RT07_filled.png
- RT07_form.png
- RT07_menu.png
- RT08_First_Approval_after_submit_message.png
- RT08_First_Approval_filled.png
- RT08_filled.png
- RT08_form.png
- RT08_menu.png
- RT09_Final_Approval_after_submit_message.png
- RT09_Final_Approval_filled.png
- RT09_form.png
- RT09_menu.png
- RT10_Submission_For_DE_after_submit_message.png
- RT10_Submission_For_DE_filled.png
- RT10_form.png
- RT10_menu.png
- RT11_authorize_check_EBE-10014_menu.png
- RT11_authorize_check_EBE-10016_no_actions.png
- RT11_authorize_check_EBE-10017_menu.png
- RT12_Level1_after_submit_message.png
- RT12_Level1_filled.png
- RT12_Level1_form.png
- RT12_Level1_menu.png
