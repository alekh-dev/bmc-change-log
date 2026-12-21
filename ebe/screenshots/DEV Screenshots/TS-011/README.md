# TS-011 - Closed cases still show status "Initiate SDE"; update status to "Closed" in UI and reports.

- Module / area: Case Status / Reports
- Training session: 11-Sep-2026, point 11
- UAT status: **Passed** (30-Oct-2026, Alekh Banshwar)
- Where to test: DE list (/ebe/DEList) and Analytics (/ebe/analytics)

## Actual result
Re-check 30-Oct: after Case Close of FFDE test DE 017558 the DE List showed CLOSED and Analytics showed CASE CLOSED, Completed 100% (closed total 6,339 -> 6,340). (017558 later went UNDER APPEAL because of the appeal test.)

## Remarks (this UAT run)
UAT 30-Oct-2026 (Passed): Analytics puts the closed FFDE under 'Track OTHER' (BUG-09). Re-checked on live UAT.

## Screenshots
- Analytics_017494-CASE-CLOSED_143.png
- DE-list_017494-CLOSED_142.png
- R01_DE_list_closed_case_017558.png
- R02_analytics_017558_case_closed_100.png
- R03_017558_case_close_after_reject_actions_menu.png
- R03_017558_case_close_after_reject_form_opened.png
- R04_case_close_after_reject_filled.png
- R04_case_close_after_reject_submitted.png
- R05_DE_list_017558_UNDER_APPEAL_after_failed_close.png
- R06_analytics_017558.png
- R07_017558_after_appeal_close_actions_menu.png
- R08_analytics_after_first_close_6340_closed.png
- R09_analytics_017558_CASE_CLOSED_100.png
