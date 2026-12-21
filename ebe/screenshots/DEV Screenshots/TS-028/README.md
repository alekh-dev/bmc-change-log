# TS-028 - Update Designation of Ordering Authority dropdown with Competent Authority designations; add "Other" with manual entry.

- Module / area: PE
- Training session: 16-Sep-2026, point 2
- UAT status: **Passed** (30-Oct-2026, Alekh Banshwar)
- Where to test: PE detail page, Designation of Ordering Authority dropdown; also PE detail › Actions › First Approval / Final Approval (Designation of Competent Authority).

## Actual result
PE Create > Designation of Ordering Authority lists the Competent Authority designations (all 238 names of 'Designation of Competent Authority Final.xlsx' are in the list of 258) and ends with 'Others'; choosing Others opens a 'Please specify' text box that accepts typed text.

## Remarks (this UAT run)
UAT 30-Oct-2026 (Passed): Checked as Level 3 (EBE-10015), form not saved. Note: the list also holds test values typed under Others earlier (e.g. 'TEST DESIG ORDER 7.8'). First/Final Approval designation not checked here (covered by TS-042).

## Screenshots
- 01_pe_create_form.png
- 02_ordering_authority_list_has_Others.png
- 03_Others_opens_text_box_typed.png
