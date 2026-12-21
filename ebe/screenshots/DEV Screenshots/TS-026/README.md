# TS-026 - Allow selection of multiple employees during Hearing, as the Hearing form is the same for all.

- Module / area: Hearing
- Training session: 15-Sep-2026, point 4
- UAT status: **Passed** (31-Oct-2026, Alekh Banshwar)
- Where to test: DE detail › Actions › Case Hearing form (case with several employees): select two or more employees, then open each employee.

## Actual result
Retest on live after deployment (31-Oct): FFDE 017652, employee 8955901 > Case Hearing - the header picker lists UAT Testone and UAT Testtwo (clicked one pre-selected); both selected, one hearing submitted, both employees moved to CASE_HEARD. Note: the '+1 more' chip shows the raw key EBE_MORE until upload_labels.sh is run.

## Screenshots
- 00_new_test_employee_8955901_filled.png
- 00_new_test_employee_8955902_filled.png
- 00_new_test_employee_8955902_saved.png
- 01_FFDE_017652_chargesheet_form.png
- 02_chargesheet_filled_8955901.png
- 02_chargesheet_filled_8955902.png
- 03_chargesheet_8955901_after_submit_message.png
- 03_chargesheet_8955902_after_submit_message.png
- 11_8955901_Acknowledge_after_submit_message.png
- 11_8955901_Acknowledge_filled.png
- 11_8955902_Dispatch_after_submit_message.png
- 11_8955902_Dispatch_filled.png
- 12_8955901_Employee_Reply_after_submit_message.png
- 12_8955901_Employee_Reply_filled.png
- 12_8955902_Acknowledge_after_submit_message.png
- 12_8955902_Acknowledge_filled.png
- 13_8955902_Employee_Reply_after_submit_message.png
- 13_8955902_Employee_Reply_filled.png
- 14_8955901_7.8_Report_Dispatch_Details_after_submit_message.png
- 14_8955901_7.8_Report_Dispatch_Details_filled.png
- 14_8955902_7.8_Report_Dispatch_Details_after_submit_message.png
- 14_8955902_7.8_Report_Dispatch_Details_filled.png
- 15_8955901_7.8_Order_after_submit_message.png
- 15_8955901_7.8_Order_filled.png
- 15_8955902_7.8_Order_after_submit_message.png
- 15_8955902_7.8_Order_filled.png
- 17_8955902_case_assigning_actions_menu.png
- 17_8955902_case_assigning_form_opened.png
- 18_8955902_case_assigning_after_submit_message.png
- 18_8955902_case_assigning_filled.png
- 19_8955901_case_assigning_actions_menu.png
- 19_8955901_case_assigning_after_submit_message.png
- 19_8955901_case_assigning_filled.png
- 19_8955901_case_assigning_form_opened.png
- 21_case_hearing_actions_menu.png
- 21_case_hearing_form_opened.png
- LOCAL_RT01_8955901_actions_menu_localhost_build.png
- LOCAL_RT02_case_hearing_form_header_picker_localhost_build.png
- LOCAL_RT03_case_hearing_employee_picker_open_localhost_build.png
- RT01_8955901_actions_menu.png
- RT02_FAIL_deployed_case_hearing_no_employee_picker.png
- RT04_live_case_hearing_picker_both_employees.png
- RT05_live_case_hearing_filled_two_employees.png
- RT06_live_case_hearing_two_employees_after_submit_message.png
