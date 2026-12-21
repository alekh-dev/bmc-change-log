# TS-002 - Designation should be displayed in Marathi, even when English is selected.

- Module / area: Localisation
- Training session: 11-Sep-2026, point 2
- UAT status: **Passed** (30-Oct-2026, Alekh Banshwar)
- Where to test: Any screen with a Designation, with language = English. Example: Employee list on a DE/PE, or Case Assigning form.

## Actual result
Retest after deployment (English): employee 8955837 stored as 'Junior Engineer ( B&R)' now shows 'जूनियर अभियंता (बी अँड आर)'; IO/EO designation also Marathi (DE 017652A, 017653).

## Remarks (this UAT run)
UAT 30-Oct-2026 (Passed): Retest after deployment 30-Oct-2026: BUG-13 verified fixed.

## Screenshots
- R01_english_employee_and_ioeo_designation_marathi.png
- RT01_english_017652A_employee_and_ioeo_designation_in_marathi.png
- TS-002_28-Oct_employee-master_designations-in-Marathi-with-English-language.png
- TS-002_28-Oct_employee-master_designations-in-Marathi-with-English-language_2.png
