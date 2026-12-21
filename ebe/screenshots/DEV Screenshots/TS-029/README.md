# TS-029 - Ensure Marathi conjunct characters (संयुक्त अक्षरे) render correctly in all reports without breaking or overlap.

- Module / area: Localisation / Reports
- Training session: 16-Sep-2026, point 3
- UAT status: **Passed** (30-Oct-2026, Alekh Banshwar)
- Where to test: Analytics page (…/ebe/analytics): Download Report (Excel / PDF) or Print / PDF. Look at the Marathi text.

## Actual result
Re-check 30-Oct: downloaded Analytics report eBinder_DE_Report_All_2026-10-30.xlsx (3 sheets, 61,469 Marathi cells): joined letters क्ष 6,849, ज्ञ 635, श्र 7,086, त्र 5,927, द्य 1,037 stored intact; 0 replacement characters, 0 '?' in words, 0 stray halants.

## Remarks (this UAT run)
UAT 30-Oct-2026 (Passed): Text-level check of the file; the visual check in Excel was done on 28-Oct (Alekh Banshwar). PDF / Print not checked.

## Screenshots
- R01_download_report_options.png
- R02_download_ready.png
