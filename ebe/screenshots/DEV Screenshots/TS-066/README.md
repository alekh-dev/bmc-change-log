# TS-066 - New form after Employee Reply (FFDE only): 7.8 Report Dispatch Details – Dispatch No., Date of Dispatch, Designation of CA, Name of CA (non-mandatory), Remarks.

- Module / area: FFDE – 7.8
- Training session: 23-Sep-2026 (Additional Obs.), point 8
- UAT status: **Passed** (30-Oct-2026, Alekh Banshwar)
- Where to test: DE detail (FFDE) › Actions › 7.8 Report Dispatch Details (after Employee Reply, before 7.8 Order).

## Actual result
Re-check 30-Oct on FFDE 017495 (one employee): after Employee Reply the only action was '7.8 Report Dispatch Details' (fields Dispatch No., Date of Dispatch, Designation of CA, Name of CA, Remarks); saved with Name of CA empty; next action became 7.8 Order. Also used on FFDE 017652 (two employees) for each employee.

## Remarks (this UAT run)
UAT 30-Oct-2026 (Passed): Re-checked on live UAT.

## Screenshots
- R01_78_report_dispatch_form_after_employee_reply.png
- R02_name_of_CA_left_empty.png
- R03_saved_next_step_78_order.png
- TS-066_28-Oct_7.8-report-dispatch-form_Others-designation.png
- TS-066_28-Oct_7.8-report-dispatch-form_filled.png
