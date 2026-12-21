# TS-062 - Subject to be different for SDE and FFDE.

- Module / area: Create DE
- Training session: 23-Sep-2026 (Additional Obs.), point 4
- UAT status: **Passed** (30-Oct-2026, Alekh Banshwar)
- Where to test: Create DE from PE (…/ebe/pdeCreate/1/<PE no>): hint under Enquiry Subject; create an SDE and an FFDE from one PE with different subjects, then check the DE List.

## Actual result
From one test PE (Z1-ENQ-2026-10-30-001953, Final Approval SDE/FFDE) an SDE (017652A, employee 8955837) and an FFDE (017652, employees 8955901 + 8955902) were created with different subjects; the DE List shows each DE with its own subject. Create DE shows the hint 'This subject will be saved for the SDE/FFDE enquiry. Change it before creating the other enquiry type if its subject is different.'

## Remarks (this UAT run)
UAT 30-Oct-2026 (Passed): Each employee can get only one enquiry type, so the PE needs at least two employees (the first test PE 001951 had one). Test employees 8955901/8955902 created in Employee Master for this (user's own contact details).

## Screenshots
- 00_after_authorize_no_actions.png
- 01_create_DE_page.png
- 02_create_DE_from_PE_form.png
- 02_final_approval_filled_SDE_FFDE.png
- 03_final_approval_after_submit_message.png
- 03_new_PE_ioeo_added.png
- 03_order_type_chosen_subject_hint.png
- 03a_ioeo_popup_filled.png
- 04_SDE_subject_employee_selected.png
- 04_new_PE_actions_menu.png
- 05_actions_menu.png
- 05_initiate_popup.png
- 06_SDE_initiate_popup.png
- 06_initiate_after_submit_message.png
- 07_SDE_initiated_after_submit_message.png
- 11_employee_list_after_SDE.png
- 20_PE_main_fields.png
- 22_employees_added.png
- 24_Case_Assessment_after_submit_message.png
- 24_Case_Assessment_filled.png
- 24_Case_Assessment_form.png
- 24_Case_Assessment_menu.png
- 25_Document_Collection_after_submit_message.png
- 25_Document_Collection_filled.png
- 25_Document_Collection_form.png
- 25_Document_Collection_menu.png
- 26_Statement_Recording_after_submit_message.png
- 26_Statement_Recording_filled.png
- 26_Statement_Recording_form.png
- 26_Statement_Recording_menu.png
- 27_Report_Writing_after_submit_message.png
- 27_Report_Writing_filled.png
- 27_Report_Writing_form.png
- 27_Report_Writing_menu.png
- 28_report_verification_after_submit_message.png
- 28_report_verification_filled.png
- 28_report_verification_form.png
- 28_report_verification_menu.png
- 29_first_approval_after_submit_message.png
- 29_first_approval_filled.png
- 29_first_approval_form.png
- 29_first_approval_menu.png
- 30_final_approval_form.png
- 30_final_approval_menu.png
- 31_submission_for_DE_after_submit_message.png
- 31_submission_for_DE_form.png
- 31_submission_for_DE_menu.png
- 32_authorize_after_submit_message.png
- 32_authorize_filled.png
- 32_authorize_form.png
- 32_authorize_menu.png
- 33_create_DE_form.png
- 34_SDE_initiated_after_submit_message.png
- 34_SDE_ready.png
- 35_FFDE_initiated_after_submit_message.png
- 35_FFDE_ready.png
- 35a_create_DE_form.png
- 36_DE_list_SDE_and_FFDE_own_subjects.png
