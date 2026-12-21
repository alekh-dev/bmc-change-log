# TS-020 - Display Punishment Order details in Hearing Completed (Appeal) screen for revision or retention.

- Module / area: Appeal
- Training session: 11-Sep-2026, point 20
- UAT status: **Passed** (30-Oct-2026, Alekh Banshwar)
- Where to test: Appeal List › open the case › Actions › Hearing Completed (Appeal).

## Actual result
Hearing Completed (Appeal) of SDE 017494 shows a 'Punishment Order Details' table (order no., sanction date, code '16 - मूळ निवृत्‍ती वेतनात कपात (एकरकमी)', description) next to the Appeal Order Description dropdown, where the officer keeps the order (same code) or revises it (a '(सूधारित शिक्षादेश/आदेश)' / '(अपिल आदेश)' code).

## Remarks (this UAT run)
UAT 30-Oct-2026 (Passed): There is no separate Revise / Retain switch: the choice is made through the Appeal Order Description code (as designed in ChargesheetAcknowledgement.js). Department may want to confirm this is enough.

## Screenshots
- 00_L2L1_DE017558_actions_menu.png
- 01_next_after_appoint_actions_menu.png
- 02_hearing_appeal_actions_menu.png
- 02_hearing_appeal_form_opened.png
- 03_hearing_appeal_filled.png
- 04_hearing_appeal_after_submit_message.png
- 05_next_actions_menu.png
- 06_hearing_completed_actions_menu.png
- 06_hearing_completed_form_opened.png
- 07_form_lower_part_punishment_details.png
