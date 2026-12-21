# TS-009 - SAP accepts a maximum of 225 characters for Subject; limitation to be confirmed.

- Module / area: SAP Integration
- Training session: 11-Sep-2026, point 9
- UAT status: **Passed** (30-Oct-2026, Alekh Banshwar)
- Where to test: Create PE page (PE List › Create) and Create DE page (…/ebe/DeptCreate or …/ebe/pdeCreate/1/<PE no>): Enquiry Subject box.

## Actual result
Retest after deployment: pasting 300 characters into Enquiry Subject keeps the first 225 on PE Create and on Create DE.

## Remarks (this UAT run)
UAT 30-Oct-2026 (Passed): Retest after deployment 30-Oct-2026: BUG-17 verified fixed on PE Create and Create DE.

## Screenshots
- Create-DE_225-limit-alert_139.png
- Create-PE_225-limit-alert_140.png
- R01_PE_create_subject_stops_at_225.png
- R02_PE_create_paste_300_chars_result.png
- RT01_DE_create_paste_300_cut_to_225.png
- RT01_PE_create_paste_300_cut_to_225.png
