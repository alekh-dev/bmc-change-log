# TS-022 - If Punishment Order is passed and Acknowledgement Date entered before Appeal stage, include in Case Closed count and set status to Case Closed.

- Module / area: Case Closure
- Training session: 11-Sep-2026, point 22
- UAT status: **Passed** (30-Oct-2026, Alekh Banshwar)
- Where to test: Analytics page (…/ebe/analytics): 'Case Closed' count and the status of a case where the Punishment Order was passed and the Acknowledgement Date entered before the Appeal stage.

## Actual result
FFDE test DE 017558 (Punishment Order passed, PO Acknowledgement Date 30/10/2026 entered at Case Close, before any appeal): DE List status CLOSED; Analytics shows it as CASE CLOSED, Completed 100%, and the closed total went from 6,339 to 6,340.

## Remarks (this UAT run)
UAT 30-Oct-2026 (Passed): BUG-09: in Analytics the closed FFDE is counted under 'TRACK · OTHER - Track not recorded' instead of FFDE (FFDE closed stays 3,736). Closed with the user's OK (group E).

## Screenshots
- 01_analytics_before_close.png
- 01_analytics_before_close_search.png
- 02_case_close_017558_actions_menu.png
- 02_case_close_017558_form_opened.png
- 03_case_close_017558_after_submit_message.png
- 03_case_close_017558_filled.png
- 04_analytics_after_close.png
- 04_analytics_after_close_search.png
- 05_analytics_other_track_scope.png
- RT_BUG09_live_analytics.png
