# TS-042 - Add "Other" option with manual input for Department and Designation across the application.

- Module / area: Master Data
- Training session: 16-Sep-2026, point 17
- UAT status: **Passed** (30-Oct-2026, Alekh Banshwar)
- Where to test: Employee Master (…/ebe/master/employees), Add Employee (PE and DE), PE Create, Dispatch / Acknowledge forms: Department and Designation dropdown › 'Others'.

## Actual result
Re-check 30-Oct: Employee Master > Add Employee - Designation 'Others' opens a 'Please specify' box; Department 'Others' opens a name box and a code box ('e.g. PA99'). PE Create Ordering Authority 'Others' opens 'Please specify' (TS-028). Custom values typed earlier appear in the shared lists.

## Remarks (this UAT run)
UAT 30-Oct-2026 (Passed): Not saved in this re-check (no new custom value added). Many test values typed under Others are now in the lists (e.g. 'tst depart', 'TEST DESIG ORDER 7.8') - clean-up advised.

## Screenshots
- R01_employee_master_Others_text_boxes.png
- TS-042_28-Oct_add-employee_typed-designations-in-dropdown.png
- TS-042_28-Oct_employee-master_list-with-typed-designation.png
- TS-042_28-Oct_employee-master_typed-designation-saved.png
