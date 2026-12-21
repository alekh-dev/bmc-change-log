# TS-046 - Rename Next case hearing as Case hearing 1, 2…; show Date of Hearing against each in workflow timeline.

- Module / area: Case Hearing / Timeline
- Training session: 16-Sep-2026, point 22
- UAT status: **Passed** (30-Oct-2026, Alekh Banshwar)
- Where to test: DE detail › Actions › Case Hearing, then Next Case Hearing (add two hearings): names 'Case hearing 1 / 2' and the Workflow Timeline.

## Actual result
DE 017475, employee 4211754: two hearings added (Case Hearing, then Next Case Hearing). Hearing numbers 'Hearing-1' / 'Hearing-2'; the Workflow Timeline shows 'CASE HEARING 1 - 30 OCT 2026' and 'CASE HEARING 2 - 05 NOV 2026'. Hearing 2's date is taken from hearing 1's Next Hearing Date.

## Remarks (this UAT run)
UAT 30-Oct-2026 (Passed): Note: the action in the menu and the status badge still read 'Next Case Hearing' / 'NEXT CASE HEARING' (only the hearings themselves are numbered). Submitted as Level 3 with the user's OK.

## Screenshots
- 01_DE_017558_timeline_case_hearing_1_with_date.png
- 02_DE017475_4211754_actions_menu.png
- 03_case_hearing_actions_menu.png
- 03_case_hearing_form_opened.png
- 04_hearing1_hearing_after_submit_message.png
- 04_hearing1_hearing_filled.png
- 05_after_hearing1_actions_menu.png
- 06_next_case_hearing_actions_menu.png
- 06_next_case_hearing_form_opened.png
- 07_hearing2_filled.png
- 08_hearing2_after_submit_message.png
- 09_timeline_case_hearing_1_and_2_with_dates.png
