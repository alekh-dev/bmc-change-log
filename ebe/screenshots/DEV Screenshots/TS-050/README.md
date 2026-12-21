# TS-050 - Submit to CA (Appeal): if rejected, stop flow and provide fields for Appeal Order No. as in accepted case.

- Module / area: Appeal
- Training session: 16-Sep-2026, point 27
- UAT status: **Passed** (30-Oct-2026, Alekh Banshwar)
- Where to test: Appeal List › open the case › Actions › Submit to CA (Appeal): Accept Appeal / Reject Appeal.

## Actual result
Retest after deployment on DE 017558 (employee 1689987): after Reject Appeal no Case Close is offered to Level 2 or Level 1A (no failing step); timeline Reject Appeal shows order UAT-REJ-ORDER-050 / 30 Oct 2026; DE list shows CLOSED (was UNDER APPEAL).

## Remarks (this UAT run)
UAT 30-Oct-2026 (Passed): Retest after deployment 30-Oct-2026: BUG-14 and BUG-10 verified fixed.

## Screenshots
- 01_reject_appeal_actions_menu.png
- 01_reject_appeal_form_opened.png
- 02_reject_appeal_empty_required_fields.png
- 02_reject_appeal_remark_only_submit_state.png
- 03_accept_appeal_actions_menu.png
- 03_accept_appeal_form_opened.png
- 04_accept_appeal_filled.png
- 05_accept_appeal_after_submit_message.png
- 06_reopened_accept_appeal_saved.png
- 07_017558_request_appeal_actions_menu.png
- 07_017558_request_appeal_form_opened.png
- 08_017558_request_appeal_after_submit_message.png
- 09_017558_submit_to_CA_actions_menu.png
- 09_017558_submit_to_CA_form_opened.png
- 10_017558_submit_to_CA_after_submit_message.png
- 11_017558_reject_appeal_actions_menu.png
- 11_017558_reject_appeal_form_opened.png
- 12_017558_reject_appeal_filled.png
- 13_017558_reject_appeal_after_submit_message.png
- 14_after_reject_EBE-10014_actions_menu.png
- 14_after_reject_EBE-10017_actions_menu.png
- 15_reject_appeal_details_saved.png
- 15_timeline_actions_menu.png
- 16_submit_to_CA_details_after_reject.png
- RT01_017558_EBE-10014_main_no_actions.png
- RT02_017558_after_reject_EBE-10014_no_actions.png
- RT02_017558_after_reject_EBE-10017_no_actions.png
- RT03_timeline_reject_appeal_details.png
- RT04_DE_list_017558_status.png
