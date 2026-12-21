# TS-003 - On employee transfer or addition of a new employee, provide the Chief Enquiry Officer access to add/update Designation and employee details.

- Module / area: Master Data
- Training session: 11-Sep-2026, point 3
- UAT status: **Passed** (31-Oct-2026, Alekh Banshwar)
- Where to test: Login as Chief Enquiry Officer. PE or DE detail page › Employee list › Add Employees (after the list is locked), and edit an employee row (Department / Designation / mobile).

## Actual result
Test user EBE-10014 given CHIEF_ENQUIRY_OFFICER (31-Oct). Locked DE 017652 (chargesheet started) and locked PE 001954 (finally approved): 'Add Employee' shown for EBE-10014, not for EBE-10016 (Level 2, no role). In the Add Employee form a master code (8955837) fills the details; Department, Designation and Mobile stay editable for the Chief Enquiry Officer (name, email, retirement date stay from the master). Form closed without saving.

## Screenshots
- RT01_DE017652_EBE-10014_add_employee_form.png
- RT01_DE017652_EBE-10014_employee_list.png
- RT01_DE017652_EBE-10016_employee_list.png
- RT02_DE017652_EBE-10014_master_code_filled.png
- RT03_PE001954_EBE-10014_employee_list.png
- RT03_PE001954_EBE-10016_employee_list.png
