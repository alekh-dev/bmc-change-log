# TS-015 - Add Written Statement Received – Yes/No. If Yes, Written Statement Date mandatory; if No, allow submission without date. Delay in Enq. Report Submission blank for No.

- Module / area: PO Report / Written Statement
- Training session: 11-Sep-2026, point 15
- UAT status: **Passed** (30-Oct-2026, Alekh Banshwar)
- Where to test: PO Report/Written Statement form (after Case Hearing) and the next form Enq Report Submission

## Actual result
DE 017475, employee 4211754, PO Report: Written Statement Received = Yes with the date empty -> label 'WRITTEN STATEMENT DATE*' and Submit disabled. = No -> '*' gone, Submit enabled, submitted without a date. Next form (Enq Report Submission): Employee Final Statement Date empty and DELAY (DAYS) '—' (blank).

## Remarks (this UAT run)
UAT 30-Oct-2026 (Passed): Completes the checks left open on 30-Oct (Yes with a date was seen earlier on DE 017558). Submitted as Level 3 with the user's OK.

## Screenshots
- 01_po_report_actions_menu.png
- 01_po_report_form_opened.png
- 02_yes_with_empty_date_submit_blocked.png
- 03_no_without_date_submit_enabled.png
- 04_po_report_no_submitted_after_submit_message.png
- 05_enq_report_after_No_delay_blank_final_statement_empty.png
- step01_Case-Assigning-form-empty_168.png
- step02_Case-Assigning-form-filled_169.png
- step03_Case-Hearing-form_170.png
- step04_Next-Case-Hearing-form_171.png
- step05_PO-Report_Written-Statement-YES-with-date_173.png
- step06_PO-Report_Written-Statement-NO-label-no-star_174.png
- step07_PO-Report_YES-with-date-23-12_175.png
- step08_PO-Report-submitted_timeline-8-of-12_176.png
- step09_Enq-Report-Submission-form-filled-delay-44-days_177.png
