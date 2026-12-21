# TS-019 - Update revised Department and Designation list provided by Enquiry Department.

- Module / area: Master Data
- Training session: 11-Sep-2026, point 19
- UAT status: **Passed** (30-Oct-2026, Alekh Banshwar)
- Where to test: Any Department and Designation dropdown (for example Employee Master: …/ebe/master/employees, or Add Employee in a PE/DE).

## Actual result
Retest after deployment: Add Employee designation list (501 names) and Ordering Authority list (258) have no repeated names; 'Dy. Municipal Secretary' appears once (was 6 times).

## Remarks (this UAT run)
UAT 30-Oct-2026 (Passed): Retest after deployment 30-Oct-2026: BUG-02 verified fixed in the dropdowns. Designation.json still holds the duplicate codes (department decision).

## Screenshots
- 01_level3_employee_master_access_denied.png
- 03_pe_create_department_dropdown_level3.png
- 05_employee_master_superuser.png
- 06_add_employee_form.png
- 07_designation_new_names_present.png
- 08_FAIL_designation_same_name_6_times.png
- 09_department_new_name_present.png
- RT01_add_employee_designation_municipal_secretary_once.png
- RT02_PE_create_ordering_authority_list_has_no_repeats_name_not_in_this_list.png
