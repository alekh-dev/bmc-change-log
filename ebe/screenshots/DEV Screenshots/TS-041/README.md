# TS-041 - Stipulated period default: SDE – 30 days; FFDE – show both 30 and 60 days.

- Module / area: Case Closure
- Training session: 16-Sep-2026, point 16
- UAT status: **Passed** (30-Oct-2026, Alekh Banshwar)
- Where to test: DE detail › Actions › Case Close form: Stipulated Period (SDE 30 days, FFDE 30 and 60 days).

## Actual result
Case Close form: SDE (DE 017499A) shows Stipulated Period '30 days' already filled; FFDE (DE 017558) offers both '30 days' and '60 days'.

## Remarks (this UAT run)
UAT 30-Oct-2026 (Passed): Opened as Level 2/1 (EBE-10014) and cancelled; no case was closed. The SDE Punishment Order (code 3) was submitted first to reach Case Close, with the user's OK.

## Screenshots
- 01_FFDE_017558_case_close_actions_menu.png
- 01_FFDE_017558_case_close_form_opened.png
- 02_SDE_punishment_order_filled.png
- 03_SDE_punishment_order_after_submit_message.png
- 04_SDE_after_PO_EBE-10014_actions_menu.png
- 04_SDE_after_PO_EBE-10015_no_actions.png
- 05_SDE_case_close_actions_menu.png
- 05_SDE_case_close_form_opened.png
