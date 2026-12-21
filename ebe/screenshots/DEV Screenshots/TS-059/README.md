# TS-059 - Check whether nickname is provided in API; consider it for fetching employee name.

- Module / area: Integration – Employee API
- Training session: 23-Sep-2026 (Additional Obs.), point 1
- UAT status: **Passed** (30-Oct-2026, Alekh Banshwar)
- Where to test: Any employee lookup: Add Employees popup (PE / DE), Employee Master (…/ebe/master/employees). Network tab (F12) for the 'nickname' in the employee API.

## Actual result
Name built as First + Middle + Last: 4026688 -> 'Prakash Mahadev Agre'; 8955837 (middle name null) -> 'Alekh Banshwar' (single space, no 'undefined'/'null'). Employee API /employee-service/employee/_get sends no nickname field (fields: empFname, empMname, empLname, ...).

## Remarks (this UAT run)
UAT 30-Oct-2026 (Passed): Open question answered: the API has NO nickname field, so the nickname fallback is never used on UAT.

## Screenshots
- 01_add_ioeo_popup.png
- 02_ioeo_lookup_filled.png
- 03_employee_8955837_lookup_name.png
