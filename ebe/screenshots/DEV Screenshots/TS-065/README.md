# TS-065 - Make Sub Department non-mandatory in Dispatch.

- Module / area: Dispatch
- Training session: 23-Sep-2026 (Additional Obs.), point 7
- UAT status: **Passed** (30-Oct-2026, Alekh Banshwar)
- Where to test: DE detail › Actions › Dispatch form: Sub Department left empty, then Submit.

## Actual result
Re-check 30-Oct on new test FFDE 017653 (employee 8955902): Dispatch submitted with Sub Department left empty (number UAT-DISP-065, date 30/10/2026); no error; employee moved to DISPATCH FFDE.

## Remarks (this UAT run)
UAT 30-Oct-2026 (Passed): Dispatch form 'Charge Sheet Details' table shows raw keys EBE_BREACHOFMUNICIPALCONDUCTRULEMC / EBE_PUNISHABLEUNDERMMCACT (label rows missing).

## Screenshots
- 02_chargesheet_filled_8955902.png
- 03_chargesheet_8955902_after_submit_message.png
- 03_new_PE_ioeo_added.png
- 03a_ioeo_popup_filled.png
- R00_new_DE_form.png
- R01_new_FFDE_main_fields.png
- R02_employees_added.png
- R03_new_DE_actions.png
- R04_initiate_FFDE_after_submit_message.png
- R05_new_FFDE_in_list.png
- R05b_chargesheet_form_DE_017653.png
- R06_dispatch_actions_menu.png
- R06_dispatch_form_opened.png
- R07_dispatch_sub_department_empty.png
- R08_dispatch_after_submit_message.png
