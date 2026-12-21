# TS-018 - Add Name and Designation of Appeal Authority 1 and 2 in Appoint Appeal Officer form; at least one mandatory.

- Module / area: Appeal
- Training session: 11-Sep-2026, point 18
- UAT status: **Passed** (30-Oct-2026, Alekh Banshwar)
- Where to test: Appeal List › open the case › Actions › Appoint Appeal Officer: Authority 1 and 2 (Name and Designation).

## Actual result
Appoint Appeal Officer has Name + Designation of Appeal Authority 1 and 2. All four empty: Submit disabled. Only Authority 1: Submit enabled. Only Authority 2: Submit enabled. Saved with both; reopened details show both names and designations.

## Remarks (this UAT run)
UAT 30-Oct-2026 (Passed): Only one real save possible on this case (with both authorities); 'only 1' and 'only 2' checked by the Submit button state. BUG-03 (Low): labels show raw keys NAME_OF_APPEAL_AUTHORITY_1 etc., details headers misspelt ('DESGINATION', 'AUTHROITY'), no error text when all empty.

## Screenshots
- 00_next_after_accept_actions_menu.png
- 00_reopen_actions_menu.png
- 00_reopen_form_opened.png
- 01_all_four_empty_submit_state.png
- 02_only_authority_1_filled.png
- 03_only_authority_2_filled.png
- 04_both_authorities_filled.png
- 05_appoint_appeal_officer_after_submit_message.png
- 06_reopened_both_authorities_saved.png
