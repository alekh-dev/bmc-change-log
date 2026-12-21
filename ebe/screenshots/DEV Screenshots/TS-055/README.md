# TS-055 - Make Statement date non-mandatory in Add Employee.

- Module / area: Add Employee
- Training session: 17-Sep-2026, point 2
- UAT status: **Passed** (30-Oct-2026, Alekh Banshwar)
- Where to test: PE or DE detail › Add Employees popup: Statement date left empty, then Save.

## Actual result
Test PE 001951: employee 8955837 added with Statement Date and Supplement Statement Date left empty; Save gave no error; after the PE was initiated and authorised, Create DE shows the employee with Statement Date '-'.

## Remarks (this UAT run)
UAT 30-Oct-2026 (Passed): Checked as Level 3 (add) and Level 2 (Create DE).

## Screenshots
- 01_statement_date_left_empty.png
- 02_employee_saved_without_statement_date.png
