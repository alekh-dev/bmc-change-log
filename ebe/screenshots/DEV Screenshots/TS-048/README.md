# TS-048 - Rename to "Acknowledgement of enquiry report by employee" (manual); calculate delay from this and final statement date; >10 days is delay.

- Module / area: Enq. Report Submission
- Training session: 16-Sep-2026, point 24
- UAT status: **Passed** (30-Oct-2026, Alekh Banshwar)
- Where to test: DE detail › Actions › Enquiry Report Submitted (Enq Report Submission / CA first approval form): title and the field 'Acknowledgement of enquiry report by employee'.

## Actual result
Enq Report Submission/CA First Approval has the field 'ACKNOWLEDGEMENT OF ENQUIRY REPORT BY EMPLOYEE*' (manual date). Acknowledgement 30/10/2026 + Employee Final Statement 23/12/2026 -> DELAY (DAYS) 44 (54 days minus 10 days grace); 30/10 + 05/11 (6 days) -> 0 days.

## Remarks (this UAT run)
UAT 30-Oct-2026 (Passed): Form not submitted (cancelled). Note CR-008 (23-Sep) asks to remove these fields later.

## Screenshots
- 01_ack_30-10_final_23-12_delay.png
- 02_within_10_days_delay.png
